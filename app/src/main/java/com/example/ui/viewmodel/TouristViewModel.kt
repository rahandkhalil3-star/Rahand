package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HalabjaTouristCatalog
import com.example.data.remote.AdminEditablePlace
import com.example.data.remote.FirestoreTouristRepository
import com.example.model.PlaceUserState
import com.example.model.TouristPlace
import com.example.model.TouristRegion
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TouristTab {
    PLACES,
    SAVED,
    GUIDE,
    ADMIN
}

data class TouristUiState(
    val activeTab: TouristTab = TouristTab.PLACES,
    val searchQuery: String = "",
    val selectedRegion: TouristRegion? = null,
    val selectedPlace: TouristPlace? = null,
    val allPlaces: List<TouristPlace> = HalabjaTouristCatalog.allPlaces,
    val userStates: Map<String, PlaceUserState> = emptyMap(),
    val adminPlaces: List<AdminEditablePlace> = emptyList(),
    val isAdminMutating: Boolean = false,
    val adminStatusMessage: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val featuredPlaces: List<TouristPlace>
        get() = allPlaces.filter { it.isFeatured }

    val filteredPlaces: List<TouristPlace>
        get() {
            val q = searchQuery.trim()
            return allPlaces.filter { place ->
                val matchesRegion = selectedRegion == null || place.region == selectedRegion
                val matchesQuery = q.isEmpty() ||
                    place.nameKu.contains(q, ignoreCase = true) ||
                    place.subtitleKu.contains(q, ignoreCase = true) ||
                    place.region.titleKu.contains(q, ignoreCase = true) ||
                    place.descriptionKu.contains(q, ignoreCase = true)
                matchesRegion && matchesQuery
            }
        }

    val favoritePlaces: List<TouristPlace>
        get() = allPlaces.filter { userStates[it.id]?.isFavorite == true }

    val visitedPlaces: List<TouristPlace>
        get() = allPlaces.filter { userStates[it.id]?.isVisited == true }
}

private sealed interface SyncResult<out T> {
    data class Success<T>(val data: T) : SyncResult<T>
    data class Error(val message: String) : SyncResult<Nothing>
}

