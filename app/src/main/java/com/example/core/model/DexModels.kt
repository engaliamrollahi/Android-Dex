package com.example.core.model

enum class DexTab {
    DESKTOP,
    APPS,
    ASSISTANT,
    GUIDE,
    SETTINGS,
    ABOUT,
}

enum class EnvironmentMode {
    ANDROID_AUTO_PROJECTION,
    EXTERNAL_DISPLAY_DESKTOP,
    STANDALONE_PHONE_DESKTOP,
    DRIVING_SAFE_MODE,
}

enum class AppCompatibility {
    OFFICIAL_CAR_TEMPLATE,
    DESKTOP_COMPATIBLE,
    PHONE_SIDE_ONLY,
    UNSUPPORTED,
}

enum class AppCategory {
    ALL,
    NAVIGATION,
    MEDIA,
    COMMUNICATION,
    PRODUCTIVITY,
    UTILITIES,
    SYSTEM,
}

enum class DexThemeMode(val id: String) {
    DARK("dark"),
    LIGHT("light"),
    AMOLED("amoled"),
    AUTO("auto"),
    ;

    companion object {
        fun fromId(id: String?): DexThemeMode = entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class AccentColor(val id: String) {
    ELECTRIC_CYAN("cyan"),
    SAPPHIRE_BLUE("sapphire"),
    EMERALD_PULSE("emerald"),
    AMBER_SIGNAL("amber"),
    VIOLET_NEBULA("violet"),
    ;

    companion object {
        fun fromId(id: String?): AccentColor = entries.firstOrNull { it.id == id } ?: ELECTRIC_CYAN
    }
}

enum class WallpaperPreset(val id: String) {
    COCKPIT("cockpit"),
    AURORA("aurora"),
    DAYLIGHT("daylight"),
    CUSTOM("custom"),
    ;

    companion object {
        fun fromId(id: String?): WallpaperPreset = entries.firstOrNull { it.id == id } ?: COCKPIT
    }
}

enum class DockPosition(val id: String) {
    BOTTOM("bottom"),
    LEFT_RAIL("left_rail"),
    ;

    companion object {
        fun fromId(id: String?): DockPosition = entries.firstOrNull { it.id == id } ?: BOTTOM
    }
}

enum class ClockStyle(val id: String) {
    WIDE_COCKPIT("wide"),
    MINIMAL_DIGITAL("minimal"),
    COMPACT_STATUS("compact"),
    ;

    companion object {
        fun fromId(id: String?): ClockStyle = entries.firstOrNull { it.id == id } ?: WIDE_COCKPIT
    }
}

enum class AppLanguage(val id: String) {
    ENGLISH("en"),
    PERSIAN("fa"),
    ;

    companion object {
        fun fromId(id: String?): AppLanguage = entries.firstOrNull { it.id == id } ?: ENGLISH
    }
}

enum class DrawerLayoutMode(val id: String) {
    GRID("grid"),
    LIST("list"),
    ;

    companion object {
        fun fromId(id: String?): DrawerLayoutMode = entries.firstOrNull { it.id == id } ?: GRID
    }
}

enum class DesktopDensity(val id: String) {
    COMPACT("compact"),
    BALANCED("balanced"),
    SPACIOUS("spacious"),
    ;

    companion object {
        fun fromId(id: String?): DesktopDensity = entries.firstOrNull { it.id == id } ?: BALANCED
    }
}

enum class PlayUpdateMode(val id: String) {
    FLEXIBLE("flexible"),
    IMMEDIATE("immediate"),
    ;

    companion object {
        fun fromId(id: String?): PlayUpdateMode = entries.firstOrNull { it.id == id } ?: FLEXIBLE
    }
}

enum class DesktopWindowId {
    MEDIA_DECK,
    DIAGNOSTICS,
    COMPATIBILITY_MATRIX,
    QUICK_ACTIONS,
}

data class DesktopWindowState(
    val id: DesktopWindowId,
    val isOpen: Boolean = false,
    val isMinimized: Boolean = false,
    val isExpanded: Boolean = false,
)

data class CatalogApp(
    val id: String,
    val label: String,
    val packageName: String,
    val category: AppCategory,
    val compatibility: AppCompatibility,
    val descriptionEn: String,
    val descriptionFa: String,
    val fallbackUrl: String? = null,
    val launchUri: String? = null,
    val isSystemShortcut: Boolean = false,
    val isInstalled: Boolean = true,
)

data class WorkspaceProfile(
    val id: String,
    val name: String,
    val themeMode: DexThemeMode,
    val accentColor: AccentColor,
    val density: DesktopDensity,
    val dockPosition: DockPosition,
    val wallpaperPreset: WallpaperPreset,
    val drivingSafeMode: Boolean,
    val pinnedAppIds: List<String>,
)

data class DexSettings(
    val themeMode: DexThemeMode = DexThemeMode.DARK,
    val accentColor: AccentColor = AccentColor.ELECTRIC_CYAN,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.COCKPIT,
    val customWallpaperUri: String? = null,
    val surfaceOpacity: Float = 0.86f,
    val iconSizeDp: Int = 52,
    val iconCornerRadiusDp: Int = 16,
    val fontScale: Float = 1.0f,
    val cardCornerRadiusDp: Int = 20,
    val dockHeightDp: Int = 72,
    val dockPosition: DockPosition = DockPosition.BOTTOM,
    val clockStyle: ClockStyle = ClockStyle.WIDE_COCKPIT,
    val drawerLayout: DrawerLayoutMode = DrawerLayoutMode.GRID,
    val density: DesktopDensity = DesktopDensity.BALANCED,
    val reducedMotion: Boolean = false,
    val drivingSafeMode: Boolean = false,
    val autoCarModeSwitch: Boolean = true,
    val highContrast: Boolean = false,
    val largeButtonMode: Boolean = false,
    val confirmDistractingActions: Boolean = true,
    val showMediaWidget: Boolean = true,
    val startupTab: DexTab = DexTab.DESKTOP,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val pinnedAppIds: List<String> = DEFAULT_PINNED_APPS,
    val favoriteAppIds: Set<String> = setOf("shortcut_maps", "shortcut_media", "shortcut_dialer"),
    val hiddenAppIds: Set<String> = emptySet(),
    val recentAppIds: List<String> = listOf("shortcut_maps", "shortcut_media"),
    val profiles: List<WorkspaceProfile> = DEFAULT_PROFILES,
    val autoCheckPlayUpdates: Boolean = true,
    val preferredUpdateMode: PlayUpdateMode = PlayUpdateMode.FLEXIBLE,
) {
    companion object {
        const val APP_VERSION_NAME = "1.3.0"
        const val APP_VERSION_CODE = 4
        val DEFAULT_PINNED_APPS = listOf(
            "shortcut_maps",
            "shortcut_media",
            "shortcut_dialer",
            "shortcut_messages",
            "shortcut_browser",
            "shortcut_settings",
        )
        val DEFAULT_PROFILES = listOf(
            WorkspaceProfile(
                id = "profile_commute",
                name = "Daily Commute",
                themeMode = DexThemeMode.DARK,
                accentColor = AccentColor.ELECTRIC_CYAN,
                density = DesktopDensity.BALANCED,
                dockPosition = DockPosition.BOTTOM,
                wallpaperPreset = WallpaperPreset.COCKPIT,
                drivingSafeMode = true,
                pinnedAppIds = DEFAULT_PINNED_APPS,
            ),
            WorkspaceProfile(
                id = "profile_night_amoled",
                name = "Night Highway AMOLED",
                themeMode = DexThemeMode.AMOLED,
                accentColor = AccentColor.EMERALD_PULSE,
                density = DesktopDensity.SPACIOUS,
                dockPosition = DockPosition.BOTTOM,
                wallpaperPreset = WallpaperPreset.AURORA,
                drivingSafeMode = true,
                pinnedAppIds = DEFAULT_PINNED_APPS,
            ),
            WorkspaceProfile(
                id = "profile_parked_dex",
                name = "Parked Desktop",
                themeMode = DexThemeMode.DARK,
                accentColor = AccentColor.SAPPHIRE_BLUE,
                density = DesktopDensity.COMPACT,
                dockPosition = DockPosition.LEFT_RAIL,
                wallpaperPreset = WallpaperPreset.COCKPIT,
                drivingSafeMode = false,
                pinnedAppIds = DEFAULT_PINNED_APPS,
            ),
        )
    }
}

data class EnvironmentDiagnostics(
    val carConnectionType: Int = 0, // 0 = unknown/none, 1 = native AAOS, 2 = projection
    val carConnectionLabelEn: String = "Standalone Phone",
    val carConnectionLabelFa: String = "گوشی مستقل",
    val isCarUiMode: Boolean = false,
    val displayCount: Int = 1,
    val externalDisplayName: String? = null,
    val primaryResolution: String = "—",
    val rotationDegrees: Int = 0,
    val batteryPercent: Int = -1,
    val isCharging: Boolean = false,
    val networkLabelEn: String = "Offline",
    val networkLabelFa: String = "آفلاین",
    val isWifiConnected: Boolean = false,
    val bluetoothStateEn: String = "Unknown",
    val bluetoothStateFa: String = "نامشخص",
    val isBluetoothEnabled: Boolean = false,
    val musicVolumePercent: Int = 50,
    val isMusicActive: Boolean = false,
    val sdkInt: Int = 0,
    val deviceModel: String = "",
    val hasCarAppServiceRegistered: Boolean = true,
)
