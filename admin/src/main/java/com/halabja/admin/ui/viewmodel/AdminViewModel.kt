package com.halabja.admin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.halabja.admin.data.AdminRepository
import com.halabja.admin.model.AdminPlaceItem
import com.halabja.admin.model.AdminRegion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AdminFeedState {
    data object Loading : AdminFeedState
    data class Success(val places: List<AdminPlaceItem>) : AdminFeedState
    data class Error(val message: String) : AdminFeedState
}

data class AdminDashboardUiState(
    val places: List<AdminPlaceItem> = emptyList(),
    val filteredPlaces: List<AdminPlaceItem> = emptyList(),
    val searchQuery: String = "",
    val selectedRegion: AdminRegion? = null,
    val isLoading: Boolean = true,
    val isMutating: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class AdminViewModel(
    private val repository: AdminRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedRegion = MutableStateFlow<AdminRegion?>(null)
    private val isMutating = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val actionError = MutableStateFlow<String?>(null)
    private var hasAutoSeeded = false

    private val livePlaces: StateFlow<AdminFeedState> = repository.observeAllPlaces()
        .onEach { list ->
            actionError.value = null
            if (list.isEmpty() && !hasAutoSeeded) {
                hasAutoSeeded = true
                seedDefaultPlaces(overwriteExisting = false)
            }
        }
        .let { flow ->
            kotlinx.coroutines.flow.flow<AdminFeedState> {
                try {
                    flow.collect { list -> emit(AdminFeedState.Success(list)) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    emit(
                        AdminFeedState.Error(
                            e.localizedMessage ?: "هێنانی داتاکان لە فایەربەیس سەرکەوتوو نەبوو"
                        )
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AdminFeedState.Loading
        )

    private val filterControls = combine(
        searchQuery,
        selectedRegion,
        isMutating,
        statusMessage,
        actionError
    ) { q, reg, busy, msg, err ->
        FilterControls(q, reg, busy, msg, err)
    }

    val uiState: StateFlow<AdminDashboardUiState> = combine(
        livePlaces,
        filterControls
    ) { feed, controls ->
        val places = (feed as? AdminFeedState.Success)?.places.orEmpty()
        val feedError = (feed as? AdminFeedState.Error)?.message
        val q = controls.searchQuery.trim()
        val filtered = places.filter { place ->
            val matchesRegion = controls.selectedRegion == null || place.region == controls.selectedRegion
            val matchesSearch = q.isEmpty() ||
                place.nameKu.contains(q, ignoreCase = true) ||
                place.subtitleKu.contains(q, ignoreCase = true) ||
                place.id.contains(q, ignoreCase = true)
            matchesRegion && matchesSearch
        }
        AdminDashboardUiState(
            places = places,
            filteredPlaces = filtered,
            searchQuery = controls.searchQuery,
            selectedRegion = controls.selectedRegion,
            isLoading = feed is AdminFeedState.Loading,
            isMutating = controls.isMutating,
            statusMessage = controls.statusMessage,
            errorMessage = controls.actionError ?: feedError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminDashboardUiState()
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectRegion(region: AdminRegion?) {
        selectedRegion.value = region
    }

    fun clearBannerMessages() {
        statusMessage.value = null
        actionError.value = null
    }

    fun seedDefaultPlaces(overwriteExisting: Boolean = false) {
        viewModelScope.launch {
            isMutating.value = true
            clearBannerMessages()
            repository.seedDefaultPlaces(overwriteExisting).fold(
                onSuccess = { count ->
                    statusMessage.value = if (count > 0) {
                        "$count شوێنی بنەڕەتی بە سەرکەوتوویی نێردرا بۆ ئەپە سەرەکییەکە"
                    } else {
                        "هەموو ٢٤ شوێنە بنەڕەتییەکە پێشتر لە فایەربەیسدا هەن"
                    }
                },
                onFailure = { e ->
                    actionError.value = e.localizedMessage ?: "ناردنی شوێنە بنەڕەتییەکان سەرکەوتوو نەبوو"
                }
            )
            isMutating.value = false
        }
    }

    fun savePlace(place: AdminPlaceItem, onSaved: () -> Unit) {
        viewModelScope.launch {
            isMutating.value = true
            clearBannerMessages()
            repository.savePlace(place).fold(
                onSuccess = {
                    statusMessage.value = "«${place.nameKu}» پاشەکەوت کرا و ڕاستەوخۆ لە ڕێبەری هەڵەبجەدا نوێ بووەوە"
                    onSaved()
                },
                onFailure = { e ->
                    actionError.value = e.localizedMessage ?: "پاشەکەوتکردن سەرکەوتوو نەبوو"
                }
            )
            isMutating.value = false
        }
    }

    fun togglePublished(place: AdminPlaceItem) {
        viewModelScope.launch {
            isMutating.value = true
            clearBannerMessages()
            val next = !place.published
            repository.togglePublished(place.id, next).fold(
                onSuccess = {
                    statusMessage.value = if (next) {
                        "«${place.nameKu}» بڵاوکرایەوە لە ئەپی سەرەکیدا"
                    } else {
                        "«${place.nameKu}» لە ئەپی سەرەکی شاردرایەوە"
                    }
                },
                onFailure = { e ->
                    actionError.value = e.localizedMessage ?: "گۆڕینی دۆخ سەرکەوتوو نەبوو"
                }
            )
            isMutating.value = false
        }
    }

    fun toggleFeatured(place: AdminPlaceItem) {
        viewModelScope.launch {
            isMutating.value = true
            clearBannerMessages()
            val next = !place.featured
            repository.toggleFeatured(place.id, next).fold(
                onSuccess = {
                    statusMessage.value = if (next) {
                        "«${place.nameKu}» خرایە ناو شوێنە هەڵبژێردراوەکان"
                    } else {
                        "«${place.nameKu}» لە شوێنە هەڵبژێردراوەکان لابرا"
                    }
                },
                onFailure = { e ->
                    actionError.value = e.localizedMessage ?: "نوێکردنەوە سەرکەوتوو نەبوو"
                }
            )
            isMutating.value = false
        }
    }

    fun deletePlace(place: AdminPlaceItem, onDeleted: () -> Unit) {
        viewModelScope.launch {
            isMutating.value = true
            clearBannerMessages()
            repository.deletePlace(place.id).fold(
                onSuccess = {
                    statusMessage.value = "«${place.nameKu}» سڕایەوە"
                    onDeleted()
                },
                onFailure = { e ->
                    actionError.value = e.localizedMessage ?: "سڕینەوە سەرکەوتوو نەبوو"
                }
            )
            isMutating.value = false
        }
    }

    private data class FilterControls(
        val searchQuery: String,
        val selectedRegion: AdminRegion?,
        val isMutating: Boolean,
        val statusMessage: String?,
        val actionError: String?
    )
}
