package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CallRecording
import com.example.data.model.RecordingFilter
import com.example.data.model.RecordingSort
import com.example.data.preferences.AppSettings
import com.example.service.ActiveRecordingState
import com.example.service.PlaybackState
import com.example.ui.components.AutoRecordHeroCard
import com.example.ui.components.HaloBrandEmblem
import com.example.ui.components.LiveWaveformBars
import com.example.ui.components.RecordingItemCard
import com.example.ui.theme.EmberGlowAmber
import com.example.ui.theme.EmberHaloBrush
import com.example.ui.theme.EmberRedOrange
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.HomeUiState
import com.example.util.DeviceHealthStatus
import com.example.util.Formatters

@Composable
fun HomeScreen(
    homeState: HomeUiState,
    settings: AppSettings,
    activeRecording: ActiveRecordingState,
    playbackState: PlaybackState,
    deviceHealth: DeviceHealthStatus,
    onToggleAutoRecord: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (RecordingFilter) -> Unit,
    onSelectSort: (RecordingSort) -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenXiaomiGuide: () -> Unit,
    onOpenFolder: () -> Unit,
    onSyncFolder: () -> Unit,
    onGoToStudio: () -> Unit,
    onStopActiveRecording: () -> Unit,
    onPlayPause: (CallRecording) -> Unit,
    onOpenDetails: (CallRecording) -> Unit,
    onToggleStar: (CallRecording) -> Unit,
    onShare: (CallRecording) -> Unit,
    onRename: (CallRecording, String) -> Unit,
    onDelete: (CallRecording) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMenuOpen by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<CallRecording?>(null) }
    var deleteTarget by remember { mutableStateOf<CallRecording?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Brand Top Bar
            item(key = "top_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HaloBrandEmblem(size = 42.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ریکورد کال",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ضبط هوشمند تماس با کیفیت بالا",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onSyncFolder,
                            enabled = !homeState.isSyncing,
                            modifier = Modifier.testTag("sync_folder_button")
                        ) {
                            if (homeState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = EmberRedOrange
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "همگام‌سازی پوشه",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenXiaomiGuide,
                            modifier = Modifier.testTag("xiaomi_guide_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = "راهنمای شیائومی 11T Pro",
                                tint = if (!deviceHealth.isBatteryUnrestricted) WarningAmber else EmberGlowAmber
                            )
                        }
                    }
                }
            }

            // Permission Warning Banner (only if core permissions are missing)
            if (!deviceHealth.hasCorePermissions) {
                item(key = "permission_banner") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, WarningAmber.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        color = WarningAmber.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "دسترسی‌های ضبط تماس لازم است",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "میکروفون و وضعیت تماس را فعال کنید تا ضبط خودکار کار کند.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onRequestPermissions,
                                colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("grant_permissions_button")
                            ) {
                                Text("فعال‌سازی", color = Color(0xFF231500), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Master Auto-Record Hero Card (ON by default)
            item(key = "auto_record_hero") {
                AutoRecordHeroCard(
                    enabled = settings.autoRecordEnabled,
                    ruleTitle = settings.autoRecordRule.titleFa,
                    folderName = settings.customFolderDisplayName ?: "Recordings/${settings.folderName}",
                    onToggle = onToggleAutoRecord,
                    onOpenFolder = onOpenFolder
                )
            }

            // Live Active Recording Banner (when recording right now)
            item(key = "active_rec_banner") {
                AnimatedVisibility(visible = activeRecording.isRecording) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, EmberRedOrange, RoundedCornerShape(18.dp))
                            .clickable(onClick = onGoToStudio),
                        shape = RoundedCornerShape(18.dp),
                        color = EmberRedOrange.copy(alpha = 0.14f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(EmberRedOrange)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (activeRecording.isManualMemo) "در حال ضبط صوتی..." else "در حال ضبط تماس...",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = Formatters.formatDuration(activeRecording.elapsedMillis, settings.usePersianDigits),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = EmberRedOrange
                                )
                            }
                            LiveWaveformBars(
                                amplitudes = activeRecording.waveformHistory,
                                isActive = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeRecording.formatBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(onClick = onStopActiveRecording) {
                                    Text("توقف و ذخیره", color = EmberRedOrange, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item(key = "stats_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactStatCard(
                        label = "تعداد فایل‌ها",
                        value = Formatters.toDigits("${homeState.allCount}", settings.usePersianDigits),
                        modifier = Modifier.weight(1f)
                    )
                    CompactStatCard(
                        label = "حجم مصرفی",
                        value = Formatters.formatFileSize(homeState.totalSizeBytes, settings.usePersianDigits),
                        modifier = Modifier.weight(1f)
                    )
                    CompactStatCard(
                        label = "کیفیت فعال",
                        value = settings.formatPreset.badgeLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Search Bar + Sort
            item(key = "search_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = homeState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("جست‌وجو در نام، شماره یا یادداشت...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (homeState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "پاک کردن جستجو")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            focusedBorderColor = EmberRedOrange,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_recordings_input")
                    )

                    Box {
                        Surface(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                .testTag("sort_button")
                                .clickable { sortMenuOpen = true },
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Sort,
                                    contentDescription = "مرتب‌سازی",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = sortMenuOpen,
                            onDismissRequest = { sortMenuOpen = false }
                        ) {
                            RecordingSort.entries.forEach { sortOption ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = sortOption.labelFa,
                                            fontWeight = if (homeState.selectedSort == sortOption) FontWeight.Bold else FontWeight.Normal,
                                            color = if (homeState.selectedSort == sortOption) EmberRedOrange else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        sortMenuOpen = false
                                        onSelectSort(sortOption)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Filter Chips
            item(key = "filter_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecordingFilter.entries.forEach { filter ->
                        val selected = homeState.selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(filter.labelFa) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberRedOrange.copy(alpha = 0.18f),
                                selectedLabelColor = EmberRedOrange
                            ),
                            modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            // Recordings List OR Clean Empty State
            if (homeState.filteredRecordings.isEmpty()) {
                item(key = "empty_state") {
                    EmptyRecordingsState(
                        isSearching = homeState.searchQuery.isNotBlank() || homeState.selectedFilter != RecordingFilter.ALL,
                        folderName = settings.folderName,
                        onStartTestRecord = onGoToStudio,
                        onOpenFolder = onOpenFolder,
                        onSyncFolder = onSyncFolder
                    )
                }
            } else {
                items(
                    items = homeState.filteredRecordings,
                    key = { it.id }
                ) { recording ->
                    val isActive = playbackState.activeRecording?.id == recording.id
                    RecordingItemCard(
                        recording = recording,
                        isActive = isActive,
                        isPlaying = isActive && playbackState.isPlaying,
                        usePersianDigits = settings.usePersianDigits,
                        isDarkTheme = settings.darkThemeEnabled,
                        onPlayPause = { onPlayPause(recording) },
                        onOpenDetails = { onOpenDetails(recording) },
                        onToggleStar = { onToggleStar(recording) },
                        onShare = { onShare(recording) },
                        onRenameRequest = { renameTarget = recording },
                        onDeleteRequest = { deleteTarget = recording },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    // Rename Dialog
    renameTarget?.let { target ->
        var text by remember(target.id) { mutableStateOf(target.title) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("تغییر نام ضبط") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("نام جدید") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRename(target, text)
                        renameTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberRedOrange)
                ) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("انصراف") }
            }
        )
    }

    // Delete Confirmation Dialog
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف فایل ضبط‌شده") },
            text = { Text("آیا از حذف کامل «${target.displayName}» از برنامه و پوشه فایل منیجر مطمئن هستید؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun CompactStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyRecordingsState(
    isSearching: Boolean,
    folderName: String,
    onStartTestRecord: () -> Unit,
    onOpenFolder: () -> Unit,
    onSyncFolder: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(EmberRedOrange.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = null,
                    tint = EmberRedOrange,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = if (isSearching) "موردی پیدا نشد" else "هنوز تماسی ضبط نشده است",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isSearching) {
                    "عبارت جست‌وجو یا فیلتر انتخاب‌شده را تغییر دهید."
                } else {
                    "به محض برقراری یا دریافت تماس، فایل صوتی به‌طور خودکار در پوشه Recordings/$folderName ذخیره و اینجا نمایش داده می‌شود."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!isSearching) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onStartTestRecord,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmberHaloBrush)
                        .testTag("empty_test_record_button")
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تست کیفیت ضبط صدا", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenFolder,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("پوشه", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSyncFolder,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بررسی پوشه", maxLines = 1)
                    }
                }
            }
        }
    }
}
