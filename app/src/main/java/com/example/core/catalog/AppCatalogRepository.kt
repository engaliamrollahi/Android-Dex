package com.example.core.catalog

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.core.model.AppCategory
import com.example.core.model.AppCompatibility
import com.example.core.model.CatalogApp

class AppCatalogRepository(private val context: Context) {

    fun loadCatalog(): List<CatalogApp> {
        val coreShortcuts = buildCoreShortcuts()
        val discovered = discoverInstalledApps()
        val existingPkgs = coreShortcuts.map { it.packageName }.toSet()
        return coreShortcuts + discovered.filterNot { it.packageName in existingPkgs }
    }

    private fun buildCoreShortcuts(): List<CatalogApp> = listOf(
        CatalogApp(
            id = "shortcut_maps",
            label = "Navigation",
            packageName = "system.intent.geo",
            category = AppCategory.NAVIGATION,
            compatibility = AppCompatibility.OFFICIAL_CAR_TEMPLATE,
            descriptionEn = "Uses standard geo: navigation intents compatible with Android Auto turn-by-turn hosts.",
            descriptionFa = "از اینتنت استاندارد مسیریابی geo: سازگار با میزبان اندروید اتو استفاده می‌کند.",
            launchUri = "geo:0,0?q=gas+station",
            isSystemShortcut = true,
        ),
        CatalogApp(
            id = "shortcut_media",
            label = "Audio Hub",
            packageName = "system.intent.media",
            category = AppCategory.MEDIA,
            compatibility = AppCompatibility.OFFICIAL_CAR_TEMPLATE,
            descriptionEn = "Routes playback via approved Android media key events and MediaBrowserService apps.",
            descriptionFa = "کنترل پخش صدا از طریق کلیدهای رسمی رسانه و سرویس‌های MediaBrowserService.",
            isSystemShortcut = true,
        ),
        CatalogApp(
            id = "shortcut_dialer",
            label = "Phone",
            packageName = "system.intent.tel",
            category = AppCategory.COMMUNICATION,
            compatibility = AppCompatibility.OFFICIAL_CAR_TEMPLATE,
            descriptionEn = "Zero-permission ACTION_DIAL shortcut that hands off safely to the system dialer.",
            descriptionFa = "میان‌بر امن بدون نیاز به مجوز تماس که شماره‌گیر سیستم را باز می‌کند.",
            launchUri = "tel:",
            isSystemShortcut = true,
        ),
        CatalogApp(
            id = "shortcut_messages",
            label = "Messages",
            packageName = "system.intent.smsto",
            category = AppCategory.COMMUNICATION,
            compatibility = AppCompatibility.OFFICIAL_CAR_TEMPLATE,
            descriptionEn = "Opens system messaging safely via ACTION_SENDTO without reading SMS permissions.",
            descriptionFa = "پیام‌رسان سیستم را بدون دسترسی به پیامک‌ها با ACTION_SENDTO باز می‌کند.",
            launchUri = "smsto:",
            isSystemShortcut = true,
        ),
        CatalogApp(
            id = "shortcut_browser",
            label = "Web Portal",
            packageName = "system.intent.https",
            category = AppCategory.PRODUCTIVITY,
            compatibility = AppCompatibility.UNSUPPORTED,
            descriptionEn = "Full web browsing is blocked while driving on Android Auto. Use on phone or while parked.",
            descriptionFa = "مرورگر کامل در اندروید اتو حین رانندگی مسدود است. فقط در گوشی یا حالت پارک قابل استفاده است.",
            fallbackUrl = "https://developer.android.com/training/cars",
            launchUri = "https://developer.android.com/training/cars",
            isSystemShortcut = true,
        ),
        CatalogApp(
            id = "shortcut_settings",
            label = "Device Settings",
            packageName = "system.android.settings",
            category = AppCategory.SYSTEM,
            compatibility = AppCompatibility.DESKTOP_COMPATIBLE,
            descriptionEn = "Opens Android system settings on phone or compatible external desktop display.",
            descriptionFa = "تنظیمات سیستم اندروید را در گوشی یا نمایشگر خارجی سازگار باز می‌کند.",
            isSystemShortcut = true,
        ),
        CatalogApp(
            id = "shortcut_video_ref",
            label = "Video Apps",
            packageName = "policy.restricted.video",
            category = AppCategory.MEDIA,
            compatibility = AppCompatibility.UNSUPPORTED,
            descriptionEn = "Arbitrary video playback is prohibited on Android Auto projection for driver distraction safety.",
            descriptionFa = "پخش ویدیوی آزاد روی اندروید اتو برای جلوگیری از حواس‌پرتی راننده ممنوع است.",
            fallbackUrl = "https://developer.android.com/training/cars/apps",
            isSystemShortcut = true,
        ),
    )

