package com.example.ui.desktop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.AppCompatibility
import com.example.core.model.CatalogApp
import com.example.core.model.ClockStyle
import com.example.core.model.DesktopDensity
import com.example.core.model.DesktopWindowId
import com.example.core.model.DesktopWindowState
import com.example.core.model.DexTab
import com.example.core.model.EnvironmentMode
import com.example.core.strings.DexStrings
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.DexAppIconBadge
import com.example.ui.components.DexGlassCard
import com.example.ui.components.LiveIndicatorDot
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusDesktopBlue
import com.example.ui.theme.StatusOfficialGreen
import com.example.ui.theme.StatusPhoneAmber
import com.example.ui.theme.StatusUnsupportedCoral
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopScreen(
    state: DexUiState,
    strings: DexStrings,
    onAppClick: (CatalogApp) -> Unit,
    onNavigateTab: (DexTab) -> Unit,
    onToggleDriveMode: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onOpenWindow: (DesktopWindowId) -> Unit,
    onMinimizeWindow: (DesktopWindowId) -> Unit,
    onExpandWindow: (DesktopWindowId) -> Unit,
    onCloseWindow: (DesktopWindowId) -> Unit,
    onRefreshDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val locale = if (strings.isPersian) Locale.forLanguageTag("fa") else Locale.getDefault()
    val timeText = remember(nowMillis, locale) { SimpleDateFormat("HH:mm", locale).format(Date(nowMillis)) }
    val dateText = remember(nowMillis, locale) { SimpleDateFormat("EEE, MMM d", locale).format(Date(nowMillis)) }

    val densitySpacing = when (state.settings.density) {
        DesktopDensity.COMPACT -> 10.dp
        DesktopDensity.BALANCED -> 14.dp
        DesktopDensity.SPACIOUS -> 18.dp
    }
    val pinnedApps = remember(state.catalog, state.settings.pinnedAppIds) {
        val byId = state.catalog.associateBy { it.id }
        state.settings.pinnedAppIds.mapNotNull { byId[it] }
    }
    val recentApps = remember(state.catalog, state.settings.recentAppIds) {
        val byId = state.catalog.associateBy { it.id }
        state.settings.recentAppIds.mapNotNull { byId[it] }.take(5)
    }
    val openWindows = remember(state.windows) { state.windows.filter { it.isOpen && !it.isMinimized } }
    val minimizedWindows = remember(state.windows) { state.windows.filter { it.isOpen && it.isMinimized } }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("desktop_screen_list"),
            contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(densitySpacing),
        ) {
            // Driving safe mode banner
            if (state.settings.drivingSafeMode) {
                item {
                    Surface(
                        color = StatusOfficialGreen.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, StatusOfficialGreen.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.DirectionsCar, null, tint = StatusOfficialGreen)
                            Text(
                                text = strings.drivingSafeBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Hero cockpit dashboard row
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(densitySpacing),
                    ) {
                        HeroClockCard(
                            timeText = timeText,
                            dateText = dateText,
                            state = state,
                            strings = strings,
                            onToggleDriveMode = onToggleDriveMode,
                            onOpenQuickSettings = onOpenQuickSettings,
                            modifier = Modifier.weight(1.25f),
                        )
                        if (state.settings.showMediaWidget) {
                            MediaDeckCard(
                                state = state,
                                strings = strings,
                                onVolumeChange = onVolumeChange,
                                onPrev = onMediaPrev,
                                onPlayPause = onMediaPlayPause,
                                onNext = onMediaNext,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(densitySpacing)) {
                        HeroClockCard(
                            timeText = timeText,
                            dateText = dateText,
                            state = state,
                            strings = strings,
                            onToggleDriveMode = onToggleDriveMode,
                            onOpenQuickSettings = onOpenQuickSettings,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (state.settings.showMediaWidget) {
                            MediaDeckCard(
                                state = state,
                                strings = strings,
                                onVolumeChange = onVolumeChange,
                                onPrev = onMediaPrev,
                                onPlayPause = onMediaPlayPause,
                                onNext = onMediaNext,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Large automotive quick-action tiles
            item {
                val buttonHeight = if (state.settings.largeButtonMode || state.settings.drivingSafeMode) 64.dp else 54.dp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickTileButton(
                        label = strings.navAction,
                        icon = Icons.Rounded.Navigation,
                        tint = StatusOfficialGreen,
                        minHeight = buttonHeight,
                        onClick = { state.catalog.firstOrNull { it.id == "shortcut_maps" }?.let(onAppClick) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tile_nav"),
                    )
                    QuickTileButton(
                        label = strings.phoneAction,
                        icon = Icons.Rounded.Call,
                        tint = StatusDesktopBlue,
                        minHeight = buttonHeight,
                        onClick = { state.catalog.firstOrNull { it.id == "shortcut_dialer" }?.let(onAppClick) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tile_phone"),
                    )
                    QuickTileButton(
                        label = strings.mediaAction,
                        icon = Icons.Rounded.MusicNote,
                        tint = MaterialTheme.colorScheme.primary,
                        minHeight = buttonHeight,
                        onClick = { onOpenWindow(DesktopWindowId.MEDIA_DECK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tile_media"),
                    )
                    QuickTileButton(
                        label = strings.appsAction,
                        icon = Icons.Rounded.Apps,
                        tint = StatusPhoneAmber,
                        minHeight = buttonHeight,
                        onClick = { onNavigateTab(DexTab.APPS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tile_apps"),
                    )
                }
            }

            // Pinned Desktop Shortcuts
            item {
                DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = strings.pinnedDockTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        FilledTonalButton(
                            onClick = { onNavigateTab(DexTab.APPS) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("manage_pinned_button"),
                        ) {
                            Icon(Icons.Rounded.GridView, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.tabApps)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pinnedApps.forEach { app ->
                            DesktopShortcutTile(
                                app = app,
                                iconSizeDp = state.settings.iconSizeDp,
                                cornerRadiusDp = state.settings.iconCornerRadiusDp,
                                strings = strings,
                                onClick = { onAppClick(app) },
                                modifier = Modifier.width(if (isWide) 118.dp else 94.dp),
                            )
                        }
                    }
                }
            }

            // DeX Multi-Panel Workspace Launcher (parked / standalone external desktop mode)
            item {
                DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.openPanelsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = strings.parkedOnlyNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DesktopWindowId.entries.forEach { winId ->
                            val isOpen = state.windows.firstOrNull { it.id == winId }?.isOpen == true
                            val label = windowTitle(winId, strings)
                            val icon = when (winId) {
                                DesktopWindowId.MEDIA_DECK -> Icons.Rounded.MusicNote
                                DesktopWindowId.DIAGNOSTICS -> Icons.Rounded.MonitorHeart
                                DesktopWindowId.COMPATIBILITY_MATRIX -> Icons.Rounded.GridView
                                DesktopWindowId.QUICK_ACTIONS -> Icons.Rounded.Tune
                            }
                            StatusPill(
                                label = label,
                                icon = icon,
                                tint = if (isOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                active = isOpen,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("open_panel_${winId.name.lowercase()}"),
                                onClick = { onOpenWindow(winId) },
                            )
                        }
                    }
                    if (minimizedWindows.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        ) {
                            Text(
                                text = "${strings.minimizedLabel}:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically),
                            )
                            minimizedWindows.forEach { mw ->
                                FilledTonalButton(
                                    onClick = { onOpenWindow(mw.id) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(windowTitle(mw.id, strings))
                                }
                            }
                        }
                    }
                }
            }

            // Active Desktop-Style Window Panels
            if (openWindows.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        openWindows.forEach { win ->
                            DesktopWindowPanel(
                                window = win,
                                state = state,
                                strings = strings,
                                onMinimize = { onMinimizeWindow(win.id) },
                                onExpand = { onExpandWindow(win.id) },
                                onClose = { onCloseWindow(win.id) },
                                onVolumeChange = onVolumeChange,
                                onPrev = onMediaPrev,
                                onPlayPause = onMediaPlayPause,
                                onNext = onMediaNext,
                                onRefreshDiagnostics = onRefreshDiagnostics,
                                onToggleDriveMode = onToggleDriveMode,
                                onNavigateTab = onNavigateTab,
                            )
                        }
                    }
                }
            }

            // Recent Apps Strip
            if (recentApps.isNotEmpty()) {
                item {
                    DexGlassCard(settings = state.settings, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.recentAppsTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            recentApps.forEach { app ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .clickable { onAppClick(app) }
                                        .heightIn(min = 48.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        DexAppIconBadge(app = app, sizeDp = 32, cornerRadiusDp = 10)
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HeroClockCard(
    timeText: String,
    dateText: String,
    state: DexUiState,
    strings: DexStrings,
    onToggleDriveMode: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val envColor = when (state.environmentMode) {
        EnvironmentMode.ANDROID_AUTO_PROJECTION -> StatusOfficialGreen
        EnvironmentMode.EXTERNAL_DISPLAY_DESKTOP -> StatusDesktopBlue
        EnvironmentMode.DRIVING_SAFE_MODE -> StatusPhoneAmber
        EnvironmentMode.STANDALONE_PHONE_DESKTOP -> MaterialTheme.colorScheme.primary
    }
    DexGlassCard(
        settings = state.settings,
        highlightBorder = state.environmentMode == EnvironmentMode.ANDROID_AUTO_PROJECTION,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LiveIndicatorDot(color = envColor)
                    Text(
                        text = strings.environmentModeLabel(state.environmentMode),
                        style = MaterialTheme.typography.labelMedium,
                        color = envColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                when (state.settings.clockStyle) {
                    ClockStyle.WIDE_COCKPIT -> {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "$dateText  ·  ${strings.desktopWelcome}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ClockStyle.MINIMAL_DIGITAL -> {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ClockStyle.COMPACT_STATUS -> {
                        Text(
                            text = strings.desktopWelcome,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "$timeText  ·  $dateText",
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalIconButton(
                    onClick = onOpenQuickSettings,
                    modifier = Modifier.testTag("desktop_quick_settings_button"),
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = strings.quickSettingsTitle)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPill(
                label = "${strings.driveModeLabel}: ${if (state.settings.drivingSafeMode) strings.driveModeOn else strings.driveModeOff}",
                icon = Icons.Rounded.DirectionsCar,
                tint = if (state.settings.drivingSafeMode) StatusOfficialGreen else MaterialTheme.colorScheme.primary,
                active = state.settings.drivingSafeMode,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("toggle_drive_mode_pill"),
                onClick = onToggleDriveMode,
            )
            StatusPill(
                label = if (state.diagnostics.batteryPercent >= 0) "${state.diagnostics.batteryPercent}%" else "Power",
                icon = if (state.diagnostics.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StatusPill(
                label = if (strings.isPersian) state.diagnostics.networkLabelFa else state.diagnostics.networkLabelEn,
                icon = Icons.Rounded.Wifi,
                tint = if (state.diagnostics.isWifiConnected) StatusOfficialGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StatusPill(
                label = if (strings.isPersian) state.diagnostics.bluetoothStateFa else state.diagnostics.bluetoothStateEn,
                icon = Icons.Rounded.Bluetooth,
                tint = if (state.diagnostics.isBluetoothEnabled) StatusDesktopBlue else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MediaDeckCard(
    state: DexUiState,
    strings: DexStrings,
    onVolumeChange: (Int) -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DexGlassCard(settings = state.settings, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Column {
                    Text(strings.mediaDeckTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (state.diagnostics.isMusicActive) strings.mediaPlaying else strings.mediaNoPlayback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrev, modifier = Modifier.testTag("media_prev_button")) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track")
                }
                FilledTonalIconButton(onClick = onPlayPause, modifier = Modifier.testTag("media_play_pause_button")) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play or pause media")
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("media_next_button")) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next track")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.VolumeUp, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = state.diagnostics.musicVolumePercent.toFloat(),
                onValueChange = { onVolumeChange(it.toInt()) },
                valueRange = 0f..100f,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${state.diagnostics.musicVolumePercent}%",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFontFamily,
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.End,
            )
        }
        Text(
            text = strings.mediaHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun QuickTileButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    minHeight: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = minHeight)
            .clickable(onClick = onClick),
        color = tint.copy(alpha = 0.16f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DesktopShortcutTile(
    app: CatalogApp,
    iconSizeDp: Int,
    cornerRadiusDp: Int,
    strings: DexStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DexAppIconBadge(app = app, sizeDp = iconSizeDp, cornerRadiusDp = cornerRadiusDp)
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        CompatibilityBadge(compatibility = app.compatibility, strings = strings)
    }
}

private fun windowTitle(id: DesktopWindowId, strings: DexStrings): String = when (id) {
    DesktopWindowId.MEDIA_DECK -> strings.panelMedia
    DesktopWindowId.DIAGNOSTICS -> strings.panelDiagnostics
    DesktopWindowId.COMPATIBILITY_MATRIX -> strings.panelMatrix
    DesktopWindowId.QUICK_ACTIONS -> strings.panelQuick
}

@Composable
private fun DesktopWindowPanel(
    window: DesktopWindowState,
    state: DexUiState,
    strings: DexStrings,
    onMinimize: () -> Unit,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onRefreshDiagnostics: () -> Unit,
    onToggleDriveMode: () -> Unit,
    onNavigateTab: (DexTab) -> Unit,
) {
    DexGlassCard(
        settings = state.settings,
        highlightBorder = window.isExpanded,
        contentPadding = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (window.isExpanded) Modifier.heightIn(min = 240.dp) else Modifier)
            .testTag("desktop_window_${window.id.name.lowercase()}"),
    ) {
        // DeX window title bar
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
            ) {
                LiveIndicatorDot(MaterialTheme.colorScheme.primary)
                Text(
                    text = windowTitle(window.id, strings),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMinimize) {
                    Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_minimize))
                }
                IconButton(onClick = onExpand) {
                    Icon(
                        if (window.isExpanded) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                        contentDescription = stringResource(R.string.cd_maximize),
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (window.id) {
                DesktopWindowId.MEDIA_DECK -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onPrev) { Icon(Icons.Rounded.SkipPrevious, "Previous") }
                        Button(onClick = onPlayPause, modifier = Modifier.heightIn(min = 48.dp)) {
                            Icon(Icons.Rounded.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.diagnostics.isMusicActive) strings.mediaPlaying else "Play / Pause")
                        }
                        IconButton(onClick = onNext) { Icon(Icons.Rounded.SkipNext, "Next") }
                    }
                    Slider(
                        value = state.diagnostics.musicVolumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..100f,
                    )
                }
                DesktopWindowId.DIAGNOSTICS -> {
                    val d = state.diagnostics
                    DiagRow("Device", d.deviceModel.ifBlank { "Android Device" })
                    DiagRow("Android SDK", "API ${d.sdkInt}")
                    DiagRow("Connection", if (strings.isPersian) d.carConnectionLabelFa else d.carConnectionLabelEn)
                    DiagRow("Displays", "${d.displayCount} (${d.primaryResolution}, ${d.rotationDegrees}°)")
                    DiagRow("External Display", d.externalDisplayName ?: "None detected")
                    DiagRow("CarAppService", if (d.hasCarAppServiceRegistered) "Registered (POI Template)" else "Missing")
                    FilledTonalButton(
                        onClick = onRefreshDiagnostics,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.runDiagnosticsCheck)
                    }
                }
                DesktopWindowId.COMPATIBILITY_MATRIX -> {
                    val counts = AppCompatibility.entries.associateWith { compat ->
                        state.catalog.count { it.compatibility == compat }
                    }
                    DiagRow(strings.compatOfficial, "${counts[AppCompatibility.OFFICIAL_CAR_TEMPLATE] ?: 0} apps", StatusOfficialGreen)
                    DiagRow(strings.compatDesktop, "${counts[AppCompatibility.DESKTOP_COMPATIBLE] ?: 0} apps", StatusDesktopBlue)
                    DiagRow(strings.compatPhoneOnly, "${counts[AppCompatibility.PHONE_SIDE_ONLY] ?: 0} apps", StatusPhoneAmber)
                    DiagRow(strings.compatUnsupported, "${counts[AppCompatibility.UNSUPPORTED] ?: 0} apps", StatusUnsupportedCoral)
                    Button(
                        onClick = { onNavigateTab(DexTab.GUIDE) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(strings.tabGuide)
                    }
                }
                DesktopWindowId.QUICK_ACTIONS -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = onToggleDriveMode,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.DirectionsCar, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.settings.drivingSafeMode) strings.driveModeOn else strings.driveModeOff)
                        }
                        FilledTonalButton(
                            onClick = { onNavigateTab(DexTab.SETTINGS) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.Tune, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.tabSettings)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = JetBrainsMonoFontFamily,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
