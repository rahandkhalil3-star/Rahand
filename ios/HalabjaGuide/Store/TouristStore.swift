import Foundation
import Combine

@MainActor
final class TouristStore: ObservableObject {
    @Published var searchQuery: String = ""
    @Published var selectedRegion: TouristRegion? = nil
    @Published var userStates: [String: PlaceUserState] = [:]

    let allPlaces: [TouristPlace] = HalabjaTouristData.allPlaces
    private let storageKey = "halabja_guide_user_states_v1"

    init() {
        loadStates()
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
                place.region.titleKu.localizedCaseInsensitiveContains(q) ||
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

    func state(for placeId: String) -> PlaceUserState {
        userStates[placeId] ?? PlaceUserState()
    }

    func toggleFavorite(_ placeId: String) {
        var current = state(for: placeId)
        current.isFavorite.toggle()
        userStates[placeId] = current
        saveStates()
    }

    func toggleVisited(_ placeId: String) {
        var current = state(for: placeId)
        current.isVisited.toggle()
        userStates[placeId] = current
        saveStates()
    }

    func saveNote(_ note: String, for placeId: String) {
        var current = state(for: placeId)
        current.personalNote = note
        userStates[placeId] = current
        saveStates()
    }

    private func loadStates() {
        guard let data = UserDefaults.standard.data(forKey: storageKey),
              let decoded = try? JSONDecoder().decode([String: PlaceUserState].self, from: data) else {
            return
        }
        userStates = decoded
    }

    private func saveStates() {
        if let encoded = try? JSONEncoder().encode(userStates) {
            UserDefaults.standard.set(encoded, forKey: storageKey)
        }
    }
}
