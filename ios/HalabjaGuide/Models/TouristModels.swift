import SwiftUI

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
        lhs.isFeatured == rhs.isFeatured &&
        lhs.published == rhs.published &&
        lhs.bannerName == rhs.bannerName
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
