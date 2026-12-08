package com.example.data.remote

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.example.model.EditableRegion
import com.example.model.PlaceUserState
import com.example.model.StaffRole
import com.example.model.TouristCategory
import com.example.model.TouristPlace
import com.example.model.TouristRegion
import com.example.model.UserAccountRecord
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
    val customImageBase64: String? = null,
    val customImageUrl: String? = null,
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
            bannerRes = resolveBannerDrawable(bannerKey),
            customImageBase64 = customImageBase64?.takeIf { it.isNotBlank() },
            customImageUrl = customImageUrl?.takeIf { it.isNotBlank() }
        )
    }

    fun toEditableAdminPlace(): AdminEditablePlace {
        val resolvedRegion = enumValues<TouristRegion>().firstOrNull { it.name == region }
            ?: TouristRegion.HAWRAMAN
        val resolvedCategory = enumValues<TouristCategory>().firstOrNull { it.name == category }
            ?: TouristCategory.MOUNTAIN_RESORT
        return AdminEditablePlace(
            id = id,
            nameKu = nameKu,
            subtitleKu = subtitleKu,
            region = resolvedRegion,
            category = resolvedCategory,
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
            sortOrder = sortOrder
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

data class AdminEditablePlace(
    val id: String = "",
    val nameKu: String = "",
    val subtitleKu: String = "",
    val region: TouristRegion = TouristRegion.HAWRAMAN,
    val category: TouristCategory = TouristCategory.MOUNTAIN_RESORT,
    val bestSeasonKu: String = "بەهار و هاوین",
    val distanceFromCenterKu: String = "١٠ کم",
    val latitude: Double = 35.1785,
    val longitude: Double = 45.9868,
    val featured: Boolean = false,
    val published: Boolean = true,
    val descriptionKu: String = "",
    val guideOverviewKu: String = "",
    val highlightsKu: List<String> = emptyList(),
    val visitorTipsKu: String = "",
    val bannerKey: String = "img_hawraman_ahmadawa",
    val customImageBase64: String? = null,
    val customImageUrl: String? = null,
    val sortOrder: Long = 100L
)

@Keep
@IgnoreExtraProperties
data class FirestoreTouristRegion(
    @DocumentId val id: String = "",
    val titleKu: String = "",
    val published: Boolean = true,
    val sortOrder: Long = 0L,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(fallbackRegion: TouristRegion): EditableRegion = EditableRegion(
        region = fallbackRegion,
        titleKu = titleKu.ifBlank { fallbackRegion.titleKu },
        published = published,
        sortOrder = sortOrder.toInt().coerceIn(0, 1000)
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreUserAccount(
    @DocumentId val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val provider: String = "google",
    val role: String = "MEMBER",
    val lastLoginAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): UserAccountRecord = UserAccountRecord(
        uid = uid,
        email = email,
        displayName = displayName,
        provider = provider,
        role = StaffRole.fromFirestore(role),
        lastLoginMillis = lastLoginAt?.toDate()?.time ?: 0L
    )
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
