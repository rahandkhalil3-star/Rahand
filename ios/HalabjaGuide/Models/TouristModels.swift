import SwiftUI
import UIKit

enum TouristRegion: String, CaseIterable, Identifiable {
    case hawraman = "hawraman"
    case ahmadawaZalm = "ahmadawa_zalm"
    case cityHeritage = "city_heritage"
    case oldQuarters = "old_quarters"
    case mountainsResorts = "mountains_resorts"
    case orchardsVillages = "orchards_villages"
    case sirwanPlain = "sirwan_plain"

    var id: String { rawValue }

    var firestoreKey: String {
        switch self {
        case .hawraman: return "HAWRAMAN"
        case .ahmadawaZalm: return "AHMADAWA_ZALM"
        case .cityHeritage: return "CITY_HERITAGE"
        case .oldQuarters: return "OLD_QUARTERS"
        case .mountainsResorts: return "MOUNTAINS_RESORTS"
        case .orchardsVillages: return "ORCHARDS_VILLAGES"
        case .sirwanPlain: return "SIRWAN_PLAIN"
        }
    }

    var defaultSortOrder: Int {
        switch self {
        case .ahmadawaZalm: return 1
        case .hawraman: return 2
        case .mountainsResorts: return 3
        case .cityHeritage: return 4
        case .oldQuarters: return 5
        case .orchardsVillages: return 6
        case .sirwanPlain: return 7
        }
    }

    init(firestoreKey: String) {
        switch firestoreKey {
        case "AHMADAWA_ZALM": self = .ahmadawaZalm
        case "CITY_HERITAGE": self = .cityHeritage
        case "OLD_QUARTERS": self = .oldQuarters
        case "MOUNTAINS_RESORTS": self = .mountainsResorts
        case "ORCHARDS_VILLAGES": self = .orchardsVillages
        case "SIRWAN_PLAIN": self = .sirwanPlain
        default: self = .hawraman
        }
    }

    var titleKu: String {
        switch self {
        case .hawraman: return "هەورامان"
        case .ahmadawaZalm: return "ئەحمەدئاوا و زەڵم"
        case .cityHeritage: return "ناوشاری هەڵەبجە"
        case .oldQuarters: return "گەڕەکە دێرینەکان"
        case .mountainsResorts: return "شاخ و سەیرانگاکان"
        case .orchardsVillages: return "باخەکان و گوندەکان"
        case .sirwanPlain: return "سیروان و دەشتی شارەزوور"
        }
    }

    var accentColor: Color {
        switch self {
        case .hawraman: return Color(red: 0.106, green: 0.263, blue: 0.196)
        case .ahmadawaZalm: return Color(red: 0.059, green: 0.463, blue: 0.431)
        case .cityHeritage: return Color(red: 0.725, green: 0.110, blue: 0.110)
        case .oldQuarters: return Color(red: 0.604, green: 0.204, blue: 0.071)
        case .mountainsResorts: return Color(red: 0.176, green: 0.416, blue: 0.310)
        case .orchardsVillages: return Color(red: 0.706, green: 0.325, blue: 0.035)
        case .sirwanPlain: return Color(red: 0.012, green: 0.412, blue: 0.631)
        }
    }
}

enum TouristCategory: String, CaseIterable, Identifiable {
    case waterfallSpring
    case heritageMonument
    case mountainResort
    case orchardNature
    case historicQuarter
    case mosqueCulture

    var id: String { rawValue }

    var firestoreKey: String {
        switch self {
        case .waterfallSpring: return "WATERFALL_SPRING"
        case .heritageMonument: return "HERITAGE_MONUMENT"
        case .mountainResort: return "MOUNTAIN_RESORT"
        case .orchardNature: return "ORCHARD_NATURE"
        case .historicQuarter: return "HISTORIC_QUARTER"
        case .mosqueCulture: return "MOSQUE_CULTURE"
        }
    }

    init(firestoreKey: String) {
        switch firestoreKey {
        case "WATERFALL_SPRING": self = .waterfallSpring
        case "HERITAGE_MONUMENT": self = .heritageMonument
        case "ORCHARD_NATURE": self = .orchardNature
        case "HISTORIC_QUARTER": self = .historicQuarter
        case "MOSQUE_CULTURE": self = .mosqueCulture
        default: self = .mountainResort
        }
    }

    var labelKu: String {
        switch self {
        case .waterfallSpring: return "تاڤگە و کانی"
        case .heritageMonument: return "مێژوویی و مۆنۆمێنت"
        case .mountainResort: return "چیا و هاوینەهەوار"
        case .orchardNature: return "باخ و سروشت"
        case .historicQuarter: return "بازاڕ و گەڕەکی کۆن"
        case .mosqueCulture: return "مزگەوت و فەرهەنگ"
        }
    }
}

struct TouristPlace: Identifiable, Hashable {
    let id: String
    var nameKu: String
    var subtitleKu: String
    var region: TouristRegion
    var category: TouristCategory
    var bestSeasonKu: String
    var distanceFromCenterKu: String
    var latitude: Double
    var longitude: Double
    var isFeatured: Bool
    var descriptionKu: String
    var guideOverviewKu: String
    var highlightsKu: [String]
    var visitorTipsKu: String
    var bannerName: String
    var customImageBase64: String? = nil
    var customImageUrl: String? = nil
    var published: Bool = true
    var sortOrder: Int = 100

    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }

    static func == (lhs: TouristPlace, rhs: TouristPlace) -> Bool {
        lhs.id == rhs.id &&
        lhs.nameKu == rhs.nameKu &&
        lhs.subtitleKu == rhs.subtitleKu &&
        lhs.region == rhs.region &&
        lhs.category == rhs.category &&
        lhs.latitude == rhs.latitude &&
        lhs.longitude == rhs.longitude &&
        lhs.isFeatured == rhs.isFeatured &&
        lhs.published == rhs.published &&
        lhs.bannerName == rhs.bannerName &&
        lhs.customImageBase64 == rhs.customImageBase64 &&
        lhs.customImageUrl == rhs.customImageUrl
    }
}

