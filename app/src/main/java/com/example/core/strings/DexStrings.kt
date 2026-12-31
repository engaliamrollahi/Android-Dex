package com.example.core.strings

import com.example.core.model.AppCategory
import com.example.core.model.AppCompatibility
import com.example.core.model.AppLanguage
import com.example.core.model.ClockStyle
import com.example.core.model.DesktopDensity
import com.example.core.model.DexThemeMode
import com.example.core.model.DockPosition
import com.example.core.model.EnvironmentMode
import com.example.core.model.WallpaperPreset

data class DexStrings(
    val isPersian: Boolean,
    val appName: String,
    val appSubtitle: String,
    // Nav Tabs
    val tabDesktop: String,
    val tabApps: String,
    val tabAssistant: String,
    val tabGuide: String,
    val tabSettings: String,
    val tabAbout: String,
    // Environment modes
    val modeAutoProjection: String,
    val modeExternalDesktop: String,
    val modePhoneDesktop: String,
    val modeDrivingSafe: String,
    // Desktop
    val desktopWelcome: String,
    val desktopSubtitle: String,
    val drivingSafeBanner: String,
    val quickLaunchTitle: String,
    val mediaDeckTitle: String,
    val mediaNoPlayback: String,
    val mediaPlaying: String,
    val mediaHint: String,
    val pinnedDockTitle: String,
    val openPanelsTitle: String,
    val panelMedia: String,
    val panelDiagnostics: String,
    val panelMatrix: String,
    val panelQuick: String,
    val recentAppsTitle: String,
    val quickActionsTitle: String,
    val driveModeLabel: String,
    val driveModeOn: String,
    val driveModeOff: String,
    val navAction: String,
    val phoneAction: String,
    val mediaAction: String,
    val appsAction: String,
    val volumeLabel: String,
    val minimizedLabel: String,
    val parkedOnlyNotice: String,
    // Apps & catalog
    val searchAppsHint: String,
    val noAppsFound: String,
    val pinnedBadge: String,
    val hiddenAppsNotice: String,
    val compatOfficial: String,
    val compatDesktop: String,
    val compatPhoneOnly: String,
    val compatUnsupported: String,
    val launchOnPhone: String,
    val openAlternative: String,
    val pinToDock: String,
    val unpinFromDock: String,
    val hideApp: String,
    val unhideApp: String,
    val showHiddenApps: String,
    val unsupportedTitle: String,
    val confirmDrivingActionTitle: String,
    val confirmDrivingActionBody: String,
    val cancel: String,
    val proceed: String,
    val appLaunchedMsg: String,
    val appLaunchFailedMsg: String,
    // Quick settings
    val quickSettingsTitle: String,
    val switchTheme: String,
    val switchLanguage: String,
    val openDiagnostics: String,
    val workspaceProfiles: String,
    // Settings sections
    val settingsTitle: String,
    val settingsAppearance: String,
    val settingsLayout: String,
    val settingsAutomotive: String,
    val settingsConnectivity: String,
    val settingsAudio: String,
    val settingsApps: String,
    val settingsLanguage: String,
    val themeModeLabel: String,
    val accentColorLabel: String,
    val wallpaperLabel: String,
    val pickCustomWallpaper: String,
    val surfaceOpacityLabel: String,
    val iconSizeLabel: String,
    val iconRadiusLabel: String,
    val fontScaleLabel: String,
    val cardRadiusLabel: String,
    val dockHeightLabel: String,
    val dockPositionLabel: String,
    val clockStyleLabel: String,
    val drawerDefaultLabel: String,
    val densityLabel: String,
    val reducedMotionLabel: String,
    val autoCarModeLabel: String,
    val highContrastLabel: String,
    val largeButtonLabel: String,
    val confirmDistractingLabel: String,
    val showMediaWidgetLabel: String,
    val startupTabLabel: String,
    val languageLabel: String,
    val resetHiddenApps: String,
    val exportBackup: String,
    val importBackup: String,
    val backupExportedMsg: String,
    val backupImportedMsg: String,
    val backupInvalidMsg: String,
    val saveCurrentProfile: String,
    val applyProfile: String,
    val deleteProfile: String,
    val profileNameHint: String,
    val profileSavedMsg: String,
    val profileAppliedMsg: String,
    val runDiagnosticsCheck: String,
    val diagnosticsRefreshedMsg: String,
    val resetDefaults: String,
    val resetDefaultsMsg: String,
    // Guide tab
    val guideTitle: String,
    val guideSubtitle: String,
    val guideFeasibilityTitle: String,
    val guideMatrixTitle: String,
    val guideSetupStepsTitle: String,
    val guideVerifyAutoTitle: String,
    val guideArchitectureTitle: String,
    val guideSafetyTitle: String,
    val guideTroubleshootingTitle: String,
    val guideLimitationsTitle: String,
    val openOfficialDocs: String,
    // About tab
    val aboutTitle: String,
    val aboutVersionLabel: String,
    val aboutDescription: String,
    val aboutChangelogTitle: String,
    val aboutStackTitle: String,
    val aboutComplianceTitle: String,
    val aboutPrivacyTitle: String,
    val aboutPrivacyBody: String,
    val aboutDisclaimerTitle: String,
    val aboutDisclaimerBody: String,
    val aboutDocsTitle: String,
    val cloudSyncTitle: String,
    val signInWithGoogle: String,
    val signOut: String,
    val uploadProfileToCloud: String,
    val aiTitle: String,
    val aiSubtitle: String,
    val aiInputHint: String,
    val aiSend: String,
    val aiClear: String,
    val aiDrivingNotice: String,
    // Google Play lightweight In-App Updates
    val updatesTitle: String,
    val updatesSubtitle: String,
    val updatesCheckButton: String,
    val updatesChecking: String,
    val updatesUpToDate: String,
    val updatesAvailableTitle: String,
    val updatesStartFlexible: String,
    val updatesStartImmediate: String,
    val updatesDownloading: String,
    val updatesReadyToInstall: String,
    val updatesRestartAndInstall: String,
    val updatesInstalling: String,
    val updatesUnavailable: String,
    val updatesFailed: String,
    val updatesAutoCheckLabel: String,
    val updatesModeLabel: String,
    val updatesModeFlexible: String,
    val updatesModeImmediate: String,
    val updatesOpenPlayStore: String,
    val updatesSplitBadge: String,
    val updatesDeltaBadge: String,
) {
    fun categoryLabel(category: AppCategory): String = if (isPersian) {
        when (category) {
            AppCategory.ALL -> "همه"
            AppCategory.NAVIGATION -> "مسیریابی"
            AppCategory.MEDIA -> "رسانه"
            AppCategory.COMMUNICATION -> "ارتباطات"
            AppCategory.PRODUCTIVITY -> "بهره‌وری"
            AppCategory.UTILITIES -> "ابزارها"
            AppCategory.SYSTEM -> "سیستم"
        }
    } else {
        when (category) {
            AppCategory.ALL -> "All"
            AppCategory.NAVIGATION -> "Navigation"
            AppCategory.MEDIA -> "Media"
            AppCategory.COMMUNICATION -> "Communication"
            AppCategory.PRODUCTIVITY -> "Productivity"
            AppCategory.UTILITIES -> "Utilities"
            AppCategory.SYSTEM -> "System"
        }
    }

    fun compatibilityLabel(compat: AppCompatibility): String = when (compat) {
        AppCompatibility.OFFICIAL_CAR_TEMPLATE -> compatOfficial
        AppCompatibility.DESKTOP_COMPATIBLE -> compatDesktop
        AppCompatibility.PHONE_SIDE_ONLY -> compatPhoneOnly
        AppCompatibility.UNSUPPORTED -> compatUnsupported
    }

    fun environmentModeLabel(mode: EnvironmentMode): String = when (mode) {
        EnvironmentMode.ANDROID_AUTO_PROJECTION -> modeAutoProjection
        EnvironmentMode.EXTERNAL_DISPLAY_DESKTOP -> modeExternalDesktop
        EnvironmentMode.STANDALONE_PHONE_DESKTOP -> modePhoneDesktop
        EnvironmentMode.DRIVING_SAFE_MODE -> modeDrivingSafe
    }

    fun themeLabel(mode: DexThemeMode): String = if (isPersian) {
        when (mode) {
            DexThemeMode.DARK -> "تاریک"
            DexThemeMode.LIGHT -> "روشن"
            DexThemeMode.AMOLED -> "AMOLED"
            DexThemeMode.AUTO -> "خودکار"
        }
    } else {
        when (mode) {
            DexThemeMode.DARK -> "Dark"
            DexThemeMode.LIGHT -> "Light"
            DexThemeMode.AMOLED -> "AMOLED"
            DexThemeMode.AUTO -> "Auto"
        }
    }

    fun wallpaperLabel(preset: WallpaperPreset): String = if (isPersian) {
        when (preset) {
            WallpaperPreset.COCKPIT -> "کابین شب"
            WallpaperPreset.AURORA -> "شفق AMOLED"
            WallpaperPreset.DAYLIGHT -> "نور روز"
            WallpaperPreset.CUSTOM -> "دلخواه"
        }
    } else {
        when (preset) {
            WallpaperPreset.COCKPIT -> "Cockpit"
            WallpaperPreset.AURORA -> "Aurora"
            WallpaperPreset.DAYLIGHT -> "Daylight"
            WallpaperPreset.CUSTOM -> "Custom"
        }
    }

    fun dockPositionLabel(pos: DockPosition): String = if (isPersian) {
        when (pos) {
            DockPosition.BOTTOM -> "نوار پایین"
            DockPosition.LEFT_RAIL -> "نوار کناری"
        }
    } else {
        when (pos) {
            DockPosition.BOTTOM -> "Bottom Dock"
            DockPosition.LEFT_RAIL -> "Side Rail"
        }
    }

    fun clockStyleLabel(style: ClockStyle): String = if (isPersian) {
        when (style) {
            ClockStyle.WIDE_COCKPIT -> "عریض داشبورد"
            ClockStyle.MINIMAL_DIGITAL -> "دیجیتال ساده"
            ClockStyle.COMPACT_STATUS -> "فشرده"
        }
    } else {
        when (style) {
            ClockStyle.WIDE_COCKPIT -> "Wide Cockpit"
            ClockStyle.MINIMAL_DIGITAL -> "Minimal"
            ClockStyle.COMPACT_STATUS -> "Compact"
        }
    }

    fun densityLabel(density: DesktopDensity): String = if (isPersian) {
        when (density) {
            DesktopDensity.COMPACT -> "فشرده"
            DesktopDensity.BALANCED -> "متعادل"
            DesktopDensity.SPACIOUS -> "جادار"
        }
    } else {
        when (density) {
            DesktopDensity.COMPACT -> "Compact"
            DesktopDensity.BALANCED -> "Balanced"
            DesktopDensity.SPACIOUS -> "Spacious"
        }
    }
}

