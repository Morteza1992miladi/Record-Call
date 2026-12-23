package com.example.ui.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ExpandedPlayerSheet
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioRecorderScreen
import com.example.ui.screens.XiaomiGuideScreen
import com.example.ui.theme.EmberHaloBrush
import com.example.ui.theme.EmberRedOrange
import com.example.ui.viewmodel.MainViewModel
import com.example.util.XiaomiHelper

object AppRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_STUDIO = "studio"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_XIAOMI_GUIDE = "xiaomi_guide"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    NavTab(
        route = AppRoutes.ROUTE_HOME,
        label = "تماس‌ها",
        selectedIcon = Icons.Filled.Call,
        unselectedIcon = Icons.Outlined.Call,
        testTag = "nav_tab_home"
    ),
    NavTab(
        route = AppRoutes.ROUTE_STUDIO,
        label = "ضبط زنده",
        selectedIcon = Icons.Filled.Mic,
        unselectedIcon = Icons.Outlined.Mic,
        testTag = "nav_tab_studio"
    ),
    NavTab(
        route = AppRoutes.ROUTE_SETTINGS,
        label = "تنظیمات",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings"
    )
)

@Composable
fun RecordCallRoot(
    viewModel: MainViewModel,
    onRequestPermissions: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val activeRecording by viewModel.activeRecording.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val deviceHealth by viewModel.deviceHealth.collectAsStateWithLifecycle()
    val isPinUnlocked by viewModel.isPinUnlocked.collectAsStateWithLifecycle()
    val expandedPlayerRecording by viewModel.expandedPlayerRecording.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.ROUTE_HOME

    var renameFromSheet by remember { mutableStateOf(false) }
    var deleteFromSheet by remember { mutableStateOf(false) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onCustomFolderPicked(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Show PIN lock screen if user enabled it
    if (settings.appLockEnabled && !settings.appLockPinHash.isNullOrBlank() && !isPinUnlocked) {
        PinLockScreen(
            usePersianDigits = settings.usePersianDigits,
            onVerifyPin = { viewModel.unlockWithPin(it) }
        )
        return
    }

    val showChrome = currentRoute != AppRoutes.ROUTE_XIAOMI_GUIDE

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentRoute == AppRoutes.ROUTE_HOME) {
                    FloatingActionButton(
                        onClick = { navigateToTab(AppRoutes.ROUTE_STUDIO) },
                        shape = CircleShape,
                        containerColor = Color.Transparent,
                        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EmberHaloBrush)
                            .testTag("home_fab_record")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "ضبط دستی",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (showChrome && !useRail) {
                    Column(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        if (playbackState.activeRecording != null) {
                            MiniPlayerBar(
                                playbackState = playbackState,
                                usePersianDigits = settings.usePersianDigits,
                                onTogglePlay = {
                                    playbackState.activeRecording?.let(viewModel::togglePlay)
                                },
                                onExpand = {
                                    playbackState.activeRecording?.let(viewModel::openPlayerSheet)
                                },
                                onClose = { viewModel.playbackManager.stop() }
                            )
                        }
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmberRedOrange,
                                        selectedTextColor = EmberRedOrange,
                                        indicatorColor = EmberRedOrange.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmberRedOrange,
                                    selectedTextColor = EmberRedOrange,
                                    indicatorColor = EmberRedOrange.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.ROUTE_HOME
                        ) {
                        composable(AppRoutes.ROUTE_HOME) {
                            HomeScreen(
                                homeState = homeState,
                                settings = settings,
                                activeRecording = activeRecording,
                                playbackState = playbackState,
                                deviceHealth = deviceHealth,
                                onToggleAutoRecord = viewModel::toggleAutoRecord,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onSelectFilter = viewModel::onSelectFilter,
                                onSelectSort = viewModel::onSelectSort,
                                onRequestPermissions = onRequestPermissions,
                                onOpenXiaomiGuide = { navController.navigate(AppRoutes.ROUTE_XIAOMI_GUIDE) },
                                onOpenFolder = viewModel::openFolderInFileManager,
                                onSyncFolder = viewModel::syncFolder,
                                onGoToStudio = { navigateToTab(AppRoutes.ROUTE_STUDIO) },
                                onStopActiveRecording = viewModel::stopActiveRecording,
                                onPlayPause = viewModel::togglePlay,
                                onOpenDetails = viewModel::openPlayerSheet,
                                onToggleStar = viewModel::toggleStar,
                                onShare = viewModel::shareRecording,
                                onRename = viewModel::renameRecording,
                                onDelete = viewModel::deleteRecording
                            )
                        }

                        composable(AppRoutes.ROUTE_STUDIO) {
                            StudioRecorderScreen(
                                settings = settings,
                                activeRecording = activeRecording,
                                hasMicPermission = deviceHealth.hasMicPermission,
                                onRequestPermissions = onRequestPermissions,
                                onStartManualRecording = viewModel::startManualRecording,
                                onStopAndSave = viewModel::stopActiveRecording,
                                onCancelRecording = viewModel::cancelActiveRecording,
                                onSelectFormatPreset = viewModel::setFormatPreset,
                                onOpenFolder = viewModel::openFolderInFileManager
                            )
                        }

                        composable(AppRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                deviceHealth = deviceHealth,
                                onToggleAutoRecord = viewModel::toggleAutoRecord,
                                onSelectAutoRecordRule = viewModel::setAutoRecordRule,
                                onSelectFormatPreset = viewModel::setFormatPreset,
                                onSelectAudioSource = viewModel::setAudioSource,
                                onToggleAutoSpeakerphone = viewModel::setAutoSpeakerphoneHint,
                                onChangeStartDelay = viewModel::setStartDelaySeconds,
                                onChangeMinDuration = viewModel::setMinDurationSeconds,
                                onSelectAutoDeletePolicy = viewModel::setAutoDeletePolicy,
                                onRenameDefaultFolder = viewModel::setFolderName,
                                onPickCustomFolder = { folderPickerLauncher.launch(null) },
                                onResetDefaultFolder = viewModel::resetToDefaultFolder,
                                onOpenFolder = viewModel::openFolderInFileManager,
                                onTogglePostCallNotification = viewModel::setShowPostCallNotification,
                                onToggleIncludeContactName = viewModel::setIncludeContactInFileName,
                                onToggleDarkTheme = viewModel::setDarkTheme,
                                onTogglePersianDigits = viewModel::setUsePersianDigits,
                                onEnablePin = viewModel::enablePinLock,
                                onDisablePin = viewModel::disablePinLock,
                                onOpenXiaomiGuide = { navController.navigate(AppRoutes.ROUTE_XIAOMI_GUIDE) }
                            )
                        }

                        composable(AppRoutes.ROUTE_XIAOMI_GUIDE) {
                            XiaomiGuideScreen(
                                deviceHealth = deviceHealth,
                                onBack = { navController.popBackStack() },
                                onRequestPermissions = onRequestPermissions,
                                onOpenBatterySettings = { XiaomiHelper.openBatteryOptimizationSettings(context) },
                                onOpenAutostartSettings = { XiaomiHelper.openXiaomiAutostartSettings(context) },
                                onOpenAccessibilitySettings = { XiaomiHelper.openAccessibilitySettings(context) },
                                onOpenAppSettings = { XiaomiHelper.openAppSettings(context) }
                            )
                        }
                    }
                    }
                    if (showChrome && useRail && playbackState.activeRecording != null) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            usePersianDigits = settings.usePersianDigits,
                            onTogglePlay = {
                                playbackState.activeRecording?.let(viewModel::togglePlay)
                            },
                            onExpand = {
                                playbackState.activeRecording?.let(viewModel::openPlayerSheet)
                            },
                            onClose = { viewModel.playbackManager.stop() }
                        )
                    }
                }
            }
        }
    }

    // Expanded Audio Player Modal Sheet
    expandedPlayerRecording?.let { rec ->
        ExpandedPlayerSheet(
            recording = rec,
            playbackState = playbackState,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = viewModel::closePlayerSheet,
            onTogglePlay = { viewModel.togglePlay(rec) },
            onSeek = { viewModel.playbackManager.seekTo(it) },
            onSkipBy = { viewModel.playbackManager.skipBy(it) },
            onCycleSpeed = { viewModel.playbackManager.cycleSpeed() },
            onToggleStar = { viewModel.toggleStar(rec) },
            onShare = { viewModel.shareRecording(rec) },
            onSaveNote = { viewModel.updateNote(rec, it) },
            onRenameRequest = { renameFromSheet = true },
            onDeleteRequest = { deleteFromSheet = true }
        )

        if (renameFromSheet) {
            var newTitle by remember(rec.id) { mutableStateOf(rec.title) }
            AlertDialog(
                onDismissRequest = { renameFromSheet = false },
                title = { Text("تغییر نام فایل") },
                text = {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        singleLine = true,
                        label = { Text("نام جدید") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.renameRecording(rec, newTitle)
                            renameFromSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberRedOrange)
                    ) { Text("ذخیره") }
                },
                dismissButton = {
                    TextButton(onClick = { renameFromSheet = false }) { Text("انصراف") }
                }
            )
        }

        if (deleteFromSheet) {
            AlertDialog(
                onDismissRequest = { deleteFromSheet = false },
                title = { Text("حذف فایل ضبط‌شده") },
                text = { Text("«${rec.displayName}» به‌طور کامل از برنامه و پوشه حذف شود؟") },
                confirmButton = {
                    Button(
                        onClick = {
                            deleteFromSheet = false
                            viewModel.deleteRecording(rec)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("حذف") }
                },
                dismissButton = {
                    TextButton(onClick = { deleteFromSheet = false }) { Text("انصراف") }
                }
            )
        }
    }
}
