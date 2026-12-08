import Foundation
import AuthenticationServices
import CryptoKit
import UIKit

struct AuthSession: Codable {
    let uid: String
    let email: String
    let displayName: String
    let emailVerified: Bool
    let provider: String
    var idToken: String
    var refreshToken: String
    var expiresAt: TimeInterval

    init(
        uid: String,
        email: String,
        displayName: String = "",
        emailVerified: Bool,
        provider: String,
        idToken: String,
        refreshToken: String,
        expiresAt: TimeInterval
    ) {
        self.uid = uid
        self.email = email
        self.displayName = displayName
        self.emailVerified = emailVerified
        self.provider = provider
        self.idToken = idToken
        self.refreshToken = refreshToken
        self.expiresAt = expiresAt
    }

    var isAdmin: Bool {
        emailVerified && email.lowercased() == FirebaseConfig.adminEmail
    }
}

enum FirebaseConfig {
    static let adminEmail = "rahand.plus1@gmail.com"

    static var apiKey: String {
        Bundle.main.object(forInfoDictionaryKey: "FirebaseAPIKey") as? String ?? ""
    }

    static var projectId: String {
        Bundle.main.object(forInfoDictionaryKey: "FirebaseProjectID") as? String ?? ""
    }

    static var databaseId: String {
        Bundle.main.object(forInfoDictionaryKey: "FirestoreDatabaseID") as? String ?? ""
    }