struct EditableRegion: Identifiable, Hashable {
    let region: TouristRegion
    var titleKu: String
    var published: Bool
    var sortOrder: Int

    var id: String { region.firestoreKey }

    static var defaults: [EditableRegion] {
        TouristRegion.allCases
            .map { EditableRegion(region: $0, titleKu: $0.titleKu, published: true, sortOrder: $0.defaultSortOrder) }
            .sorted { $0.sortOrder < $1.sortOrder }
    }
}

enum StaffRole: String, Codable {
    case admin = "ADMIN"
    case helper = "HELPER"
    case member = "MEMBER"

    var labelKu: String {
        switch self {
        case .admin: return "ئەدمین"
        case .helper: return "هێڵپەر"
        case .member: return "مێمبەر"
        }
    }

    init(firestoreValue: String?) {
        switch (firestoreValue ?? "").uppercased() {
        case "ADMIN": self = .admin
        case "HELPER": self = .helper
        default: self = .member
        }
    }
}

struct UserAccountRecord: Identifiable {
    let uid: String
    let email: String
    let displayName: String
    let provider: String
    var role: StaffRole
    let lastLoginAt: Date?

    var id: String { uid }
}

struct HalabjaLocationPreset: Identifiable {
    let labelKu: String
    let latitude: Double
    let longitude: Double
    var id: String { labelKu }
}

enum HalabjaMediaAndLocationHelper {
    static let presets: [HalabjaLocationPreset] = [
        HalabjaLocationPreset(labelKu: "ناوەندی هەڵەبجە", latitude: 35.1785, longitude: 45.9868),
        HalabjaLocationPreset(labelKu: "مۆنۆمێنتی هەڵەبجە", latitude: 35.1844, longitude: 45.9735),
        HalabjaLocationPreset(labelKu: "تاڤگەی ئەحمەدئاوا", latitude: 35.3086, longitude: 46.0667),
        HalabjaLocationPreset(labelKu: "سەرچاوەی زەڵم", latitude: 35.3097, longitude: 46.0861),
        HalabjaLocationPreset(labelKu: "خورماڵ", latitude: 35.2994, longitude: 46.0289),
        HalabjaLocationPreset(labelKu: "بیارە", latitude: 35.2256, longitude: 46.1208),
        HalabjaLocationPreset(labelKu: "تەوێڵە", latitude: 35.2067, longitude: 46.1856),
        HalabjaLocationPreset(labelKu: "شاخی شنروێ", latitude: 35.1583, longitude: 45.9958),
        HalabjaLocationPreset(labelKu: "قەزای سیروان", latitude: 35.2336, longitude: 45.9017)
    ]

    static func parseCoordinates(from input: String) -> (Double, Double)? {
        let trimmed = input.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return nil }

        let patterns = [
            #"@(-?\d{1,2}\.\d+),(-?\d{1,3}\.\d+)"#,
            #"(?:q|ll|destination|center|sll)=(-?\d{1,2}\.\d+)[,%2C+\s]+(-?\d{1,3}\.\d+)"#,
            #"!3d(-?\d{1,2}\.\d+)!4d(-?\d{1,3}\.\d+)"#,
            #"(-?\d{1,2}\.\d{3,})\s*[,،\s]\s*(-?\d{1,3}\.\d{3,})"#
        ]
        for pattern in patterns {
            if let regex = try? NSRegularExpression(pattern: pattern),
               let match = regex.firstMatch(in: trimmed, range: NSRange(trimmed.startIndex..., in: trimmed)),
               match.numberOfRanges >= 3,
               let latRange = Range(match.range(at: 1), in: trimmed),
               let lngRange = Range(match.range(at: 2), in: trimmed),
               let lat = Double(trimmed[latRange]),
               let lng = Double(trimmed[lngRange]),
               (-90.0...90.0).contains(lat),
               (-180.0...180.0).contains(lng) {
                return (lat, lng)
            }
        }
        return nil
    }

    static func encodeJPEGToBase64(_ data: Data, maxDimension: CGFloat = 900, maxChars: Int = 460_000) -> String? {
        guard let image = UIImage(data: data) else { return nil }
        let size = image.size
        let maxSide = max(size.width, size.height)
        let scaledImage: UIImage
        if maxSide > maxDimension, maxSide > 0 {
            let scale = maxDimension / maxSide
            let newSize = CGSize(width: max(1, floor(size.width * scale)), height: max(1, floor(size.height * scale)))
            let renderer = UIGraphicsImageRenderer(size: newSize)
            scaledImage = renderer.image { _ in
                image.draw(in: CGRect(origin: .zero, size: newSize))
            }
        } else {
            scaledImage = image
        }

        var quality: CGFloat = 0.76
        while quality >= 0.35 {
            if let jpegData = scaledImage.jpegData(compressionQuality: quality) {
                let b64 = jpegData.base64EncodedString()
                if b64.count <= maxChars {
                    return b64
                }
            }
            quality -= 0.10
        }
        return nil
    }
}

struct PlaceUserState: Codable {
    var isFavorite: Bool = false
    var isVisited: Bool = false
    var personalNote: String = ""
}

enum HalabjaTheme {
    static let emerald = Color(red: 0.106, green: 0.263, blue: 0.196)
    static let gold = Color(red: 0.831, green: 0.639, blue: 0.220)
    static let crimson = Color(red: 0.725, green: 0.110, blue: 0.110)
}
