package com.example.data.remote

import com.example.data.HalabjaTouristCatalog
import com.example.model.PlaceUserState
import com.example.model.TouristPlace
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreTouristRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observePublishedPlaces(): Flow<List<TouristPlace>> = flow {
        requireUserId()
        val path = "tourist_places"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    val remotePlaces = snapshot.documents
                        .mapNotNull { doc ->
                            doc.toObject(
                                FirestoreTouristPlace::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }
                        .sortedBy { it.sortOrder }
                        .map { it.toDomain() }

                    // Show local defaults only if Admin hasn't populated Firestore yet
                    remotePlaces.ifEmpty { HalabjaTouristCatalog.allPlaces }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserStates(userId: String): Flow<Map<String, PlaceUserState>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/place_states"
        emitAll(
            db.collection("users").document(uid).collection("place_states")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { doc ->
                            doc.toObject(
                                FirestorePlaceUserState::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }
                        .associate { it.id to it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(userId: String, placeId: String): Result<Unit> =
        mutateUserState(userId, placeId) { existing ->
            val currentFav = existing?.favorite ?: false
            if (existing == null) {
                CreateOrUpdate.Create(
                    mapOf(
                        "favorite" to true,
                        "visited" to false,
                        "personalNote" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                CreateOrUpdate.Update(
                    mapOf(
                        "favorite" to !currentFav,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

    suspend fun toggleVisited(userId: String, placeId: String): Result<Unit> =
        mutateUserState(userId, placeId) { existing ->
            val currentVisited = existing?.visited ?: false
            if (existing == null) {
                CreateOrUpdate.Create(
                    mapOf(
                        "favorite" to false,
                        "visited" to true,
                        "personalNote" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                CreateOrUpdate.Update(
                    mapOf(
                        "visited" to !currentVisited,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

    suspend fun savePersonalNote(userId: String, placeId: String, note: String): Result<Unit> {
        val trimmed = note.take(1000)
        return mutateUserState(userId, placeId) { existing ->
            if (existing == null) {
                CreateOrUpdate.Create(
                    mapOf(
                        "favorite" to false,
                        "visited" to false,
                        "personalNote" to trimmed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                CreateOrUpdate.Update(
                    mapOf(
                        "personalNote" to trimmed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }
    }

    private sealed interface CreateOrUpdate {
        data class Create(val data: Map<String, Any>) : CreateOrUpdate
        data class Update(val data: Map<String, Any>) : CreateOrUpdate
    }

    private suspend fun mutateUserState(
        userId: String,
        placeId: String,
        buildMutation: (FirestorePlaceUserState?) -> CreateOrUpdate
    ): Result<Unit> {
        var docPath = "users/$userId/place_states/$placeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(placeId.isNotBlank()) { "Place ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("place_states").document(placeId)
            docPath = docRef.path

            val snap = docRef.get().await()
            val existing = if (snap.exists()) {
                snap.toObject(
                    FirestorePlaceUserState::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else {
                null
            }

            when (val mutation = buildMutation(existing)) {
                is CreateOrUpdate.Create -> docRef.set(mutation.data).await()
                is CreateOrUpdate.Update -> docRef.update(mutation.data).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