class TouristViewModel(
    private val repository: FirestoreTouristRepository,
    private val currentUserId: String,
    private val isAdmin: Boolean = false
) : ViewModel() {

    private val _navState = MutableStateFlow(TouristUiState())
    private val _mutationError = MutableStateFlow<String?>(null)
    private val _adminMutating = MutableStateFlow(false)
    private val _adminStatus = MutableStateFlow<String?>(null)
    private var hasAutoSeededAdmin = false

    private val placesStream = repository.observePublishedPlaces()
        .map<List<TouristPlace>, SyncResult<List<TouristPlace>>> { SyncResult.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing tourist places", rootError)
            emit(SyncResult.Error(rootError.localizedMessage ?: "کێشە لە هێنانی شوێنەکان"))
        }

    private val userStatesStream = repository.observeUserStates(currentUserId)
        .map<Map<String, PlaceUserState>, SyncResult<Map<String, PlaceUserState>>> { SyncResult.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user place states", rootError)
            emit(SyncResult.Error(rootError.localizedMessage ?: "کێشە لە هێنانی دڵخوازەکان"))
        }

    private val adminPlacesStream = if (isAdmin) {
        repository.observeAllAdminPlaces()
            .onEach { list ->
                if (list.isEmpty() && !hasAutoSeededAdmin) {
                    hasAutoSeededAdmin = true
                    seedDefaultPlaces(overwriteExisting = false)
                }
            }
            .map<List<AdminEditablePlace>, SyncResult<List<AdminEditablePlace>>> { SyncResult.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing admin places", rootError)
                emit(SyncResult.Error(rootError.localizedMessage ?: "کێشە لە هێنانی لیستی ئەدمین"))
            }
    } else {
        flowOf(SyncResult.Success(emptyList()))
    }

    private val adminControls = combine(_adminMutating, _adminStatus) { busy, msg -> busy to msg }

    val uiState: StateFlow<TouristUiState> = combine(
        _navState,
        placesStream,
        userStatesStream,
        combine(_mutationError, adminPlacesStream, adminControls) { err, adminRes, controls ->
            Triple(err, adminRes, controls)
        }
    ) { nav, placesRes, statesRes, adminBundle ->
        val (mutationErr, adminRes, controls) = adminBundle
        val places = (placesRes as? SyncResult.Success)?.data ?: nav.allPlaces
        val states = (statesRes as? SyncResult.Success)?.data ?: nav.userStates
        val adminPlaces = (adminRes as? SyncResult.Success)?.data ?: nav.adminPlaces
        val updatedSelected = nav.selectedPlace?.let { selected ->
            if (placesRes is SyncResult.Success) {
                places.firstOrNull { it.id == selected.id }
            } else {
                selected
            }
        }
        val errMsg = mutationErr
            ?: (placesRes as? SyncResult.Error)?.message
            ?: (statesRes as? SyncResult.Error)?.message
            ?: (if (isAdmin) (adminRes as? SyncResult.Error)?.message else null)
        nav.copy(
            allPlaces = places,
            userStates = states,
            adminPlaces = if (isAdmin) adminPlaces else emptyList(),
            isAdminMutating = controls.first,
            adminStatusMessage = controls.second,
            selectedPlace = updatedSelected,
            isLoading = false,
            errorMessage = errMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = TouristUiState()
    )

    fun selectTab(tab: TouristTab) {
        val safeTab = if (tab == TouristTab.ADMIN && !isAdmin) TouristTab.PLACES else tab
        _navState.update { it.copy(activeTab = safeTab, selectedPlace = null) }
    }

    fun updateSearchQuery(query: String) {
        _navState.update { it.copy(searchQuery = query) }
    }

    fun selectRegion(region: TouristRegion?) {
        _navState.update { it.copy(selectedRegion = region) }
    }

    fun openPlaceDetail(place: TouristPlace) {
        _navState.update { it.copy(selectedPlace = place) }
    }

    fun closePlaceDetail() {
        _navState.update { it.copy(selectedPlace = null) }
    }

    fun clearError() {
        _mutationError.value = null
        _adminStatus.value = null
    }

    fun toggleFavorite(placeId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(currentUserId, placeId).onFailure { err ->
                _mutationError.value = err.localizedMessage ?: "نەتوانرا دڵخواز بگۆڕدرێت"
            }
        }
    }

    fun toggleVisited(placeId: String) {
        viewModelScope.launch {
            repository.toggleVisited(currentUserId, placeId).onFailure { err ->
                _mutationError.value = err.localizedMessage ?: "نەتوانرا تۆمار بکرێت"
            }
        }
    }

    fun savePersonalNote(placeId: String, note: String) {
        viewModelScope.launch {
            repository.savePersonalNote(currentUserId, placeId, note).onFailure { err ->
                _mutationError.value = err.localizedMessage ?: "نەتوانرا یادداشت پاشەکەوت بکرێت"
            }
        }
    }

    fun seedDefaultPlaces(overwriteExisting: Boolean = false) {
        if (!isAdmin) return
        viewModelScope.launch {
            _adminMutating.value = true
            clearError()
            repository.seedDefaultPlaces(overwriteExisting).fold(
                onSuccess = { count ->
                    _adminStatus.value = if (count > 0) {
                        "$count شوێنی بنەڕەتی نێردرا بۆ فایەربەیس"
                    } else {
                        "هەموو ٢٤ شوێنەکە پێشتر لە فایەربەیسدا هەن"
                    }
                },
                onFailure = { err ->
                    _mutationError.value = err.localizedMessage ?: "ناردنی شوێنەکان سەرکەوتوو نەبوو"
                }
            )
            _adminMutating.value = false
        }
    }

    fun saveAdminPlace(place: AdminEditablePlace, onSaved: () -> Unit) {
        if (!isAdmin) return
        viewModelScope.launch {
            _adminMutating.value = true
            clearError()
            repository.saveAdminPlace(place).fold(
                onSuccess = {
                    _adminStatus.value = "«${place.nameKu}» پاشەکەوت کرا و لە ئەندرۆید و ئایفۆندا نوێ بووەوە"
                    onSaved()
                },
                onFailure = { err ->
                    _mutationError.value = err.localizedMessage ?: "پاشەکەوتکردن سەرکەوتوو نەبوو"
                }
            )
            _adminMutating.value = false
        }
    }

    fun toggleAdminPublished(place: AdminEditablePlace) {
        if (!isAdmin) return
        viewModelScope.launch {
            _adminMutating.value = true
            clearError()
            val next = !place.published
            repository.togglePlacePublished(place.id, next).fold(
                onSuccess = {
                    _adminStatus.value = if (next) "«${place.nameKu}» بڵاوکرایەوە" else "«${place.nameKu}» شاردرایەوە"
                },
                onFailure = { err ->
                    _mutationError.value = err.localizedMessage ?: "گۆڕینی دۆخ سەرکەوتوو نەبوو"
                }
            )
            _adminMutating.value = false
        }
    }

    fun toggleAdminFeatured(place: AdminEditablePlace) {
        if (!isAdmin) return
        viewModelScope.launch {
            _adminMutating.value = true
            clearError()
            val next = !place.featured
            repository.togglePlaceFeatured(place.id, next).fold(
                onSuccess = {
                    _adminStatus.value = if (next) "«${place.nameKu}» هەڵبژێردرا" else "«${place.nameKu}» لە هەڵبژێردراو لابرا"
                },
                onFailure = { err ->
                    _mutationError.value = err.localizedMessage ?: "نوێکردنەوە سەرکەوتوو نەبوو"
                }
            )
            _adminMutating.value = false
        }
    }

    fun deleteAdminPlace(place: AdminEditablePlace, onDeleted: () -> Unit) {
        if (!isAdmin) return
        viewModelScope.launch {
            _adminMutating.value = true
            clearError()
            repository.deleteAdminPlace(place.id).fold(
                onSuccess = {
                    _adminStatus.value = "«${place.nameKu}» سڕایەوە"
                    onDeleted()
                },
                onFailure = { err ->
                    _mutationError.value = err.localizedMessage ?: "سڕینەوە سەرکەوتوو نەبوو"
                }
            )
            _adminMutating.value = false
        }
    }

    private companion object {
        const val TAG = "TouristVM"
    }
}