    static var iosClientId: String {
        let fromPlist = (Bundle.main.object(forInfoDictionaryKey: "FirebaseIOSClientID") as? String ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        if !fromPlist.isEmpty { return fromPlist }
        return (UserDefaults.standard.string(forKey: "halabja_custom_ios_client_id_v1") ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }

    static func saveCustomIOSClientId(_ value: String) {
        let normalized = normalizeClientId(value)
        if normalized.isEmpty {
            UserDefaults.standard.removeObject(forKey: "halabja_custom_ios_client_id_v1")
        } else {
            UserDefaults.standard.set(normalized, forKey: "halabja_custom_ios_client_id_v1")
        }
    }

    static func normalizeClientId(_ raw: String) -> String {
        let trimmed = raw
            .replacingOccurrences(of: "<string>", with: "")
            .replacingOccurrences(of: "</string>", with: "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "\"", with: "")
            .replacingOccurrences(of: "'", with: "")
        if trimmed.hasPrefix("com.googleusercontent.apps.") {
            return trimmed.split(separator: ".").reversed().joined(separator: ".")
        }
        return trimmed
    }

    static var documentsBaseURL: String {
        "https://firestore.googleapis.com/v1/projects/\(projectId)/databases/\(databaseId)/documents"
    }
}

enum FirebaseServiceError: LocalizedError {
    case missingConfig(String)
    case authFailed(String)
    case firestoreFailed(String)

    var errorDescription: String? {
        switch self {
        case .missingConfig(let msg): return msg
        case .authFailed(let msg): return msg
        case .firestoreFailed(let msg): return msg
        }
    }
}

final class WebAuthPresentationProvider: NSObject, ASWebAuthenticationPresentationContextProviding {
    static let shared = WebAuthPresentationProvider()

    func presentationAnchor(for session: ASWebAuthenticationSession) -> ASPresentationAnchor {
        let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
        return scenes.flatMap { $0.windows }.first { $0.isKeyWindow } ?? ASPresentationAnchor()
    }
}

@MainActor
final class FirebaseService {
    static let shared = FirebaseService()
    private let sessionStorageKey = "halabja_firebase_auth_session_v1"
    private var activeWebAuthSession: ASWebAuthenticationSession?
    private var pendingAuthContinuation: CheckedContinuation<URL, Error>?

    private init() {}

    func loadSavedSession() -> AuthSession? {
        guard let data = UserDefaults.standard.data(forKey: sessionStorageKey),
              let session = try? JSONDecoder().decode(AuthSession.self, from: data) else {
            return nil
        }
        return session
    }

    func saveSession(_ session: AuthSession?) {
        if let session, let data = try? JSONEncoder().encode(session) {
            UserDefaults.standard.set(data, forKey: sessionStorageKey)
        } else {
            UserDefaults.standard.removeObject(forKey: sessionStorageKey)
        }
    }

    func refreshSessionIfNeeded(_ session: AuthSession) async throws -> AuthSession {
        if Date().timeIntervalSince1970 < (session.expiresAt - 90) {
            return session
        }
        let urlString = "https://securetoken.googleapis.com/v1/token?key=\(FirebaseConfig.apiKey)"
        guard let url = URL(string: urlString) else {
            throw FirebaseServiceError.missingConfig("ڕێکخستنی Firebase نادروستە")
        }
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.setValue("application/x-www-form-urlencoded", forHTTPHeaderField: "Content-Type")
        let body = "grant_type=refresh_token&refresh_token=\(session.refreshToken)"
        req.httpBody = body.data(using: .utf8)

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let newToken = json["id_token"] as? String else {
            throw FirebaseServiceError.authFailed("تکایە دووبارە بچۆ ژوورەوە")
        }
        let newRefresh = (json["refresh_token"] as? String) ?? session.refreshToken
        let expiresIn = Double((json["expires_in"] as? String) ?? "3600") ?? 3600
        let updated = AuthSession(
            uid: session.uid,
            email: session.email,
            displayName: session.displayName,
            emailVerified: session.emailVerified,
            provider: session.provider,
            idToken: newToken,
            refreshToken: newRefresh,
            expiresAt: Date().timeIntervalSince1970 + expiresIn
        )
        saveSession(updated)
        return updated
    }

    func signInWithApple(idToken: String, rawNonce: String) async throws -> AuthSession {
        return try await exchangeIdpToken(
            postBody: "id_token=\(urlEncode(idToken))&providerId=apple.com",
            nonce: rawNonce,
            provider: "apple"
        )
    }

    func signInWithGoogleViaBrowser(customIOSClientId: String? = nil) async throws -> AuthSession {
        let rawInput = (customIOSClientId?.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty == false)
            ? customIOSClientId!
            : FirebaseConfig.iosClientId
        let clientId = FirebaseConfig.normalizeClientId(rawInput)

        guard !clientId.isEmpty else {
            throw FirebaseServiceError.missingConfig(
                "بۆ گووگڵ لە ئایفۆندا، لە Google Cloud / Firebase Console کۆدی iOS CLIENT_ID دروست بکە و لێرە دایبنێ."
            )
        }

        guard clientId.hasSuffix(".apps.googleusercontent.com"), !clientId.contains("xxxx") else {
            throw FirebaseServiceError.missingConfig(
                "ئەم کۆدە iOS Client ID ڕاستەقینە نییە. دەبێت وەک 571297799025-....apps.googleusercontent.com بێت (نەک Bundle ID یان 1:571297799025:ios:...)."
            )
        }

        guard clientId.hasPrefix("571297799025-") else {
            throw FirebaseServiceError.missingConfig(
                "ئەم کۆدە هی پڕۆژەی gen-lang-client-0763510157 (571297799025) نییە. لە ناو هەمان پڕۆژەدا iOS OAuth Client دروست بکە."
            )
        }

        let webClientId = (Bundle.main.object(forInfoDictionaryKey: "FirebaseWebClientID") as? String ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        if !webClientId.isEmpty && clientId == webClientId {
            throw FirebaseServiceError.missingConfig(
                "ئەم کۆدە Web Client ID یە؛ پێویستە جۆری iOS OAuth Client ID دابنێیت."
            )
        }

        let reversedScheme = clientId.split(separator: ".").reversed().joined(separator: ".")
        let redirectUri = "\(reversedScheme):/oauth2redirect"
        let codeVerifier = randomNonceString(length: 64)
        let codeChallenge = sha256Base64URL(codeVerifier)

        var components = URLComponents(string: "https://accounts.google.com/o/oauth2/v2/auth")!
        components.queryItems = [
            URLQueryItem(name: "client_id", value: clientId),
            URLQueryItem(name: "redirect_uri", value: redirectUri),
            URLQueryItem(name: "response_type", value: "code"),
            URLQueryItem(name: "scope", value: "openid email profile"),
            URLQueryItem(name: "code_challenge", value: codeChallenge),
            URLQueryItem(name: "code_challenge_method", value: "S256")
        ]

        guard let authURL = components.url else {
            throw FirebaseServiceError.authFailed("نەتوانرا بەستەری گووگڵ دروست بکرێت")
        }

        let callbackURL: URL = try await withCheckedThrowingContinuation { continuation in
            self.pendingAuthContinuation = continuation
            let authSession = ASWebAuthenticationSession(
                url: authURL,
                callbackURLScheme: reversedScheme
            ) { url, error in
                Task { @MainActor [weak self] in
                    guard let self, let cont = self.pendingAuthContinuation else { return }
                    self.pendingAuthContinuation = nil
                    self.activeWebAuthSession = nil
                    if let error = error {
                        cont.resume(throwing: error)
                    } else if let url = url {
                        cont.resume(returning: url)
                    } else {
                        cont.resume(throwing: FirebaseServiceError.authFailed("چوونەژوورەوە هەڵوەشایەوە"))
                    }
                }
            }
            self.activeWebAuthSession = authSession
            authSession.presentationContextProvider = WebAuthPresentationProvider.shared
            authSession.prefersEphemeralWebBrowserSession = false
            if !authSession.start() {
                let cont = self.pendingAuthContinuation
                self.pendingAuthContinuation = nil
                self.activeWebAuthSession = nil
                cont?.resume(throwing: FirebaseServiceError.authFailed("نەتوانرا پەڕەی چوونەژوورەوە بکرێتەوە"))
            }
        }

        guard let queryItems = URLComponents(url: callbackURL, resolvingAgainstBaseURL: false)?.queryItems,
              let code = queryItems.first(where: { $0.name == "code" })?.value else {
            throw FirebaseServiceError.authFailed("کۆدی دڵنیایی گووگڵ نەگەڕایەوە")
        }

        var tokenReq = URLRequest(url: URL(string: "https://oauth2.googleapis.com/token")!)
        tokenReq.httpMethod = "POST"
        tokenReq.setValue("application/x-www-form-urlencoded", forHTTPHeaderField: "Content-Type")
        let tokenBody = [
            "client_id=\(urlEncode(clientId))",
            "code=\(urlEncode(code))",
            "code_verifier=\(urlEncode(codeVerifier))",
            "grant_type=authorization_code",
            "redirect_uri=\(urlEncode(redirectUri))"
        ].joined(separator: "&")
        tokenReq.httpBody = tokenBody.data(using: .utf8)

        let (tokenData, tokenResp) = try await URLSession.shared.data(for: tokenReq)
        guard let tokenHttp = tokenResp as? HTTPURLResponse, (200...299).contains(tokenHttp.statusCode),
              let tokenJson = try? JSONSerialization.jsonObject(with: tokenData) as? [String: Any],
              let googleIdToken = tokenJson["id_token"] as? String else {
            throw FirebaseServiceError.authFailed("گۆڕینەوەی کۆدی گووگڵ سەرکەوتوو نەبوو")
        }

        return try await exchangeIdpToken(
            postBody: "id_token=\(urlEncode(googleIdToken))&providerId=google.com",
            nonce: nil,
            provider: "google"
        )
    }

    private func exchangeIdpToken(postBody: String, nonce: String?, provider: String) async throws -> AuthSession {
        let urlString = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=\(FirebaseConfig.apiKey)"
        guard let url = URL(string: urlString) else {
            throw FirebaseServiceError.missingConfig("ڕێکخستنی Firebase نادروستە")
        }

        var bodyDict: [String: Any] = [
            "postBody": postBody,
            "requestUri": "http://localhost",
            "returnIdpCredential": true,
            "returnSecureToken": true
        ]
        if let nonce {
            bodyDict["nonce"] = nonce
        }

        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        req.httpBody = try JSONSerialization.data(withJSONObject: bodyDict)

        let (data, response) = try await URLSession.shared.data(for: req)
        let json = (try? JSONSerialization.jsonObject(with: data) as? [String: Any]) ?? [:]
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let idToken = json["idToken"] as? String,
              let uid = json["localId"] as? String else {
            let apiMsg = ((json["error"] as? [String: Any])?["message"] as? String) ?? "چوونەژوورەوە سەرکەوتوو نەبوو"
            throw FirebaseServiceError.authFailed(apiMsg)
        }

        let email = (json["email"] as? String) ?? ""
        let displayName = (json["displayName"] as? String) ?? ((json["fullName"] as? String) ?? "")
        let emailVerified = (json["emailVerified"] as? Bool) ?? true
        let refreshToken = (json["refreshToken"] as? String) ?? ""
        let expiresIn = Double((json["expiresIn"] as? String) ?? "3600") ?? 3600

        let session = AuthSession(
            uid: uid,
            email: email,
            displayName: displayName,
            emailVerified: emailVerified,
            provider: provider,
            idToken: idToken,
            refreshToken: refreshToken,
            expiresAt: Date().timeIntervalSince1970 + expiresIn
        )
        saveSession(session)
        return session
    }

    // MARK: - User Account Registration & Role Checks

    func syncCurrentUserAccount(session: AuthSession) async {
        do {
            let validSession = try await refreshSessionIfNeeded(session)
            let docUrl = "\(FirebaseConfig.documentsBaseURL)/user_accounts/\(validSession.uid)"
            let exists = try await documentExists(fullDocUrl: docUrl, token: validSession.idToken)
            let docPath = "projects/\(FirebaseConfig.projectId)/databases/\(FirebaseConfig.databaseId)/documents/user_accounts/\(validSession.uid)"

            let safeEmail = String(validSession.email.trimmingCharacters(in: .whitespacesAndNewlines).prefix(200))
            let safeName = String(validSession.displayName.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
            let safeProvider = String(validSession.provider.prefix(60)).isEmpty ? "google" : String(validSession.provider.prefix(60))

            var fields: [String: Any] = [
                "email": ["stringValue": safeEmail],
                "displayName": ["stringValue": safeName],
                "provider": ["stringValue": safeProvider]
            ]

            var write: [String: Any] = [
                "currentDocument": ["exists": exists],
                "update": [
                    "name": docPath,
                    "fields": fields
                ]
            ]

            if exists {
                write["updateMask"] = ["fieldPaths": ["email", "displayName", "provider"]]
                write["updateTransforms"] = [
                    ["fieldPath": "lastLoginAt", "setToServerValue": "REQUEST_TIME"],
                    ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
                ]
            } else {
                fields["role"] = ["stringValue": validSession.isAdmin ? "ADMIN" : "MEMBER"]
                write["update"] = [
                    "name": docPath,
                    "fields": fields
                ]
                write["updateTransforms"] = [
                    ["fieldPath": "lastLoginAt", "setToServerValue": "REQUEST_TIME"],
                    ["fieldPath": "createdAt", "setToServerValue": "REQUEST_TIME"],
                    ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
                ]
            }
            try await commitWrites([write], token: validSession.idToken)
        } catch {
            // Non-blocking sync for login directory
        }
    }

    func checkIsHelper(session: AuthSession) async -> Bool {
        if session.isAdmin { return false }
        do {
            let validSession = try await refreshSessionIfNeeded(session)
            return try await documentExists(
                fullDocUrl: "\(FirebaseConfig.documentsBaseURL)/helpers/\(validSession.uid)",
                token: validSession.idToken
            )
        } catch {
            return false
        }
    }

    func fetchUserAccounts(session: AuthSession) async throws -> [UserAccountRecord] {
        let validSession = try await refreshSessionIfNeeded(session)
        guard validSession.isAdmin else { return [] }
        let urlString = "\(FirebaseConfig.documentsBaseURL):runQuery"
        guard let url = URL(string: urlString) else { return [] }

        let queryObj: [String: Any] = [
            "from": [["collectionId": "user_accounts"]]
        ]
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.setValue("Bearer \(validSession.idToken)", forHTTPHeaderField: "Authorization")
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        req.httpBody = try JSONSerialization.data(withJSONObject: ["structuredQuery": queryObj])

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            throw FirebaseServiceError.firestoreFailed(extractErrorMessage(from: data))
        }
        guard let rows = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
            return []
        }

        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        let fallbackFormatter = ISO8601DateFormatter()

        return rows.compactMap { row -> UserAccountRecord? in
            guard let doc = row["document"] as? [String: Any],
                  let name = doc["name"] as? String,
                  let fields = doc["fields"] as? [String: Any] else {
                return nil
            }
            let uid = name.split(separator: "/").last.map(String.init) ?? ""
            guard !uid.isEmpty else { return nil }
            let tsStr = (fields["lastLoginAt"] as? [String: Any])?["timestampValue"] as? String
            let date = tsStr.flatMap { formatter.date(from: $0) ?? fallbackFormatter.date(from: $0) }
            return UserAccountRecord(
                uid: uid,
                email: stringField(fields, "email") ?? "",
                displayName: stringField(fields, "displayName") ?? "",
                provider: stringField(fields, "provider") ?? "google",
                role: StaffRole(firestoreValue: stringField(fields, "role")),
                lastLoginAt: date
            )
        }.sorted { lhs, rhs in
            if lhs.role != rhs.role {
                let order: [StaffRole: Int] = [.admin: 0, .helper: 1, .member: 2]
                return (order[lhs.role] ?? 2) < (order[rhs.role] ?? 2)
            }
            return (lhs.lastLoginAt ?? .distantPast) > (rhs.lastLoginAt ?? .distantPast)
        }
    }

    func setUserHelperRole(session: AuthSession, targetUid: String, targetEmail: String, makeHelper: Bool) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        guard validSession.isAdmin else {
            throw FirebaseServiceError.authFailed("تەنها \(FirebaseConfig.adminEmail) دەتوانێت ڕۆڵ بگۆڕێت.")
        }
        guard targetEmail.lowercased() != FirebaseConfig.adminEmail else {
            throw FirebaseServiceError.authFailed("ناکرێت ڕۆڵی ئەدمینی سەرەکی بگۆڕدرێت.")
        }

        let baseDoc = "projects/\(FirebaseConfig.projectId)/databases/\(FirebaseConfig.databaseId)/documents"
        let accountPath = "\(baseDoc)/user_accounts/\(targetUid)"
        let helperPath = "\(baseDoc)/helpers/\(targetUid)"

        let roleWrite: [String: Any] = [
            "currentDocument": ["exists": true],
            "update": [
                "name": accountPath,
                "fields": [
                    "role": ["stringValue": makeHelper ? "HELPER" : "MEMBER"]
                ]
            ],
            "updateMask": ["fieldPaths": ["role"]],
            "updateTransforms": [
                ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
            ]
        ]

        let helperWrite: [String: Any]
        if makeHelper {
            let safeEmail = targetEmail.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
                ? "helper@halabja.app"
                : String(targetEmail.prefix(200))
            helperWrite = [
                "update": [
                    "name": helperPath,
                    "fields": [
                        "email": ["stringValue": safeEmail],
                        "addedBy": ["stringValue": validSession.uid]
                    ]
                ],
                "updateTransforms": [
                    ["fieldPath": "createdAt", "setToServerValue": "REQUEST_TIME"]
                ]
            ]
        } else {
            helperWrite = ["delete": helperPath]
        }

        try await commitWrites([roleWrite, helperWrite], token: validSession.idToken)
    }

    // MARK: - Places & Regions CRUD

    func fetchPlaces(session: AuthSession, includeHiddenForStaff: Bool) async throws -> [TouristPlace] {
        let validSession = try await refreshSessionIfNeeded(session)
        let urlString = "\(FirebaseConfig.documentsBaseURL):runQuery"
        guard let url = URL(string: urlString) else { return [] }

        var queryObj: [String: Any] = [
            "from": [["collectionId": "tourist_places"]]
        ]
        if !includeHiddenForStaff {
            queryObj["where"] = [
                "fieldFilter": [
                    "field": ["fieldPath": "published"],
                    "op": "EQUAL",
                    "value": ["booleanValue": true]
                ]
            ]
        }

        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.setValue("Bearer \(validSession.idToken)", forHTTPHeaderField: "Authorization")
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        req.httpBody = try JSONSerialization.data(withJSONObject: ["structuredQuery": queryObj])

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let msg = extractErrorMessage(from: data)
            throw FirebaseServiceError.firestoreFailed(msg)
        }

        guard let rows = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
            return []
        }

