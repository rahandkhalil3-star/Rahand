package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class TouristRegion(
    val titleKu: String,
    val accentColor: Color,
    val defaultSortOrder: Int
) {
    AHMADAWA_ZALM("ئەحمەدئاوا، زەڵم و خورماڵ", Color(0xFF0369A1), 1),
    HAWRAMAN("هەورامان، بیارە و تەوێڵە", Color(0xFFB45309), 2),
    MOUNTAINS_RESORTS("چیاکان و سەیرانگاکان", Color(0xFF3F6212), 3),
    CITY_HERITAGE("ناوەندی هەڵەبجە و مۆنۆمێنت", Color(0xFF1B4332), 4),
    OLD_QUARTERS("گەڕەکە دێرینەکان", Color(0xFF9A3412), 5),
    ORCHARDS_VILLAGES("باخەکانی هەنار و گوندەکان", Color(0xFFB91C1C), 6),
    SIRWAN_PLAIN("سیروان و دەشتی شارەزوور", Color(0xFF0F766E), 7)
}

enum class TouristCategory(val labelKu: String) {
    WATERFALL_SPRING("تاڤگە و کانی"),
    MOUNTAIN_RESORT("چیا و سەیرانگا"),
    HERITAGE_MONUMENT("مۆنۆمێنت و کەلەپوور"),
    ORCHARD_NATURE("باخ و سروشت"),
    HISTORIC_QUARTER("گەڕەک و بازاڕی کۆن"),
    MOSQUE_CULTURE("مزگەوت و خانەقا")
}

data class TouristPlace(
    val id: String,
    val nameKu: String,
    val subtitleKu: String,
    val region: TouristRegion,
    val category: TouristCategory,
    val bestSeasonKu: String,
    val distanceFromCenterKu: String,
    val latitude: Double,
    val longitude: Double,
    val isFeatured: Boolean = false,
    val descriptionKu: String,
    val guideOverviewKu: String,
    val highlightsKu: List<String>,
    val visitorTipsKu: String,
    @DrawableRes val bannerRes: Int = R.drawable.img_hawraman_ahmadawa,
    val customImageBase64: String? = null,
    val customImageUrl: String? = null
)

data class PlaceUserState(
    val placeId: String,
    val isFavorite: Boolean = false,
    val isVisited: Boolean = false,
    val personalNote: String = ""
)

data class EditableRegion(
    val region: TouristRegion,
    val titleKu: String = region.titleKu,
    val published: Boolean = true,
    val sortOrder: Int = region.defaultSortOrder
)

enum class StaffRole(val labelKu: String) {
    ADMIN("ئەدمین"),
    HELPER("هێڵپەر"),
    MEMBER("مێمبەر");

    companion object {
        fun fromFirestore(raw: String?): StaffRole = when (raw?.uppercase()) {
            "ADMIN" -> ADMIN
            "HELPER" -> HELPER
            else -> MEMBER
        }
    }
}

data class UserAccountRecord(
    val uid: String,
    val email: String,
    val displayName: String,
    val provider: String,
    val role: StaffRole,
    val lastLoginMillis: Long = 0L
)
