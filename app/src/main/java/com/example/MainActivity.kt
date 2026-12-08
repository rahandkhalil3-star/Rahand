package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.TouristDatabase
import com.example.data.local.TouristRepository
import com.example.ui.screens.HalabjaGuideInfoScreen
import com.example.ui.screens.SavedPlacesScreen
import com.example.ui.screens.TouristDetailScreen
import com.example.ui.screens.TouristExploreScreen
import com.example.ui.theme.HalabjaQuestTheme
import com.example.ui.viewmodel.TouristTab
import com.example.ui.viewmodel.TouristViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HalabjaQuestTheme {
                val viewModel: TouristViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val db = TouristDatabase.getInstance(app)
                            TouristViewModel(TouristRepository(db.touristDao()))
                        }
                    }
                )
                HalabjaTouristApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HalabjaTouristApp(viewModel: TouristViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val selectedPlace = uiState.selectedPlace
        if (selectedPlace != null) {
            TouristDetailScreen(
                place = selectedPlace,
                userState = uiState.userStates[selectedPlace.id],
                onBack = viewModel::closePlaceDetail,
                onToggleFavorite = { viewModel.toggleFavorite(selectedPlace.id) },
                onToggleVisited = { viewModel.toggleVisited(selectedPlace.id) },
                onSaveNote = { note -> viewModel.savePersonalNote(selectedPlace.id, note) }
            )
            return@CompositionLocalProvider
        }

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = uiState.activeTab == TouristTab.PLACES,
                        onClick = { viewModel.selectTab(TouristTab.PLACES) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeTab == TouristTab.PLACES) Icons.Filled.Explore else Icons.Outlined.Explore,
                                contentDescription = "شوێنەکان"
                            )
                        },
                        label = { Text("شوێنەکان") },
                        modifier = Modifier.testTag("nav_places_tab")
                    )
                    NavigationBarItem(
                        selected = uiState.activeTab == TouristTab.SAVED,
                        onClick = { viewModel.selectTab(TouristTab.SAVED) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeTab == TouristTab.SAVED) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "دڵخوازەکان"
                            )
                        },
                        label = { Text("دڵخوازەکان") },
                        modifier = Modifier.testTag("nav_saved_tab")
                    )
                    NavigationBarItem(
                        selected = uiState.activeTab == TouristTab.GUIDE,
                        onClick = { viewModel.selectTab(TouristTab.GUIDE) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeTab == TouristTab.GUIDE) Icons.Filled.Info else Icons.Outlined.Info,
                                contentDescription = "ڕێبەری هەڵەبجە"
                            )
                        },
                        label = { Text("ڕێبەری هەڵەبجە") },
                        modifier = Modifier.testTag("nav_guide_tab")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (uiState.activeTab) {
                    TouristTab.PLACES -> TouristExploreScreen(
                        allPlacesCount = uiState.allPlaces.size,
                        featuredPlaces = uiState.featuredPlaces,
                        filteredPlaces = uiState.filteredPlaces,
                        searchQuery = uiState.searchQuery,
                        selectedRegion = uiState.selectedRegion,
                        userStates = uiState.userStates,
                        onSearchChange = viewModel::updateSearchQuery,
                        onRegionSelect = viewModel::selectRegion,
                        onPlaceClick = viewModel::openPlaceDetail,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onOpenGuide = { viewModel.selectTab(TouristTab.GUIDE) }
                    )
                    TouristTab.SAVED -> SavedPlacesScreen(
                        favoritePlaces = uiState.favoritePlaces,
                        visitedPlaces = uiState.visitedPlaces,
                        userStates = uiState.userStates,
                        onPlaceClick = viewModel::openPlaceDetail,
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                    TouristTab.GUIDE -> HalabjaGuideInfoScreen(
                        totalPlaces = uiState.allPlaces.size
                    )
                }
            }
        }
    }
}
