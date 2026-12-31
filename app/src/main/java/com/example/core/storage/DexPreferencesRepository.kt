package com.example.core.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.dexDataStore: DataStore<Preferences> by preferencesDataStore(name = "android_dex_prefs")

class DexPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val SURFACE_OPACITY = floatPreferencesKey("surface_opacity")
        val ICON_SIZE_DP = intPreferencesKey("icon_size_dp")
        val ICON_CORNER_RADIUS_DP = intPreferencesKey("icon_corner_radius_dp")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val CARD_CORNER_RADIUS_DP = intPreferencesKey("card_corner_radius_dp")
        val DOCK_HEIGHT_DP = intPreferencesKey("dock_height_dp")
        val DOCK_POSITION = stringPreferencesKey("dock_position")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val DRAWER_LAYOUT = stringPreferencesKey("drawer_layout")
        val DENSITY = stringPreferencesKey("density")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val DRIVING_SAFE_MODE = booleanPreferencesKey("driving_safe_mode")
        val AUTO_CAR_MODE_SWITCH = booleanPreferencesKey("auto_car_mode_switch")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGE_BUTTON_MODE = booleanPreferencesKey("large_button_mode")
        val CONFIRM_DISTRACTING = booleanPreferencesKey("confirm_distracting")
        val SHOW_MEDIA_WIDGET = booleanPreferencesKey("show_media_widget")
        val STARTUP_TAB = stringPreferencesKey("startup_tab")
        val LANGUAGE = stringPreferencesKey("language")
        val PINNED_APP_IDS = stringPreferencesKey("pinned_app_ids_csv")
        val FAVORITE_APP_IDS = stringSetPreferencesKey("favorite_app_ids")
        val HIDDEN_APP_IDS = stringSetPreferencesKey("hidden_app_ids")
        val RECENT_APP_IDS = stringPreferencesKey("recent_app_ids_csv")
        val PROFILES_JSON = stringPreferencesKey("workspace_profiles_json")
        val AUTO_CHECK_PLAY_UPDATES = booleanPreferencesKey("auto_check_play_updates")
        val PREFERRED_UPDATE_MODE = stringPreferencesKey("preferred_update_mode")
    }

    val settingsFlow: Flow<DexSettings> = context.dexDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { prefs -> prefs.toDexSettings() }

    suspend fun updateSettings(transform: (DexSettings) -> DexSettings) {
        context.dexDataStore.edit { prefs ->
            val updated = transform(prefs.toDexSettings())
            prefs.applyDexSettings(updated)
        }
    }

    suspend fun resetDefaults() {
        context.dexDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    fun exportToJson(settings: DexSettings): String {
        val root = JSONObject().apply {
            put("app", "Android Dex")
            put("version", DexSettings.APP_VERSION_NAME)
            put("versionCode", DexSettings.APP_VERSION_CODE)
            put("themeMode", settings.themeMode.id)
            put("accentColor", settings.accentColor.id)
            put("wallpaperPreset", settings.wallpaperPreset.id)
            put("surfaceOpacity", settings.surfaceOpacity.toDouble())
            put("iconSizeDp", settings.iconSizeDp)
            put("iconCornerRadiusDp", settings.iconCornerRadiusDp)
            put("fontScale", settings.fontScale.toDouble())
            put("cardCornerRadiusDp", settings.cardCornerRadiusDp)
            put("dockHeightDp", settings.dockHeightDp)
            put("dockPosition", settings.dockPosition.id)
            put("clockStyle", settings.clockStyle.id)
            put("drawerLayout", settings.drawerLayout.id)
            put("density", settings.density.id)
            put("reducedMotion", settings.reducedMotion)
            put("drivingSafeMode", settings.drivingSafeMode)
            put("autoCarModeSwitch", settings.autoCarModeSwitch)
            put("highContrast", settings.highContrast)
            put("largeButtonMode", settings.largeButtonMode)
            put("confirmDistractingActions", settings.confirmDistractingActions)
            put("showMediaWidget", settings.showMediaWidget)
            put("startupTab", settings.startupTab.name)
            put("language", settings.language.id)
            put("pinnedAppIds", JSONArray(settings.pinnedAppIds))
            put("favoriteAppIds", JSONArray(settings.favoriteAppIds.toList()))
            put("hiddenAppIds", JSONArray(settings.hiddenAppIds.toList()))
            put("profiles", serializeProfiles(settings.profiles))
            put("autoCheckPlayUpdates", settings.autoCheckPlayUpdates)
            put("preferredUpdateMode", settings.preferredUpdateMode.id)
        }
        return root.toString(2)
    }

    fun parseBackupJson(raw: String, current: DexSettings): Result<DexSettings> = runCatching {
        val trimmed = raw.trim()
        require(trimmed.startsWith("{") && trimmed.length <= 64_000) { "Invalid JSON payload" }
        val json = JSONObject(trimmed)
        val pinned = json.optJSONArray("pinnedAppIds")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }
        }?.takeIf { it.isNotEmpty() } ?: current.pinnedAppIds

        val favorites = json.optJSONArray("favoriteAppIds")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }.toSet()
        } ?: current.favoriteAppIds

        val hidden = json.optJSONArray("hiddenAppIds")?.let { arr ->
            (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }.toSet()
        } ?: current.hiddenAppIds

        val startupTab = runCatching {
            DexTab.valueOf(json.optString("startupTab", current.startupTab.name))
        }.getOrDefault(current.startupTab)

        val profiles = json.optJSONArray("profiles")?.toString()?.let { deserializeProfiles(it) }
            ?.takeIf { it.isNotEmpty() } ?: current.profiles

        current.copy(
            themeMode = DexThemeMode.fromId(json.optString("themeMode", current.themeMode.id)),
            accentColor = AccentColor.fromId(json.optString("accentColor", current.accentColor.id)),
            wallpaperPreset = WallpaperPreset.fromId(json.optString("wallpaperPreset", current.wallpaperPreset.id)).let {
                if (it == WallpaperPreset.CUSTOM && current.customWallpaperUri.isNullOrBlank()) WallpaperPreset.COCKPIT else it
            },
            surfaceOpacity = json.optDouble("surfaceOpacity", current.surfaceOpacity.toDouble()).toFloat().coerceIn(0.45f, 1.0f),
            iconSizeDp = json.optInt("iconSizeDp", current.iconSizeDp).coerceIn(40, 72),
            iconCornerRadiusDp = json.optInt("iconCornerRadiusDp", current.iconCornerRadiusDp).coerceIn(6, 32),
            fontScale = json.optDouble("fontScale", current.fontScale.toDouble()).toFloat().coerceIn(0.85f, 1.35f),
            cardCornerRadiusDp = json.optInt("cardCornerRadiusDp", current.cardCornerRadiusDp).coerceIn(8, 28),
            dockHeightDp = json.optInt("dockHeightDp", current.dockHeightDp).coerceIn(58, 92),
            dockPosition = DockPosition.fromId(json.optString("dockPosition", current.dockPosition.id)),
            clockStyle = ClockStyle.fromId(json.optString("clockStyle", current.clockStyle.id)),
            drawerLayout = DrawerLayoutMode.fromId(json.optString("drawerLayout", current.drawerLayout.id)),
            density = DesktopDensity.fromId(json.optString("density", current.density.id)),
            reducedMotion = json.optBoolean("reducedMotion", current.reducedMotion),
            drivingSafeMode = json.optBoolean("drivingSafeMode", current.drivingSafeMode),
            autoCarModeSwitch = json.optBoolean("autoCarModeSwitch", current.autoCarModeSwitch),
            highContrast = json.optBoolean("highContrast", current.highContrast),
            largeButtonMode = json.optBoolean("largeButtonMode", current.largeButtonMode),
            confirmDistractingActions = json.optBoolean("confirmDistractingActions", current.confirmDistractingActions),
            showMediaWidget = json.optBoolean("showMediaWidget", current.showMediaWidget),
            startupTab = startupTab,
            language = AppLanguage.fromId(json.optString("language", current.language.id)),
            pinnedAppIds = pinned.distinct(),
            favoriteAppIds = favorites,
            hiddenAppIds = hidden,
            profiles = profiles,
            autoCheckPlayUpdates = json.optBoolean("autoCheckPlayUpdates", current.autoCheckPlayUpdates),
            preferredUpdateMode = PlayUpdateMode.fromId(json.optString("preferredUpdateMode", current.preferredUpdateMode.id)),
        )
    }

    private fun Preferences.toDexSettings(): DexSettings {
        val pinnedCsv = this[Keys.PINNED_APP_IDS]
        val pinned = pinnedCsv?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
            ?: DexSettings.DEFAULT_PINNED_APPS
        val recentCsv = this[Keys.RECENT_APP_IDS]
        val recent = recentCsv?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
            ?: listOf("shortcut_maps", "shortcut_media")
        val startupTab = runCatching {
            DexTab.valueOf(this[Keys.STARTUP_TAB] ?: DexTab.DESKTOP.name)
        }.getOrDefault(DexTab.DESKTOP)
        val profiles = this[Keys.PROFILES_JSON]?.let { deserializeProfiles(it) }
            ?.takeIf { it.isNotEmpty() } ?: DexSettings.DEFAULT_PROFILES

        return DexSettings(
            themeMode = DexThemeMode.fromId(this[Keys.THEME_MODE]),
            accentColor = AccentColor.fromId(this[Keys.ACCENT_COLOR]),
            wallpaperPreset = WallpaperPreset.fromId(this[Keys.WALLPAPER_PRESET]),
            customWallpaperUri = this[Keys.CUSTOM_WALLPAPER_URI],
            surfaceOpacity = (this[Keys.SURFACE_OPACITY] ?: 0.86f).coerceIn(0.45f, 1.0f),
            iconSizeDp = (this[Keys.ICON_SIZE_DP] ?: 52).coerceIn(40, 72),
            iconCornerRadiusDp = (this[Keys.ICON_CORNER_RADIUS_DP] ?: 16).coerceIn(6, 32),
            fontScale = (this[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            cardCornerRadiusDp = (this[Keys.CARD_CORNER_RADIUS_DP] ?: 20).coerceIn(8, 28),
            dockHeightDp = (this[Keys.DOCK_HEIGHT_DP] ?: 72).coerceIn(58, 92),
            dockPosition = DockPosition.fromId(this[Keys.DOCK_POSITION]),
            clockStyle = ClockStyle.fromId(this[Keys.CLOCK_STYLE]),
            drawerLayout = DrawerLayoutMode.fromId(this[Keys.DRAWER_LAYOUT]),
            density = DesktopDensity.fromId(this[Keys.DENSITY]),
            reducedMotion = this[Keys.REDUCED_MOTION] ?: false,
            drivingSafeMode = this[Keys.DRIVING_SAFE_MODE] ?: false,
            autoCarModeSwitch = this[Keys.AUTO_CAR_MODE_SWITCH] ?: true,
            highContrast = this[Keys.HIGH_CONTRAST] ?: false,
            largeButtonMode = this[Keys.LARGE_BUTTON_MODE] ?: false,
            confirmDistractingActions = this[Keys.CONFIRM_DISTRACTING] ?: true,
            showMediaWidget = this[Keys.SHOW_MEDIA_WIDGET] ?: true,
            startupTab = startupTab,
            language = AppLanguage.fromId(this[Keys.LANGUAGE]),
            pinnedAppIds = pinned,
            favoriteAppIds = this[Keys.FAVORITE_APP_IDS] ?: setOf("shortcut_maps", "shortcut_media", "shortcut_dialer"),
            hiddenAppIds = this[Keys.HIDDEN_APP_IDS] ?: emptySet(),
            recentAppIds = recent,
            profiles = profiles,
            autoCheckPlayUpdates = this[Keys.AUTO_CHECK_PLAY_UPDATES] ?: true,
            preferredUpdateMode = PlayUpdateMode.fromId(this[Keys.PREFERRED_UPDATE_MODE]),
        )
    }

    private fun androidx.datastore.preferences.core.MutablePreferences.applyDexSettings(settings: DexSettings) {
        this[Keys.THEME_MODE] = settings.themeMode.id
        this[Keys.ACCENT_COLOR] = settings.accentColor.id
        this[Keys.WALLPAPER_PRESET] = settings.wallpaperPreset.id
        if (settings.customWallpaperUri.isNullOrBlank()) remove(Keys.CUSTOM_WALLPAPER_URI)
        else this[Keys.CUSTOM_WALLPAPER_URI] = settings.customWallpaperUri
        this[Keys.SURFACE_OPACITY] = settings.surfaceOpacity.coerceIn(0.45f, 1.0f)
        this[Keys.ICON_SIZE_DP] = settings.iconSizeDp.coerceIn(40, 72)
        this[Keys.ICON_CORNER_RADIUS_DP] = settings.iconCornerRadiusDp.coerceIn(6, 32)
        this[Keys.FONT_SCALE] = settings.fontScale.coerceIn(0.85f, 1.35f)
        this[Keys.CARD_CORNER_RADIUS_DP] = settings.cardCornerRadiusDp.coerceIn(8, 28)
        this[Keys.DOCK_HEIGHT_DP] = settings.dockHeightDp.coerceIn(58, 92)
        this[Keys.DOCK_POSITION] = settings.dockPosition.id
        this[Keys.CLOCK_STYLE] = settings.clockStyle.id
        this[Keys.DRAWER_LAYOUT] = settings.drawerLayout.id
        this[Keys.DENSITY] = settings.density.id
        this[Keys.REDUCED_MOTION] = settings.reducedMotion
        this[Keys.DRIVING_SAFE_MODE] = settings.drivingSafeMode
        this[Keys.AUTO_CAR_MODE_SWITCH] = settings.autoCarModeSwitch
        this[Keys.HIGH_CONTRAST] = settings.highContrast
        this[Keys.LARGE_BUTTON_MODE] = settings.largeButtonMode
        this[Keys.CONFIRM_DISTRACTING] = settings.confirmDistractingActions
        this[Keys.SHOW_MEDIA_WIDGET] = settings.showMediaWidget
        this[Keys.STARTUP_TAB] = settings.startupTab.name
        this[Keys.LANGUAGE] = settings.language.id
        this[Keys.PINNED_APP_IDS] = settings.pinnedAppIds.distinct().joinToString(",")
        this[Keys.FAVORITE_APP_IDS] = settings.favoriteAppIds
        this[Keys.HIDDEN_APP_IDS] = settings.hiddenAppIds
        this[Keys.RECENT_APP_IDS] = settings.recentAppIds.distinct().take(12).joinToString(",")
        this[Keys.PROFILES_JSON] = serializeProfiles(settings.profiles).toString()
        this[Keys.AUTO_CHECK_PLAY_UPDATES] = settings.autoCheckPlayUpdates
        this[Keys.PREFERRED_UPDATE_MODE] = settings.preferredUpdateMode.id
    }

    private fun serializeProfiles(profiles: List<WorkspaceProfile>): JSONArray = JSONArray().apply {
        profiles.forEach { p ->
            put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("themeMode", p.themeMode.id)
                    put("accentColor", p.accentColor.id)
                    put("density", p.density.id)
                    put("dockPosition", p.dockPosition.id)
                    put("wallpaperPreset", p.wallpaperPreset.id)
                    put("drivingSafeMode", p.drivingSafeMode)
                    put("pinnedAppIds", JSONArray(p.pinnedAppIds))
                },
            )
        }
    }

    private fun deserializeProfiles(raw: String): List<WorkspaceProfile> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { idx ->
            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
            val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val name = obj.optString("name").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val pinned = obj.optJSONArray("pinnedAppIds")?.let { pa ->
                (0 until pa.length()).mapNotNull { j -> pa.optString(j).takeIf { it.isNotBlank() } }
            } ?: DexSettings.DEFAULT_PINNED_APPS
            WorkspaceProfile(
                id = id,
                name = name,
                themeMode = DexThemeMode.fromId(obj.optString("themeMode")),
                accentColor = AccentColor.fromId(obj.optString("accentColor")),
                density = DesktopDensity.fromId(obj.optString("density")),
                dockPosition = DockPosition.fromId(obj.optString("dockPosition")),
                wallpaperPreset = WallpaperPreset.fromId(obj.optString("wallpaperPreset")),
                drivingSafeMode = obj.optBoolean("drivingSafeMode", false),
                pinnedAppIds = pinned,
            )
        }
    }.getOrDefault(emptyList())
}
