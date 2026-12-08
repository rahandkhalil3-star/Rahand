package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HalabjaTouristCatalog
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TouristTab {
    PLACES,
    SAVED,
    GUIDE
}

data class TouristUiState(
    val activeTab: TouristTab = TouristTab.PLACES,
    val searchQuery: String = "",
    val selectedRegion: TouristRegion? = null,
    val selectedPlace: TouristPlace? = null,
    val allPlaces: List<TouristPlace> = HalabjaTouristCatalog.allPlaces,
    val userStates: Map<String, PlaceUserState> = emptyMap(),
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
    private val currentUserId: String
) : ViewModel() {

    private val _navState = MutableStateFlow(TouristUiState())
    private val _mutationError = MutableStateFlow<String?>(null)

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

    val uiState: StateFlow<TouristUiState> = combine(
        _navState,
        placesStream,
        userStatesStream,
        _mutationError
    ) { nav, placesRes, statesRes, mutationErr ->
        val places = (placesRes as? SyncResult.Success)?.data ?: nav.allPlaces
        val states = (statesRes as? SyncResult.Success)?.data ?: nav.userStates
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
        nav.copy(
            allPlaces = places,
            userStates = states,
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
        _navState.update { it.copy(activeTab = tab, selectedPlace = null) }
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

    private companion object {
        const val TAG = "TouristVM"
    }
}
