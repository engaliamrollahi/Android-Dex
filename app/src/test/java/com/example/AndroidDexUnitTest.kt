package com.example

import com.example.core.catalog.AppCatalogRepository
import com.example.core.model.AppCategory
import com.example.core.model.AppCompatibility
import com.example.core.model.AppLanguage
import com.example.core.model.DexSettings
import com.example.core.model.DexThemeMode
import com.example.core.model.PlayUpdateMode
import com.example.core.strings.getDexStrings
import com.example.core.update.PlayUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidDexUnitTest {

    @Test
    fun versionMetadata_isIncremented() {
        assertTrue(DexSettings.APP_VERSION_CODE >= 4)
        assertEquals("1.3.0", DexSettings.APP_VERSION_NAME)
    }

    @Test
    fun playUpdateFormatting_andModeParsing() {
        assertEquals("0 KB", PlayUpdateManager.formatBytes(0L))
        assertEquals("512 KB", PlayUpdateManager.formatBytes(512L * 1024L))
        assertEquals("2.5 MB", PlayUpdateManager.formatBytes((2.5 * 1024 * 1024).toLong()))
        assertEquals(PlayUpdateMode.FLEXIBLE, PlayUpdateMode.fromId("flexible"))
        assertEquals(PlayUpdateMode.IMMEDIATE, PlayUpdateMode.fromId("immediate"))
        assertEquals(PlayUpdateMode.FLEXIBLE, PlayUpdateMode.fromId("unknown"))
    }

    @Test
    fun compatibilityClassifier_identifiesOfficialCarApps() {
        val result = AppCatalogRepository.classifyCompatibility(
            packageName = "com.example.maps",
            carPackages = setOf("com.example.maps"),
            mediaPackages = emptySet(),
            geoPackages = emptySet(),
            browserPackages = emptySet(),
        )
        assertEquals(AppCompatibility.OFFICIAL_CAR_TEMPLATE, result)
    }

    @Test
    fun compatibilityClassifier_flagsVideoAndBrowsersAsUnsupported() {
        val video = AppCatalogRepository.classifyCompatibility(
            packageName = "com.google.android.youtube",
            carPackages = emptySet(),
            mediaPackages = emptySet(),
            geoPackages = emptySet(),
            browserPackages = emptySet(),
        )
        val browser = AppCatalogRepository.classifyCompatibility(
            packageName = "org.mozilla.firefox",
            carPackages = emptySet(),
            mediaPackages = emptySet(),
            geoPackages = emptySet(),
            browserPackages = setOf("org.mozilla.firefox"),
        )
        assertEquals(AppCompatibility.UNSUPPORTED, video)
        assertEquals(AppCompatibility.UNSUPPORTED, browser)
    }

    @Test
    fun compatibilityClassifier_identifiesDesktopAndPhoneOnlyApps() {
        val desktop = AppCatalogRepository.classifyCompatibility(
            packageName = "com.android.settings",
            carPackages = emptySet(),
            mediaPackages = emptySet(),
            geoPackages = emptySet(),
            browserPackages = emptySet(),
        )
        val phoneOnly = AppCatalogRepository.classifyCompatibility(
            packageName = "com.random.utility",
            carPackages = emptySet(),
            mediaPackages = emptySet(),
            geoPackages = emptySet(),
            browserPackages = emptySet(),
        )
        assertEquals(AppCompatibility.DESKTOP_COMPATIBLE, desktop)
        assertEquals(AppCompatibility.PHONE_SIDE_ONLY, phoneOnly)
    }

    @Test
    fun categoryClassifier_mapsNavigationAndMedia() {
        val nav = AppCatalogRepository.classifyCategory(
            packageName = "com.waze",
            label = "Waze",
            mediaPackages = emptySet(),
            geoPackages = setOf("com.waze"),
            browserPackages = emptySet(),
        )
        val media = AppCatalogRepository.classifyCategory(
            packageName = "com.spotify.music",
            label = "Spotify",
            mediaPackages = setOf("com.spotify.music"),
            geoPackages = emptySet(),
            browserPackages = emptySet(),
        )
        assertEquals(AppCategory.NAVIGATION, nav)
        assertEquals(AppCategory.MEDIA, media)
    }

    @Test
    fun localization_switchesBetweenEnglishAndPersian() {
        val en = getDexStrings(AppLanguage.ENGLISH)
        val fa = getDexStrings(AppLanguage.PERSIAN)
        assertFalse(en.isPersian)
        assertTrue(fa.isPersian)
        assertEquals("Desktop", en.tabDesktop)
        assertEquals("دسکتاپ", fa.tabDesktop)
        assertEquals("Settings", en.tabSettings)
        assertEquals("تنظیمات", fa.tabSettings)
    }

    @Test
    fun defaultProfiles_includeValidConfigurations() {
        val profiles = DexSettings.DEFAULT_PROFILES
        assertTrue(profiles.size >= 3)
        assertTrue(profiles.any { it.themeMode == DexThemeMode.AMOLED })
        assertTrue(profiles.all { it.pinnedAppIds.isNotEmpty() })
    }
}
