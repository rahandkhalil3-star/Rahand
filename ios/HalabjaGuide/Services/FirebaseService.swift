import Foundation
import AuthenticationServices
import CryptoKit
import UIKit

struct AuthSession: Codable {
    let uid: String
    let email: String
    let emailVerified: Bool
    let provider: String
    var idToken: String
    var refreshToken: String
    var expiresAt: TimeInterval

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
        let emailVerified = (json["emailVerified"] as? Bool) ?? true
        let refreshToken = (json["refreshToken"] as? String) ?? ""
        let expiresIn = Double((json["expiresIn"] as? String) ?? "3600") ?? 3600

        let session = AuthSession(
            uid: uid,
            email: email,
            emailVerified: emailVerified,
            provider: provider,
            idToken: idToken,
            refreshToken: refreshToken,
            expiresAt: Date().timeIntervalSince1970 + expiresIn
        )
        saveSession(session)
        return session
    }

    func fetchPlaces(session: AuthSession, includeHiddenForAdmin: Bool) async throws -> [TouristPlace] {
        let validSession = try await refreshSessionIfNeeded(session)
        let urlString = "\(FirebaseConfig.documentsBaseURL):runQuery"
        guard let url = URL(string: urlString) else { return [] }

        var queryObj: [String: Any] = [
            "from": [["collectionId": "tourist_places"]]
        ]
        if !(includeHiddenForAdmin && validSession.isAdmin) {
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

    func saveAdminPlace(session: AuthSession, place: TouristPlace) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        guard validSession.isAdmin else {
            throw FirebaseServiceError.authFailed("تەنها \(FirebaseConfig.adminEmail) دەسەڵاتی ئەدمینی هەیە.")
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

    func deleteAdminPlace(session: AuthSession, placeId: String) async throws {
        let validSession = try await refreshSessionIfNeeded(session)
        guard validSession.isAdmin else {
            throw FirebaseServiceError.authFailed("تەنها \(FirebaseConfig.adminEmail) دەسەڵاتی ئەدمینی هەیە.")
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
