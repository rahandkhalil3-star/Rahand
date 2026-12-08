package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.remote.FirestoreTouristRepository
import com.example.model.EditableRegion
import com.example.model.StaffRole
import com.example.model.UserAccountRecord
import com.example.ui.theme.HawramanGold
import com.example.ui.theme.PomegranateCrimson

@Composable
fun AdminRegionsManagerList(
    regions: List<EditableRegion>,
    isMutating: Boolean,
    onSaveRegion: (EditableRegion, () -> Unit) -> Unit
) {
    var editingRegion by remember { mutableStateOf<EditableRegion?>(null) }

    editingRegion?.let { current ->
        var titleInput by remember(current.region) { mutableStateOf(current.titleKu) }
        var sortInput by remember(current.region) { mutableStateOf(current.sortOrder.toString()) }
        var publishedInput by remember(current.region) { mutableStateOf(current.published) }
        var localErr by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editingRegion = null },
            title = { Text("دەستکاریکردنی بەش", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ناسنامەی بەش: ${current.region.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (localErr != null) {
                        Text(
                            text = localErr ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        singleLine = true,
                        label = { Text("ناوی بەش بە کوردی *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sortInput,
                        onValueChange = { sortInput = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("ڕیزبەندی (0..1000)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("لە ئەپەکەدا دەربکەوێت", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = publishedInput, onCheckedChange = { publishedInput = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isMutating,
                    colors = ButtonDefaults.buttonColors(containerColor = PomegranateCrimson),
                    onClick = {
                        val trimmed = titleInput.trim()
                        if (trimmed.isEmpty()) {
                            localErr = "ناوی بەش بنووسە"
                        } else {
                            onSaveRegion(
                                current.copy(
                                    titleKu = trimmed,
                                    published = publishedInput,
                                    sortOrder = (sortInput.trim().toIntOrNull() ?: current.sortOrder).coerceIn(0, 1000)
                                )
                            ) {
                                editingRegion = null
                            }
                        }
                    }
                ) {
                    Text("پاشەکەوتکردن", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRegion = null }) {
                    Text("داخستن")
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "دەتوانیت ناو، ڕیزبەندی، و پیشاندانی هەر ٧ بەشەکەی ڕێبەر بگۆڕیت:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        items(regions, key = { it.region.name }) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingRegion = item }
                    .testTag("admin_region_card_${item.region.name}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(item.region.accentColor)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.titleKu,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ڕیزبەندی: ${item.sortOrder} • ${if (item.published) "پیشاندراو" else "شاردراوە"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        enabled = !isMutating,
                        onClick = { onSaveRegion(item.copy(published = !item.published)) {} }
                    ) {
                        Icon(
                            imageVector = if (item.published) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "پیشاندان/شاردنەوە",
                            tint = if (item.published) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                    IconButton(onClick = { editingRegion = item }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "دەستکاری کردنی بەش",
                            tint = PomegranateCrimson
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUsersManagerList(
    userAccounts: List<UserAccountRecord>,
    isMutating: Boolean,
    onSetUserHelperRole: (UserAccountRecord, Boolean) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(userAccounts, search) {
        val q = search.trim()
        if (q.isEmpty()) userAccounts else userAccounts.filter {
            it.email.contains(q, ignoreCase = true) ||
                it.displayName.contains(q, ignoreCase = true) ||
                it.role.labelKu.contains(q, ignoreCase = true)
        }
    }
    val helperCount = userAccounts.count { it.role == StaffRole.HELPER }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "کۆی ئەکاونتەکان: ${userAccounts.size} • هێڵپەرەکان: $helperCount",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ئەم لیستە تەنها لای ئەدمینی سەرەکی دەردەکەوێت و هێڵپەرەکان نایبینن.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            singleLine = true,
            placeholder = { Text("گەڕان بە ئیمەیڵ یان ناو...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "سڕینەوە")
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("admin_users_search_input")
        )

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "هێشتا هیچ ئەکاونتێک تۆمار نەکراوە",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "هەر کەسێک بە گووگڵ بچێتە ناو ئەپەکە لێرە دەردەکەوێت.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.uid }) { account ->
                    val isMainAdmin = account.email.equals(FirestoreTouristRepository.ADMIN_EMAIL, ignoreCase = true)
                    val isHelper = account.role == StaffRole.HELPER
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_user_card_${account.uid}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isMainAdmin -> PomegranateCrimson
                                    isHelper -> HawramanGold
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (account.displayName.firstOrNull() ?: account.email.firstOrNull() ?: 'U').uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isMainAdmin) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = account.displayName.ifBlank { account.email.substringBefore("@") },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = account.email.ifBlank { account.uid },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            isMainAdmin -> PomegranateCrimson.copy(alpha = 0.14f)
                                            isHelper -> HawramanGold.copy(alpha = 0.25f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ) {
                                        Text(
                                            text = if (isMainAdmin) "ئەدمینی سەرەکی" else account.role.labelKu,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMainAdmin) PomegranateCrimson else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    ) {
                                        Text(
                                            text = account.provider.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            if (!isMainAdmin) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Switch(
                                        checked = isHelper,
                                        enabled = !isMutating,
                                        onCheckedChange = { checked ->
                                            onSetUserHelperRole(account, checked)
                                        }
                                    )
                                    Text(
                                        text = if (isHelper) "هێڵپەرە" else "مێمبەر",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isHelper) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
