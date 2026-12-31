package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.model.AppCategory
import com.example.core.model.AppCompatibility
import com.example.core.model.CatalogApp
import com.example.core.model.DexSettings
import com.example.core.model.DexThemeMode
import com.example.core.model.WallpaperPreset
import com.example.core.strings.DexStrings
import com.example.ui.theme.StatusDesktopBlue
import com.example.ui.theme.StatusOfficialGreen
import com.example.ui.theme.StatusPhoneAmber
import com.example.ui.theme.StatusUnsupportedCoral

@Composable
fun WallpaperBackground(
    settings: DexSettings,
    modifier: Modifier = Modifier,
) {
    val isAmoled = settings.themeMode == DexThemeMode.AMOLED
    val drawableFallback = when (settings.wallpaperPreset) {
        WallpaperPreset.COCKPIT -> R.drawable.img_wallpaper_cockpit
        WallpaperPreset.AURORA -> R.drawable.img_wallpaper_aurora
        WallpaperPreset.DAYLIGHT -> R.drawable.img_wallpaper_daylight
        WallpaperPreset.CUSTOM -> R.drawable.img_wallpaper_cockpit
    }
    val model: Any = if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && !settings.customWallpaperUri.isNullOrBlank()) {
        settings.customWallpaperUri
    } else {
        drawableFallback
    }
    val previewPainter = if (LocalInspectionMode.current && model is Int) painterResource(model) else null

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (!isAmoled || settings.wallpaperPreset == WallpaperPreset.AURORA || settings.wallpaperPreset == WallpaperPreset.CUSTOM) {
            AsyncImage(
                model = model,
                contentDescription = stringResource(R.string.cd_wallpaper),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        val base = MaterialTheme.colorScheme.background
        val topAlpha = if (isAmoled) 0.50f else if (settings.themeMode == DexThemeMode.LIGHT) 0.35f else 0.42f
        val bottomAlpha = if (isAmoled) 0.72f else if (settings.themeMode == DexThemeMode.LIGHT) 0.55f else 0.70f
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(base.copy(alpha = topAlpha), base.copy(alpha = bottomAlpha)),
                    ),
                ),
        )
    }
}

@Composable
fun DexGlassCard(
    settings: DexSettings,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    highlightBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val alpha = if (settings.highContrast) 0.96f else settings.surfaceOpacity.coerceIn(0.45f, 1.0f)
    val bgColor = MaterialTheme.colorScheme.surface.copy(alpha = alpha)
    val borderColor = when {
        highlightBorder -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
        settings.highContrast -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val shape = RoundedCornerShape(settings.cardCornerRadiusDp.dp)
    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = bgColor,
        shape = shape,
        border = BorderStroke(if (settings.highContrast || highlightBorder) 1.5.dp else 1.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

fun appIconFor(app: CatalogApp): ImageVector = when (app.id) {
    "shortcut_maps" -> Icons.Rounded.Navigation
    "shortcut_media" -> Icons.Rounded.MusicNote
    "shortcut_dialer" -> Icons.Rounded.Call
    "shortcut_messages" -> Icons.Rounded.Forum
    "shortcut_browser" -> Icons.Rounded.Language
    "shortcut_settings" -> Icons.Rounded.Settings
    "shortcut_video_ref" -> Icons.Rounded.PlayCircle
    else -> when (app.category) {
        AppCategory.NAVIGATION -> Icons.Rounded.Navigation
        AppCategory.MEDIA -> Icons.Rounded.MusicNote
        AppCategory.COMMUNICATION -> Icons.Rounded.Forum
        AppCategory.PRODUCTIVITY -> Icons.Rounded.Widgets
        AppCategory.SYSTEM -> Icons.Rounded.Settings
        AppCategory.UTILITIES, AppCategory.ALL -> Icons.Rounded.Apps
    }
}

fun compatibilityColor(compat: AppCompatibility): Color = when (compat) {
    AppCompatibility.OFFICIAL_CAR_TEMPLATE -> StatusOfficialGreen
    AppCompatibility.DESKTOP_COMPATIBLE -> StatusDesktopBlue
    AppCompatibility.PHONE_SIDE_ONLY -> StatusPhoneAmber
    AppCompatibility.UNSUPPORTED -> StatusUnsupportedCoral
}

fun compatibilityIcon(compat: AppCompatibility): ImageVector = when (compat) {
    AppCompatibility.OFFICIAL_CAR_TEMPLATE -> Icons.Rounded.CheckCircle
    AppCompatibility.DESKTOP_COMPATIBLE -> Icons.Rounded.DesktopWindows
    AppCompatibility.PHONE_SIDE_ONLY -> Icons.Rounded.Smartphone
    AppCompatibility.UNSUPPORTED -> Icons.Rounded.Block
}

@Composable
fun DexAppIconBadge(
    app: CatalogApp,
    sizeDp: Int,
    cornerRadiusDp: Int,
    modifier: Modifier = Modifier,
) {
    val tint = compatibilityColor(app.compatibility)
    val iconSize = (sizeDp * 0.52f).dp
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(cornerRadiusDp.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(tint.copy(alpha = 0.28f), MaterialTheme.colorScheme.surfaceContainerHigh),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = appIconFor(app),
            contentDescription = app.label,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun CompatibilityBadge(
    compatibility: AppCompatibility,
    strings: DexStrings,
    modifier: Modifier = Modifier,
) {
    val color = compatibilityColor(compatibility)
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = compatibilityIcon(compatibility),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = strings.compatibilityLabel(compatibility),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    active: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val bg = if (active) tint.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
    val border = if (active) tint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun LiveIndicatorDot(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color),
    )
}
