package com.halabja.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.halabja.admin.data.AdminRepository
import com.halabja.admin.model.AdminPlaceItem
import com.halabja.admin.ui.auth.AdminAuthScreen
import com.halabja.admin.ui.auth.adminAuthStateFlow
import com.halabja.admin.ui.auth.adminSignOut
import com.halabja.admin.ui.screens.AdminDashboardScreen
import com.halabja.admin.ui.screens.AdminPlaceEditorScreen
import com.halabja.admin.ui.theme.HalabjaAdminTheme
import com.halabja.admin.ui.viewmodel.AdminViewModel

class AdminMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val databaseId = getString(R.string.firestore_database_id)
        val repository = AdminRepository(
            db = Firebase.firestore(databaseId),
            auth = Firebase.auth
        )

        setContent {
            HalabjaAdminTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AdminRoot(repository = repository)
                }
            }
        }
    }
}

private enum class AdminVerificationState {
    CHECKING,
    AUTHORIZED,
    UNAUTHORIZED
}

@Composable
private fun AdminRoot(repository: AdminRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by remember { Firebase.auth.adminAuthStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        AdminAuthScreen(onAuthSuccess = {})
        return
    }

    var verificationState by remember(user.uid) { mutableStateOf(AdminVerificationState.CHECKING) }

    LaunchedEffect(user.uid) {
        verificationState = AdminVerificationState.CHECKING
        val isAllowed = repository.verifyIsAdmin(user)
        verificationState = if (isAllowed) {
            AdminVerificationState.AUTHORIZED
        } else {
            AdminVerificationState.UNAUTHORIZED
        }
    }

    when (verificationState) {
        AdminVerificationState.CHECKING -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("پشکنینی مۆڵەتی ئەدمین...")
                }
            }
        }

        AdminVerificationState.UNAUTHORIZED -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "دەسەڵاتی ئەدمین نییە",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ئەم هەژمارە (${user.email ?: "نەناسراو"}) مۆڵەتی ئەدمینی ڕێبەری هەڵەبجەی نییە. تکایە بە هەژماری ${AdminRepository.BOOTSTRAPPED_ADMIN_EMAIL} بچۆ ژوورەوە.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { adminSignOut(credentialManager, scope) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("چوونەدەرەوە و گۆڕینی هەژمار")
                            }
                        }
                    }
                }
            }
        }

        AdminVerificationState.AUTHORIZED -> {
            key(user.uid) {
                val viewModel: AdminViewModel = viewModel(
                    key = user.uid,
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return AdminViewModel(repository) as T
                        }
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                var editingPlace by remember { mutableStateOf<AdminPlaceItem?>(null) }
                var isEditorOpen by remember { mutableStateOf(false) }

                if (isEditorOpen) {
                    AdminPlaceEditorScreen(
                        initialPlace = editingPlace,
                        isMutating = uiState.isMutating,
                        errorMessage = uiState.errorMessage,
                        onSave = { updated ->
                            viewModel.savePlace(updated) {
                                isEditorOpen = false
                                editingPlace = null
                            }
                        },
                        onDelete = { target ->
                            viewModel.deletePlace(target) {
                                isEditorOpen = false
                                editingPlace = null
                            }
                        },
                        onBack = {
                            isEditorOpen = false
                            editingPlace = null
                        }
                    )
                } else {
                    AdminDashboardScreen(
                        uiState = uiState,
                        adminEmail = user.email ?: AdminRepository.BOOTSTRAPPED_ADMIN_EMAIL,
                        onSearchChange = viewModel::updateSearchQuery,
                        onSelectRegion = viewModel::selectRegion,
                        onSeedDefaults = { viewModel.seedDefaultPlaces(overwriteExisting = false) },
                        onAddNewPlace = {
                            viewModel.clearBannerMessages()
                            editingPlace = null
                            isEditorOpen = true
                        },
                        onEditPlace = { place ->
                            viewModel.clearBannerMessages()
                            editingPlace = place
                            isEditorOpen = true
                        },
                        onTogglePublished = viewModel::togglePublished,
                        onToggleFeatured = viewModel::toggleFeatured,
                        onDismissMessages = viewModel::clearBannerMessages,
                        onSignOut = { adminSignOut(credentialManager, scope) }
                    )
                }
            }
        }
    }
}
