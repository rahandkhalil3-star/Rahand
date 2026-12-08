import SwiftUI
import UIKit

struct DetailView: View {
    @EnvironmentObject private var store: TouristStore
    let place: TouristPlace

    @State private var noteText: String = ""
    @State private var showSavedToast = false

    var body: some View {
        let userState = store.state(for: place.id)

        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                headerBanner(isFavorite: userState.isFavorite)

                VStack(alignment: .leading, spacing: 16) {
                    HStack(spacing: 8) {
                        StatBadgeCard(icon: "sun.max.fill", label: "باشترین کات", value: place.bestSeasonKu)
                        StatBadgeCard(icon: "mappin.and.ellipse", label: "دووری لە ناوشار", value: place.distanceFromCenterKu)
                        StatBadgeCard(icon: "tag.fill", label: "جۆر", value: place.category.labelKu)
                    }

                    // Halabja Guide Overview Card
                    HStack(alignment: .top, spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(HalabjaTheme.emerald)
                                .frame(width: 44, height: 44)
                            Image(systemName: "safari.fill")
                                .foregroundColor(HalabjaTheme.gold)
                        }
                        VStack(alignment: .leading, spacing: 4) {
                            Text("ڕێبەری هەڵەبجە")
                                .font(.headline)
                                .foregroundColor(HalabjaTheme.emerald)
                            Text(place.guideOverviewKu)
                                .font(.body)
                        }
                    }
                    .padding(14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(HalabjaTheme.emerald.opacity(0.10))
                    .clipShape(RoundedRectangle(cornerRadius: 16))

                    Text(place.descriptionKu)
                        .font(.body)

                    // Highlights
                    VStack(alignment: .leading, spacing: 8) {
                        Text("دیارترین تایبەتمەندییەکان")
                            .font(.headline)
                            .foregroundColor(HalabjaTheme.emerald)
                        ForEach(place.highlightsKu, id: \.self) { item in
                            HStack(alignment: .top, spacing: 6) {
                                Text("•")
                                    .fontWeight(.bold)
                                    .foregroundColor(HalabjaTheme.gold)
                                Text(item)
                                    .font(.subheadline)
                            }
                        }
                    }
                    .padding(14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color(.secondarySystemGroupedBackground))
                    .clipShape(RoundedRectangle(cornerRadius: 16))

                    // Visitor Tips
                    HStack(alignment: .top, spacing: 10) {
                        Image(systemName: "lightbulb.fill")
                            .foregroundColor(HalabjaTheme.gold)
                        VStack(alignment: .leading, spacing: 4) {
                            Text("ڕێنمایی گەشتیار")
                                .font(.headline)
                            Text(place.visitorTipsKu)
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                        }
                    }
                    .padding(14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(HalabjaTheme.gold.opacity(0.14))
                    .clipShape(RoundedRectangle(cornerRadius: 16))

                    // Map & Visited Actions
                    HStack(spacing: 10) {
                        Button {
                            openInAppleMaps()
                        } label: {
                            Label("پیشاندان لە نەخشە", systemImage: "map.fill")
                                .font(.subheadline.bold())
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 13)
                                .background(HalabjaTheme.emerald)
                                .foregroundColor(.white)
                                .clipShape(RoundedRectangle(cornerRadius: 14))
                        }

                        Button {
                            store.toggleVisited(place.id)
                        } label: {
                            Label(
                                userState.isVisited ? "سەردانم کردووە ✓" : "تۆماری سەردان",
                                systemImage: "checkmark.circle.fill"
                            )
                            .font(.subheadline.bold())
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 13)
                            .background(userState.isVisited ? HalabjaTheme.emerald.opacity(0.18) : Color(.secondarySystemGroupedBackground))
                            .foregroundColor(HalabjaTheme.emerald)
                            .clipShape(RoundedRectangle(cornerRadius: 14))
                            .overlay(
                                RoundedRectangle(cornerRadius: 14)
                                    .stroke(HalabjaTheme.emerald, lineWidth: 1)
                            )
                        }
                    }

                    // Personal Note
                    VStack(alignment: .leading, spacing: 8) {
                        Label("یادداشتی گەشتەکەت لێرە", systemImage: "note.text")
                            .font(.headline)
                            .foregroundColor(HalabjaTheme.emerald)

                        TextEditor(text: $noteText)
                            .frame(minHeight: 75)
                            .padding(8)
                            .background(Color(.systemBackground))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                            .overlay(
                                RoundedRectangle(cornerRadius: 10)
                                    .stroke(Color.secondary.opacity(0.25), lineWidth: 1)
                            )

                        HStack {
                            if showSavedToast {
                                Text("یادداشت پاشەکەوت کرا ✓")
                                    .font(.caption)
                                    .foregroundColor(HalabjaTheme.emerald)
                            }
                            Spacer()
                            Button("پاشەکەوتکردنی یادداشت") {
                                store.saveNote(noteText, for: place.id)
                                showSavedToast = true
                            }
                            .font(.subheadline.bold())
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(HalabjaTheme.emerald.opacity(0.12))
                            .foregroundColor(HalabjaTheme.emerald)
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                        }
                    }
                    .padding(14)
                    .background(Color(.secondarySystemGroupedBackground))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                }
                .padding(.horizontal, 16)
            }
            .padding(.bottom, 28)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle(place.nameKu)
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            noteText = store.state(for: place.id).personalNote
        }
    }

    private func headerBanner(isFavorite: Bool) -> some View {
        ZStack(alignment: .bottomLeading) {
            BundleImageView(
                imageName: place.bannerName,
                customImageBase64: place.customImageBase64,
                customImageUrl: place.customImageUrl
            )
            .frame(height: 245)
            .clipped()

            LinearGradient(
                colors: [.black.opacity(0.25), .black.opacity(0.86)],
                startPoint: .top,
                endPoint: .bottom
            )

            VStack(alignment: .leading, spacing: 6) {
                Text(store.regionTitle(place.region))
                    .font(.caption.bold())
                    .padding(.horizontal, 10)
                    .padding(.vertical, 4)
                    .background(place.region.accentColor)
                    .foregroundColor(.white)
                    .clipShape(RoundedRectangle(cornerRadius: 8))

                Text(place.nameKu)
                    .font(.title2.bold())
                    .foregroundColor(.white)

                Text(place.subtitleKu)
                    .font(.subheadline)
                    .foregroundColor(.white.opacity(0.9))
            }
            .padding(16)
        }
        .overlay(alignment: .topTrailing) {
            Button {
                store.toggleFavorite(place.id)
            } label: {
                Image(systemName: isFavorite ? "heart.fill" : "heart")
                    .font(.title3)
                    .foregroundColor(isFavorite ? HalabjaTheme.crimson : .white)
                    .padding(10)
                    .background(Color.black.opacity(0.45))
                    .clipShape(Circle())
            }
            .padding(14)
        }
    }

    private func openInAppleMaps() {
        let encoded = place.nameKu.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? "Halabja"
        if let url = URL(string: "http://maps.apple.com/?ll=\(place.latitude),\(place.longitude)&q=\(encoded)") {
            UIApplication.shared.open(url)
        }
    }
}

private struct StatBadgeCard: View {
    let icon: String
    let label: String
    let value: String

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Image(systemName: icon)
                .font(.subheadline)
                .foregroundColor(HalabjaTheme.emerald)
            Text(label)
                .font(.caption2)
                .foregroundColor(.secondary)
            Text(value)
                .font(.caption.bold())
                .lineLimit(2)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(10)
        .background(Color(.secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }
}
