import Foundation
import Combine

@MainActor
final class TouristStore: ObservableObject {
    @Published var session: AuthSession?
    @Published var searchQuery: String = ""
    @Published var selectedRegion: TouristRegion? = nil
    @Published var allPlaces: [TouristPlace] = HalabjaTouristData.allPlaces
    @Published var adminAllPlaces: [TouristPlace] = []
    @Published var publishedRegions: [EditableRegion] = EditableRegion.defaults
    @Published var staffRegions: [EditableRegion] = EditableRegion.defaults
    @Published var userAccounts: [UserAccountRecord] = []
    @Published var isHelper: Bool = false
    @Published var userStates: [String: PlaceUserState] = [:]
    @Published var isSyncing: Bool = false
    @Published var isMutating: Bool = false
    @Published var errorMessage: String? = nil
    @Published var statusMessage: String? = nil
    @Published var isGuestMode: Bool = false

    private let guestStatesKey = "halabja_guest_user_states_v1"

    private let firebase = FirebaseService.shared
    private var pollTask: Task<Void, Never>?
    private var hasAutoSeeded = false
    private var hasSyncedAccount = false

    var isAdmin: Bool {
        session?.isAdmin == true
    }

    var isStaff: Bool {
        isAdmin || isHelper
    }

    func regionTitle(_ region: TouristRegion) -> String {
        publishedRegions.first(where: { $0.region == region })?.titleKu
            ?? staffRegions.first(where: { $0.region == region })?.titleKu
            ?? region.titleKu
    }

    var featuredPlaces: [TouristPlace] {
        allPlaces.filter { $0.isFeatured }
    }

    var filteredPlaces: [TouristPlace] {
        let q = searchQuery.trimmingCharacters(in: .whitespacesAndNewlines)
        return allPlaces.filter { place in
            let matchesRegion = selectedRegion == nil || place.region == selectedRegion
            let matchesQuery = q.isEmpty ||
                place.nameKu.localizedCaseInsensitiveContains(q) ||
                place.subtitleKu.localizedCaseInsensitiveContains(q) ||
                regionTitle(place.region).localizedCaseInsensitiveContains(q) ||
                place.descriptionKu.localizedCaseInsensitiveContains(q)
            return matchesRegion && matchesQuery
        }
    }

    var favoritePlaces: [TouristPlace] {
        allPlaces.filter { userStates[$0.id]?.isFavorite == true }
    }

    var visitedPlaces: [TouristPlace] {
        allPlaces.filter { userStates[$0.id]?.isVisited == true }
    }

    init() {
        self.session = firebase.loadSavedSession()
        if let existing = session {
            Task {
                await firebase.syncCurrentUserAccount(session: existing)
                hasSyncedAccount = true
            }
            startLiveSync()
        }
    }

    deinit {
        pollTask?.cancel()
    }

    func onSignedIn(_ newSession: AuthSession) {
        session = newSession
        isGuestMode = false
        hasAutoSeeded = false
        hasSyncedAccount = false
        isHelper = false
        userAccounts = []
        errorMessage = nil
        statusMessage = nil
        Task {
            await firebase.syncCurrentUserAccount(session: newSession)
            hasSyncedAccount = true
            await refreshFromFirebase()
        }
        startLiveSync()
    }

    func enterGuestMode() {
        isGuestMode = true
        isHelper = false
        userAccounts = []
        allPlaces = HalabjaTouristData.allPlaces
        adminAllPlaces = []
        publishedRegions = EditableRegion.defaults
        staffRegions = EditableRegion.defaults
        if let data = UserDefaults.standard.data(forKey: guestStatesKey),
           let decoded = try? JSONDecoder().decode([String: PlaceUserState].self, from: data) {
            userStates = decoded
        }
    }

    func exitGuestModeToSignIn() {
        isGuestMode = false
    }

    func signOut() {
        pollTask?.cancel()
        pollTask = nil
        firebase.saveSession(nil)
        session = nil
        isGuestMode = false
        isHelper = false
        adminAllPlaces = []
        userAccounts = []
        userStates = [:]
        allPlaces = HalabjaTouristData.allPlaces
        publishedRegions = EditableRegion.defaults
        staffRegions = EditableRegion.defaults
        errorMessage = nil
        statusMessage = nil
        hasAutoSeeded = false
        hasSyncedAccount = false
    }

    func startLiveSync() {
        pollTask?.cancel()
        pollTask = Task { [weak self] in
            while !Task.isCancelled {
                guard let self else { return }
                await self.refreshFromFirebase()
                try? await Task.sleep(nanoseconds: 6_000_000_000)
            }
        }
    }

    func refreshFromFirebase() async {
        guard let currentSession = session else { return }
        isSyncing = true
        defer { isSyncing = false }

        do {
            if !hasSyncedAccount {
                await firebase.syncCurrentUserAccount(session: currentSession)
                hasSyncedAccount = true
            }

            let helperFlag = await firebase.checkIsHelper(session: currentSession)
            isHelper = helperFlag
            let staffFlag = currentSession.isAdmin || helperFlag

            let remote = try await firebase.fetchPlaces(
                session: currentSession,
                includeHiddenForStaff: staffFlag
            )
            if staffFlag {
                adminAllPlaces = remote
                let publishedOnly = remote.filter { $0.published }
                allPlaces = publishedOnly.isEmpty ? HalabjaTouristData.allPlaces : publishedOnly
                if remote.isEmpty && !hasAutoSeeded && currentSession.isAdmin {
                    hasAutoSeeded = true
                    await seedDefaultPlaces(overwriteExisting: false)
                }
            } else {
                adminAllPlaces = []
                allPlaces = remote.isEmpty ? HalabjaTouristData.allPlaces : remote
            }

            let pubRegs = await firebase.fetchRegions(session: currentSession, includeHiddenForStaff: false)
            publishedRegions = pubRegs
            if staffFlag {
                staffRegions = await firebase.fetchRegions(session: currentSession, includeHiddenForStaff: true)
            } else {
                staffRegions = EditableRegion.defaults
            }

            if currentSession.isAdmin {
                if let accounts = try? await firebase.fetchUserAccounts(session: currentSession) {
                    userAccounts = accounts
                }
            } else {
                userAccounts = []
            }

            let states = try await firebase.fetchUserStates(session: currentSession)
            userStates = states
            if let refreshed = firebase.loadSavedSession() {
                session = refreshed
            }
        } catch {
            if !Task.isCancelled {
                errorMessage = error.localizedDescription
            }
        }
    }

