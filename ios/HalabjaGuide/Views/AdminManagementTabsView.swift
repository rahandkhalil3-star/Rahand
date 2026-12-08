import SwiftUI

struct AdminRegionsTabView: View {
    @EnvironmentObject private var store: TouristStore
    @State private var editingRegion: EditableRegion? = nil

    var body: some View {
        List {
            ForEach(store.staffRegions) { item in
                let countInRegion = store.adminAllPlaces.filter { $0.region == item.region }.count
                HStack(spacing: 12) {
                    Circle()
                        .fill(item.region.accentColor)
                        .frame(width: 14, height: 14)

                    VStack(alignment: .leading, spacing: 4) {
                        Text(item.titleKu)
                            .font(.headline)
                        Text("\(countInRegion) شوێن • ڕیزبەندی: \(item.sortOrder)")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }

                    Spacer()

                    Button {
                        var updated = item
                        updated.published.toggle()
                        store.saveRegion(updated) {}
                    } label: {
                        Image(systemName: item.published ? "eye.fill" : "eye.slash.fill")
                            .foregroundColor(item.published ? HalabjaTheme.emerald : .red)
                    }
                    .buttonStyle(.borderless)
                    .disabled(store.isMutating)
                }
                .contentShape(Rectangle())
                .onTapGesture {
                    editingRegion = item
                }
            }
        }
        .listStyle(.plain)
        .refreshable {
            await store.refreshFromFirebase()
        }
        .sheet(item: $editingRegion) { reg in
            AdminRegionEditorSheet(regionItem: reg)
                .environmentObject(store)
        }
    }
}

private struct AdminRegionEditorSheet: View {
    @EnvironmentObject private var store: TouristStore
    @Environment(\.dismiss) private var dismiss

    let regionItem: EditableRegion

    @State private var titleKu: String = ""
    @State private var sortOrderText: String = "1"
    @State private var published: Bool = true
    @State private var validationError: String? = nil

    var body: some View {
        NavigationStack {
            Form {
                if let validationError {
                    Text(validationError)
                        .font(.caption)
                        .foregroundColor(.red)
                }

                Section("زانیاری بەش") {
                    Text("کۆدی بنەڕەتی: \(regionItem.id)")
                        .font(.caption)
                        .foregroundColor(.secondary)
                    TextField("ناوی بەش بە کوردی *", text: $titleKu)
                    TextField("ڕیزبەندی (ژمارە)", text: $sortOrderText)
                        .keyboardType(.numberPad)
                    Toggle("پیشاندان لە ئەپدا", isOn: $published)
                }

                Section {
                    Button {
                        let clean = titleKu.trimmingCharacters(in: .whitespacesAndNewlines)
                        guard !clean.isEmpty else {
                            validationError = "تکایە ناوی بەش بنووسە"
                            return
                        }
                        let updated = EditableRegion(
                            region: regionItem.region,
                            titleKu: clean,
                            published: published,
                            sortOrder: Int(sortOrderText) ?? regionItem.sortOrder
                        )
                        store.saveRegion(updated) {
                            dismiss()
                        }
                    } label: {
                        HStack {
                            Spacer()
                            Text(store.isMutating ? "پاشەکەوت دەکرێت..." : "پاشەکەوتکردنی بەش")
                                .font(.headline)
                                .foregroundColor(.white)
                            Spacer()
                        }
                        .padding(.vertical, 6)
                    }
                    .listRowBackground(HalabjaTheme.emerald)
                    .disabled(store.isMutating)
                }
            }
            .navigationTitle("دەستکاری بەش")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("داخستن") { dismiss() }
                }
            }
            .onAppear {
                titleKu = regionItem.titleKu
                sortOrderText = String(regionItem.sortOrder)
                published = regionItem.published
            }
        }
    }
}

struct AdminUsersTabView: View {
    @EnvironmentObject private var store: TouristStore
    @State private var searchText: String = ""

