package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.remote.FirestoreTouristRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.screens.HalabjaGuideInfoScreen
import com.example.ui.screens.InAppAdminTabScreen
import com.example.ui.screens.SavedPlacesScreen
import com.example.ui.screens.TouristDetailScreen
import com.example.ui.screens.TouristExploreScreen
import com.example.ui.theme.HalabjaQuestTheme
import com.example.ui.viewmodel.TouristTab
import com.example.ui.viewmodel.TouristViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(
                this,
                FirebaseOptions.Builder()
                    .setProjectId(getString(R.string.fallback_firebase_project_id))
                    .setApplicationId(getString(R.string.fallback_firebase_app_id))
                    .setApiKey(getString(R.string.fallback_firebase_api_key))
                    .setStorageBucket(getString(R.string.fallback_firebase_storage_bucket))
                    .build()
            )
        }
        enableEdgeToEdge()
        setContent {
            HalabjaQuestTheme {
                HalabjaAppRoot()
            }
        }
    }
}

@Composable
fun HalabjaAppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = {})
        } else {
            val isAdmin = FirestoreTouristRepository.isAuthorizedAdmin(user)
            key(user.uid, isAdmin) {
                val viewModel: TouristViewModel = viewModel(
                    key = "${user.uid}_$isAdmin",
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val databaseId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(databaseId)
                            TouristViewModel(
                                repository = FirestoreTouristRepository(db),
                                currentUserId = user.uid,
                                isAdmin = isAdmin,
                                currentUser = user
                            )
                        }
                    }
                )
                HalabjaTouristApp(
                    viewModel = viewModel,
                    userEmail = user.email,
                    onSignOut = {
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                )
            }
        }
    }
}

@Composable
fun HalabjaTouristApp(
    viewModel: TouristViewModel,
    userEmail: String?,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val selectedPlace = uiState.selectedPlace
    if (selectedPlace != null) {
        TouristDetailScreen(
            place = selectedPlace,
            regionTitle = uiState.regionTitle(selectedPlace.region),
            userState = uiState.userStates[selectedPlace.id],
            onBack = viewModel::closePlaceDetail,
            onToggleFavorite = { viewModel.toggleFavorite(selectedPlace.id) },
            onToggleVisited = { viewModel.toggleVisited(selectedPlace.id) },
            onSaveNote = { note -> viewModel.savePersonalNote(selectedPlace.id, note) }
        )
        return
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
                if (uiState.isStaff) {
                    val tabTitle = if (uiState.isAdmin) "ئەدمین" else "بەڕێوەبردن"
                    NavigationBarItem(
                        selected = uiState.activeTab == TouristTab.ADMIN,
                        onClick = { viewModel.selectTab(TouristTab.ADMIN) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeTab == TouristTab.ADMIN) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                contentDescription = tabTitle
                            )
                        },
                        label = { Text(tabTitle) },
                        modifier = Modifier.testTag("nav_admin_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                when (uiState.activeTab) {
                    TouristTab.PLACES -> TouristExploreScreen(
                        allPlacesCount = uiState.allPlaces.size,
                        featuredPlaces = uiState.featuredPlaces,
                        filteredPlaces = uiState.filteredPlaces,
                        regions = uiState.publishedRegions,
                        regionTitleLookup = uiState::regionTitle,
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
                        totalPlaces = uiState.allPlaces.size,
                        userEmail = userEmail,
                        onSignOut = onSignOut
                    )
                    TouristTab.ADMIN -> if (uiState.isStaff) {
                        InAppAdminTabScreen(
                            staffEmail = userEmail ?: FirestoreTouristRepository.ADMIN_EMAIL,
                            isAdmin = uiState.isAdmin,
                            places = uiState.adminPlaces,
                            regions = uiState.staffRegions,
                            userAccounts = uiState.userAccounts,
                            isMutating = uiState.isAdminMutating,
                            statusMessage = uiState.adminStatusMessage,
                            onDismissStatus = viewModel::clearError,
                            onSeedDefaults = { viewModel.seedDefaultPlaces(overwriteExisting = false) },
                            onSavePlace = viewModel::saveAdminPlace,
                            onTogglePublished = viewModel::toggleAdminPublished,
                            onToggleFeatured = viewModel::toggleAdminFeatured,
                            onDeletePlace = viewModel::deleteAdminPlace,
                            onSaveRegion = viewModel::saveRegion,
                            onSetUserHelperRole = viewModel::setUserHelperRole
                        )
                    }
                }
            }
        }
    }
}
