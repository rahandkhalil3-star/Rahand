import SwiftUI

@main
struct HalabjaGuideApp: App {
    @StateObject private var store = TouristStore()
    @Environment(\.scenePhase) private var scenePhase
    @State private var selectedTab: Int = 0

    var body: some Scene {
        WindowGroup {
            Group {
                if store.session == nil && !store.isGuestMode {
                    AuthView()
                } else {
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

                        if store.isStaff {
                            InAppAdminView()
                                .tabItem {
                                    Label(store.isAdmin ? "ئەدمین" : "بەڕێوەبردن", systemImage: "slider.horizontal.3")
                                }
                                .tag(3)
                        }
                    }
                    .tint(HalabjaTheme.emerald)
                }
            }
            .environmentObject(store)
            .environment(\.layoutDirection, .rightToLeft)
            .onChange(of: scenePhase) { phase in
                if phase == .active && store.session != nil {
                    Task { await store.refreshFromFirebase() }
                }
            }
        }
    }
}
