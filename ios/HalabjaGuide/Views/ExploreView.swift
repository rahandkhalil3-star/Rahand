import SwiftUI

struct ExploreView: View {
    @EnvironmentObject private var store: TouristStore
    let onOpenGuide: () -> Void

    var body: some View {
        NavigationStack {
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 16) {
                    heroBanner

                    searchBar

                    regionChips

                    if store.searchQuery.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && store.selectedRegion == nil {
                        featuredSection
                    }

                    sectionHeader

                    if store.filteredPlaces.isEmpty {
                        emptySearchCard
                    } else {
                        LazyVStack(spacing: 12) {
                            ForEach(store.filteredPlaces) { place in
                                NavigationLink {
                                    DetailView(place: place)
                                } label: {
                                    TouristPlaceRowCard(place: place)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.horizontal, 16)
                    }
                }
                .padding(.bottom, 24)
            }
            .background(Color(.systemGroupedBackground))
            .toolbar(.hidden, for: .navigationBar)
        }
    }

    private var heroBanner: some View {
        ZStack(alignment: .bottomLeading) {
            BundleImageView(imageName: "img_hawraman_ahmadawa")
                .frame(height: 235)
                .clipped()

            LinearGradient(
                colors: [Color.black.opacity(0.25), Color(red: 0.04, green: 0.14, blue: 0.10).opacity(0.90)],
                startPoint: .top,
                endPoint: .bottom
            )

            VStack(alignment: .leading, spacing: 10) {
                Text("ڕێبەری هەڵەبجە")
                    .font(.largeTitle.bold())
                    .foregroundColor(.white)

                Button(action: onOpenGuide) {
                    HStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(HalabjaTheme.emerald)
                                .frame(width: 48, height: 48)
                                .overlay(Circle().stroke(HalabjaTheme.gold, lineWidth: 2))
                            Image(systemName: "safari.fill")
                                .font(.title3)
                                .foregroundColor(HalabjaTheme.gold)
                        }

                        VStack(alignment: .leading, spacing: 3) {
                            Text("شوێنە گەشتیارییەکانی هەڵەبجەی شەهید")
                                .font(.headline)
                                .foregroundColor(.white)
                            Text("ڕێبەری تەواوی \(store.allPlaces.count) شوێنە گەشتیاری، سروشتی و مێژووییەکەی پارێزگای هەڵەبجە")
                                .font(.caption)
                                .foregroundColor(.white.opacity(0.9))
                                .lineLimit(2)
                        }
                        Spacer(minLength: 0)
                    }
                    .padding(12)
                    .background(Color.white.opacity(0.14))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                    .overlay(
                        RoundedRectangle(cornerRadius: 16)
                            .stroke(HalabjaTheme.gold.opacity(0.65), lineWidth: 1)
                    )
                }
                .buttonStyle(.plain)
            }
            .padding(16)
        }
    }

    private var searchBar: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .foregroundColor(.secondary)
            TextField("گەڕان بۆ شوێنە گەشتیارییەکانی هەڵەبجە...", text: $store.searchQuery)
                .textFieldStyle(.plain)
            if !store.searchQuery.isEmpty {
                Button {
                    store.searchQuery = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundColor(.secondary)
                }
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(Color(.secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 14))
        .padding(.horizontal, 16)
    }

    private var regionChips: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                FilterChipButton(
                    title: "هەموو شوێنەکان (\(store.allPlaces.count))",
                    isSelected: store.selectedRegion == nil
                ) {
                    store.selectedRegion = nil
                }
                ForEach(store.publishedRegions) { item in
                    FilterChipButton(
                        title: item.titleKu,
                        isSelected: store.selectedRegion == item.region
                    ) {
                        store.selectedRegion = item.region
                    }
                }
            }
            .padding(.horizontal, 16)
        }
    }

    private var featuredSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("دیارترین شوێنە گەشتیارییەکان")
                .font(.title3.bold())
                .foregroundColor(HalabjaTheme.emerald)
                .padding(.horizontal, 16)

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(store.featuredPlaces) { place in
                        NavigationLink {
                            DetailView(place: place)
                        } label: {
                            FeaturedCard(place: place)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    private var sectionHeader: some View {
        HStack {
            Text(store.selectedRegion.map { store.regionTitle($0) } ?? "تەواوی شوێنە گەشتیارییەکان")
                .font(.title3.bold())
            Spacer()
            Text("\(store.filteredPlaces.count) شوێن")
                .font(.subheadline.weight(.semibold))
                .foregroundColor(HalabjaTheme.emerald)
        }
        .padding(.horizontal, 16)
    }

    private var emptySearchCard: some View {
        VStack(spacing: 8) {
            Image(systemName: "mappin.slash")
                .font(.largeTitle)
                .foregroundColor(HalabjaTheme.emerald)
            Text("هیچ شوێنێک بەو ناوە نەدۆزرایەوە")
                .font(.headline)
            Text("وشەیەکی تر تاقی بکەرەوە یان فلتەری ناوچە بگۆڕە.")
                .font(.subheadline)
                .foregroundColor(.secondary)
        }
        .frame(maxWidth: .infinity)
        .padding(24)
        .background(Color(.secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 18))
        .padding(.horizontal, 16)
    }
}

private struct FilterChipButton: View {
    let title: String
    let isSelected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.subheadline.weight(.medium))
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .background(isSelected ? HalabjaTheme.emerald : Color(.secondarySystemGroupedBackground))
                .foregroundColor(isSelected ? .white : .primary)
                .clipShape(Capsule())
        }
        .buttonStyle(.plain)
    }
}

