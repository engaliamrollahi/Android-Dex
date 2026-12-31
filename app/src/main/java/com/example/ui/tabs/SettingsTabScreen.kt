package com.example.ui.tabs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import com.example.core.firebase.onGoogleSignInClicked
import com.example.core.firebase.signOutGoogle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.AccentColor
import com.example.core.model.AppLanguage
import com.example.core.model.ClockStyle
import com.example.core.model.DesktopDensity
import com.example.core.model.DexSettings
import com.example.core.model.DexTab
import com.example.core.model.DexThemeMode
import com.example.core.model.DockPosition
import com.example.core.model.DrawerLayoutMode
import com.example.core.model.PlayUpdateMode
import com.example.core.model.WallpaperPreset
import com.example.core.model.WorkspaceProfile
import com.example.core.strings.DexStrings
import com.example.core.update.PlayUpdateManager
import com.example.core.update.PlayUpdateUiState
import com.example.ui.components.DexGlassCard
import com.example.ui.desktop.DexUiState
import com.example.ui.desktop.DexViewModel
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSapphire
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsTabScreen(
    state: DexUiState,
    strings: DexStrings,
    viewModel: DexViewModel,
    updateState: PlayUpdateUiState = PlayUpdateUiState.Idle,
    onCheckForUpdate: () -> Unit = {},
    onStartUpdate: (PlayUpdateMode) -> Unit = {},
    onCompleteFlexibleUpdate: () -> Unit = {},
    onOpenPlayStore: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val settings = state.settings
    var newProfileName by remember { mutableStateOf("") }
    var authBusy by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Zero-permission Android Photo Picker for custom wallpaper
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.setCustomWallpaperUri(uri.toString())
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_tab_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text(strings.appSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Firebase Cloud Sync & Google Sign-In
        item {
            SettingsCard(settings, strings.cloudSyncTitle, Icons.Rounded.CloudDone) {
                if (state.signedInUid == null) {
                    Text(
                        text = if (strings.isPersian) {
                            "برای همگام‌سازی ابری پروفایل‌های میز کار در Cloud Firestore با حساب Google وارد شوید."
                        } else {
                            "Sign in with Google to sync your workspace profiles safely across devices via Cloud Firestore."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = {
                            authBusy = true
                            viewModel.setCloudSyncError(null)
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { authBusy = false },
                                onAuthError = { msg ->
                                    authBusy = false
                                    viewModel.setCloudSyncError(msg)
                                },
                                scope = scope,
                                onAuthCancelled = { authBusy = false },
                            )
                        },
                        enabled = !authBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_google_signin_button"),
                    ) {
                        Text(if (authBusy) "…" else strings.signInWithGoogle)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.signedInEmail ?: state.signedInUid,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${state.cloudProfiles.size} synced cloud profiles",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = { signOutGoogle(credentialManager, scope) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("settings_google_signout_button"),
                        ) {
                            Icon(Icons.Rounded.Logout, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.signOut)
                        }
                    }
                    state.cloudProfiles.forEach { cloud ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cloud.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${cloud.themeMode} · ${cloud.dockPosition}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilledTonalButton(
                                        onClick = { viewModel.applyWorkspaceProfile(cloud.toWorkspaceProfile()) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(strings.applyProfile)
                                    }
                                    IconButton(onClick = { viewModel.deleteCloudProfile(cloud.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.deleteProfile)
                                    }
                                }
                            }
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            settings.profiles.firstOrNull()?.let { viewModel.uploadProfileToCloud(it) }
                        },
                        enabled = !state.cloudSyncBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_upload_cloud_button"),
                    ) {
                        Icon(Icons.Rounded.CloudUpload, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.uploadProfileToCloud)
                    }
                }
                state.cloudSyncError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Google Play Lightweight In-App Updates
        item {
            SettingsCard(settings, strings.updatesTitle, Icons.Rounded.SystemUpdate) {
                Text(
                    text = strings.updatesSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "v${DexSettings.APP_VERSION_NAME} (Build ${DexSettings.APP_VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = strings.updatesDeltaBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = strings.updatesSplitBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                when (val upd = updateState) {
                    PlayUpdateUiState.Idle -> Unit
                    PlayUpdateUiState.Checking -> {
                        Text(strings.updatesChecking, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    PlayUpdateUiState.UpToDate -> {
                        Text(strings.updatesUpToDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    is PlayUpdateUiState.UpdateAvailable -> {
                        Text(
                            text = "${strings.updatesAvailableTitle} (Build ${upd.availableVersionCode})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (upd.isFlexibleAllowed) {
                                Button(
                                    onClick = { onStartUpdate(PlayUpdateMode.FLEXIBLE) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_update_flexible_button"),
                                ) {
                                    Text(strings.updatesStartFlexible, maxLines = 1)
                                }
                            }
                            if (upd.isImmediateAllowed) {
                                FilledTonalButton(
                                    onClick = { onStartUpdate(PlayUpdateMode.IMMEDIATE) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_update_immediate_button"),
                                ) {
                                    Text(strings.updatesStartImmediate, maxLines = 1)
                                }
                            }
                        }
                    }
                    is PlayUpdateUiState.Downloading -> {
                        val sizeText = "${PlayUpdateManager.formatBytes(upd.bytesDownloaded)} / ${PlayUpdateManager.formatBytes(upd.totalBytesToDownload)}"
                        Text("${strings.updatesDownloading} $sizeText", style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFontFamily)
                        if (upd.totalBytesToDownload > 0L) {
                            LinearProgressIndicator(progress = { upd.progressFraction }, modifier = Modifier.fillMaxWidth())
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                    PlayUpdateUiState.Downloaded -> {
                        Text(strings.updatesReadyToInstall, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Button(
                            onClick = onCompleteFlexibleUpdate,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_update_restart_button"),
                        ) {
                            Text(strings.updatesRestartAndInstall)
                        }
                    }
                    PlayUpdateUiState.Installing -> {
                        Text(strings.updatesInstalling, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    is PlayUpdateUiState.Unavailable -> {
                        Text(strings.updatesUnavailable, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    is PlayUpdateUiState.Failed -> {
                        Text("${strings.updatesFailed} (${upd.detail})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }

                SettingsToggleRow(strings.updatesAutoCheckLabel, settings.autoCheckPlayUpdates) {
                    viewModel.setAutoCheckPlayUpdates(it)
                }
                Text(strings.updatesModeLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.preferredUpdateMode == PlayUpdateMode.FLEXIBLE,
                        onClick = { viewModel.setPreferredUpdateMode(PlayUpdateMode.FLEXIBLE) },
                        label = { Text(strings.updatesModeFlexible) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_update_mode_flexible"),
                    )
                    FilterChip(
                        selected = settings.preferredUpdateMode == PlayUpdateMode.IMMEDIATE,
                        onClick = { viewModel.setPreferredUpdateMode(PlayUpdateMode.IMMEDIATE) },
                        label = { Text(strings.updatesModeImmediate) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_update_mode_immediate"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(
                        onClick = onCheckForUpdate,
                        enabled = updateState !is PlayUpdateUiState.Checking && updateState !is PlayUpdateUiState.Downloading,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_check_updates_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.updatesCheckButton, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenPlayStore,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_open_playstore_button"),
                    ) {
                        Icon(Icons.Rounded.Shop, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.updatesOpenPlayStore, maxLines = 1)
                    }
                }
            }
        }

        // G. Language & Accessibility (placed prominently for instant RTL/LTR discovery)
        item {
            SettingsCard(settings, strings.settingsLanguage, Icons.Rounded.Language) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.language == AppLanguage.ENGLISH,
                        onClick = { viewModel.setLanguage(AppLanguage.ENGLISH) },
                        label = { Text("English (LTR)") },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_lang_en"),
                    )
                    FilterChip(
                        selected = settings.language == AppLanguage.PERSIAN,
                        onClick = { viewModel.setLanguage(AppLanguage.PERSIAN) },
                        label = { Text("فارسی (RTL)") },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_lang_fa"),
                    )
                }
                SettingsToggleRow(strings.highContrastLabel, settings.highContrast) { viewModel.setHighContrast(it) }
                SettingsToggleRow(strings.largeButtonLabel, settings.largeButtonMode) { viewModel.setLargeButtonMode(it) }
                SettingsToggleRow(strings.reducedMotionLabel, settings.reducedMotion) { viewModel.setReducedMotion(it) }
                SettingsSliderRow(
                    label = strings.fontScaleLabel,
                    valueText = "${(settings.fontScale * 100).toInt()}%",
                    value = settings.fontScale,
                    range = 0.85f..1.35f,
                    onValueChange = { viewModel.setFontScale(it) },
                )
            }
        }

        // A. Appearance & Theme
        item {
            SettingsCard(settings, strings.settingsAppearance, Icons.Rounded.Palette) {
                Text(strings.themeModeLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DexThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(strings.themeLabel(mode)) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("settings_theme_${mode.id}"),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(strings.accentColorLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AccentColor.entries.forEach { accent ->
                        val swatch = when (accent) {
                            AccentColor.ELECTRIC_CYAN -> AccentCyan
                            AccentColor.SAPPHIRE_BLUE -> AccentSapphire
                            AccentColor.EMERALD_PULSE -> AccentEmerald
                            AccentColor.AMBER_SIGNAL -> AccentAmber
                            AccentColor.VIOLET_NEBULA -> AccentViolet
                        }
                        val selected = settings.accentColor == accent
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { viewModel.setAccentColor(accent) }
                                .testTag("settings_accent_${accent.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 36.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .then(
                                        if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        else Modifier,
                                    ),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(strings.wallpaperLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(WallpaperPreset.COCKPIT, WallpaperPreset.AURORA, WallpaperPreset.DAYLIGHT).forEach { preset ->
                        FilterChip(
                            selected = settings.wallpaperPreset == preset,
                            onClick = { viewModel.setWallpaperPreset(preset) },
                            label = { Text(strings.wallpaperLabel(preset)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_pick_wallpaper_button"),
                ) {
                    Icon(Icons.Rounded.Image, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.pickCustomWallpaper)
                }
                SettingsSliderRow(strings.surfaceOpacityLabel, "${(settings.surfaceOpacity * 100).toInt()}%", settings.surfaceOpacity, 0.45f..1.0f) {
                    viewModel.setSurfaceOpacity(it)
                }
                SettingsSliderRow(strings.iconSizeLabel, "${settings.iconSizeDp} dp", settings.iconSizeDp.toFloat(), 40f..72f) {
                    viewModel.setIconSizeDp(it.toInt())
                }
                SettingsSliderRow(strings.iconRadiusLabel, "${settings.iconCornerRadiusDp} dp", settings.iconCornerRadiusDp.toFloat(), 6f..32f) {
                    viewModel.setIconCornerRadiusDp(it.toInt())
                }
                SettingsSliderRow(strings.cardRadiusLabel, "${settings.cardCornerRadiusDp} dp", settings.cardCornerRadiusDp.toFloat(), 8f..28f) {
                    viewModel.setCardCornerRadiusDp(it.toInt())
                }
                Text(strings.clockStyleLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClockStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.clockStyle == style,
                            onClick = { viewModel.setClockStyle(style) },
                            label = { Text(strings.clockStyleLabel(style)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }

        // B. Layout & Dock
        item {
            SettingsCard(settings, strings.settingsLayout, Icons.Rounded.DashboardCustomize) {
                Text(strings.dockPositionLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DockPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = settings.dockPosition == pos,
                            onClick = { viewModel.setDockPosition(pos) },
                            label = { Text(strings.dockPositionLabel(pos)) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("settings_dock_${pos.id}"),
                        )
                    }
                }
                SettingsSliderRow(strings.dockHeightLabel, "${settings.dockHeightDp} dp", settings.dockHeightDp.toFloat(), 58f..92f) {
                    viewModel.setDockHeightDp(it.toInt())
                }
                Text(strings.densityLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopDensity.entries.forEach { density ->
                        FilterChip(
                            selected = settings.density == density,
                            onClick = { viewModel.setDensity(density) },
                            label = { Text(strings.densityLabel(density)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Text(strings.drawerDefaultLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.drawerLayout == DrawerLayoutMode.GRID,
                        onClick = { viewModel.setDrawerLayout(DrawerLayoutMode.GRID) },
                        label = { Text("Grid") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    FilterChip(
                        selected = settings.drawerLayout == DrawerLayoutMode.LIST,
                        onClick = { viewModel.setDrawerLayout(DrawerLayoutMode.LIST) },
                        label = { Text("List") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        // C. Automotive Behavior
        item {
            SettingsCard(settings, strings.settingsAutomotive, Icons.Rounded.DirectionsCar) {
                SettingsToggleRow(strings.driveModeLabel, settings.drivingSafeMode) { viewModel.setDrivingSafeMode(it) }
                SettingsToggleRow(strings.autoCarModeLabel, settings.autoCarModeSwitch) { viewModel.setAutoCarModeSwitch(it) }
                SettingsToggleRow(strings.confirmDistractingLabel, settings.confirmDistractingActions) { viewModel.setConfirmDistracting(it) }
                Text(strings.startupTabLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(DexTab.DESKTOP, DexTab.APPS, DexTab.GUIDE).forEach { tab ->
                        FilterChip(
                            selected = settings.startupTab == tab,
                            onClick = { viewModel.setStartupTab(tab) },
                            label = {
                                Text(
                                    when (tab) {
                                        DexTab.DESKTOP -> strings.tabDesktop
                                        DexTab.APPS -> strings.tabApps
                                        DexTab.GUIDE -> strings.tabGuide
                                        else -> tab.name
                                    },
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }

        // D. Connectivity & Live Diagnostics
        item {
            val d = state.diagnostics
            SettingsCard(settings, strings.settingsConnectivity, Icons.Rounded.Bluetooth) {
                TelemetryRow("Android Auto", if (strings.isPersian) d.carConnectionLabelFa else d.carConnectionLabelEn)
                TelemetryRow("Network", if (strings.isPersian) d.networkLabelFa else d.networkLabelEn)
                TelemetryRow("Bluetooth", if (strings.isPersian) d.bluetoothStateFa else d.bluetoothStateEn)
                TelemetryRow("Displays", "${d.displayCount} (${d.primaryResolution})")
                TelemetryRow("External Display", d.externalDisplayName ?: "None")
                TelemetryRow("Battery", if (d.batteryPercent >= 0) "${d.batteryPercent}%${if (d.isCharging) " ⚡" else ""}" else "—")
                FilledTonalButton(
                    onClick = { viewModel.refreshDiagnostics() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_refresh_diag_button"),
                ) {
                    Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.runDiagnosticsCheck)
                }
            }
        }

        // E. Audio & Media
        item {
            SettingsCard(settings, strings.settingsAudio, Icons.Rounded.AudioFile) {
                SettingsToggleRow(strings.showMediaWidgetLabel, settings.showMediaWidget) { viewModel.setShowMediaWidget(it) }
                SettingsSliderRow(
                    label = strings.volumeLabel,
                    valueText = "${state.diagnostics.musicVolumePercent}%",
                    value = state.diagnostics.musicVolumePercent.toFloat(),
                    range = 0f..100f,
                    onValueChange = { viewModel.setVolumePercent(it.toInt()) },
                )
            }
        }

        // F. Apps, Workspace Profiles & Backup
        item {
            SettingsCard(settings, strings.settingsApps, Icons.Rounded.Apps) {
                OutlinedButton(
                    onClick = { viewModel.resetHiddenApps() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text("${strings.resetHiddenApps} (${settings.hiddenAppIds.size})")
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(strings.workspaceProfiles, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                settings.profiles.forEach { profile: WorkspaceProfile ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profile.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${strings.themeLabel(profile.themeMode)} · ${strings.dockPositionLabel(profile.dockPosition)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilledTonalButton(
                                    onClick = { viewModel.applyWorkspaceProfile(profile) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(strings.applyProfile)
                                }
                                if (settings.profiles.size > 1) {
                                    IconButton(onClick = { viewModel.deleteWorkspaceProfile(profile.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.deleteProfile)
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newProfileName,
                        onValueChange = { newProfileName = it },
                        placeholder = { Text(strings.profileNameHint) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("settings_profile_name_input"),
                    )
                    Button(
                        onClick = {
                            if (newProfileName.isNotBlank()) {
                                viewModel.saveWorkspaceProfile(newProfileName)
                                newProfileName = ""
                            }
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_save_profile_button"),
                    ) {
                        Icon(Icons.Rounded.Save, null, Modifier.size(18.dp))
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(
                        onClick = { viewModel.openExportBackup() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_export_backup"),
                    ) {
                        Icon(Icons.Rounded.Upload, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.exportBackup, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { viewModel.openImportBackup() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_import_backup"),
                    ) {
                        Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.importBackup, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.resetAllDefaults() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_reset_defaults"),
                ) {
                    Icon(Icons.Rounded.Restore, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.resetDefaults)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingsCard(
    settings: com.example.core.model.DexSettings,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    DexGlassCard(settings = settings, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun SettingsToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingsSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueText, style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMonoFontFamily)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMonoFontFamily)
    }
}