    private fun discoverInstalledApps(): List<CatalogApp> {
        val pm = context.packageManager
        val carPackages = queryIntentPackages(pm, Intent("androidx.car.app.CarAppService"))
        val mediaPackages = queryIntentPackages(pm, Intent("android.media.browse.MediaBrowserService"))
        val geoPackages = queryIntentPackages(pm, Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")))
        val browserPackages = queryIntentPackages(pm, Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")))
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        }.getOrDefault(emptyList())

        val myPkg = context.packageName
        return resolved
            .mapNotNull { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == myPkg) return@mapNotNull null
                val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault(pkg)
                val category = classifyCategory(pkg, label, mediaPackages, geoPackages, browserPackages)
                val compatibility = classifyCompatibility(pkg, carPackages, mediaPackages, geoPackages, browserPackages)
                val (descEn, descFa) = compatibilityNotes(compatibility, label)
                CatalogApp(
                    id = "pkg_$pkg",
                    label = label.ifBlank { pkg },
                    packageName = pkg,
                    category = category,
                    compatibility = compatibility,
                    descriptionEn = descEn,
                    descriptionFa = descFa,
                    fallbackUrl = if (compatibility == AppCompatibility.UNSUPPORTED) "https://developer.android.com/training/cars" else null,
                    isInstalled = true,
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(compareBy<CatalogApp> { it.compatibility.ordinal }.thenBy { it.label.lowercase() })
            .take(60)
    }

    private fun queryIntentPackages(pm: PackageManager, intent: Intent): Set<String> = runCatching {
        val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(0)) +
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentServices(intent, 0) + pm.queryIntentActivities(intent, 0)
        }
        list.mapNotNull { it.serviceInfo?.packageName ?: it.activityInfo?.packageName }.toSet()
    }.getOrDefault(emptySet())

    fun launchApp(app: CatalogApp): Boolean = runCatching {
        val intent = when (app.id) {
            "shortcut_maps" -> Intent(Intent.ACTION_VIEW, Uri.parse(app.launchUri ?: "geo:0,0"))
            "shortcut_dialer" -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
            "shortcut_messages" -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
            "shortcut_browser" -> Intent(Intent.ACTION_VIEW, Uri.parse(app.fallbackUrl ?: "https://developer.android.com/training/cars"))
            "shortcut_settings" -> Intent(Settings.ACTION_SETTINGS)
            "shortcut_video_ref" -> Intent(Intent.ACTION_VIEW, Uri.parse(app.fallbackUrl ?: "https://developer.android.com/training/cars/apps"))
            else -> context.packageManager.getLaunchIntentForPackage(app.packageName)
        } ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openUrl(url: String): Boolean = runCatching {
        val safeUri = Uri.parse(url)
        val scheme = safeUri.scheme?.lowercase()
        if (scheme != "https" && scheme != "http") return false
        val intent = Intent(Intent.ACTION_VIEW, safeUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    companion object {
        fun classifyCategory(
            packageName: String,
            label: String,
            mediaPackages: Set<String>,
            geoPackages: Set<String>,
            browserPackages: Set<String>,
        ): AppCategory {
            val lower = "$packageName $label".lowercase()
            return when {
                packageName in geoPackages || lower.contains("map") || lower.contains("nav") || lower.contains("waze") -> AppCategory.NAVIGATION
                packageName in mediaPackages || lower.contains("music") || lower.contains("audio") || lower.contains("spotify") || lower.contains("podcast") || lower.contains("radio") -> AppCategory.MEDIA
                lower.contains("phone") || lower.contains("dial") || lower.contains("messag") || lower.contains("sms") || lower.contains("telegram") || lower.contains("whatsapp") -> AppCategory.COMMUNICATION
                packageName in browserPackages || lower.contains("chrome") || lower.contains("browser") || lower.contains("docs") || lower.contains("note") || lower.contains("calendar") -> AppCategory.PRODUCTIVITY
                lower.contains("setting") || lower.contains("system") -> AppCategory.SYSTEM
                else -> AppCategory.UTILITIES
            }
        }

        fun classifyCompatibility(
            packageName: String,
            carPackages: Set<String>,
            mediaPackages: Set<String>,
            geoPackages: Set<String>,
            browserPackages: Set<String>,
        ): AppCompatibility {
            val lower = packageName.lowercase()
            return when {
                packageName in carPackages || packageName in mediaPackages || packageName in geoPackages ->
                    AppCompatibility.OFFICIAL_CAR_TEMPLATE
                lower.contains("youtube") || lower.contains("netflix") || lower.contains("video") || lower.contains("tiktok") || packageName in browserPackages ->
                    AppCompatibility.UNSUPPORTED
                lower.contains("setting") || lower.contains("files") || lower.contains("calendar") || lower.contains("calculator") || lower.contains("note") || lower.contains("docs") ->
                    AppCompatibility.DESKTOP_COMPATIBLE
                else -> AppCompatibility.PHONE_SIDE_ONLY
            }
        }

        private fun compatibilityNotes(compat: AppCompatibility, label: String): Pair<String, String> = when (compat) {
            AppCompatibility.OFFICIAL_CAR_TEMPLATE ->
                "$label exposes official Android Auto car templates or media/navigation services." to
                    "برنامه $label سرویس رسمی اندروید اتو، رسانه یا مسیریابی ارائه می‌دهد."
            AppCompatibility.DESKTOP_COMPATIBLE ->
                "$label adapts well to phone & external desktop screens, but cannot draw freeform windows on Android Auto." to
                    "برنامه $label روی نمایشگر دسکتاپ خارجی مناسب است اما روی اندروید اتو پنجره آزاد ندارد."
            AppCompatibility.PHONE_SIDE_ONLY ->
                "$label can be launched on the phone or parked external display only; Android Auto projection restricts its UI." to
                    "برنامه $label فقط روی گوشی یا نمایشگر پارک‌شده اجرا می‌شود و روی اندروید اتو محدود است."
            AppCompatibility.UNSUPPORTED ->
                "$label is restricted on Android Auto for driver safety (unrestricted browsing or video playback)." to
                    "برنامه $label به‌دلیل ایمنی رانندگی (مرورگر آزاد یا ویدیو) در اندروید اتو مسدود است."
        }
    }
}
