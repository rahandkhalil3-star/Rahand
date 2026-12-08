import SwiftUI

struct SavedPlacesView: View {
    @EnvironmentObject private var store: TouristStore
    @State private var showVisitedOnly = false

    var body: some View {
        let items = showVisitedOnly ? store.visitedPlaces : store.favoritePlaces

        NavigationStack {
            VStack(alignment: .leading, spacing: 12) {
                HStack(spacing: 10) {
                    Button {
                        showVisitedOnly = false
                    } label: {
                        Label("دڵخوازەکان (\(store.favoritePlaces.count))", systemImage: "heart.fill")
                            .font(.subheadline.weight(.semibold))
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(!showVisitedOnly ? HalabjaTheme.emerald : Color(.secondarySystemGroupedBackground))
                            .foregroundColor(!showVisitedOnly ? .white : .primary)
                            .clipShape(Capsule())
                    }

                    Button {
                        showVisitedOnly = true
                    } label: {
                        Label("سەردانکراوەکان (\(store.visitedPlaces.count))", systemImage: "checkmark.circle.fill")
                            .font(.subheadline.weight(.semibold))
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(showVisitedOnly ? HalabjaTheme.emerald : Color(.secondarySystemGroupedBackground))
                            .foregroundColor(showVisitedOnly ? .white : .primary)
                            .clipShape(Capsule())
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)

                if items.isEmpty {
                    Spacer()
                    VStack(spacing: 10) {
                        Image(systemName: showVisitedOnly ? "checkmark.circle" : "heart")
                            .font(.largeTitle)
                            .foregroundColor(HalabjaTheme.emerald)
                        Text(showVisitedOnly
                             ? "هێشتا هیچ شوێنێکت وەک سەردانکراو تۆمار نەکردووە"
                             : "هێشتا هیچ شوێنێکت لە دڵخوازەکاندا پاشەکەوت نەکردووە")
                            .font(.headline)
                            .multilineTextAlignment(.center)
                        Text("لە لیستی شوێنەکاندا نیشانەی دڵ دابگرە بۆ ئەوەی پلان بۆ گەشتەکانت دابنێیت.")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .padding(24)
                    .frame(maxWidth: .infinity)
                    .background(Color(.secondarySystemGroupedBackground))
                    .clipShape(RoundedRectangle(cornerRadius: 18))
                    .padding(.horizontal, 20)
                    Spacer()
                } else {
                    ScrollView {
                        LazyVStack(spacing: 12) {
                            ForEach(items) { place in
                                NavigationLink {
                                    DetailView(place: place)
                                } label: {
                                    TouristPlaceRowCard(place: place)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(16)
                    }
                }
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle("شوێنە دڵخوازەکان")
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}

struct HalabjaGuideInfoView: View {
    @EnvironmentObject private var store: TouristStore
    let totalPlaces: Int

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                ZStack(alignment: .bottom) {
                    BundleImageView(imageName: "img_halabja_monument")
                        .frame(height: 230)
                        .clipped()

                    LinearGradient(
                        colors: [Color.black.opacity(0.25), Color(.systemGroupedBackground)],
                        startPoint: .top,
                        endPoint: .bottom
                    )

                    VStack(spacing: 8) {
                        Label("پارێزگای هەڵەبجەی شەهید", systemImage: "safari.fill")
                            .font(.subheadline.bold())
                            .padding(.horizontal, 14)
                            .padding(.vertical, 6)
                            .background(HalabjaTheme.emerald)
                            .foregroundColor(.white)
                            .clipShape(RoundedRectangle(cornerRadius: 10))

                        Text("ڕێبەری هەڵەبجە")
                            .font(.largeTitle.bold())
                            .foregroundColor(HalabjaTheme.emerald)
                    }
                    .padding(.bottom, 12)
                }

                VStack(spacing: 8) {
                    Text("شاری ئاشتی، هەنار و هەورامان")
                        .font(.headline)
                        .foregroundColor(.secondary)
                    Text("ڕێبەری گەشتیاری پارێزگای هەڵەبجە هاوڕێی گەشتەکانتە بۆ ناسینی \(totalPlaces) شوێنی گەشتیاری، سروشتی و مێژوویی؛ لە تاڤگە و کوێستانە سەوزەکانی هەورامان و شنروێ و باڵامبۆوە تا باخەکانی هەنار، بازاڕە ڕەسەنەکان و یادگارییە نیشتمانییەکانی هەڵەبجەی شەهید.")
                        .font(.body)
                        .foregroundColor(.secondary)
                        .multilineTextAlignment(.center)
                }
                .padding(.horizontal, 16)

                VStack(alignment: .leading, spacing: 10) {
                    Label("وەرزە گەشتیارییەکانی هەڵەبجە (\(totalPlaces) شوێن)", systemImage: "sun.max.fill")
                        .font(.headline)
                        .foregroundColor(HalabjaTheme.emerald)

                    SeasonRow(season: "بەهار", places: "شاخی شنروێ، باڵامبۆ، سەیرانگای چاوگ، دەشتی سیروان و خورماڵ.")
                    SeasonRow(season: "هاوین", places: "تاڤگەی ئەحمەدئاوا، سەرچاوەی زەڵم، بیارە، تەوێڵە و سەرگەت.")
                    SeasonRow(season: "پاییز", places: "باخەکانی هەنار، فیستیڤاڵی هەناری هەڵەبجە، عەنەب و عەبابەیلێ.")
                    SeasonRow(season: "زستان", places: "مۆنۆمێنتی هەڵەبجە، بازاڕی قەیسەری، سەرا و دیمەنی بەفری هەورامان.")
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color(.secondarySystemGroupedBackground))
                .clipShape(RoundedRectangle(cornerRadius: 16))
                .padding(.horizontal, 16)

                VStack(alignment: .leading, spacing: 8) {
                    Label("بەرهەم و دیارییە ناودارەکانی هەڵەبجە", systemImage: "bag.fill")
                        .font(.headline)
                        .foregroundColor(HalabjaTheme.emerald)
                    Text("• هەنار و دۆشاوی هەناری هەڵەبجە\n• گوێز و هەنجیر و تووی هەورامان\n• کڵاشی دەستچنی تەوێڵە و بیارە\n• کلانە، دۆینە و هەنگوینی کوێستان")
                        .font(.subheadline)
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(HalabjaTheme.emerald.opacity(0.10))
                .clipShape(RoundedRectangle(cornerRadius: 16))
                .padding(.horizontal, 16)

                HStack {
                    if let currentSession = store.session {
                        VStack(alignment: .leading, spacing: 3) {
                            Text("هاوکاتکردنی زیندوو لەسەر هەژمار")
                                .font(.subheadline.bold())
                            Text(currentSession.email.isEmpty ? "هەژماری ئەپڵ / گووگڵ" : currentSession.email)
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                        Button("چوونەدەرەوە") {
                            store.signOut()
                        }
                        .font(.subheadline.weight(.semibold))
                        .padding(.horizontal, 12)
                        .padding(.vertical, 7)
                        .background(Color.red.opacity(0.12))
                        .foregroundColor(.red)
                        .clipShape(RoundedRectangle(cornerRadius: 10))
                    } else {
                        VStack(alignment: .leading, spacing: 3) {
                            Text("بەکارهێنانی بێ هەژمار")
                                .font(.subheadline.bold())
                            Text("بۆ هاوکاتکردن و بەشی ئەدمین بچۆ ژوورەوە")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                        Button("چوونەژوورەوە") {
                            store.exitGuestModeToSignIn()
                        }
                        .font(.subheadline.weight(.semibold))
                        .padding(.horizontal, 12)
                        .padding(.vertical, 7)
                        .background(HalabjaTheme.emerald.opacity(0.14))
                        .foregroundColor(HalabjaTheme.emerald)
                        .clipShape(RoundedRectangle(cornerRadius: 10))
                    }
                }
                .padding(14)
                .background(Color(.secondarySystemGroupedBackground))
                .clipShape(RoundedRectangle(cornerRadius: 16))
                .padding(.horizontal, 16)
            }
            .padding(.bottom, 28)
        }
        .background(Color(.systemGroupedBackground))
    }
}

private struct SeasonRow: View {
    let season: String
    let places: String

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Text(season)
                .font(.caption.bold())
                .padding(.horizontal, 8)
                .padding(.vertical, 4)
                .background(HalabjaTheme.gold.opacity(0.25))
                .clipShape(RoundedRectangle(cornerRadius: 8))
            Text(places)
                .font(.subheadline)
                .foregroundColor(.secondary)
            Spacer(minLength: 0)
        }
    }
}
