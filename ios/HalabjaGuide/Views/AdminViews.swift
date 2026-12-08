import SwiftUI
import PhotosUI
import UIKit

struct InAppAdminView: View {
    @EnvironmentObject private var store: TouristStore

    @State private var selectedSectionTab: Int = 0
    @State private var searchText = ""
    @State private var isAddingNew = false
    @State private var editingPlace: TouristPlace? = nil

    private var filteredAdminPlaces: [TouristPlace] {
        let q = searchText.trimmingCharacters(in: .whitespacesAndNewlines)
        if q.isEmpty { return store.adminAllPlaces }
        return store.adminAllPlaces.filter {
            $0.nameKu.localizedCaseInsensitiveContains(q) ||
            $0.subtitleKu.localizedCaseInsensitiveContains(q) ||
            $0.id.localizedCaseInsensitiveContains(q)
        }
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(store.isAdmin ? "پانێڵی ئەدمینی هەڵەبجە" : "پانێڵی هێڵپەر")
                                .font(.title3.bold())
                                .foregroundColor(.white)
                            Text(store.session?.email ?? FirebaseConfig.adminEmail)
                                .font(.caption)
                                .foregroundColor(HalabjaTheme.gold)
                        }
                        Spacer()
                        if selectedSectionTab == 0 {
                            Button {
                                isAddingNew = true
                            } label: {
                                Label("شوێنی نوێ", systemImage: "plus.circle.fill")
                                    .font(.subheadline.bold())
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 8)
                                    .background(Color.white.opacity(0.2))
                                    .foregroundColor(.white)
                                    .clipShape(Capsule())
                            }
                        }
                    }

                    Picker("بەشەکانی بەڕێوەبردن", selection: $selectedSectionTab) {
                        Text("شوێنەکان").tag(0)
                        Text("بەشەکان").tag(1)
                        if store.isAdmin {
                            Text("بەکارهێنەران").tag(2)
                        }
                    }
                    .pickerStyle(.segmented)
                    .colorScheme(.dark)

                    if selectedSectionTab == 0 && store.isAdmin {
                        Button {
                            Task { await store.seedDefaultPlaces(overwriteExisting: false) }
                        } label: {
                            Label("هاوردەکردنی ٢٤ شوێنە بنەڕەتییەکە", systemImage: "icloud.and.arrow.up.fill")
                                .font(.subheadline.weight(.semibold))
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 9)
                                .background(Color.white.opacity(0.15))
                                .foregroundColor(.white)
                                .clipShape(RoundedRectangle(cornerRadius: 10))
                        }
                        .disabled(store.isMutating)
                    }
                }
                .padding(16)
                .background(store.isAdmin ? HalabjaTheme.crimson : HalabjaTheme.emerald)

                if store.isMutating || store.isSyncing {
                    ProgressView()
                        .padding(.vertical, 6)
                }

                if let status = store.statusMessage {
                    HStack {
                        Text(status)
                            .font(.caption)
                            .foregroundColor(HalabjaTheme.emerald)
                        Spacer()
                        Button {
                            store.statusMessage = nil
                        } label: {
                            Image(systemName: "xmark")
                                .font(.caption)
                        }
                    }
                    .padding(10)
                    .background(HalabjaTheme.emerald.opacity(0.12))
                    .clipShape(RoundedRectangle(cornerRadius: 10))
                    .padding(.horizontal, 16)
                    .padding(.top, 8)
                }

                if let err = store.errorMessage {
                    HStack {
                        Text(err)
                            .font(.caption)
                            .foregroundColor(.red)
                        Spacer()
                        Button {
                            store.errorMessage = nil
                        } label: {
                            Image(systemName: "xmark")
                                .font(.caption)
                        }
                    }
                    .padding(10)
                    .background(Color.red.opacity(0.10))
                    .clipShape(RoundedRectangle(cornerRadius: 10))
                    .padding(.horizontal, 16)
                    .padding(.top, 8)
                }

                if selectedSectionTab == 1 {
                    AdminRegionsTabView()
                } else if selectedSectionTab == 2 && store.isAdmin {
                    AdminUsersTabView()
                } else {
                    placesListContent
                }
            }
            .sheet(isPresented: $isAddingNew) {
                AdminPlaceEditorSheet(initialPlace: nil)
                    .environmentObject(store)
            }
            .sheet(item: $editingPlace) { place in
                AdminPlaceEditorSheet(initialPlace: place)
                    .environmentObject(store)
            }
        }
    }

    private var placesListContent: some View {
        VStack(spacing: 0) {
            HStack {
                Image(systemName: "magnifyingglass")
                    .foregroundColor(.secondary)
                TextField("گەڕان لە شوێنەکان...", text: $searchText)
                    .textFieldStyle(.plain)
            }
            .padding(10)
            .background(Color(.secondarySystemGroupedBackground))
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .padding(.horizontal, 16)
            .padding(.vertical, 10)

            List {
                ForEach(filteredAdminPlaces) { place in
                    HStack(spacing: 12) {
                        BundleImageView(
                            imageName: place.bannerName,
                            customImageBase64: place.customImageBase64,
                            customImageUrl: place.customImageUrl
                        )
                        .frame(width: 60, height: 60)
                        .clipShape(RoundedRectangle(cornerRadius: 12))

                        VStack(alignment: .leading, spacing: 4) {
                            Text(place.nameKu)
                                .font(.headline)
                                .lineLimit(1)
                            Text(place.subtitleKu)
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .lineLimit(1)
                            Text(place.published ? "بڵاوکراوە" : "شاردراوە")
                                .font(.caption2.bold())
                                .padding(.horizontal, 8)
                                .padding(.vertical, 2)
                                .background(place.published ? HalabjaTheme.emerald.opacity(0.14) : Color.red.opacity(0.14))
                                .foregroundColor(place.published ? HalabjaTheme.emerald : .red)
                                .clipShape(Capsule())
                        }

                        Spacer()

                        Button {
                            store.togglePublished(place)
                        } label: {
                            Image(systemName: place.published ? "eye.fill" : "eye.slash.fill")
                                .foregroundColor(place.published ? HalabjaTheme.emerald : .red)
                        }
                        .buttonStyle(.borderless)

                        Button {
                            store.toggleFeatured(place)
                        } label: {
                            Image(systemName: place.isFeatured ? "star.fill" : "star")
                                .foregroundColor(place.isFeatured ? HalabjaTheme.gold : .secondary)
                        }
                        .buttonStyle(.borderless)
                    }
                    .contentShape(Rectangle())
                    .onTapGesture {
                        editingPlace = place
                    }
                }
            }
            .listStyle(.plain)
            .refreshable {
                await store.refreshFromFirebase()
            }
        }
    }
}