        let parsed = rows.compactMap { row -> TouristPlace? in
            guard let doc = row["document"] as? [String: Any],
                  let name = doc["name"] as? String,
                  let fields = doc["fields"] as? [String: Any] else {
                return nil
            }
            let docId = name.split(separator: "/").last.map(String.init) ?? ""
            guard !docId.isEmpty else { return nil }
            return parsePlace(id: docId, fields: fields)
        }
        return parsed.sorted { $0.sortOrder < $1.sortOrder }
    }

    func fetchRegions(session: AuthSession, includeHiddenForStaff: Bool) async -> [EditableRegion] {
        do {
            let validSession = try await refreshSessionIfNeeded(session)
            let urlString = "\(FirebaseConfig.documentsBaseURL):runQuery"
            guard let url = URL(string: urlString) else { return EditableRegion.defaults }

            var queryObj: [String: Any] = [
                "from": [["collectionId": "tourist_regions"]]
            ]
            if !includeHiddenForStaff {
                queryObj["where"] = [
                    "fieldFilter": [
                        "field": ["fieldPath": "published"],
                        "op": "EQUAL",
                        "value": ["booleanValue": true]
                    ]
                ]
            }

            var req = URLRequest(url: url)
            req.httpMethod = "POST"
            req.setValue("Bearer \(validSession.idToken)", forHTTPHeaderField: "Authorization")
            req.setValue("application/json", forHTTPHeaderField: "Content-Type")
            req.httpBody = try JSONSerialization.data(withJSONObject: ["structuredQuery": queryObj])

            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let rows = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
                return EditableRegion.defaults
            }

            var remoteMap: [TouristRegion: EditableRegion] = [:]
            for row in rows {
                guard let doc = row["document"] as? [String: Any],
                      let name = doc["name"] as? String,
                      let fields = doc["fields"] as? [String: Any] else { continue }
                let docId = name.split(separator: "/").last.map(String.init) ?? ""
                guard TouristRegion.allCases.contains(where: { $0.firestoreKey == docId }) else { continue }
                let regEnum = TouristRegion(firestoreKey: docId)
                let titleKu = stringField(fields, "titleKu")?.trimmingCharacters(in: .whitespacesAndNewlines) ?? regEnum.titleKu
                remoteMap[regEnum] = EditableRegion(
                    region: regEnum,
                    titleKu: titleKu.isEmpty ? regEnum.titleKu : titleKu,
                    published: boolField(fields, "published") ?? true,
                    sortOrder: intField(fields, "sortOrder") ?? regEnum.defaultSortOrder
                )
            }

            if includeHiddenForStaff {
                return TouristRegion.allCases.map { r in
                    remoteMap[r] ?? EditableRegion(region: r, titleKu: r.titleKu, published: true, sortOrder: r.defaultSortOrder)
                }.sorted { $0.sortOrder < $1.sortOrder }
            } else {
                if remoteMap.isEmpty {
                    return EditableRegion.defaults
                }
                return Array(remoteMap.values).sorted { $0.sortOrder < $1.sortOrder }
            }
        } catch {
            return EditableRegion.defaults
        }
    }

    func seedMissingRegionsIfNeeded(session: AuthSession) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        let baseDoc = "projects/\(FirebaseConfig.projectId)/databases/\(FirebaseConfig.databaseId)/documents/tourist_regions"
        var writes: [[String: Any]] = []
        for reg in TouristRegion.allCases {
            let exists = try await documentExists(
                fullDocUrl: "\(FirebaseConfig.documentsBaseURL)/tourist_regions/\(reg.firestoreKey)",
                token: validSession.idToken
            )
            if !exists {
                writes.append([
                    "currentDocument": ["exists": false],
                    "update": [
                        "name": "\(baseDoc)/\(reg.firestoreKey)",
                        "fields": [
                            "titleKu": ["stringValue": reg.titleKu],
                            "published": ["booleanValue": true],
                            "sortOrder": ["integerValue": String(reg.defaultSortOrder)],
                            "updatedBy": ["stringValue": validSession.uid]
                        ]
                    ],
                    "updateTransforms": [
                        ["fieldPath": "createdAt", "setToServerValue": "REQUEST_TIME"],
                        ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
                    ]
                ])
            }
        }
        if !writes.isEmpty {
            try await commitWrites(writes, token: validSession.idToken)
        }
    }

    func saveRegion(session: AuthSession, isStaff: Bool, region: EditableRegion) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        guard isStaff || validSession.isAdmin else {
            throw FirebaseServiceError.authFailed("تەنها ئەدمین یان هێڵپەر دەسەڵاتی گۆڕانکاریی هەیە.")
        }
        let cleanTitle = String(region.titleKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))
        guard !cleanTitle.isEmpty else {
            throw FirebaseServiceError.firestoreFailed("ناوی بەش نابێت بەتاڵ بێت.")
        }
        try await seedMissingRegionsIfNeeded(session: validSession)

        let docPath = "projects/\(FirebaseConfig.projectId)/databases/\(FirebaseConfig.databaseId)/documents/tourist_regions/\(region.region.firestoreKey)"
        let exists = try await documentExists(
            fullDocUrl: "\(FirebaseConfig.documentsBaseURL)/tourist_regions/\(region.region.firestoreKey)",
            token: validSession.idToken
        )

        let fields: [String: Any] = [
            "titleKu": ["stringValue": cleanTitle],
            "published": ["booleanValue": region.published],
            "sortOrder": ["integerValue": String(max(0, min(1000, region.sortOrder)))],
            "updatedBy": ["stringValue": validSession.uid]
        ]

        var write: [String: Any] = [
            "currentDocument": ["exists": exists],
            "update": [
                "name": docPath,
                "fields": fields
            ]
        ]
        if exists {
            write["updateMask"] = ["fieldPaths": ["titleKu", "published", "sortOrder", "updatedBy"]]
            write["updateTransforms"] = [
                ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
            ]
        } else {
            write["updateTransforms"] = [
                ["fieldPath": "createdAt", "setToServerValue": "REQUEST_TIME"],
                ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
            ]
        }
        try await commitWrites([write], token: validSession.idToken)
    }

    func fetchUserStates(session: AuthSession) async throws -> [String: PlaceUserState] {
        let validSession = try await refreshSessionIfNeeded(session)
        let urlString = "\(FirebaseConfig.documentsBaseURL)/users/\(validSession.uid)/place_states"
        guard let url = URL(string: urlString) else { return [:] }

        var req = URLRequest(url: url)
        req.httpMethod = "GET"
        req.setValue("Bearer \(validSession.idToken)", forHTTPHeaderField: "Authorization")

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            return [:]
        }
        guard let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let docs = json["documents"] as? [[String: Any]] else {
            return [:]
        }

        var result: [String: PlaceUserState] = [:]
        for doc in docs {
            guard let name = doc["name"] as? String,
                  let fields = doc["fields"] as? [String: Any],
                  let placeId = name.split(separator: "/").last.map(String.init) else { continue }
            result[placeId] = PlaceUserState(
                isFavorite: boolField(fields, "favorite") ?? false,
                isVisited: boolField(fields, "visited") ?? false,
                personalNote: stringField(fields, "personalNote") ?? ""
            )
        }
        return result
    }

    func saveUserState(session: AuthSession, placeId: String, state: PlaceUserState) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        let docPath = "projects/\(FirebaseConfig.projectId)/databases/\(FirebaseConfig.databaseId)/documents/users/\(validSession.uid)/place_states/\(placeId)"
        let exists = try await documentExists(fullDocUrl: "\(FirebaseConfig.documentsBaseURL)/users/\(validSession.uid)/place_states/\(placeId)", token: validSession.idToken)

        let fields: [String: Any] = [
            "favorite": ["booleanValue": state.isFavorite],
            "visited": ["booleanValue": state.isVisited],
            "personalNote": ["stringValue": String(state.personalNote.prefix(1000))]
        ]

        var write: [String: Any] = [
            "currentDocument": ["exists": exists],
            "update": [
                "name": docPath,
                "fields": fields
            ]
        ]

        if exists {
            write["updateMask"] = ["fieldPaths": ["favorite", "visited", "personalNote"]]
            write["updateTransforms"] = [
                ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
            ]
        } else {
            write["updateTransforms"] = [
                ["fieldPath": "createdAt", "setToServerValue": "REQUEST_TIME"],
                ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
            ]
        }

        try await commitWrites([write], token: validSession.idToken)
    }

    func saveAdminPlace(session: AuthSession, isStaff: Bool, place: TouristPlace) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        guard isStaff || validSession.isAdmin else {
            throw FirebaseServiceError.authFailed("تەنها ئەدمین یان هێڵپەر دەسەڵاتی گۆڕانکاریی هەیە.")
        }

        let cleanId = place.id.trimmingCharacters(in: .whitespacesAndNewlines)
        let docPath = "projects/\(FirebaseConfig.projectId)/databases/\(FirebaseConfig.databaseId)/documents/tourist_places/\(cleanId)"
        let exists = try await documentExists(fullDocUrl: "\(FirebaseConfig.documentsBaseURL)/tourist_places/\(cleanId)", token: validSession.idToken)

        let bannerKey: String
        switch place.bannerName {
        case "img_halabja_monument", "img_halabja_bazaar", "img_hawraman_ahmadawa":
            bannerKey = place.bannerName
        default:
            bannerKey = "img_hawraman_ahmadawa"
        }

        let highlightValues = place.highlightsKu
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
            .prefix(10)
            .map { ["stringValue": $0] }

        let cleanBase64 = place.customImageBase64?.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanUrl = place.customImageUrl?.trimmingCharacters(in: .whitespacesAndNewlines)

        if let cleanBase64, !cleanBase64.isEmpty, cleanBase64.count > 550_000 {
            throw FirebaseServiceError.firestoreFailed("قەبارەی وێنەکە زۆر گەورەیە، تکایە وێنەیەکی تر هەڵبژێرە.")
        }
        if let cleanUrl, !cleanUrl.isEmpty, (!cleanUrl.hasPrefix("https://") || cleanUrl.count > 1000) {
            throw FirebaseServiceError.firestoreFailed("بەستەری وێنە دەبێت بە https:// دەست پێ بکات.")
        }

        let customBase64Field: [String: Any] = (cleanBase64 != nil && !(cleanBase64?.isEmpty ?? true))
            ? ["stringValue": cleanBase64!]
            : ["nullValue": NSNull()]
        let customUrlField: [String: Any] = (cleanUrl != nil && !(cleanUrl?.isEmpty ?? true))
            ? ["stringValue": cleanUrl!]
            : ["nullValue": NSNull()]

        let fields: [String: Any] = [
            "nameKu": ["stringValue": String(place.nameKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(120))],
            "subtitleKu": ["stringValue": String(place.subtitleKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(200))],
            "region": ["stringValue": place.region.firestoreKey],
            "category": ["stringValue": place.category.firestoreKey],
            "bestSeasonKu": ["stringValue": String(place.bestSeasonKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(100))],
            "distanceFromCenterKu": ["stringValue": String(place.distanceFromCenterKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(100))],
            "latitude": ["doubleValue": place.latitude],
            "longitude": ["doubleValue": place.longitude],
            "featured": ["booleanValue": place.isFeatured],
            "published": ["booleanValue": place.published],
            "descriptionKu": ["stringValue": String(place.descriptionKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(2000))],
            "guideOverviewKu": ["stringValue": String(place.guideOverviewKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(1000))],
            "highlightsKu": ["arrayValue": ["values": highlightValues]],
            "visitorTipsKu": ["stringValue": String(place.visitorTipsKu.trimmingCharacters(in: .whitespacesAndNewlines).prefix(1000))],
            "bannerKey": ["stringValue": bannerKey],
            "customImageBase64": customBase64Field,
            "customImageUrl": customUrlField,
            "sortOrder": ["integerValue": String(max(0, min(10000, place.sortOrder)))],
            "updatedBy": ["stringValue": validSession.uid]
        ]

        var write: [String: Any] = [
            "currentDocument": ["exists": exists],
            "update": [
                "name": docPath,
                "fields": fields
            ]
        ]

        if exists {
            write["updateMask"] = ["fieldPaths": Array(fields.keys)]
            write["updateTransforms"] = [
                ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
            ]
        } else {
            write["updateTransforms"] = [
                ["fieldPath": "createdAt", "setToServerValue": "REQUEST_TIME"],
                ["fieldPath": "updatedAt", "setToServerValue": "REQUEST_TIME"]
            ]
        }

        try await commitWrites([write], token: validSession.idToken)
    }

    func deleteAdminPlace(session: AuthSession, isStaff: Bool, placeId: String) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        guard isStaff || validSession.isAdmin else {
            throw FirebaseServiceError.authFailed("تەنها ئەدمین یان هێڵپەر دەسەڵاتی سڕینەوەی هەیە.")
        }
        guard let url = URL(string: "\(FirebaseConfig.documentsBaseURL)/tourist_places/\(placeId)") else { return }
        var req = URLRequest(url: url)
        req.httpMethod = "DELETE"
        req.setValue("Bearer \(validSession.idToken)", forHTTPHeaderField: "Authorization")
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            throw FirebaseServiceError.firestoreFailed(extractErrorMessage(from: data))
        }
    }

    private func documentExists(fullDocUrl: String, token: String) async throws -> Bool {
        guard let url = URL(string: fullDocUrl) else { return false }
        var req = URLRequest(url: url)
        req.httpMethod = "GET"
        req.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        let (_, response) = try await URLSession.shared.data(for: req)
        if let http = response as? HTTPURLResponse {
            return (200...299).contains(http.statusCode)
        }
        return false
    }

    private func commitWrites(_ writes: [[String: Any]], token: String) async throws {
        guard let url = URL(string: "\(FirebaseConfig.documentsBaseURL):commit") else { return }
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        req.httpBody = try JSONSerialization.data(withJSONObject: ["writes": writes])

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            throw FirebaseServiceError.firestoreFailed(extractErrorMessage(from: data))
        }
    }

    private func parsePlace(id: String, fields: [String: Any]) -> TouristPlace {
        let regionKey = stringField(fields, "region") ?? "HAWRAMAN"
        let categoryKey = stringField(fields, "category") ?? "MOUNTAIN_RESORT"
        let b64 = stringField(fields, "customImageBase64")?.trimmingCharacters(in: .whitespacesAndNewlines)
        let imgUrl = stringField(fields, "customImageUrl")?.trimmingCharacters(in: .whitespacesAndNewlines)
        return TouristPlace(
            id: id,
            nameKu: stringField(fields, "nameKu") ?? "",
            subtitleKu: stringField(fields, "subtitleKu") ?? "",
            region: TouristRegion(firestoreKey: regionKey),
            category: TouristCategory(firestoreKey: categoryKey),
            bestSeasonKu: stringField(fields, "bestSeasonKu") ?? "",
            distanceFromCenterKu: stringField(fields, "distanceFromCenterKu") ?? "",
            latitude: doubleField(fields, "latitude") ?? 35.1785,
            longitude: doubleField(fields, "longitude") ?? 45.9868,
            isFeatured: boolField(fields, "featured") ?? false,
            descriptionKu: stringField(fields, "descriptionKu") ?? "",
            guideOverviewKu: stringField(fields, "guideOverviewKu") ?? "",
            highlightsKu: stringArrayField(fields, "highlightsKu"),
            visitorTipsKu: stringField(fields, "visitorTipsKu") ?? "",
            bannerName: stringField(fields, "bannerKey") ?? "img_hawraman_ahmadawa",
            customImageBase64: (b64?.isEmpty == false) ? b64 : nil,
            customImageUrl: (imgUrl?.isEmpty == false) ? imgUrl : nil,
            published: boolField(fields, "published") ?? true,
            sortOrder: intField(fields, "sortOrder") ?? 100
        )
    }

    private func stringField(_ fields: [String: Any], _ key: String) -> String? {
        (fields[key] as? [String: Any])?["stringValue"] as? String
    }

    private func boolField(_ fields: [String: Any], _ key: String) -> Bool? {
        (fields[key] as? [String: Any])?["booleanValue"] as? Bool
    }

    private func doubleField(_ fields: [String: Any], _ key: String) -> Double? {
        guard let val = fields[key] as? [String: Any] else { return nil }
        if let d = val["doubleValue"] as? Double { return d }
        if let s = val["integerValue"] as? String { return Double(s) }
        if let i = val["integerValue"] as? Int { return Double(i) }
        return nil
    }

    private func intField(_ fields: [String: Any], _ key: String) -> Int? {
        guard let val = fields[key] as? [String: Any] else { return nil }
        if let s = val["integerValue"] as? String { return Int(s) }
        if let i = val["integerValue"] as? Int { return i }
        return nil
    }

    private func stringArrayField(_ fields: [String: Any], _ key: String) -> [String] {
        guard let arr = (fields[key] as? [String: Any])?["arrayValue"] as? [String: Any],
              let values = arr["values"] as? [[String: Any]] else {
            return []
        }
        return values.compactMap { $0["stringValue"] as? String }
    }

    private func extractErrorMessage(from data: Data) -> String {
        if let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
           let err = json["error"] as? [String: Any],
           let msg = err["message"] as? String {
            return msg
        }
        return "کێشە لە پەیوەندی بە بنکەدراوەی زیندووەوە ڕوویدا"
    }

    private func urlEncode(_ str: String) -> String {
        let unreserved = CharacterSet(charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~")
        return str.addingPercentEncoding(withAllowedCharacters: unreserved) ?? str
    }

    func randomNonceString(length: Int = 32) -> String {
        let charset: [Character] = Array("0123456789ABCDEFGHIJKLMNOPQRSTUVXYZabcdefghijklmnopqrstuvwxyz-._")
        var result = ""
        var remainingLength = length
        while remainingLength > 0 {
            let randoms: [UInt8] = (0..<16).map { _ in
                var random: UInt8 = 0
                _ = SecRandomCopyBytes(kSecRandomDefault, 1, &random)
                return random
            }
            for random in randoms {
                if remainingLength == 0 { break }
                if random < charset.count {
                    result.append(charset[Int(random)])
                    remainingLength -= 1
                }
            }
        }
        return result
    }

    func sha256Hex(_ input: String) -> String {
        let hashed = SHA256.hash(data: Data(input.utf8))
        return hashed.compactMap { String(format: "%02x", $0) }.joined()
    }

    private func sha256Base64URL(_ input: String) -> String {
        let hashed = SHA256.hash(data: Data(input.utf8))
        return Data(hashed).base64EncodedString()
            .replacingOccurrences(of: "+", with: "-")
            .replacingOccurrences(of: "/", with: "_")
            .replacingOccurrences(of: "=", with: "")
    }
}
