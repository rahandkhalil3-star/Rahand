package com.halabja.admin.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.halabja.admin.R

enum class AdminRegion(
    val titleKu: String,
    val accentColor: Color
) {
    AHMADAWA_ZALM("ئەحمەدئاوا، زەڵم و خورماڵ", Color(0xFF0369A1)),
    HAWRAMAN("هەورامان، بیارە و تەوێڵە", Color(0xFFB45309)),
    MOUNTAINS_RESORTS("چیاکان و سەیرانگاکان", Color(0xFF3F6212)),
    CITY_HERITAGE("ناوەندی هەڵەبجە و مۆنۆمێنت", Color(0xFF1B4332)),
    OLD_QUARTERS("گەڕەکە دێرینەکان", Color(0xFF9A3412)),
    ORCHARDS_VILLAGES("باخەکانی هەنار و گوندەکان", Color(0xFFB91C1C)),
    SIRWAN_PLAIN("سیروان و دەشتی شارەزوور", Color(0xFF0F766E))
}

enum class AdminCategory(val labelKu: String) {
    WATERFALL_SPRING("تاڤگە و کانی"),
    MOUNTAIN_RESORT("چیا و سەیرانگا"),
    HERITAGE_MONUMENT("مۆنۆمێنت و کەلەپوور"),
    ORCHARD_NATURE("باخ و سروشت"),
    HISTORIC_QUARTER("گەڕەک و بازاڕی کۆن"),
    MOSQUE_CULTURE("مزگەوت و خانەقا")
}

enum class AdminBannerOption(
    val key: String,
    val labelKu: String,
    @DrawableRes val drawableRes: Int
) {
    HAWRAMAN("img_hawraman_ahmadawa", "سروشت و هەورامان", R.drawable.img_hawraman_ahmadawa),
    MONUMENT("img_halabja_monument", "مۆنۆمێنت و چیا", R.drawable.img_halabja_monument),
    BAZAAR("img_halabja_bazaar", "بازاڕ و کەلەپوور", R.drawable.img_halabja_bazaar);

    companion object {
        fun fromKey(key: String): AdminBannerOption =
            entries.firstOrNull { it.key == key } ?: HAWRAMAN
    }
}

data class AdminPlaceItem(
    val id: String = "",
    val nameKu: String = "",
    val subtitleKu: String = "",
    val region: AdminRegion = AdminRegion.HAWRAMAN,
    val category: AdminCategory = AdminCategory.MOUNTAIN_RESORT,
    val bestSeasonKu: String = "بەهار و هاوین",
    val distanceFromCenterKu: String = "",
    val latitude: Double = 35.1785,
    val longitude: Double = 45.9868,
    val featured: Boolean = false,
    val published: Boolean = true,
    val descriptionKu: String = "",
    val guideOverviewKu: String = "",
    val highlightsKu: List<String> = emptyList(),
    val visitorTipsKu: String = "",
    val bannerKey: String = AdminBannerOption.HAWRAMAN.key,
    val customImageBase64: String? = null,
    val customImageUrl: String? = null,
    val sortOrder: Long = 100L,
    val updatedBy: String = ""
)

@Keep
@IgnoreExtraProperties
data class FirestoreAdminPlace(
    @DocumentId val id: String = "",
    val nameKu: String = "",
    val subtitleKu: String = "",
    val region: String = AdminRegion.HAWRAMAN.name,
    val category: String = AdminCategory.MOUNTAIN_RESORT.name,
    val bestSeasonKu: String = "",
    val distanceFromCenterKu: String = "",
    val latitude: Double = 35.1785,
    val longitude: Double = 45.9868,
    val featured: Boolean = false,
    val published: Boolean = true,
    val descriptionKu: String = "",
    val guideOverviewKu: String = "",
    val highlightsKu: List<String> = emptyList(),
    val visitorTipsKu: String = "",
    val bannerKey: String = AdminBannerOption.HAWRAMAN.key,
    val customImageBase64: String? = null,
    val customImageUrl: String? = null,
    val sortOrder: Long = 0L,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): AdminPlaceItem = AdminPlaceItem(
        id = id,
        nameKu = nameKu,
        subtitleKu = subtitleKu,
        region = enumValues<AdminRegion>().firstOrNull { it.name == region } ?: AdminRegion.HAWRAMAN,
        category = enumValues<AdminCategory>().firstOrNull { it.name == category } ?: AdminCategory.MOUNTAIN_RESORT,
        bestSeasonKu = bestSeasonKu,
        distanceFromCenterKu = distanceFromCenterKu,
        latitude = latitude,
        longitude = longitude,
        featured = featured,
        published = published,
        descriptionKu = descriptionKu,
        guideOverviewKu = guideOverviewKu,
        highlightsKu = highlightsKu,
        visitorTipsKu = visitorTipsKu,
        bannerKey = bannerKey,
        customImageBase64 = customImageBase64?.takeIf { it.isNotBlank() },
        customImageUrl = customImageUrl?.takeIf { it.isNotBlank() },
        sortOrder = sortOrder,
        updatedBy = updatedBy
    )
}
