# Android Dex (`Car DeX Experience`)

**Version:** `v1.2.0` (`versionCode = 3`)  
**Package ID:** `com.aistudio.androiddex.kqvmtr`  
**Stack:** Kotlin · Jetpack Compose · Material 3 · Android for Cars App Library `1.7.0` · Firebase AI Logic (Gemini) · Firebase App Check · Cloud Firestore · Google Sign-In (`CredentialManager`) · Jetpack DataStore · Coil `2.7.0`

Android Dex delivers a Samsung DeX-inspired automotive desktop environment on Android phones and compatible external displays, paired with an **official, Google Play-compliant Android Auto `CarAppService`**, a streaming **Gemini AI Co-Pilot** (via Firebase AI Logic + App Check), and **UID-scoped Cloud Firestore profile sync** (via Google Sign-In).

> **Engineering Honesty Notice:** Ordinary Android Auto apps cannot launch arbitrary third-party Android windows, mirror unrestricted phone screens, or bypass Google's template rules. Android Dex strictly uses official APIs — no root, no Accessibility abuse, no `QUERY_ALL_PACKAGES`, no ad SDKs, no client-side Gemini API keys, and no prohibited projection hacks.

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
| Custom wallpapers (`PickVisualMedia`), themes, RTL switch | ℹ️ Day/Night only on host | ✅ Full customization |
| Arbitrary screen mirroring / unrestricted video | ❌ Prohibited | ⚠️ Blocked while driving |

---

## 2. Application Architecture

```text
app/src/main/java/com/example/
├── MainActivity.kt                        # App Check init, edge-to-edge host & lifecycle refresh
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
│   ├── model/DexModels.kt                 # Immutable state, profiles, tabs & settings models
│   ├── storage/DexPreferencesRepository.kt # Jetpack DataStore + validated JSON backup/restore
│   └── strings/DexStrings.kt              # Complete English (LTR) & Persian (RTL) string tables
└── ui/
    ├── components/DexSharedComponents.kt  # WallpaperBackground, DexGlassCard, CompatibilityBadge
    ├── desktop/
    │   ├── AndroidDexApp.kt               # Adaptive Dock / SideRail shell, dialogs & BackHandler
    │   ├── AppsScreen.kt                  # Searchable, filterable Grid/List app catalog
    │   ├── DesktopScreen.kt               # DeX cockpit workspace, media deck & floating panels
    │   ├── DexViewModel.kt                # Unidirectional StateFlow, AI & Cloud sync coordinator
    │   └── QuickSettingsPanel.kt          # Floating Control Center overlay
    ├── tabs/
    │   ├── AboutTabScreen.kt              # v1.2.0 info, Firebase/Gemini badges, changelog & privacy
    │   ├── AssistantTabScreen.kt          # Streaming Gemini AI Co-Pilot tab with quick prompts
    │   ├── GuideTabScreen.kt              # Feasibility, matrix, architecture, setup & troubleshooting
    │   └── SettingsTabScreen.kt           # Personalization modules, Photo Picker & Cloud Sync card
    └── theme/
        ├── Color.kt                       # Cockpit Dark, AMOLED, Daylight & 5 accent palettes
        ├── Theme.kt                       # Dynamic RTL/LTR Material 3 theme engine
        └── Type.kt                        # Space Grotesk, Inter, Vazirmatn & JetBrains Mono
```

---

## 3. Verifying in the Official Android Auto Launcher

1. Open **Android Auto** settings on your Android phone.
2. Scroll to **Version** and tap it 10 times to unlock **Developer Settings**.
3. Open the overflow menu → **Developer settings** → enable **Unknown sources** (for local debug builds).
4. Connect to a compatible head unit (USB or Wireless) or Google's **Desktop Head Unit (DHU)**.
5. Confirm **Android Dex** appears in the launcher (registered via `com.google.android.gms.car.application` → `@xml/automotive_app_desc` and `androidx.car.app.category.POI`).

---

## 4. Build & Test Instructions

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run local JVM unit tests
./gradlew :app:testDebugUnitTest

# Run Firestore security rules tests (with emulator on 127.0.0.1:8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## 5. Changelog

### v1.2.0 (`Build 3`)
- Added **Firebase AI Logic (Gemini)** streaming Co-Pilot tab (`AssistantTabScreen`) with quick automotive prompts, live diagnostics context, and automatic transient-error failover (`gemini-4-hydrogen` → `gemini-3.5-flash-lite`) protected by **Firebase App Check**.
- Added **Cloud Firestore** workspace profile sync (`upload`, `apply`, `delete`, real-time listener) on a dedicated named database, gated behind **Google Sign-In** via Jetpack `CredentialManager`.
- Added strict zero-trust **`firestore.rules`** and `firebase-blueprint.json`, verified with local emulator tests (`4/4` passing) and deployed.
- Removed unused client-side `GEMINI_API_KEY` placeholder from `.env.example` (no API key required with Firebase AI Logic + App Check).
- Updated **About**, **Settings**, **Guide**, Android Auto policy text, and this `README.md` to `v1.2.0 (Build 3)`.

### v1.1.0 (`Build 2`)
- Initial full implementation of **Android Dex** with official Android Auto `CarAppService` (`androidx.car.app:app:1.7.0`).
- Added responsive DeX desktop workspace with floating/minimizable panels, live clock styles, and real `AudioManager` media controls.
- Added Play-compliant targeted `<queries>` app discovery and honest 4-tier compatibility classification.
- Added full bilingual **English (LTR)** & **Persian (RTL)** interface with bundled **Vazirmatn**, **Space Grotesk**, **Inter**, and **JetBrains Mono** fonts.
- Added zero-permission Android Photo Picker wallpaper selection, Workspace Profiles, and validated JSON Backup/Restore via Jetpack DataStore.
- Added custom adaptive launcher icon across all density buckets (`mdpi`–`xxxhdpi`).

---

## 6. Security & Privacy Compliance

- **Local-first with optional cloud sync:** All preferences, pinned shortcuts, profiles, and backups stay on device in Jetpack DataStore. Optional cloud sync writes only to `/users/{userId}/profiles/{profileId}` under the signed-in Google account with strict default-deny `firestore.rules`.
- **Zero client-side AI secrets:** Gemini calls go through **Firebase AI Logic** attested by **Firebase App Check** (Debug provider in debug builds, reCAPTCHA Enterprise in release builds).
- **Google Sign-In only:** Uses Jetpack `CredentialManager` (`GetSignInWithGoogleOption`). Anonymous auth and email/password auth are never used.
- **Minimal permissions:** Uses only install-time `ACCESS_NETWORK_STATE` (and standard `INTERNET` via Firebase SDKs). No `QUERY_ALL_PACKAGES`, no `BIND_ACCESSIBILITY_SERVICE`, no `SYSTEM_ALERT_WINDOW`, no storage permissions, no SMS/call-log permissions, and no advertising SDKs.
- **Host validation:** `AndroidDexCarAppService` enforces `HostValidator` allowlist (`hosts_allowlist_sample`) in release builds.
