package com.example.ui.desktop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.AppLanguage
import com.example.core.model.DexThemeMode
import com.example.core.model.WorkspaceProfile
import com.example.core.strings.DexStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsPanel(
    state: DexUiState,
    strings: DexStrings,
    onClose: () -> Unit,
    onThemeSelect: (DexThemeMode) -> Unit,
    onToggleDrivingMode: (Boolean) -> Unit,
    onLanguageSelect: (AppLanguage) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onApplyProfile: (WorkspaceProfile) -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .testTag("quick_settings_panel"),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.quickSettingsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_quick_settings_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                }
            }

            // Driving Safe Mode toggle
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = if (state.settings.drivingSafeMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        )
                        Column {
                            Text(strings.driveModeLabel, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (state.settings.drivingSafeMode) strings.driveModeOn else strings.driveModeOff,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = state.settings.drivingSafeMode,
                        onCheckedChange = onToggleDrivingMode,
                        modifier = Modifier.testTag("quick_drive_mode_switch"),
                    )
                }
            }

            // Theme chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.switchTheme, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DexThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.settings.themeMode == mode,
                            onClick = { onThemeSelect(mode) },
                            label = { Text(strings.themeLabel(mode)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (mode == DexThemeMode.LIGHT) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )
                    }
                }
            }

            // Language switch
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.switchLanguage, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.settings.language == AppLanguage.ENGLISH,
                        onClick = { onLanguageSelect(AppLanguage.ENGLISH) },
                        label = { Text("English (LTR)") },
                        leadingIcon = { Icon(Icons.Rounded.Language, null, Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("quick_lang_en"),
                    )
                    FilterChip(
                        selected = state.settings.language == AppLanguage.PERSIAN,
                        onClick = { onLanguageSelect(AppLanguage.PERSIAN) },
                        label = { Text("فارسی (RTL)") },
                        leadingIcon = { Icon(Icons.Rounded.Language, null, Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("quick_lang_fa"),
                    )
                }
            }

            // Volume slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.VolumeUp, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(strings.volumeLabel, style = MaterialTheme.typography.labelLarge)
                    }
                    Text("${state.diagnostics.musicVolumePercent}%", style = MaterialTheme.typography.labelMedium)
                }
                Slider(
                    value = state.diagnostics.musicVolumePercent.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                )
            }

            // Workspace profiles quick apply
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.workspaceProfiles, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.settings.profiles.take(4).forEach { profile ->
                        FilterChip(
                            selected = false,
                            onClick = { onApplyProfile(profile) },
                            label = { Text(profile.name) },
                        )
                    }
                }
            }

            Button(
                onClick = onOpenDiagnostics,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("quick_open_diagnostics_button"),
            ) {
                Icon(Icons.Rounded.MonitorHeart, null, Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(strings.openDiagnostics)
            }
        }
    }
}