    private var filteredAccounts: [UserAccountRecord] {
        let q = searchText.trimmingCharacters(in: .whitespacesAndNewlines)
        if q.isEmpty { return store.userAccounts }
        return store.userAccounts.filter {
            $0.email.localizedCaseInsensitiveContains(q) ||
            $0.displayName.localizedCaseInsensitiveContains(q)
        }
    }

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 12) {
                summaryChip(
                    title: "کۆی ئەکاونتەکان",
                    value: "\(store.userAccounts.count)",
                    color: HalabjaTheme.emerald
                )
                summaryChip(
                    title: "هێڵپەرەکان",
                    value: "\(store.userAccounts.filter { $0.role == .helper }.count)",
                    color: HalabjaTheme.gold
                )
            }
            .padding(.horizontal, 16)
            .padding(.top, 10)

            HStack {
                Image(systemName: "magnifyingglass")
                    .foregroundColor(.secondary)
                TextField("گەڕان بە ئیمەیڵ یان ناو...", text: $searchText)
                    .textFieldStyle(.plain)
            }
            .padding(10)
            .background(Color(.secondarySystemGroupedBackground))
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .padding(.horizontal, 16)
            .padding(.vertical, 10)

            if filteredAccounts.isEmpty {
                Spacer()
                Text("هێشتا هیچ ئەکاونتێک تۆمار نەکراوە.")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                Spacer()
            } else {
                List {
                    ForEach(filteredAccounts) { account in
                        let isPrimaryAdmin = account.email.lowercased() == FirebaseConfig.adminEmail
                        HStack(spacing: 12) {
                            Circle()
                                .fill(roleColor(account.role).opacity(0.16))
                                .frame(width: 42, height: 42)
                                .overlay(
                                    Text(initials(for: account))
                                        .font(.subheadline.bold())
                                        .foregroundColor(roleColor(account.role))
                                )

                            VStack(alignment: .leading, spacing: 3) {
                                Text(account.displayName.isEmpty ? account.email : account.displayName)
                                    .font(.subheadline.bold())
                                    .lineLimit(1)
                                Text(account.email.isEmpty ? account.uid : account.email)
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                                    .lineLimit(1)

                                HStack(spacing: 6) {
                                    Text(account.role.labelKu)
                                        .font(.caption2.bold())
                                        .padding(.horizontal, 8)
                                        .padding(.vertical, 2)
                                        .background(roleColor(account.role).opacity(0.16))
                                        .foregroundColor(roleColor(account.role))
                                        .clipShape(Capsule())

                                    Text(account.provider.uppercased())
                                        .font(.caption2)
                                        .foregroundColor(.secondary)
                                }
                            }

                            Spacer()

                            if !isPrimaryAdmin {
                                Toggle(
                                    "هێڵپەر",
                                    isOn: Binding(
                                        get: { account.role == .helper },
                                        set: { newVal in
                                            store.setUserHelperRole(account, makeHelper: newVal)
                                        }
                                    )
                                )
                                .labelsHidden()
                                .tint(HalabjaTheme.emerald)
                                .disabled(store.isMutating)
                            }
                        }
                        .padding(.vertical, 4)
                    }
                }
                .listStyle(.plain)
                .refreshable {
                    await store.refreshFromFirebase()
                }
            }
        }
    }

    private func summaryChip(title: String, value: String, color: Color) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title)
                .font(.caption)
                .foregroundColor(.secondary)
            Text(value)
                .font(.headline.bold())
                .foregroundColor(color)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(10)
        .background(Color(.secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }

    private func roleColor(_ role: StaffRole) -> Color {
        switch role {
        case .admin: return HalabjaTheme.crimson
        case .helper: return HalabjaTheme.emerald
        case .member: return .secondary
        }
    }

    private func initials(for account: UserAccountRecord) -> String {
        let base = account.displayName.isEmpty ? account.email : account.displayName
        return String(base.prefix(1)).uppercased()
    }
}