private struct AdminPlaceEditorSheet: View {
    @EnvironmentObject private var store: TouristStore
    @Environment(\.dismiss) private var dismiss

    let initialPlace: TouristPlace?

    @State private var idText: String = ""
    @State private var nameKu: String = ""
    @State private var subtitleKu: String = ""
    @State private var region: TouristRegion = .hawraman
    @State private var category: TouristCategory = .mountainResort
    @State private var bestSeasonKu: String = "بەهار و هاوین"
    @State private var distanceKu: String = "١٠ کم"
    @State private var latText: String = "35.1785"
    @State private var lngText: String = "45.9868"
    @State private var mapsLinkInput: String = ""
    @State private var sortOrderText: String = "25"
    @State private var isFeatured: Bool = false
    @State private var published: Bool = true
    @State private var bannerName: String = "img_hawraman_ahmadawa"
    @State private var customImageBase64: String? = nil
    @State private var customImageUrlText: String = ""
    @State private var selectedPhotoItem: PhotosPickerItem? = nil
    @State private var guideOverviewKu: String = ""
    @State private var descriptionKu: String = ""
    @State private var highlightsText: String = ""
    @State private var visitorTipsKu: String = ""
    @State private var validationError: String? = nil
    @State private var locationFeedback: String? = nil
    @State private var showDeleteConfirm = false

