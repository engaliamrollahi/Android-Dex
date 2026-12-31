package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.model.AccentColor
import com.example.core.model.AppLanguage
import com.example.core.model.DexThemeMode

private fun accentPair(accent: AccentColor, isDark: Boolean): Pair<Color, Color> = when (accent) {
    AccentColor.ELECTRIC_CYAN -> if (isDark) AccentCyan to AccentCyanDeep else AccentCyanDeep to AccentCyan
    AccentColor.SAPPHIRE_BLUE -> if (isDark) AccentSapphire to AccentSapphireDeep else AccentSapphireDeep to AccentSapphire
    AccentColor.EMERALD_PULSE -> if (isDark) AccentEmerald to AccentEmeraldDeep else AccentEmeraldDeep to AccentEmerald
    AccentColor.AMBER_SIGNAL -> if (isDark) AccentAmber to AccentAmberDeep else AccentAmberDeep to AccentAmber
    AccentColor.VIOLET_NEBULA -> if (isDark) AccentViolet to AccentVioletDeep else AccentVioletDeep to AccentViolet
}

private fun buildColorScheme(
    themeMode: DexThemeMode,
    accent: AccentColor,
    systemDark: Boolean,
    highContrast: Boolean,
): ColorScheme {
    val useDark = when (themeMode) {
        DexThemeMode.DARK, DexThemeMode.AMOLED -> true
        DexThemeMode.LIGHT -> false
        DexThemeMode.AUTO -> systemDark
    }
    val (primary, secondary) = accentPair(accent, useDark)
    return if (useDark) {
        val amoled = themeMode == DexThemeMode.AMOLED
        darkColorScheme(
            primary = primary,
            onPrimary = if (useDark && accent == AccentColor.AMBER_SIGNAL) Color(0xFF14110A) else Color(0xFF04131A),
            primaryContainer = primary.copy(alpha = if (highContrast) 0.28f else 0.18f),
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = if (amoled) AmoledElevated else CockpitElevated,
            onSecondaryContainer = CockpitTextPrimary,
            tertiary = StatusOfficialGreen,
            background = if (amoled) AmoledBlack else CockpitObsidian,
            onBackground = if (highContrast) Color.White else CockpitTextPrimary,
            surface = if (amoled) AmoledSurface else CockpitSlate,
            onSurface = if (highContrast) Color.White else CockpitTextPrimary,
            surfaceVariant = if (amoled) AmoledElevated else CockpitElevated,
            onSurfaceVariant = if (highContrast) Color(0xFFD9E4F5) else CockpitTextSecondary,
            surfaceContainerLowest = if (amoled) AmoledBlack else CockpitObsidian,
            surfaceContainerLow = if (amoled) AmoledSurface else CockpitSlate,
            surfaceContainer = if (amoled) AmoledElevated else CockpitElevated,
            surfaceContainerHigh = if (amoled) Color(0xFF182231) else CockpitHigh,
            outline = if (highContrast) Color(0xFF6B85AD) else if (amoled) AmoledBorder else CockpitBorder,
            outlineVariant = if (amoled) AmoledBorder else CockpitBorder.copy(alpha = 0.65f),
            error = StatusUnsupportedCoral,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.14f),
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = DaylightElevated,
            onSecondaryContainer = DaylightTextPrimary,
            tertiary = StatusOfficialGreen,
            background = DaylightBase,
            onBackground = if (highContrast) Color.Black else DaylightTextPrimary,
            surface = DaylightSurface,
            onSurface = if (highContrast) Color.Black else DaylightTextPrimary,
            surfaceVariant = DaylightElevated,
            onSurfaceVariant = if (highContrast) Color(0xFF1E293B) else DaylightTextSecondary,
            surfaceContainerLowest = DaylightSurface,
            surfaceContainerLow = DaylightBase,
            surfaceContainer = DaylightSurface,
            surfaceContainerHigh = DaylightElevated,
            outline = if (highContrast) Color(0xFF475569) else DaylightBorder,
            outlineVariant = DaylightBorder.copy(alpha = 0.7f),
            error = Color(0xFFDC2626),
            onError = Color.White,
        )
    }
}

@Composable
fun AndroidDexTheme(
    themeMode: DexThemeMode = DexThemeMode.DARK,
    accentColor: AccentColor = AccentColor.ELECTRIC_CYAN,
    language: AppLanguage = AppLanguage.ENGLISH,
    fontScaleFactor: Float = 1.0f,
    cardCornerRadiusDp: Int = 20,
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val isPersian = language == AppLanguage.PERSIAN
    val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr
    val colorScheme = buildColorScheme(themeMode, accentColor, systemDark, highContrast)
    val radius = cardCornerRadiusDp.coerceIn(8, 28)
    val shapes = Shapes(
        small = RoundedCornerShape((radius * 0.5f).dp),
        medium = RoundedCornerShape((radius * 0.8f).dp),
        large = RoundedCornerShape(radius.dp),
        extraLarge = RoundedCornerShape((radius + 6).dp),
    )
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildDexTypography(isPersian = isPersian, scaleFactor = fontScaleFactor),
            shapes = shapes,
            content = content,
        )
    }
}