fun getDexStrings(language: AppLanguage): DexStrings =
    if (language == AppLanguage.PERSIAN) PersianStrings else EnglishStrings

private val EnglishStrings = DexStrings(
    isPersian = false,
    appName = "Android Dex",
    appSubtitle = "Car DeX Desktop Environment",
    tabDesktop = "Desktop",
    tabApps = "Apps",
    tabAssistant = "Gemini",
    tabGuide = "Guide",
    tabSettings = "Settings",
    tabAbout = "About",
    modeAutoProjection = "Android Auto Host",
    modeExternalDesktop = "External Display",
    modePhoneDesktop = "Phone Desktop",
    modeDrivingSafe = "Driving Safe",
    desktopWelcome = "Automotive Desktop",
    desktopSubtitle = "Official Car App Library companion & DeX-style workspace",
    drivingSafeBanner = "Driving Safe Mode active — large targets & reduced visual load. Complex panels pause until parked.",
    quickLaunchTitle = "Quick Actions",
    mediaDeckTitle = "Media Deck",
    mediaNoPlayback = "Ready for audio playback",
    mediaPlaying = "Audio stream active",
    mediaHint = "Controls route through standard Android media key events",
    pinnedDockTitle = "Pinned Shortcuts",
    openPanelsTitle = "Workspace Panels",
    panelMedia = "Media",
    panelDiagnostics = "Diagnostics",
    panelMatrix = "Matrix",
    panelQuick = "Controls",
    recentAppsTitle = "Recently Opened",
    quickActionsTitle = "System Quick Controls",
    driveModeLabel = "Driving Safe Mode",
    driveModeOn = "Active",
    driveModeOff = "Parked",
    navAction = "Navigate",
    phoneAction = "Phone",
    mediaAction = "Media",
    appsAction = "All Apps",
    volumeLabel = "Media Volume",
    minimizedLabel = "Minimized",
    parkedOnlyNotice = "Multi-panel desktop tools are enabled in standalone / parked mode.",
    searchAppsHint = "Search installed & automotive apps…",
    noAppsFound = "No matching applications found for this filter.",
    pinnedBadge = "Pinned",
    hiddenAppsNotice = "hidden apps",
    compatOfficial = "Official Auto",
    compatDesktop = "Desktop Ready",
    compatPhoneOnly = "Phone Only",
    compatUnsupported = "Auto Blocked",
    launchOnPhone = "Launch on Phone",
    openAlternative = "Open Safe Alternative",
    pinToDock = "Pin to Dock",
    unpinFromDock = "Unpin",
    hideApp = "Hide",
    unhideApp = "Unhide",
    showHiddenApps = "Show Hidden",
    unsupportedTitle = "Compatibility Notice",
    confirmDrivingActionTitle = "Driving Safety Confirmation",
    confirmDrivingActionBody = "Driving Safe Mode is enabled. Launching a phone-side app may pull attention away from the road. Continue only if safely parked.",
    cancel = "Cancel",
    proceed = "Continue",
    appLaunchedMsg = "Opened",
    appLaunchFailedMsg = "No compatible handler found on this device.",
    quickSettingsTitle = "Control Center",
    switchTheme = "Theme",
    switchLanguage = "Language",
    openDiagnostics = "View Diagnostics",
    workspaceProfiles = "Workspace Profiles",
    settingsTitle = "Personalization",
    settingsAppearance = "Appearance & Theme",
    settingsLayout = "Layout & Dock",
    settingsAutomotive = "Automotive Behavior",
    settingsConnectivity = "Connectivity & Diagnostics",
    settingsAudio = "Audio & Media",
    settingsApps = "Apps, Profiles & Backup",
    settingsLanguage = "Language & Accessibility",
    themeModeLabel = "Theme Mode",
    accentColorLabel = "Accent Color",
    wallpaperLabel = "Wallpaper Preset",
    pickCustomWallpaper = "Pick Wallpaper (Photo Picker)",
    surfaceOpacityLabel = "Glass Panel Opacity",
    iconSizeLabel = "Shortcut Icon Size",
    iconRadiusLabel = "Icon Corner Shape",
    fontScaleLabel = "Typography Scale",
    cardRadiusLabel = "Card Corner Radius",
    dockHeightLabel = "Taskbar Height",
    dockPositionLabel = "Dock Placement",
    clockStyleLabel = "Clock Style",
    drawerDefaultLabel = "App Drawer Layout",
    densityLabel = "Dashboard Density",
    reducedMotionLabel = "Reduced Motion",
    autoCarModeLabel = "Auto-detect Car Mode",
    highContrastLabel = "High-Contrast Mode",
    largeButtonLabel = "Large Touch Targets",
    confirmDistractingLabel = "Confirm Phone Launches While Driving",
    showMediaWidgetLabel = "Show Media Card on Desktop",
    startupTabLabel = "Startup Destination",
    languageLabel = "Interface Language",
    resetHiddenApps = "Restore Hidden Apps",
    exportBackup = "Export JSON Backup",
    importBackup = "Import JSON Backup",
    backupExportedMsg = "Backup JSON generated — copy or share below.",
    backupImportedMsg = "Preferences restored successfully.",
    backupInvalidMsg = "Invalid backup JSON. Check the format and try again.",
    saveCurrentProfile = "Save Current Profile",
    applyProfile = "Apply",
    deleteProfile = "Delete",
    profileNameHint = "Profile name (e.g., Weekend Trip)",
    profileSavedMsg = "Workspace profile saved.",
    profileAppliedMsg = "Workspace profile applied.",
    runDiagnosticsCheck = "Refresh Live Telemetry",
    diagnosticsRefreshedMsg = "System diagnostics updated.",
    resetDefaults = "Reset to Defaults",
    resetDefaultsMsg = "All settings restored to factory defaults.",
    guideTitle = "Guide & Feasibility",
    guideSubtitle = "Honest Android Auto rules, architecture, setup & safety",
    guideFeasibilityTitle = "1. Technical Feasibility Analysis",
    guideMatrixTitle = "2. Android Auto Compatibility Matrix",
    guideSetupStepsTitle = "3. Setup & Connection Guide",
    guideVerifyAutoTitle = "4. Verify in Official Android Auto Launcher",
    guideArchitectureTitle = "5. System Architecture & Modules",
    guideSafetyTitle = "6. Driver Safety & Policy Compliance",
    guideTroubleshootingTitle = "7. Troubleshooting Checklist",
    guideLimitationsTitle = "8. Known Limitations & Roadmap",
    openOfficialDocs = "Open Official Android Docs",
    aboutTitle = "About Android Dex",
    aboutVersionLabel = "Version",
    aboutDescription = "Android Dex (Car DeX Experience) delivers a refined Samsung DeX-inspired desktop environment on phones and compatible external displays, paired with an official Android for Cars App Library service for compliant Android Auto projection.",
    aboutChangelogTitle = "What's New in v1.3.0",
    aboutStackTitle = "Technology & Architecture",
    aboutComplianceTitle = "Security & Play Compliance",
    aboutPrivacyTitle = "Privacy Policy Summary",
    aboutPrivacyBody = "Android Dex stores preferences locally with Jetpack DataStore. Optional Firebase Cloud Sync (behind Google Sign-In) stores only your workspace profiles scoped to your user UID. Gemini Co-Pilot runs via Firebase AI Logic with App Check attestation and requires no client-side API key. App updates use Google Play's official In-App Updates API with split AAB delivery.",
    aboutDisclaimerTitle = "Engineering Honesty Notice",
    aboutDisclaimerBody = "No ordinary Android Auto app can launch arbitrary Android windows, mirror unrestricted phone UIs, or bypass Google's Car App Library template rules. Android Dex uses official APIs only — zero root, zero Accessibility abuse, and zero unauthorized projection hacks.",
    aboutDocsTitle = "Official Reference Links",
    cloudSyncTitle = "Firebase Cloud Sync",
    signInWithGoogle = "Sign in with Google",
    signOut = "Sign Out",
    uploadProfileToCloud = "Sync to Cloud",
    aiTitle = "Gemini Co-Pilot",
    aiSubtitle = "Powered by Firebase AI Logic (no API key needed)",
    aiInputHint = "Ask about Android Auto, driving tips, or setup…",
    aiSend = "Send",
    aiClear = "Clear Chat",
    aiDrivingNotice = "Use Gemini Co-Pilot only while safely parked. Responses stream via Firebase AI Logic.",
    updatesTitle = "Google Play Updates",
    updatesSubtitle = "Lightweight delta patch & split-AAB delivery via official Play In-App Updates",
    updatesCheckButton = "Check for Updates",
    updatesChecking = "Checking Google Play…",
    updatesUpToDate = "You're on the latest available version.",
    updatesAvailableTitle = "New lightweight update available",
    updatesStartFlexible = "Download in Background",
    updatesStartImmediate = "Update Now",
    updatesDownloading = "Downloading lightweight patch…",
    updatesReadyToInstall = "Update downloaded and ready to install.",
    updatesRestartAndInstall = "Restart & Install",
    updatesInstalling = "Installing update via Google Play…",
    updatesUnavailable = "Play Store updates activate when installed from Google Play (internal testing or production).",
    updatesFailed = "Update check failed. Try again or open Google Play.",
    updatesAutoCheckLabel = "Auto-check updates on resume",
    updatesModeLabel = "Preferred Update Mode",
    updatesModeFlexible = "Flexible (Background)",
    updatesModeImmediate = "Immediate (Full-screen)",
    updatesOpenPlayStore = "Open in Google Play",
    updatesSplitBadge = "AAB Split Delivery",
    updatesDeltaBadge = "Binary Delta Patch",
)