    private var isNew: Bool { initialPlace == nil }

    var body: some View {
        NavigationStack {
            Form {
                if let validationError {
                    Text(validationError)
                        .foregroundColor(.red)
                        .font(.caption)
                }

                Section("وێنەی شوێن (لە گەلەری یان بەستەر)") {
                    BundleImageView(
                        imageName: bannerName,
                        customImageBase64: customImageBase64,
                        customImageUrl: customImageUrlText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? nil : customImageUrlText
                    )
                    .frame(height: 170)
                    .frame(maxWidth: .infinity)
                    .clipShape(RoundedRectangle(cornerRadius: 12))

                    PhotosPicker(selection: $selectedPhotoItem, matching: .images) {
                        Label("هەڵبژاردنی وێنە لە گەلەری", systemImage: "photo.on.rectangle.angled")
                            .foregroundColor(HalabjaTheme.emerald)
                    }
                    .onChange(of: selectedPhotoItem) { newItem in
                        guard let newItem else { return }
                        Task {
                            if let data = try? await newItem.loadTransferable(type: Data.self),
                               let encoded = HalabjaMediaAndLocationHelper.encodeJPEGToBase64(data) {
                                await MainActor.run {
                                    customImageBase64 = encoded
                                    customImageUrlText = ""
                                    validationError = nil
                                }
                            } else {
                                await MainActor.run {
                                    validationError = "نەتوانرا وێنەکە بگۆڕدرێت؛ وێنەیەکی تر هەڵبژێرە."
                                }
                            }
                        }
                    }

                    TextField("یان بەستەری وێنە (https://...)", text: $customImageUrlText)
                        .keyboardType(.URL)
                        .autocorrectionDisabled()
                        .textInputAutocapitalization(.never)
                        .onChange(of: customImageUrlText) { newVal in
                            if !newVal.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                                customImageBase64 = nil
                            }
                        }

                    if (customImageBase64?.isEmpty == false) || !customImageUrlText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                        Button(role: .destructive) {
                            customImageBase64 = nil
                            customImageUrlText = ""
                            selectedPhotoItem = nil
                        } label: {
                            Label("لابردنی وێنەی تایبەت و گەڕانەوە بۆ بنەڕەتی", systemImage: "trash")
                        }
                    }

                    Picker("وێنەی یەدەگی ئەپ", selection: $bannerName) {
                        Text("سروشت و هەورامان").tag("img_hawraman_ahmadawa")
                        Text("مۆنۆمێنت و چیا").tag("img_halabja_monument")
                        Text("بازاڕ و کەلەپوور").tag("img_halabja_bazaar")
                    }
                }

                Section("ناسنامە و ناونیشان") {
                    TextField("ID (بە ئینگلیزی)", text: $idText)
                        .disabled(!isNew)
                    TextField("ناوی شوێن *", text: $nameKu)
                    TextField("ژێرناونیشان *", text: $subtitleKu)
                    Toggle("بڵاوبکرێتەوە لە ئەپەدا", isOn: $published)
                    Toggle("شوێنی هەڵبژێردراو", isOn: $isFeatured)
                }

                Section("ناوچە و جۆر") {
                    Picker("بەش / ناوچە", selection: $region) {
                        ForEach(TouristRegion.allCases) { item in
                            Text(store.regionTitle(item)).tag(item)
                        }
                    }
                    Picker("جۆر", selection: $category) {
                        ForEach(TouristCategory.allCases) { item in
                            Text(item.labelKu).tag(item)
                        }
                    }
                }

                Section("لۆکەیشن و پۆتانە جوگرافییەکان") {
                    HStack {
                        TextField("بەستەری Google / Apple Maps لێرە دابنێ", text: $mapsLinkInput)
                            .autocorrectionDisabled()
                            .textInputAutocapitalization(.never)
                        Button("دەرهێنان") {
                            if let (lat, lng) = HalabjaMediaAndLocationHelper.parseCoordinates(from: mapsLinkInput) {
                                latText = String(format: "%.5f", lat)
                                lngText = String(format: "%.5f", lng)
                                locationFeedback = "پۆتانەکان بە سەرکەوتوویی وەرگیران ✓"
                            } else {
                                locationFeedback = "لینکی نەخشە یان پۆتانەکان نادروستن"
                            }
                        }
                        .buttonStyle(.borderedProminent)
                        .tint(HalabjaTheme.emerald)
                    }

                    if let locationFeedback {
                        Text(locationFeedback)
                            .font(.caption)
                            .foregroundColor(HalabjaTheme.emerald)
                    }

                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(HalabjaMediaAndLocationHelper.presets) { preset in
                                Button(preset.labelKu) {
                                    latText = String(preset.latitude)
                                    lngText = String(preset.longitude)
                                    locationFeedback = "لۆکەیشنی «\(preset.labelKu)» دانرا"
                                }
                                .font(.caption.weight(.semibold))
                                .padding(.horizontal, 10)
                                .padding(.vertical, 6)
                                .background(HalabjaTheme.emerald.opacity(0.12))
                                .foregroundColor(HalabjaTheme.emerald)
                                .clipShape(Capsule())
                            }
                        }
                    }

