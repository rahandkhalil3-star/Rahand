package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HalabjaTouristCatalog
import com.example.data.local.TouristRepository
import com.example.model.PlaceUserState
import com.example.model.TouristPlace
import com.example.model.TouristRegion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    val userStates: Map<String, PlaceUserState> = emptyMap()
) {
    val allPlaces: List<TouristPlace>
        get() = HalabjaTouristCatalog.allPlaces

    val featuredPlaces: List<TouristPlace>
        get() = HalabjaTouristCatalog.featuredPlaces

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

class TouristViewModel(
    private val repository: TouristRepository
) : ViewModel() {

    private val _navState = MutableStateFlow(TouristUiState())

    val uiState: StateFlow<TouristUiState> = combine(
        _navState,
        repository.observeUserStates()
    ) { nav, states ->
        nav.copy(userStates = states)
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

    fun toggleFavorite(placeId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(placeId)
        }
    }

    fun toggleVisited(placeId: String) {
        viewModelScope.launch {
            repository.toggleVisited(placeId)
        }
    }

    fun savePersonalNote(placeId: String, note: String) {
        viewModelScope.launch {
            repository.savePersonalNote(placeId, note)
        }
    }
}