private val PersianStrings = DexStrings(
    isPersian = true,
    appName = "Android Dex",
    appSubtitle = "محیط دسکتاپ خودرویی Car DeX",
    tabDesktop = "دسکتاپ",
    tabApps = "برنامه‌ها",
    tabAssistant = "جمنای",
    tabGuide = "راهنما",
    tabSettings = "تنظیمات",
    tabAbout = "درباره",
    modeAutoProjection = "میزبان اندروید اتو",
    modeExternalDesktop = "نمایشگر خارجی",
    modePhoneDesktop = "دسکتاپ گوشی",
    modeDrivingSafe = "حالت رانندگی ایمن",
    desktopWelcome = "دسکتاپ خودرویی",
    desktopSubtitle = "همراه رسمی Car App Library و میز کار الهام‌گرفته از DeX",
    drivingSafeBanner = "حالت ایمن رانندگی فعال است — دکمه‌های بزرگ و تمرکز بیشتر. پنجره‌های پیشرفته هنگام توقف فعال می‌شوند.",
    quickLaunchTitle = "دسترسی سریع",
    mediaDeckTitle = "پنل رسانه",
    mediaNoPlayback = "آماده پخش صدا",
    mediaPlaying = "پخش صدا فعال است",
    mediaHint = "فرمان‌ها از طریق کلیدهای استاندارد رسانه اندروید ارسال می‌شوند",
    pinnedDockTitle = "میان‌برهای سنجاق‌شده",
    openPanelsTitle = "پنجره‌های میز کار",
    panelMedia = "رسانه",
    panelDiagnostics = "عیب‌یابی",
    panelMatrix = "ماتریس",
    panelQuick = "کنترل‌ها",
    recentAppsTitle = "بازشده‌های اخیر",
    quickActionsTitle = "کنترل‌های سریع سیستم",
    driveModeLabel = "حالت رانندگی ایمن",
    driveModeOn = "فعال",
    driveModeOff = "پارک",
    navAction = "مسیریابی",
    phoneAction = "تلفن",
    mediaAction = "رسانه",
    appsAction = "همه برنامه‌ها",
    volumeLabel = "صدای رسانه",
    minimizedLabel = "کوچک‌شده",
    parkedOnlyNotice = "پنجره‌های چندگانه فقط در حالت مستقل گوشی یا نمایشگر خارجی پارک‌شده فعال است.",
    searchAppsHint = "جستجو در برنامه‌های نصب‌شده و خودرویی…",
    noAppsFound = "هیچ برنامه مطابقی با این فیلتر یافت نشد.",
    pinnedBadge = "سنجاق‌شده",
    hiddenAppsNotice = "برنامه پنهان",
    compatOfficial = "رسمی اتو",
    compatDesktop = "آماده دسکتاپ",
    compatPhoneOnly = "فقط گوشی",
    compatUnsupported = "مسدود در اتو",
    launchOnPhone = "اجرا روی گوشی",
    openAlternative = "بازکردن جایگزین ایمن",
    pinToDock = "سنجاق به داک",
    unpinFromDock = "برداشتن",
    hideApp = "پنهان‌کردن",
    unhideApp = "نمایش مجدد",
    showHiddenApps = "نمایش پنهان‌ها",
    unsupportedTitle = "اطلاعیه سازگاری",
    confirmDrivingActionTitle = "تأیید ایمنی رانندگی",
    confirmDrivingActionBody = "حالت رانندگی ایمن فعال است. اجرای برنامه روی گوشی ممکن است حواس شما را پرت کند. فقط در حالت پارک ادامه دهید.",
    cancel = "انصراف",
    proceed = "ادامه",
    appLaunchedMsg = "باز شد",
    appLaunchFailedMsg = "برنامه سازگاری روی این دستگاه یافت نشد.",
    quickSettingsTitle = "مرکز کنترل",
    switchTheme = "پوسته",
    switchLanguage = "زبان",
    openDiagnostics = "مشاهده عیب‌یابی",
    workspaceProfiles = "پروفایل‌های میز کار",
    settingsTitle = "شخصی‌سازی",
    settingsAppearance = "ظاهر و پوسته",
    settingsLayout = "چیدمان و داک",
    settingsAutomotive = "رفتار خودرویی",
    settingsConnectivity = "اتصال و عیب‌یابی",
    settingsAudio = "صدا و رسانه",
    settingsApps = "برنامه‌ها، پروفایل و پشتیبان",
    settingsLanguage = "زبان و دسترس‌پذیری",
    themeModeLabel = "حالت پوسته",
    accentColorLabel = "رنگ تاکیدی",
    wallpaperLabel = "پس‌زمینه آماده",
    pickCustomWallpaper = "انتخاب پس‌زمینه (Photo Picker)",
    surfaceOpacityLabel = "شفافیت پنل‌ها",
    iconSizeLabel = "اندازه آیکون‌ها",
    iconRadiusLabel = "گردی گوشه آیکون",
    fontScaleLabel = "مقیاس نوشته",
    cardRadiusLabel = "گردی کارت‌ها",
    dockHeightLabel = "ارتفاع نوار وظیفه",
    dockPositionLabel = "محل داک",
    clockStyleLabel = "سبک ساعت",
    drawerDefaultLabel = "نمای پیش‌فرض فهرست برنامه",
    densityLabel = "تراکم داشبورد",
    reducedMotionLabel = "کاهش انیمیشن‌ها",
    autoCarModeLabel = "تشخیص خودکار حالت خودرو",
    highContrastLabel = "کنتراست بالا",
    largeButtonLabel = "دکمه‌های لمسی بزرگ",
    confirmDistractingLabel = "تأیید اجرای برنامه هنگام رانندگی",
    showMediaWidgetLabel = "نمایش کارت رسانه در دسکتاپ",
    startupTabLabel = "صفحه شروع",
    languageLabel = "زبان رابط کاربری",
    resetHiddenApps = "بازگردانی برنامه‌های پنهان",
    exportBackup = "خروجی پشتیبان JSON",
    importBackup = "ورود پشتیبان JSON",
    backupExportedMsg = "پشتیبان JSON آماده شد — از کادر زیر کپی کنید.",
    backupImportedMsg = "تنظیمات با موفقیت بازیابی شد.",
    backupInvalidMsg = "ساختار JSON نامعتبر است. دوباره بررسی کنید.",
    saveCurrentProfile = "ذخیره پروفایل فعلی",
    applyProfile = "اعمال",
    deleteProfile = "حذف",
    profileNameHint = "نام پروفایل (مثلاً سفر آخر هفته)",
    profileSavedMsg = "پروفایل میز کار ذخیره شد.",
    profileAppliedMsg = "پروفایل میز کار اعمال شد.",
    runDiagnosticsCheck = "به‌روزرسانی وضعیت سیستم",
    diagnosticsRefreshedMsg = "اطلاعات عیب‌یابی به‌روزرسانی شد.",
    resetDefaults = "بازگشت به تنظیمات کارخانه",
    resetDefaultsMsg = "همه تنظیمات به حالت پیش‌فرض بازگشت.",
    guideTitle = "راهنما و امکان‌سنجی",
    guideSubtitle = "قوانین رسمی اندروید اتو، معماری، راه‌اندازی و ایمنی",
    guideFeasibilityTitle = "۱. تحلیل امکان‌سنجی فنی",
    guideMatrixTitle = "۲. ماتریس سازگاری اندروید اتو",
    guideSetupStepsTitle = "۳. راهنمای نصب و اتصال",
    guideVerifyAutoTitle = "۴. بررسی در لانچر رسمی اندروید اتو",
    guideArchitectureTitle = "۵. معماری سیستم و ماژول‌ها",
    guideSafetyTitle = "۶. ایمنی راننده و انطباق با قوانین",
    guideTroubleshootingTitle = "۷. چک‌لیست عیب‌یابی",
    guideLimitationsTitle = "۸. محدودیت‌های شناخته‌شده و نقشه راه",
    openOfficialDocs = "بازکردن مستندات رسمی اندروید",
    aboutTitle = "درباره Android Dex",
    aboutVersionLabel = "نسخه",
    aboutDescription = "برنامه Android Dex (تجربه Car DeX) یک محیط دسکتاپ حرفه‌ای الهام‌گرفته از سامسونگ DeX را روی گوشی و نمایشگرهای خارجی سازگار ارائه می‌دهد و هم‌زمان از سرویس رسمی Android for Cars App Library برای نمایشگر خودرو پشتیبانی می‌کند.",
    aboutChangelogTitle = "تغییرات نسخه 1.3.0",
    aboutStackTitle = "فناوری‌ها و معماری",
    aboutComplianceTitle = "امنیت و انطباق با گوگل‌پلی",
    aboutPrivacyTitle = "خلاصه حریم خصوصی",
    aboutPrivacyBody = "Android Dex تنظیمات را به‌صورت محلی با Jetpack DataStore ذخیره می‌کند. همگام‌سازی اختیاری ابری Firebase (با ورود Google) فقط پروفایل‌های میز کار را با ایزوله‌سازی کامل هر کاربر در Firestore نگهداری می‌کند. دستیار Gemini از طریق Firebase AI Logic و App Check اجرا می‌شود و هیچ کلید API دستی ندارد. به‌روزرسانی برنامه نیز فقط از طریق API رسمی گوگل پلی انجام می‌شود.",
    aboutDisclaimerTitle = "شفافیت مهندسی",
    aboutDisclaimerBody = "هیچ برنامه معمولی اندروید اتو نمی‌تواند پنجره‌های آزاد اندروید را اجرا کند یا کل صفحه گوشی را روی مانیتور خودرو آینه کند. Android Dex تنها از APIهای رسمی استفاده می‌کند — بدون روت، بدون سوءاستفاده از Accessibility و بدون روش‌های غیرمجاز.",
    aboutDocsTitle = "منابع و مستندات رسمی",
    cloudSyncTitle = "همگام‌سازی ابری Firebase",
    signInWithGoogle = "ورود با حساب Google",
    signOut = "خروج از حساب",
    uploadProfileToCloud = "ذخیره در ابر",
    aiTitle = "دستیار هوشمند جمنای",
    aiSubtitle = "متصل به Firebase AI Logic (بدون نیاز به کلید API)",
    aiInputHint = "درباره اندروید اتو، تنظیمات یا سفر بپرسید…",
    aiSend = "ارسال",
    aiClear = "پاک‌کردن گفتگو",
    aiDrivingNotice = "از دستیار جمنای فقط هنگام توقف ایمن استفاده کنید. پاسخ‌ها از طریق Firebase AI Logic ارسال می‌شوند.",
    updatesTitle = "آپدیت کم‌حجم گوگل پلی",
    updatesSubtitle = "به‌روزرسانی تفاضلی (Delta) و Split AAB از طریق API رسمی Play In-App Updates",
    updatesCheckButton = "بررسی به‌روزرسانی",
    updatesChecking = "در حال بررسی گوگل پلی…",
    updatesUpToDate = "شما از آخرین نسخه در دسترس استفاده می‌کنید.",
    updatesAvailableTitle = "نسخه جدید کم‌حجم آماده است",
    updatesStartFlexible = "دانلود در پس‌زمینه",
    updatesStartImmediate = "آپدیت فوری",
    updatesDownloading = "در حال دانلود پچ کم‌حجم…",
    updatesReadyToInstall = "آپدیت دانلود شد و آماده نصب است.",
    updatesRestartAndInstall = "راه‌اندازی مجدد و نصب",
    updatesInstalling = "در حال نصب توسط گوگل پلی…",
    updatesUnavailable = "به‌روزرسانی درون‌برنامه‌ای زمانی فعال می‌شود که برنامه از گوگل پلی (تست داخلی یا نسخه رسمی) نصب شده باشد.",
    updatesFailed = "بررسی آپدیت ناموفق بود. دوباره تلاش کنید یا گوگل پلی را باز کنید.",
    updatesAutoCheckLabel = "بررسی خودکار هنگام بازگشت به برنامه",
    updatesModeLabel = "حالت پیش‌فرض به‌روزرسانی",
    updatesModeFlexible = "انعطاف‌پذیر (پس‌زمینه)",
    updatesModeImmediate = "فوری (تمام‌صفحه)",
    updatesOpenPlayStore = "بازکردن در گوگل پلی",
    updatesSplitBadge = "تحویل تکه‌ای AAB",
    updatesDeltaBadge = "پچ تفاضلی کم‌حجم",
)
