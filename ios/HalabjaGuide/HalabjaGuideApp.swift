import SwiftUI

@main
struct HalabjaGuideApp: App {
    @StateObject private var store = TouristStore()
    @State private var selectedTab: Int = 0

    var body: some Scene {
        WindowGroup {
            TabView(selection: $selectedTab) {
                ExploreView(onOpenGuide: { selectedTab = 2 })
                    .tabItem {
                        Label("شوێنەکان", systemImage: "safari.fill")
                    }
                    .tag(0)

                SavedPlacesView()
                    .tabItem {
                        Label("دڵخوازەکان", systemImage: "heart.fill")
                    }
                    .tag(1)

                HalabjaGuideInfoView(totalPlaces: store.allPlaces.count)
                    .tabItem {
                        Label("ڕێبەری هەڵەبجە", systemImage: "info.circle.fill")
                    }
                    .tag(2)
            }
            .tint(HalabjaTheme.emerald)
            .environmentObject(store)
            .environment(\.layoutDirection, .rightToLeft)
        }
    }
}
