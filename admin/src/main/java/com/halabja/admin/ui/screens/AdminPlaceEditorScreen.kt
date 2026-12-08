package com.halabja.admin.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.halabja.admin.model.AdminBannerOption
import com.halabja.admin.model.AdminCategory
import com.halabja.admin.model.AdminPlaceItem
import com.halabja.admin.model.AdminRegion

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminPlaceEditorScreen(
    initialPlace: AdminPlaceItem?,
    isMutating: Boolean,
    errorMessage: String?,
    onSave: (AdminPlaceItem) -> Unit,
    onDelete: (AdminPlaceItem) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val isNew = initialPlace == null
    var idText by remember(initialPlace) {
        mutableStateOf(
            initialPlace?.id ?: "halabja_place_${System.currentTimeMillis() / 1000}"
        )
    }
    var nameKu by remember(initialPlace) { mutableStateOf(initialPlace?.nameKu.orEmpty()) }
    var subtitleKu by remember(initialPlace) { mutableStateOf(initialPlace?.subtitleKu.orEmpty()) }
    var region by remember(initialPlace) { mutableStateOf(initialPlace?.region ?: AdminRegion.HAWRAMAN) }
    var category by remember(initialPlace) { mutableStateOf(initialPlace?.category ?: AdminCategory.MOUNTAIN_RESORT) }
    var bestSeasonKu by remember(initialPlace) { mutableStateOf(initialPlace?.bestSeasonKu ?: "بەهار و هاوین") }
    var distanceKu by remember(initialPlace) { mutableStateOf(initialPlace?.distanceFromCenterKu ?: "١٠ کم") }
    var latText by remember(initialPlace) { mutableStateOf((initialPlace?.latitude ?: 35.1785).toString()) }
    var lngText by remember(initialPlace) { mutableStateOf((initialPlace?.longitude ?: 45.9868).toString()) }
    var sortOrderText by remember(initialPlace) { mutableStateOf((initialPlace?.sortOrder ?: 25L).toString()) }
    var published by remember(initialPlace) { mutableStateOf(initialPlace?.published ?: true) }
    var featured by remember(initialPlace) { mutableStateOf(initialPlace?.featured ?: false) }
    var bannerKey by remember(initialPlace) { mutableStateOf(initialPlace?.bannerKey ?: AdminBannerOption.HAWRAMAN.key) }
    var guideOverviewKu by remember(initialPlace) { mutableStateOf(initialPlace?.guideOverviewKu.orEmpty()) }
    var descriptionKu by remember(initialPlace) { mutableStateOf(initialPlace?.descriptionKu.orEmpty()) }
    var highlightsText by remember(initialPlace) {
        mutableStateOf(initialPlace?.highlightsKu?.joinToString("\n").orEmpty())
    }
    var visitorTipsKu by remember(initialPlace) { mutableStateOf(initialPlace?.visitorTipsKu.orEmpty()) }

    var localError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog && initialPlace != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("سڕینەوەی شوێن") },
            text = { Text("دڵنیایت لە سڕینەوەی «${initialPlace.nameKu}»؟ ئەم کارە لە ئەپی ڕێبەری هەڵەبجەش لایدەبات.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(initialPlace)
                    }
                ) {
                    Text("بسڕەوە", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("پاشگەزبوونەوە")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isNew) "زیادکردنی شوێنی نوێ" else "دەستکاریکردنی شوێن",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "گەڕانەوە"
                        )
                    }
                },
                actions = {
                    if (!isNew) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !isMutating,
                            modifier = Modifier.testTag("admin_delete_place_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "سڕینەوە",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val shownError = localError ?: errorMessage
            if (shownError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = shownError,
                        style = MaterialTheme.typography.bodyMedium,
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
                label = { Text("ناسنامەی تەکنیکی (ID بە ئینگلیزی)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nameKu,
                onValueChange = { nameKu = it },
                singleLine = true,
                label = { Text("ناوی شوێن *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_name_input")
            )

            OutlinedTextField(
                value = subtitleKu,
                onValueChange = { subtitleKu = it },
                singleLine = true,
                label = { Text("ژێرناونیشان *") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("بڵاوبکرێتەوە", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("هەڵبژێردراو", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = featured, onCheckedChange = { featured = it })
                    }
                }
            }

            Text("ناوچە", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AdminRegion.entries.forEach { item ->
                    FilterChip(
                        selected = region == item,
                        onClick = { region = item },
                        label = { Text(item.titleKu) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = item.accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text("جۆری شوێن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AdminCategory.entries.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item.labelKu) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text("وێنەی سەرەکی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminBannerOption.entries.forEach { option ->
                    val selected = bannerKey == option.key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { bannerKey = option.key }
                            .padding(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = option.drawableRes),
                            contentDescription = option.labelKu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = option.labelKu,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                    label = { Text("دووری لە ناوشار") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = { Text("Latitude") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lngText,
                    onValueChange = { lngText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = { Text("Longitude") },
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

            OutlinedTextField(
                value = guideOverviewKu,
                onValueChange = { guideOverviewKu = it },
                minLines = 2,
                maxLines = 4,
                label = { Text("وتەی کورتی ڕێبەر *") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descriptionKu,
                onValueChange = { descriptionKu = it },
                minLines = 3,
                maxLines = 8,
                label = { Text("وەسفی تەواوی شوێن *") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = highlightsText,
                onValueChange = { highlightsText = it },
                minLines = 3,
                maxLines = 6,
                label = { Text("خاڵە گرنگەکان (هەر دێڕێک خاڵێک)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = visitorTipsKu,
                onValueChange = { visitorTipsKu = it },
                minLines = 2,
                maxLines = 5,
                label = { Text("ڕێنمایی گەشتیاران *") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    localError = null
                    val lat = latText.trim().toDoubleOrNull()
                    val lng = lngText.trim().toDoubleOrNull()
                    val sort = sortOrderText.trim().toLongOrNull() ?: 100L
                    when {
                        idText.trim().isEmpty() -> localError = "تکایە ID بنووسە"
                        nameKu.trim().isEmpty() -> localError = "تکایە ناوی شوێن بنووسە"
                        subtitleKu.trim().isEmpty() -> localError = "تکایە ژێرناونیشان بنووسە"
                        descriptionKu.trim().isEmpty() -> localError = "تکایە وەسفی شوێن بنووسە"
                        guideOverviewKu.trim().isEmpty() -> localError = "تکایە کورتەی ڕێبەر بنووسە"
                        visitorTipsKu.trim().isEmpty() -> localError = "تکایە ڕێنمایی گەشتیاران بنووسە"
                        lat == null || lng == null -> localError = "تکایە پۆتانە جوگرافییەکان بە ژمارەی دروست بنووسە"
                        else -> {
                            val highlights = highlightsText
                                .lines()
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .take(10)
                            onSave(
                                AdminPlaceItem(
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
                                    highlightsKu = highlights,
                                    visitorTipsKu = visitorTipsKu.trim(),
                                    bannerKey = bannerKey,
                                    customImageBase64 = initialPlace?.customImageBase64,
                                    customImageUrl = initialPlace?.customImageUrl,
                                    sortOrder = sort
                                )
                            )
                        }
                    }
                },
                enabled = !isMutating,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("admin_save_place_button")
            ) {
                if (isMutating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "پاشەکەوتکردن و بڵاوکردنەوەی زیندوو",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}
