# Android Dex (`Car DeX Experience`)

**Version:** `v1.3.0` (`versionCode = 4`)  
**Package ID:** `com.aistudio.androiddex.kqvmtr`  
**Stack:** Kotlin · Jetpack Compose · Material 3 · Android for Cars App Library `1.7.0` · Google Play In-App Updates `2.1.0` · Firebase AI Logic (Gemini) · Firebase App Check · Cloud Firestore · Google Sign-In (`CredentialManager`) · Jetpack DataStore · Coil `2.7.0`

Android Dex delivers a Samsung DeX-inspired automotive desktop environment on Android phones and compatible external displays, paired with an **official, Google Play-compliant Android Auto `CarAppService`**, a streaming **Gemini AI Co-Pilot** (via Firebase AI Logic + App Check), **UID-scoped Cloud Firestore profile sync**, and an **official lightweight Google Play In-App Updates system** (binary delta patching + split-AAB delivery).

> **Engineering Honesty Notice:** Ordinary Android Auto apps cannot launch arbitrary third-party Android windows, mirror unrestricted phone screens, or bypass Google's template rules. Android Dex strictly uses official APIs — no root, no Accessibility abuse, no `QUERY_ALL_PACKAGES`, no `REQUEST_INSTALL_PACKAGES`, no ad SDKs, no client-side Gemini API keys, and no prohibited projection hacks.

---

## Visual Previews (Bundled Artwork Assets)

> Note: Screenshots below display the bundled artwork assets used inside the app UI (`res/drawable/`), because this headless cloud build container has no Android Emulator/ADB screen-capture runtime.

### 1. Automotive Cockpit Showcase Banner (`Guide` & `About` tabs)
![Automotive cockpit showcase banner](app/src/main/res/drawable/img_dex_showcase.jpg)

### 2. Custom Adaptive App Emblem (`Launcher Icon` & `About` tab)
<img src="app/src/main/res/drawable/ic_dex_foreground.jpg" width="180" alt="Android Dex custom launcher emblem" />

### 3. Dark Cockpit Desktop Wallpaper (`Cockpit` preset)
![Dark cockpit wallpaper](app/src/main/res/drawable/img_wallpaper_cockpit.jpg)

### 4. AMOLED Night Aurora Wallpaper (`Aurora` preset)
![AMOLED Aurora wallpaper](app/src/main/res/drawable/img_wallpaper_aurora.jpg)

### 5. Daylight High-Readability Wallpaper (`Daylight` preset)
![Daylight wallpaper](app/src/main/res/drawable/img_wallpaper_daylight.jpg)

---

## 1. Technical Feasibility Analysis

| Capability | Official Android Auto Projection | Standalone Phone / External Display (Parked) |
| :--- | :---: | :---: |
| Template UI (`GridTemplate`, `ListTemplate`, `PaneTemplate`) | ✅ Official (`CarAppService`) | ✅ Full Material 3 DeX UI |
| Turn-by-turn navigation intents (`geo:`) | ✅ Supported | ✅ Supported |
| Audio media controls & `MediaBrowserService` | ✅ Supported | ✅ Supported (`AudioManager`) |
| Safe dialer (`tel:`) & messaging (`smsto:`) handoffs | ✅ Supported | ✅ Supported |
| Multi-panel floating/minimizable workspace cards | ❌ Disallowed by host | ✅ Full desktop panel manager |
| Gemini AI Co-Pilot (streaming via Firebase AI Logic) | ℹ️ Use parked / voice handoff | ✅ Full streaming chat tab |
| Cloud profile sync (Firestore + Google Sign-In) | ℹ️ Applied on phone / reconnect | ✅ Full upload, apply & delete |
| Lightweight Play In-App Updates (Delta + Split AAB) | ℹ️ Handled via phone Play Store | ✅ Flexible & Immediate flows |
| Custom wallpapers (`PickVisualMedia`), themes, RTL switch | ℹ️ Day/Night only on host | ✅ Full customization |
| Arbitrary screen mirroring / unrestricted video | ❌ Prohibited | ⚠️ Blocked while driving |

---

## 2. Lightweight Google Play Update System (`v1.3.0`)

- **Binary Delta Patching:** Powered by `com.google.android.play:app-update-ktx:2.1.0` — Google Play downloads only changed bytes instead of the full APK.
- **AAB Split Delivery:** `app/build.gradle.kts` enables `language`, `density`, and `abi` splits inside `bundle { ... }`, ensuring users download only the resources matching their device.
- **Flexible & Immediate Flows:** Supports background patch downloading with live byte progress (`bytesDownloaded / totalBytesToDownload`), restart-to-install banner across all tabs, and full-screen immediate updates.
- **Lifecycle Resilience:** Automatically checks for stalled immediate updates or already-downloaded flexible updates inside `MainActivity.onResume()`, with graceful `Unavailable` status on sideloaded builds and a direct Google Play Store listing fallback.
- **Zero Prohibited Permissions:** Never declares `REQUEST_INSTALL_PACKAGES` or executes external APKs/code.

---

## 3. Application Architecture

