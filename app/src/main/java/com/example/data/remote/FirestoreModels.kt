package com.example.data.remote

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.example.model.PlaceUserState
import com.example.model.TouristCategory
import com.example.model.TouristPlace
import com.example.model.TouristRegion
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreTouristPlace(
    @DocumentId val id: String = "",
    val nameKu: String = "",
    val subtitleKu: String = "",
    val region: String = TouristRegion.HAWRAMAN.name,
    val category: String = TouristCategory.MOUNTAIN_RESORT.name,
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
    val bannerKey: String = "img_hawraman_ahmadawa",
    val sortOrder: Long = 0L,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): TouristPlace {
        val resolvedRegion = enumValues<TouristRegion>().firstOrNull { it.name == region }
            ?: TouristRegion.HAWRAMAN
        val resolvedCategory = enumValues<TouristCategory>().firstOrNull { it.name == category }
            ?: TouristCategory.MOUNTAIN_RESORT
        return TouristPlace(
            id = id,
            nameKu = nameKu,
            subtitleKu = subtitleKu,
            region = resolvedRegion,
            category = resolvedCategory,
            bestSeasonKu = bestSeasonKu,
            distanceFromCenterKu = distanceFromCenterKu,
            latitude = latitude,
            longitude = longitude,
            isFeatured = featured,
            descriptionKu = descriptionKu,
            guideOverviewKu = guideOverviewKu,
            highlightsKu = highlightsKu,
            visitorTipsKu = visitorTipsKu,
            bannerRes = resolveBannerDrawable(bannerKey)
        )
    }

    companion object {
        @DrawableRes
        fun resolveBannerDrawable(key: String): Int = when (key) {
            "img_halabja_monument" -> R.drawable.img_halabja_monument
            "img_halabja_bazaar" -> R.drawable.img_halabja_bazaar
            else -> R.drawable.img_hawraman_ahmadawa
        }

        fun bannerKeyFromRes(@DrawableRes resId: Int): String = when (resId) {
            R.drawable.img_halabja_monument -> "img_halabja_monument"
            R.drawable.img_halabja_bazaar -> "img_halabja_bazaar"
            else -> "img_hawraman_ahmadawa"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FirestorePlaceUserState(
    @DocumentId val id: String = "",
    val favorite: Boolean = false,
    val visited: Boolean = false,
    val personalNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): PlaceUserState = PlaceUserState(
        placeId = id,
        isFavorite = favorite,
        isVisited = visited,
        personalNote = personalNote
    )
}
