package com.example.ui.desktop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.AppLanguage
import com.example.core.model.DesktopWindowId
import com.example.core.model.DexTab
import com.example.core.model.DockPosition
import com.example.core.model.PlayUpdateMode
import com.example.core.strings.DexStrings
import com.example.core.strings.getDexStrings
import com.example.core.update.PlayUpdateManager
import com.example.core.update.PlayUpdateUiState
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.LiveIndicatorDot
import com.example.ui.components.WallpaperBackground
import com.example.ui.tabs.AboutTabScreen
import com.example.ui.tabs.AssistantTabScreen
import com.example.ui.tabs.GuideTabScreen
import com.example.ui.tabs.SettingsTabScreen
import com.example.ui.theme.AndroidDexTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.LinearProgressIndicator

@Composable
fun AndroidDexApp(
    viewModel: DexViewModel,
    updateState: PlayUpdateUiState = PlayUpdateUiState.Idle,
    onCheckForUpdate: () -> Unit = {},
    onStartUpdate: (PlayUpdateMode) -> Unit = {},
    onCompleteFlexibleUpdate: () -> Unit = {},
    onOpenPlayStore: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.settings.language) { getDexStrings(state.settings.language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle back button cleanly for overlays and secondary tabs
    BackHandler(enabled = state.quickSettingsOpen || state.activeTab != DexTab.DESKTOP) {
        if (state.quickSettingsOpen) {
            viewModel.toggleQuickSettings(false)
        } else {
            viewModel.selectTab(DexTab.DESKTOP)
        }
    }

    AndroidDexTheme(
        themeMode = state.settings.themeMode,
        accentColor = state.settings.accentColor,
        language = state.settings.language,
        fontScaleFactor = state.settings.fontScale,
        cardCornerRadiusDp = state.settings.cardCornerRadiusDp,
        highContrast = state.settings.highContrast,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackground(settings = state.settings)

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useSideRail = state.settings.dockPosition == DockPosition.LEFT_RAIL || maxWidth >= 760.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.navigationBarsPadding(),
                        )
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (useSideRail) {
                            DexSideRail(
                                activeTab = state.activeTab,
                                strings = strings,
                                onSelectTab = viewModel::selectTab,
                                onOpenQuickSettings = { viewModel.toggleQuickSettings() },
                            )
                        }

                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            // Sleek DeX Top Status Strip
                            DexTopStatusBar(
                                state = state,
                                strings = strings,
                                onToggleLanguage = {
                                    viewModel.setLanguage(
                                        if (state.settings.language == AppLanguage.ENGLISH) AppLanguage.PERSIAN else AppLanguage.ENGLISH,
                                    )
                                },
                                onOpenQuickSettings = { viewModel.toggleQuickSettings() },
                            )

                            // Global Play In-App Update banner when downloading or ready to install
                            when (val upd = updateState) {
                                is PlayUpdateUiState.Downloaded -> {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.fillMaxWidth().testTag("global_update_ready_banner"),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.SystemUpdate,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Text(
                                                    text = strings.updatesReadyToInstall,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            TextButton(
                                                onClick = onCompleteFlexibleUpdate,
                                                modifier = Modifier.heightIn(min = 48.dp).testTag("global_update_restart_button"),
                                            ) {
                                                Text(strings.updatesRestartAndInstall, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                is PlayUpdateUiState.Downloading -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f))
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = "${strings.updatesDownloading} (${PlayUpdateManager.formatBytes(upd.bytesDownloaded)} / ${PlayUpdateManager.formatBytes(upd.totalBytesToDownload)})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMonoFontFamily,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        if (upd.totalBytesToDownload > 0L) {
                                            LinearProgressIndicator(
                                                progress = { upd.progressFraction },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        } else {
                                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                        }
                                    }
                                }
                                else -> Unit
                            }

                            // Main workspace content
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                val content: @Composable (DexTab) -> Unit = { tab ->
                                    when (tab) {
                                        DexTab.DESKTOP -> DesktopScreen(
                                            state = state,
                                            strings = strings,
                                            onAppClick = viewModel::onAppClicked,
                                            onNavigateTab = viewModel::selectTab,
                                            onToggleDriveMode = { viewModel.setDrivingSafeMode(!state.settings.drivingSafeMode) },
                                            onOpenQuickSettings = { viewModel.toggleQuickSettings(true) },
                                            onVolumeChange = viewModel::setVolumePercent,
                                            onMediaPrev = viewModel::sendMediaPrevious,
                                            onMediaPlayPause = viewModel::sendMediaPlayPause,
                                            onMediaNext = viewModel::sendMediaNext,
                                            onOpenWindow = viewModel::openWindow,
                                            onMinimizeWindow = viewModel::toggleMinimizeWindow,
                                            onExpandWindow = viewModel::toggleExpandWindow,
                                            onCloseWindow = viewModel::closeWindow,
                                            onRefreshDiagnostics = { viewModel.refreshDiagnostics() },
                                        )
                                        DexTab.APPS -> AppsScreen(
                                            state = state,
                                            strings = strings,
                                            onSearchChange = viewModel::updateSearch,
                                            onCategorySelect = viewModel::selectCategory,
                                            onToggleDrawerLayout = viewModel::setDrawerLayout,
                                            onToggleShowHidden = viewModel::toggleShowHiddenApps,
                                            onRefreshCatalog = viewModel::refreshCatalog,
                                            onAppClick = viewModel::onAppClicked,
                                            onTogglePin = viewModel::togglePinApp,
                                            onToggleFavorite = viewModel::toggleFavoriteApp,
                                            onToggleHide = viewModel::toggleHideApp,
                                        )
                                        DexTab.ASSISTANT -> AssistantTabScreen(
                                            state = state,
                                            strings = strings,
                                            onSendPrompt = viewModel::sendAiPrompt,
                                            onClearChat = viewModel::clearAiChat,
                                        )
                                        DexTab.GUIDE -> GuideTabScreen(
                                            state = state,
                                            strings = strings,
                                            onOpenUrl = viewModel::openUrl,
                                        )
                                        DexTab.SETTINGS -> SettingsTabScreen(
                                            state = state,
                                            strings = strings,
                                            viewModel = viewModel,
                                            updateState = updateState,
                                            onCheckForUpdate = onCheckForUpdate,
                                            onStartUpdate = onStartUpdate,
                                            onCompleteFlexibleUpdate = onCompleteFlexibleUpdate,
                                            onOpenPlayStore = onOpenPlayStore,
                                        )
                                        DexTab.ABOUT -> AboutTabScreen(
                                            state = state,
                                            strings = strings,
                                            onOpenUrl = viewModel::openUrl,
                                            updateState = updateState,
                                            onCheckForUpdate = onCheckForUpdate,
                                            onOpenPlayStore = onOpenPlayStore,
                                        )
                                    }
                                }

                                if (state.settings.reducedMotion) {
                                    content(state.activeTab)
                                } else {
                                    AnimatedContent(
                                        targetState = state.activeTab,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "dex_tab_transition",
                                    ) { tab -> content(tab) }
                                }
                            }

                            if (!useSideRail) {
                                DexBottomDock(
                                    activeTab = state.activeTab,
                                    dockHeightDp = state.settings.dockHeightDp,
                                    surfaceOpacity = state.settings.surfaceOpacity,
                                    strings = strings,
                                    onSelectTab = viewModel::selectTab,
                                )
                            }
                        }
                    }
                }
            }

            // Floating Quick Settings Control Center overlay
            AnimatedVisibility(
                visible = state.quickSettingsOpen,
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 },
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.42f))
                        .clickable { viewModel.toggleQuickSettings(false) }
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Box(modifier = Modifier.clickable(enabled = false) {}) {
                        QuickSettingsPanel(
                            state = state,
                            strings = strings,
                            onClose = { viewModel.toggleQuickSettings(false) },
                            onThemeSelect = viewModel::setThemeMode,
                            onToggleDrivingMode = viewModel::setDrivingSafeMode,
                            onLanguageSelect = viewModel::setLanguage,
                            onVolumeChange = viewModel::setVolumePercent,
                            onApplyProfile = {
                                viewModel.applyWorkspaceProfile(it)
                                viewModel.toggleQuickSettings(false)
                            },
                            onOpenDiagnostics = {
                                viewModel.toggleQuickSettings(false)
                                viewModel.selectTab(DexTab.DESKTOP)
                                viewModel.openWindow(DesktopWindowId.DIAGNOSTICS)
                            },
                        )
                    }
                }
            }

            // Unsupported app honesty dialog
            state.pendingUnsupportedApp?.let { app ->
                AlertDialog(
                    onDismissRequest = viewModel::dismissDialogs,
                    icon = { Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    title = { Text("${strings.unsupportedTitle}: ${app.label}") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompatibilityBadge(compatibility = app.compatibility, strings = strings)
                            Text(
                                text = if (strings.isPersian) app.descriptionFa else app.descriptionEn,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    },
                    confirmButton = {
                        if (!app.fallbackUrl.isNullOrBlank()) {
                            Button(
                                onClick = { viewModel.launchAlternative(app) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(strings.openAlternative)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.forceLaunchOnPhone(app) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(strings.launchOnPhone)
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = viewModel::dismissDialogs,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(strings.cancel)
                        }
                    },
                )
            }

            // Driving Safe launch confirmation dialog
            state.pendingDrivingConfirmApp?.let { app ->
                AlertDialog(
                    onDismissRequest = viewModel::dismissDialogs,
                    icon = { Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    title = { Text(strings.confirmDrivingActionTitle) },
                    text = { Text("${app.label}\n\n${strings.confirmDrivingActionBody}") },
                    confirmButton = {
                        Button(
                            onClick = viewModel::confirmDrivingLaunch,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(strings.proceed)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = viewModel::dismissDialogs,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(strings.cancel)
                        }
                    },
                )
            }

            // JSON Backup Export / Import dialog
            state.backupDialogText?.let { initial ->
                var draft by remember(initial) { mutableStateOf(initial) }
                val clipboard = LocalClipboardManager.current
                AlertDialog(
                    onDismissRequest = viewModel::dismissDialogs,
                    title = { Text(if (state.backupDialogIsImport) strings.importBackup else strings.exportBackup) },
                    text = {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { if (state.backupDialogIsImport) draft = it },
                            readOnly = !state.backupDialogIsImport,
                            minLines = 6,
                            maxLines = 12,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier.fillMaxWidth().testTag("backup_json_textfield"),
                        )
                    },
                    confirmButton = {
                        if (state.backupDialogIsImport) {
                            Button(
                                onClick = { viewModel.submitImportBackup(draft) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(strings.proceed)
                            }
                        } else {
                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString(draft))
                                    viewModel.dismissDialogs()
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(if (strings.isPersian) "کپی و بستن" else "Copy & Close")
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = viewModel::dismissDialogs,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(strings.cancel)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DexTopStatusBar(
    state: DexUiState,
    strings: DexStrings,
    onToggleLanguage: () -> Unit,
    onOpenQuickSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                LiveIndicatorDot(color = MaterialTheme.colorScheme.primary)
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "v1.3.0",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("topbar_language_toggle"),
                ) {
                    Icon(Icons.Rounded.Language, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (strings.isPersian) "EN" else "فا", fontWeight = FontWeight.SemiBold)
                }
                IconButton(
                    onClick = onOpenQuickSettings,
                    modifier = Modifier.testTag("topbar_quick_settings_button"),
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = strings.quickSettingsTitle)
                }
            }
        }
    }
}

private data class DockTabItem(
    val tab: DexTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
private fun dockTabItems(strings: DexStrings): List<DockTabItem> = listOf(
    DockTabItem(DexTab.DESKTOP, strings.tabDesktop, Icons.Rounded.DesktopWindows, Icons.Outlined.DesktopWindows),
    DockTabItem(DexTab.APPS, strings.tabApps, Icons.Rounded.Apps, Icons.Outlined.Apps),
    DockTabItem(DexTab.ASSISTANT, strings.tabAssistant, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    DockTabItem(DexTab.GUIDE, strings.tabGuide, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    DockTabItem(DexTab.SETTINGS, strings.tabSettings, Icons.Rounded.Settings, Icons.Outlined.Settings),
    DockTabItem(DexTab.ABOUT, strings.tabAbout, Icons.Rounded.Info, Icons.Outlined.Info),
)

@Composable
private fun DexBottomDock(
    activeTab: DexTab,
    dockHeightDp: Int,
    surfaceOpacity: Float,
    strings: DexStrings,
    onSelectTab: (DexTab) -> Unit,
) {
    val items = dockTabItems(strings)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = (surfaceOpacity + 0.08f).coerceAtMost(0.96f)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dockHeightDp.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = activeTab == item.tab
                    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(bg)
                            .clickable { onSelectTab(item.tab) }
                            .padding(vertical = 6.dp, horizontal = 2.dp)
                            .testTag("dock_tab_${item.tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DexSideRail(
    activeTab: DexTab,
    strings: DexStrings,
    onSelectTab: (DexTab) -> Unit,
    onOpenQuickSettings: () -> Unit,
) {
    val items = dockTabItems(strings)
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        header = {
            IconButton(
                onClick = onOpenQuickSettings,
                modifier = Modifier.padding(top = 8.dp).testTag("rail_quick_settings_button"),
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = strings.quickSettingsTitle)
            }
        },
        modifier = Modifier.fillMaxHeight(),
    ) {
        Spacer(Modifier.height(8.dp))
        items.forEach { item ->
            val selected = activeTab == item.tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                icon = {
                    Icon(
                        if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                    )
                },
                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("rail_tab_${item.tab.name.lowercase()}"),
            )
        }
    }
}
