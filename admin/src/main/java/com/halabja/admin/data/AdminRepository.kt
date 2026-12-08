package com.halabja.admin.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.halabja.admin.model.AdminBannerOption
import com.halabja.admin.model.AdminPlaceItem
import com.halabja.admin.model.FirestoreAdminPlace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "rahand.plus1@gmail.com"
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_-]{1,128}$")
    }

    private fun requireAdminUid(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("پێویستە بە هەژماری گووگڵ بچیتە ژوورەوە.")
        return user.uid
    }

    suspend fun verifyIsAdmin(user: FirebaseUser): Boolean {
        if (user.email == BOOTSTRAPPED_ADMIN_EMAIL && user.isEmailVerified) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeAllPlaces(): Flow<List<AdminPlaceItem>> = flow {
        requireAdminUid()
        val path = "tourist_places"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { doc ->
                            doc.toObject(
                                FirestoreAdminPlace::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }
                        .sortedBy { it.sortOrder }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser != null) {
                        handleAdminFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun seedDefaultPlaces(overwriteExisting: Boolean = false): Result<Int> {
        var currentPath = "tourist_places"
        return try {
            val uid = requireAdminUid()
            var count = 0
            for (place in HalabjaDefaultPlacesSeed.defaultPlaces) {
                val docRef = db.collection("tourist_places").document(place.id)
                currentPath = docRef.path
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    docRef.set(buildCreatePayload(place, uid)).await()
                    count++
                } else if (overwriteExisting) {
                    docRef.update(buildUpdatePayload(place, uid)).await()
                    count++
                }
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleAdminFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun savePlace(place: AdminPlaceItem): Result<Unit> {
        val cleanId = place.id.trim()
        var docPath = "tourist_places/$cleanId"
        return try {
            val uid = requireAdminUid()
            require(VALID_ID_REGEX.matches(cleanId)) {
                "ناسنامە (ID) دەبێت تەنها پیتی ئینگلیزی، ژمارە، (-) یان (_) بێت."
            }
            validatePlaceFields(place)

            val docRef = db.collection("tourist_places").document(cleanId)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(buildCreatePayload(place.copy(id = cleanId), uid)).await()
            } else {
                docRef.update(buildUpdatePayload(place.copy(id = cleanId), uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleAdminFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePublished(placeId: String, published: Boolean): Result<Unit> {
        val docPath = "tourist_places/$placeId"
        return try {
            val uid = requireAdminUid()
            db.collection("tourist_places").document(placeId)
                .update(
                    mapOf(
                        "published" to published,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleAdminFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFeatured(placeId: String, featured: Boolean): Result<Unit> {
        val docPath = "tourist_places/$placeId"
        return try {
            val uid = requireAdminUid()
            db.collection("tourist_places").document(placeId)
                .update(
                    mapOf(
                        "featured" to featured,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleAdminFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePlace(placeId: String): Result<Unit> {
        val docPath = "tourist_places/$placeId"
        return try {
            requireAdminUid()
            require(VALID_ID_REGEX.matches(placeId)) { "Invalid place ID" }
            db.collection("tourist_places").document(placeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleAdminFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun validatePlaceFields(place: AdminPlaceItem) {
        require(place.nameKu.trim().length in 1..120) { "ناوی شوێن دەبێت ١ تا ١٢٠ پیت بێت." }
        require(place.subtitleKu.trim().length in 1..200) { "ژێرناونیشان دەبێت ١ تا ٢٠٠ پیت بێت." }
        require(place.bestSeasonKu.trim().length in 1..100) { "باشترین وەرز بنووسە." }
        require(place.distanceFromCenterKu.trim().length in 1..100) { "دووری لە سەنتەرەوە بنووسە." }
        require(place.latitude in -90.0..90.0) { "هێڵی پانی نادروستە." }
        require(place.longitude in -180.0..180.0) { "هێڵی درێژی نادروستە." }
        require(place.descriptionKu.trim().length in 1..2000) { "وەسفی شوێن دەبێت ١ تا ٢٠٠٠ پیت بێت." }
        require(place.guideOverviewKu.trim().length in 1..1000) { "کورتەی ڕێبەر دەبێت ١ تا ١٠٠٠ پیت بێت." }
        require(place.visitorTipsKu.trim().length in 1..1000) { "ڕێنمایی گەشتیاران دەبێت ١ تا ١٠٠٠ پیت بێت." }
        require(place.sortOrder in 0L..10000L) { "ڕیزبەندی دەبێت لە نێوان ٠ بۆ ١٠٠٠٠ بێت." }
    }

    private fun buildCreatePayload(place: AdminPlaceItem, uid: String): Map<String, Any> =
        buildMutableFieldsMap(place, uid) + mapOf(
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun buildUpdatePayload(place: AdminPlaceItem, uid: String): Map<String, Any> =
        buildMutableFieldsMap(place, uid)

    private fun buildMutableFieldsMap(place: AdminPlaceItem, uid: String): Map<String, Any> {
        val cleanHighlights = place.highlightsKu
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(10)
        return mapOf(
            "nameKu" to place.nameKu.trim().take(120),
            "subtitleKu" to place.subtitleKu.trim().take(200),
            "region" to place.region.name,
            "category" to place.category.name,
            "bestSeasonKu" to place.bestSeasonKu.trim().take(100),
            "distanceFromCenterKu" to place.distanceFromCenterKu.trim().take(100),
            "latitude" to place.latitude,
            "longitude" to place.longitude,
            "featured" to place.featured,
            "published" to place.published,
            "descriptionKu" to place.descriptionKu.trim().take(2000),
            "guideOverviewKu" to place.guideOverviewKu.trim().take(1000),
            "highlightsKu" to cleanHighlights,
            "visitorTipsKu" to place.visitorTipsKu.trim().take(1000),
            "bannerKey" to AdminBannerOption.fromKey(place.bannerKey).key,
            "sortOrder" to place.sortOrder.coerceIn(0L, 10000L),
            "updatedBy" to uid,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}
