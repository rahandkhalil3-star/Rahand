package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.AdminEditablePlace
import com.example.data.remote.FirestoreTouristPlace
import com.example.model.EditableRegion
import com.example.model.TouristCategory
import com.example.model.TouristRegion
import com.example.model.UserAccountRecord
import com.example.ui.components.PlaceBannerImage
import com.example.ui.theme.HawramanGold
import com.example.ui.theme.PomegranateCrimson
import com.example.util.LocationAndImageUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppAdminTabScreen(
    staffEmail: String,
    isAdmin: Boolean,
    places: List<AdminEditablePlace>,
    regions: List<EditableRegion>,
    userAccounts: List<UserAccountRecord>,
    isMutating: Boolean,
    statusMessage: String?,
    onDismissStatus: () -> Unit,
    onSeedDefaults: () -> Unit,
    onSavePlace: (AdminEditablePlace, () -> Unit) -> Unit,
    onTogglePublished: (AdminEditablePlace) -> Unit,
    onToggleFeatured: (AdminEditablePlace) -> Unit,
    onDeletePlace: (AdminEditablePlace, () -> Unit) -> Unit,
    onSaveRegion: (EditableRegion, () -> Unit) -> Unit,
    onSetUserHelperRole: (UserAccountRecord, Boolean) -> Unit
) {
    var selectedSectionTab by remember(isAdmin) { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var isEditorOpen by remember { mutableStateOf(false) }
    var editingPlace by remember { mutableStateOf<AdminEditablePlace?>(null) }

    if (isEditorOpen) {
        InAppAdminEditorScreen(
            initialPlace = editingPlace,
            regions = regions,
            isMutating = isMutating,
            onSave = { updated ->
                onSavePlace(updated) {
                    isEditorOpen = false
                    editingPlace = null
                }
            },
            onDelete = { target ->
                onDeletePlace(target) {
                    isEditorOpen = false
                    editingPlace = null
                }
            },
            onBack = {
                isEditorOpen = false
                editingPlace = null
            }
        )
        return
    }

    val filtered = remember(places, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) places else places.filter {
            it.nameKu.contains(q, ignoreCase = true) ||
                it.subtitleKu.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true)
        }
    }

    val tabs = remember(isAdmin) {
        if (isAdmin) listOf("شوێنەکان", "بەشەکان", "بەکارهێنەران")
        else listOf("شوێنەکان", "بەشەکان")
    }

    Scaffold(
        floatingActionButton = {
            if (selectedSectionTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingPlace = null
                        isEditorOpen = true
                    },
                    containerColor = PomegranateCrimson,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("inapp_admin_add_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("شوێنی نوێ")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                color = PomegranateCrimson,
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isAdmin) "پانێڵی ئەدمینی ڕێبەری هەڵەبجە" else "پانێڵی هێڵپەری ڕێبەری هەڵەبجە",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${if (isAdmin) "بەڕێوەبەر" else "هێڵپەر"}: $staffEmail (${places.size} شوێن)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HawramanGold
                    )
                    if (selectedSectionTab == 0) {
                        OutlinedButton(
                            onClick = onSeedDefaults,
                            enabled = !isMutating,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White,
                                containerColor = Color.White.copy(alpha = 0.14f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("هاوردەکردنی ٢٤ شوێنە بنەڕەتییەکە")
                        }
                    }
                }
            }

            SecondaryTabRow(
                selectedTabIndex = selectedSectionTab.coerceIn(0, tabs.lastIndex),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedSectionTab == index,
                        onClick = { selectedSectionTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedSectionTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            if (isMutating) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = PomegranateCrimson
                )
            }

            if (statusMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissStatus, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "داخستن")
                        }
                    }
                }
            }

            when (selectedSectionTab) {
                0 -> {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        placeholder = { Text("گەڕان لە بەڕێوەبردنی شوێنەکان...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "سڕینەوە")
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { place ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editingPlace = place
                                        isEditorOpen = true
                                    }
                                    .testTag("inapp_admin_card_${place.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PlaceBannerImage(
                                        bannerRes = FirestoreTouristPlace.resolveBannerDrawable(place.bannerKey),
                                        customImageBase64 = place.customImageBase64,
                                        customImageUrl = place.customImageUrl,
                                        contentDescription = place.nameKu,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = place.nameKu,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = place.subtitleKu,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = if (place.published) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                            modifier = Modifier.padding(top = 4.dp)
                                        ) {
                                            Text(
                                                text = if (place.published) "بڵاوکراوە" else "شاردراوە",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (place.published) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onTogglePublished(place) }, enabled = !isMutating) {
                                        Icon(
                                            imageVector = if (place.published) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "بڵاوکردنەوە/شاردنەوە",
                                            tint = if (place.published) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                        )
                                    }
                                    IconButton(onClick = { onToggleFeatured(place) }, enabled = !isMutating) {
                                        Icon(
                                            imageVector = if (place.featured) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = "هەڵبژێردراو",
                                            tint = if (place.featured) HawramanGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingPlace = place
                                        isEditorOpen = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "دەستکاری", tint = PomegranateCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> AdminRegionsManagerList(
                    regions = regions,
                    isMutating = isMutating,
                    onSaveRegion = onSaveRegion
                )
                2 -> if (isAdmin) {
                    AdminUsersManagerList(
                        userAccounts = userAccounts,
                        isMutating = isMutating,
                        onSetUserHelperRole = onSetUserHelperRole
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun InAppAdminEditorScreen(
    initialPlace: AdminEditablePlace?,
    regions: List<EditableRegion>,
    isMutating: Boolean,
    onSave: (AdminEditablePlace) -> Unit,
    onDelete: (AdminEditablePlace) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isNew = initialPlace == null
    var idText by remember(initialPlace) {
        mutableStateOf(initialPlace?.id ?: "halabja_place_${System.currentTimeMillis() / 1000}")
    }
    var nameKu by remember(initialPlace) { mutableStateOf(initialPlace?.nameKu.orEmpty()) }
    var subtitleKu by remember(initialPlace) { mutableStateOf(initialPlace?.subtitleKu.orEmpty()) }
    var region by remember(initialPlace) { mutableStateOf(initialPlace?.region ?: TouristRegion.HAWRAMAN) }
    var category by remember(initialPlace) { mutableStateOf(initialPlace?.category ?: TouristCategory.MOUNTAIN_RESORT) }
    var bestSeasonKu by remember(initialPlace) { mutableStateOf(initialPlace?.bestSeasonKu ?: "بەهار و هاوین") }
    var distanceKu by remember(initialPlace) { mutableStateOf(initialPlace?.distanceFromCenterKu ?: "١٠ کم") }
    var latText by remember(initialPlace) { mutableStateOf((initialPlace?.latitude ?: 35.1785).toString()) }
    var lngText by remember(initialPlace) { mutableStateOf((initialPlace?.longitude ?: 45.9868).toString()) }
    var mapLinkInput by remember { mutableStateOf("") }
    var sortOrderText by remember(initialPlace) { mutableStateOf((initialPlace?.sortOrder ?: 25L).toString()) }
    var published by remember(initialPlace) { mutableStateOf(initialPlace?.published ?: true) }
    var featured by remember(initialPlace) { mutableStateOf(initialPlace?.featured ?: false) }
    var bannerKey by remember(initialPlace) { mutableStateOf(initialPlace?.bannerKey ?: "img_hawraman_ahmadawa") }
    var customImageBase64 by remember(initialPlace) { mutableStateOf(initialPlace?.customImageBase64) }
    var customImageUrl by remember(initialPlace) { mutableStateOf(initialPlace?.customImageUrl.orEmpty()) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    var guideOverviewKu by remember(initialPlace) { mutableStateOf(initialPlace?.guideOverviewKu.orEmpty()) }
    var descriptionKu by remember(initialPlace) { mutableStateOf(initialPlace?.descriptionKu.orEmpty()) }
    var highlightsText by remember(initialPlace) {
        mutableStateOf(initialPlace?.highlightsKu?.joinToString("\n").orEmpty())
    }
    var visitorTipsKu by remember(initialPlace) { mutableStateOf(initialPlace?.visitorTipsKu.orEmpty()) }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingPhoto = true
            scope.launch {
                val encoded = LocationAndImageUtils.encodeUriToBase64Jpeg(context, uri)
                isProcessingPhoto = false
                if (encoded != null) {
                    customImageBase64 = encoded
                    Toast.makeText(context, "وێنەکە ئامادەکرا؛ پاشەکەوتی بکە بۆ بڵاوبوونەوە", Toast.LENGTH_SHORT).show()
                } else {
                    validationError = "نەتوانرا وێنەکە بچووک بکرێتەوە یان قەبارەی زۆر گەورەیە."
                }
            }
        }
    }

    if (showDeleteDialog && initialPlace != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("سڕینەوەی شوێن") },
            text = { Text("دڵنیایت لە سڕینەوەی «${initialPlace.nameKu}»؟") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete(initialPlace)
                }) {
                    Text("بسڕەوە", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("پاشگەزبوونەوە") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "شوێنی نوێ" else "دەستکاری کردنی شوێن", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "گەڕانەوە")
                    }
                },
                actions = {
                    if (!isNew) {
                        IconButton(onClick = { showDeleteDialog = true }, enabled = !isMutating) {
                            Icon(Icons.Default.Delete, contentDescription = "سڕینەوە", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PomegranateCrimson,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (validationError != null) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = idText,
                onValueChange = { if (isNew) idText = it },
                enabled = isNew,
                singleLine = true,
                label = { Text("ناسنامە (ID)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nameKu,
                onValueChange = { nameKu = it },
                singleLine = true,
                label = { Text("ناوی شوێن *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitleKu,
                onValueChange = { subtitleKu = it },
                singleLine = true,
                label = { Text("ژێرناونیشان *") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("بڵاوکراوە", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("هەڵبژێردراو", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = featured, onCheckedChange = { featured = it })
                    }
                }
            }

            Text("بەش / ناوچە", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TouristRegion.entries.forEach { item ->
                    val label = regions.firstOrNull { it.region == item }?.titleKu ?: item.titleKu
                    FilterChip(
                        selected = region == item,
                        onClick = { region = item },
                        label = { Text(label) }
                    )
                }
            }

            Text("جۆر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TouristCategory.entries.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item.labelKu) }
                    )
                }
            }

            Text("وێنە و گۆڕینی وێنە", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            PlaceBannerImage(
                bannerRes = FirestoreTouristPlace.resolveBannerDrawable(bannerKey),
                customImageBase64 = customImageBase64,
                customImageUrl = customImageUrl.takeIf { it.trim().startsWith("https://") },
                contentDescription = nameKu,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isProcessingPhoto && !isMutating,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isProcessingPhoto) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("هەڵبژاردنی وێنە لە مۆبایل")
                    }
                }
                if (!customImageBase64.isNullOrBlank() || customImageUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            customImageBase64 = null
                            customImageUrl = ""
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("لابردنی وێنەی تایبەت")
                    }
                }
            }

            OutlinedTextField(
                value = customImageUrl,
                onValueChange = { customImageUrl = it },
                singleLine = true,
                label = { Text("یان بەستەری وێنە (https://...)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "img_hawraman_ahmadawa" to R.drawable.img_hawraman_ahmadawa,
                    "img_halabja_monument" to R.drawable.img_halabja_monument,
                    "img_halabja_bazaar" to R.drawable.img_halabja_bazaar
                ).forEach { (key, resId) ->
                    val selected = bannerKey == key && customImageBase64.isNullOrBlank() && customImageUrl.isBlank()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) PomegranateCrimson else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                bannerKey = key
                                customImageBase64 = null
                                customImageUrl = ""
                            }
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = key,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = bestSeasonKu,
                    onValueChange = { bestSeasonKu = it },
                    singleLine = true,
                    label = { Text("باشترین وەرز") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = distanceKu,
                    onValueChange = { distanceKu = it },
                    singleLine = true,
                    label = { Text("دووری") },
                    modifier = Modifier.weight(1f)
                )
            }

            Text("گۆڕینی لۆکەیشن (GPS و نەخشە)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = mapLinkInput,
                onValueChange = { mapLinkInput = it },
                singleLine = true,
                label = { Text("لینکی Google/Apple Maps یان پۆتان لێرە دابنێ") },
                trailingIcon = {
                    TextButton(onClick = {
                        val parsed = LocationAndImageUtils.parseCoordinatesFromMapsInput(mapLinkInput)
                        if (parsed != null) {
                            latText = parsed.first.toString()
                            lngText = parsed.second.toString()
                            Toast.makeText(context, "لۆکەیشن دەرهێنرا ✓", Toast.LENGTH_SHORT).show()
                        } else {
                            validationError = "پۆتان لەم لینکەدا نەدۆزرایەوە (نموونە: 35.3086, 46.0667)"
                        }
                    }) {
                        Text("دەرهێنان")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LocationAndImageUtils.halabjaPresets.forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            latText = preset.latitude.toString()
                            lngText = preset.longitude.toString()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(preset.labelKu) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = { Text("Lat") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lngText,
                    onValueChange = { lngText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = { Text("Lng") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sortOrderText,
                    onValueChange = { sortOrderText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("ڕیزبەندی") },
                    modifier = Modifier.weight(0.8f)
                )
            }

            OutlinedButton(
                onClick = {
                    val lat = latText.trim().toDoubleOrNull()
                    val lng = lngText.trim().toDoubleOrNull()
                    if (lat != null && lng != null) {
                        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(nameKu.ifBlank { "Halabja" })})")
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                        } catch (_: Exception) {
                            Toast.makeText(context, "ئەپی نەخشە نەدۆزرایەوە", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("پشکنینی لۆکەیشن لەسەر نەخشە")
            }

            OutlinedTextField(
                value = guideOverviewKu,
                onValueChange = { guideOverviewKu = it },
                minLines = 2,
                maxLines = 4,
                label = { Text("وتەی ڕێبەر *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = descriptionKu,
                onValueChange = { descriptionKu = it },
                minLines = 3,
                maxLines = 8,
                label = { Text("وەسفی تەواو *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = highlightsText,
                onValueChange = { highlightsText = it },
                minLines = 2,
                maxLines = 5,
                label = { Text("خاڵە گرنگەکان (دێڕ بە دێڕ)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = visitorTipsKu,
                onValueChange = { visitorTipsKu = it },
                minLines = 2,
                maxLines = 4,
                label = { Text("ڕێنمایی گەشتیاران *") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    validationError = null
                    val lat = latText.trim().toDoubleOrNull()
                    val lng = lngText.trim().toDoubleOrNull()
                    val sort = sortOrderText.trim().toLongOrNull() ?: 100L
                    val cleanUrl = customImageUrl.trim()
                    when {
                        idText.trim().isEmpty() -> validationError = "ID بنووسە"
                        nameKu.trim().isEmpty() -> validationError = "ناوی شوێن بنووسە"
                        subtitleKu.trim().isEmpty() -> validationError = "ژێرناونیشان بنووسە"
                        descriptionKu.trim().isEmpty() -> validationError = "وەسف بنووسە"
                        guideOverviewKu.trim().isEmpty() -> validationError = "وتەی ڕێبەر بنووسە"
                        visitorTipsKu.trim().isEmpty() -> validationError = "ڕێنمایی بنووسە"
                        lat == null || lng == null || lat !in -90.0..90.0 || lng !in -180.0..180.0 ->
                            validationError = "پۆتانە جوگرافییەکان نادروستن"
                        cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://") ->
                            validationError = "بەستەری وێنە دەبێت بە https:// دەست پێ بکات"
                        else -> onSave(
                            AdminEditablePlace(
                                id = idText.trim(),
                                nameKu = nameKu.trim(),
                                subtitleKu = subtitleKu.trim(),
                                region = region,
                                category = category,
                                bestSeasonKu = bestSeasonKu.trim().ifEmpty { "هەموو وەرزەکانی ساڵ" },
                                distanceFromCenterKu = distanceKu.trim().ifEmpty { "ناوەندی هەڵەبجە" },
                                latitude = lat,
                                longitude = lng,
                                featured = featured,
                                published = published,
                                descriptionKu = descriptionKu.trim(),
                                guideOverviewKu = guideOverviewKu.trim(),
                                highlightsKu = highlightsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(10),
                                visitorTipsKu = visitorTipsKu.trim(),
                                bannerKey = bannerKey,
                                customImageBase64 = customImageBase64?.takeIf { it.isNotBlank() },
                                customImageUrl = cleanUrl.takeIf { it.isNotEmpty() },
                                sortOrder = sort
                            )
                        )
                    }
                },
                enabled = !isMutating && !isProcessingPhoto,
                colors = ButtonDefaults.buttonColors(containerColor = PomegranateCrimson),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isMutating) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("پاشەکەوتکردنی گۆڕانکاری", color = Color.White)
                }
            }
        }
    }
}