    func state(for placeId: String) -> PlaceUserState {
        userStates[placeId] ?? PlaceUserState()
    }

    func toggleFavorite(_ placeId: String) {
        var current = state(for: placeId)
        current.isFavorite.toggle()
        userStates[placeId] = current
        syncUserState(placeId: placeId, state: current)
    }

    func toggleVisited(_ placeId: String) {
        var current = state(for: placeId)
        current.isVisited.toggle()
        userStates[placeId] = current
        syncUserState(placeId: placeId, state: current)
    }

    func saveNote(_ note: String, for placeId: String) {
        var current = state(for: placeId)
        current.personalNote = note
        userStates[placeId] = current
        syncUserState(placeId: placeId, state: current)
    }

    private func syncUserState(placeId: String, state: PlaceUserState) {
        guard let currentSession = session else {
            if let data = try? JSONEncoder().encode(userStates) {
                UserDefaults.standard.set(data, forKey: guestStatesKey)
            }
            return
        }
        Task {
            do {
                try await firebase.saveUserState(session: currentSession, placeId: placeId, state: state)
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }

    func seedDefaultPlaces(overwriteExisting: Bool = false) async {
        guard let currentSession = session, isStaff else { return }
        isMutating = true
        defer { isMutating = false }
        errorMessage = nil
        do {
            var count = 0
            let existingIds = Set(adminAllPlaces.map { $0.id })
            for (idx, place) in HalabjaTouristData.allPlaces.enumerated() {
                if !existingIds.contains(place.id) || overwriteExisting {
                    var item = place
                    item.published = true
                    item.sortOrder = idx + 1
                    try await firebase.saveAdminPlace(session: currentSession, isStaff: isStaff, place: item)
                    count += 1
                }
            }
            try? await firebase.seedMissingRegionsIfNeeded(session: currentSession)
            statusMessage = count > 0
                ? "\(count) شوێنی بنەڕەتی نێردرا بۆ فایەربەیس"
                : "هەموو ٢٤ شوێنەکە و بەشەکان لە فایەربەیسدا هەن"
            await refreshFromFirebase()
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    func saveAdminPlace(_ place: TouristPlace, completion: @escaping () -> Void) {
        guard let currentSession = session, isStaff else { return }
        Task {
            isMutating = true
            errorMessage = nil
            do {
                try await firebase.saveAdminPlace(session: currentSession, isStaff: isStaff, place: place)
                statusMessage = "«\(place.nameKu)» پاشەکەوت کرا و لە ئایفۆن و ئەندرۆیددا نوێ بووەوە"
                await refreshFromFirebase()
                isMutating = false
                completion()
            } catch {
                isMutating = false
                errorMessage = error.localizedDescription
            }
        }
    }

    func togglePublished(_ place: TouristPlace) {
        var updated = place
        updated.published.toggle()
        saveAdminPlace(updated) {}
    }

    func toggleFeatured(_ place: TouristPlace) {
        var updated = place
        updated.isFeatured.toggle()
        saveAdminPlace(updated) {}
    }

    func deleteAdminPlace(_ place: TouristPlace, completion: @escaping () -> Void) {
        guard let currentSession = session, isStaff else { return }
        Task {
            isMutating = true
            errorMessage = nil
            do {
                try await firebase.deleteAdminPlace(session: currentSession, isStaff: isStaff, placeId: place.id)
                statusMessage = "«\(place.nameKu)» سڕایەوە"
                await refreshFromFirebase()
                isMutating = false
                completion()
            } catch {
                isMutating = false
                errorMessage = error.localizedDescription
            }
        }
    }

    func saveRegion(_ region: EditableRegion, completion: @escaping () -> Void) {
        guard let currentSession = session, isStaff else { return }
        Task {
            isMutating = true
            errorMessage = nil
            do {
                try await firebase.saveRegion(session: currentSession, isStaff: isStaff, region: region)
                statusMessage = "بەشی «\(region.titleKu)» نوێ کرایەوە"
                await refreshFromFirebase()
                isMutating = false
                completion()
            } catch {
                isMutating = false
                errorMessage = error.localizedDescription
            }
        }
    }

    func setUserHelperRole(_ account: UserAccountRecord, makeHelper: Bool) {
        guard let currentSession = session, currentSession.isAdmin else { return }
        Task {
            isMutating = true
            errorMessage = nil
            do {
                try await firebase.setUserHelperRole(
                    session: currentSession,
                    targetUid: account.uid,
                    targetEmail: account.email,
                    makeHelper: makeHelper
                )
                statusMessage = makeHelper
                    ? "«\(account.email)» کرا بە هێڵپەر"
                    : "«\(account.email)» گەڕێندرایەوە بۆ مێمبەر"
                await refreshFromFirebase()
                isMutating = false
            } catch {
                isMutating = false
                errorMessage = error.localizedDescription
            }
        }
    }
}