                    TextField("Latitude", text: $latText)
                        .keyboardType(.numbersAndPunctuation)
                    TextField("Longitude", text: $lngText)
                        .keyboardType(.numbersAndPunctuation)

                    Button {
                        if let lat = Double(latText.trimmingCharacters(in: .whitespacesAndNewlines)),
                           let lng = Double(lngText.trimmingCharacters(in: .whitespacesAndNewlines)),
                           let url = URL(string: "http://maps.apple.com/?ll=\(lat),\(lng)") {
                            UIApplication.shared.open(url)
                        }
                    } label: {
                        Label("تاقیکردنەوە لە نەخشەی ئەپڵ", systemImage: "map")
                    }

                    TextField("باشترین وەرز", text: $bestSeasonKu)
                    TextField("دووری لە ناوشار", text: $distanceKu)
                    TextField("ڕیزبەندی", text: $sortOrderText)
                        .keyboardType(.numberPad)
                }

                Section("زانیاری تەواو") {
                    TextField("وتەی ڕێبەر *", text: $guideOverviewKu, axis: .vertical)
                        .lineLimit(2...5)
                    TextField("وەسفی تەواو *", text: $descriptionKu, axis: .vertical)
                        .lineLimit(3...8)
                    TextField("خاڵە گرنگەکان (دێڕ بە دێڕ)", text: $highlightsText, axis: .vertical)
                        .lineLimit(2...6)
                    TextField("ڕێنمایی گەشتیاران *", text: $visitorTipsKu, axis: .vertical)
                        .lineLimit(2...5)
                }

                Section {
                    Button {
                        saveTapped()
                    } label: {
                        HStack {
                            Spacer()
                            Text(store.isMutating ? "پاشەکەوت دەکرێت..." : "پاشەکەوتکردن و بڵاوکردنەوە")
                                .font(.headline)
                                .foregroundColor(.white)
                            Spacer()
                        }
                        .padding(.vertical, 6)
                    }
                    .listRowBackground(HalabjaTheme.crimson)
                    .disabled(store.isMutating)

                    if let existing = initialPlace {
                        Button(role: .destructive) {
                            showDeleteConfirm = true
                        } label: {
                            HStack {
                                Spacer()
                                Text("سڕینەوەی ئەم شوێنە")
                                Spacer()
                            }
                        }
                        .alert("سڕینەوە", isPresented: $showDeleteConfirm) {
                            Button("بسڕەوە", role: .destructive) {
                                store.deleteAdminPlace(existing) {
                                    dismiss()
                                }
                            }
                            Button("پاشگەزبوونەوە", role: .cancel) {}
                        } message: {
                            Text("دڵنیایت لە سڕینەوەی «\(existing.nameKu)»؟")
                        }
                    }
                }
            }
            .navigationTitle(isNew ? "شوێنی نوێ" : "دەستکاریکردن")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("داخستن") { dismiss() }
                }
            }
            .onAppear {
                if let p = initialPlace {
                    idText = p.id
                    nameKu = p.nameKu
                    subtitleKu = p.subtitleKu
                    region = p.region
                    category = p.category
                    bestSeasonKu = p.bestSeasonKu
                    distanceKu = p.distanceFromCenterKu
                    latText = String(p.latitude)
                    lngText = String(p.longitude)
                    sortOrderText = String(p.sortOrder)
                    isFeatured = p.isFeatured
                    published = p.published
                    bannerName = p.bannerName
                    customImageBase64 = p.customImageBase64
                    customImageUrlText = p.customImageUrl ?? ""
                    guideOverviewKu = p.guideOverviewKu
                    descriptionKu = p.descriptionKu
                    highlightsText = p.highlightsKu.joined(separator: "\n")
                    visitorTipsKu = p.visitorTipsKu
                } else {
                    idText = "halabja_place_\(Int(Date().timeIntervalSince1970))"
                }
            }
        }
    }

    private func saveTapped() {
        validationError = nil
        let cleanId = idText.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanName = nameKu.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanSubtitle = subtitleKu.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanDesc = descriptionKu.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanOverview = guideOverviewKu.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanTips = visitorTipsKu.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanUrl = customImageUrlText.trimmingCharacters(in: .whitespacesAndNewlines)

        guard !cleanId.isEmpty else { validationError = "ID بنووسە"; return }
        guard !cleanName.isEmpty else { validationError = "ناوی شوێن بنووسە"; return }
        guard !cleanSubtitle.isEmpty else { validationError = "ژێرناونیشان بنووسە"; return }
        guard !cleanDesc.isEmpty else { validationError = "وەسف بنووسە"; return }
        guard !cleanOverview.isEmpty else { validationError = "وتەی ڕێبەر بنووسە"; return }
        guard !cleanTips.isEmpty else { validationError = "ڕێنمایی گەشتیاران بنووسە"; return }

        if !cleanUrl.isEmpty && !cleanUrl.hasPrefix("https://") {
            validationError = "بەستەری وێنە دەبێت بە https:// دەست پێ بکات"
            return
        }

        guard let lat = Double(latText.trimmingCharacters(in: .whitespacesAndNewlines)),
              let lng = Double(lngText.trimmingCharacters(in: .whitespacesAndNewlines)) else {
            validationError = "پۆتانە جوگرافییەکان نادروستن"
            return
        }

        let highlights = highlightsText
            .components(separatedBy: .newlines)
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
            .prefix(10)

        let place = TouristPlace(
            id: cleanId,
            nameKu: cleanName,
            subtitleKu: cleanSubtitle,
            region: region,
            category: category,
            bestSeasonKu: bestSeasonKu.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? "هەموو وەرزەکانی ساڵ" : bestSeasonKu,
            distanceFromCenterKu: distanceKu.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? "ناوەندی هەڵەبجە" : distanceKu,
            latitude: lat,
            longitude: lng,
            isFeatured: isFeatured,
            descriptionKu: cleanDesc,
            guideOverviewKu: cleanOverview,
            highlightsKu: Array(highlights),
            visitorTipsKu: cleanTips,
            bannerName: bannerName,
            customImageBase64: (customImageBase64?.isEmpty == false) ? customImageBase64 : nil,
            customImageUrl: cleanUrl.isEmpty ? nil : cleanUrl,
            published: published,
            sortOrder: Int(sortOrderText) ?? 100
        )

        store.saveAdminPlace(place) {
            dismiss()
        }
    }
}