private struct FeaturedCard: View {
    @EnvironmentObject private var store: TouristStore
    let place: TouristPlace

    var body: some View {
        let isFavorite = store.state(for: place.id).isFavorite

        ZStack(alignment: .bottomLeading) {
            BundleImageView(
                imageName: place.bannerName,
                customImageBase64: place.customImageBase64,
                customImageUrl: place.customImageUrl
            )
            .frame(width: 255, height: 170)
            .clipped()

            LinearGradient(
                colors: [.clear, .black.opacity(0.84)],
                startPoint: .top,
                endPoint: .bottom
            )

            VStack(alignment: .leading, spacing: 4) {
                Text(store.regionTitle(place.region))
                    .font(.caption2.bold())
                    .padding(.horizontal, 8)
                    .padding(.vertical, 3)
                    .background(place.region.accentColor)
                    .foregroundColor(.white)
                    .clipShape(RoundedRectangle(cornerRadius: 6))

                Text(place.nameKu)
                    .font(.headline)
                    .foregroundColor(.white)
                    .lineLimit(1)

                Text(place.distanceFromCenterKu)
                    .font(.caption)
                    .foregroundColor(HalabjaTheme.gold)
            }
            .padding(12)
        }
        .frame(width: 255, height: 170)
        .clipShape(RoundedRectangle(cornerRadius: 18))
        .overlay(alignment: .topTrailing) {
            Button {
                store.toggleFavorite(place.id)
            } label: {
                Image(systemName: isFavorite ? "heart.fill" : "heart")
                    .font(.subheadline)
                    .foregroundColor(isFavorite ? HalabjaTheme.crimson : .white)
                    .padding(8)
                    .background(Color.black.opacity(0.45))
                    .clipShape(Circle())
            }
            .padding(8)
        }
    }
}

struct TouristPlaceRowCard: View {
    @EnvironmentObject private var store: TouristStore
    let place: TouristPlace

    var body: some View {
        let userState = store.state(for: place.id)

        HStack(spacing: 12) {
            ZStack(alignment: .topLeading) {
                BundleImageView(
                    imageName: place.bannerName,
                    customImageBase64: place.customImageBase64,
                    customImageUrl: place.customImageUrl
                )
                .frame(width: 88, height: 88)
                .clipShape(RoundedRectangle(cornerRadius: 14))

                if userState.isVisited {
                    Image(systemName: "checkmark.circle.fill")
                        .font(.caption)
                        .foregroundColor(.white)
                        .padding(3)
                        .background(HalabjaTheme.emerald)
                        .clipShape(Circle())
                        .padding(5)
                }
            }

            VStack(alignment: .leading, spacing: 4) {
                HStack {
                    Text(place.category.labelKu)
                        .font(.caption2.bold())
                        .padding(.horizontal, 7)
                        .padding(.vertical, 3)
                        .background(place.region.accentColor.opacity(0.14))
                        .foregroundColor(place.region.accentColor)
                        .clipShape(RoundedRectangle(cornerRadius: 6))

                    Spacer()

                    Button {
                        store.toggleFavorite(place.id)
                    } label: {
                        Image(systemName: userState.isFavorite ? "heart.fill" : "heart")
                            .foregroundColor(userState.isFavorite ? HalabjaTheme.crimson : .secondary)
                    }
                    .buttonStyle(.plain)
                }

                Text(place.nameKu)
                    .font(.headline)
                    .foregroundColor(.primary)
                    .lineLimit(1)

                Text(place.subtitleKu)
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                    .lineLimit(2)

                HStack(spacing: 10) {
                    Label(place.distanceFromCenterKu, systemImage: "mappin.and.ellipse")
                    Label(place.bestSeasonKu, systemImage: "sun.max.fill")
                }
                .font(.caption2)
                .foregroundColor(.secondary)
                .lineLimit(1)
            }
        }
        .padding(12)
        .background(Color(.secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }
}