```text
app/src/main/java/com/example/
├── MainActivity.kt                        # App Check init, Play Update lifecycle & edge-to-edge host
├── automotive/
│   ├── AndroidDexCarAppService.kt         # Official CarAppService + HostValidator + Session
│   └── AndroidDexScreens.kt               # GridTemplate, ListTemplate, PaneTemplate screens
├── core/
│   ├── ai/
│   │   └── GeminiAssistantRepository.kt   # Firebase.ai streaming chat + split-timeout failover
│   ├── catalog/AppCatalogRepository.kt    # Targeted <queries> discovery & 4-tier classifier
│   ├── connectivity/EnvironmentMonitor.kt # CarConnection, DisplayManager, Battery, Wi-Fi, BT, Audio
│   ├── firebase/
│   │   ├── AppCheckHelper.kt              # Debug/reCAPTCHA App Check initialization
│   │   ├── CloudProfileRepository.kt      # Named Firestore DB real-time sync & CRUD
│   │   ├── FirestoreErrorHandler.kt       # Structured Firestore error reporting
│   │   └── GoogleAuthHelper.kt            # CredentialManager Google Sign-In & sign-out
│   ├── model/DexModels.kt                 # Immutable state, profiles, PlayUpdateMode & settings
│   ├── storage/DexPreferencesRepository.kt # Jetpack DataStore + validated JSON backup/restore
│   ├── strings/DexStrings.kt              # Complete English (LTR) & Persian (RTL) string tables
│   └── update/
│       └── PlayUpdateManager.kt           # Official Play In-App Updates (delta/split, progress, resume)
└── ui/
    ├── components/DexSharedComponents.kt  # WallpaperBackground, DexGlassCard, CompatibilityBadge
    ├── desktop/
    │   ├── AndroidDexApp.kt               # Adaptive Dock/SideRail, global update banner & dialogs
    │   ├── AppsScreen.kt                  # Searchable, filterable Grid/List app catalog
    │   ├── DesktopScreen.kt               # DeX cockpit workspace, media deck & floating panels
    │   ├── DexViewModel.kt                # Unidirectional StateFlow, AI, Cloud & update prefs
    │   └── QuickSettingsPanel.kt          # Floating Control Center overlay
    ├── tabs/
    │   ├── AboutTabScreen.kt              # v1.3.0 info, update check, badges, changelog & privacy
    │   ├── AssistantTabScreen.kt          # Streaming Gemini AI Co-Pilot tab with quick prompts
    │   ├── GuideTabScreen.kt              # Feasibility, matrix, architecture, setup & troubleshooting
    │   └── SettingsTabScreen.kt           # Personalization, Cloud Sync, Play Updates & Photo Picker
    └── theme/
        ├── Color.kt                       # Cockpit Dark, AMOLED, Daylight & 5 accent palettes
        ├── Theme.kt                       # Dynamic RTL/LTR Material 3 theme engine
        └── Type.kt                        # Space Grotesk, Inter, Vazirmatn & JetBrains Mono
```

---

## 4. Build & Test Instructions

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Build optimized Android App Bundle (Split APKs for Play Store)
./gradlew :app:bundleRelease

# Run local JVM unit tests
./gradlew :app:testDebugUnitTest

# Run Firestore security rules tests (with emulator on 127.0.0.1:8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## 5. Changelog

### v1.3.0 (`Build 4`)
- Added **Google Play Lightweight In-App Updates** (`com.google.android.play:app-update-ktx:2.1.0`) via `PlayUpdateManager` with **Flexible** (background delta patch + live progress + restart banner) and **Immediate** update flows.
- Enabled **AAB Split Delivery** (`language`, `density`, `abi`) in `app/build.gradle.kts` to minimize user download size on Google Play.
- Added persisted update preferences (`autoCheckPlayUpdates`, `preferredUpdateMode`) in Jetpack DataStore and JSON backup/restore.
- Updated **About**, **Settings** (new Google Play Updates card), **Guide**, Android Auto policy screen, and this `README.md` to `v1.3.0 (Build 4)`.

### v1.2.0 (`Build 3`)
- Added **Firebase AI Logic (Gemini)** streaming Co-Pilot tab (`AssistantTabScreen`) protected by **Firebase App Check**.
- Added **Cloud Firestore** workspace profile sync gated behind **Google Sign-In** (`CredentialManager`).
- Added zero-trust `firestore.rules` and `firebase-blueprint.json`, verified with local emulator tests (`4/4` passing) and deployed.

### v1.1.0 (`Build 2`)
- Initial full implementation of **Android Dex** with official Android Auto `CarAppService` (`androidx.car.app:app:1.7.0`), DeX desktop workspace, bilingual EN/FA UI, custom adaptive launcher icon, and DataStore personalization.

---

## 6. Security & Privacy Compliance

- **Official distribution & updates:** Uses Google Play In-App Updates exclusively — no `REQUEST_INSTALL_PACKAGES`, no sideloading, and no Dynamic Code Loading.
- **Local-first with optional cloud sync:** All preferences, pinned shortcuts, profiles, and backups stay on device in Jetpack DataStore. Optional cloud sync writes only to `/users/{userId}/profiles/{profileId}` under the signed-in Google account with strict default-deny `firestore.rules`.
- **Zero client-side AI secrets:** Gemini calls go through **Firebase AI Logic** attested by **Firebase App Check**.
- **Minimal permissions:** No `QUERY_ALL_PACKAGES`, no `BIND_ACCESSIBILITY_SERVICE`, no `SYSTEM_ALERT_WINDOW`, no storage permissions, no SMS/call-log permissions, and no advertising SDKs.
