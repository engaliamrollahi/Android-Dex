package com.example.ui.desktop

import android.app.Application
import android.util.Log
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ai.ChatTurn
import com.example.core.ai.GeminiAssistantRepository
import com.example.core.catalog.AppCatalogRepository
import com.example.core.connectivity.EnvironmentMonitor
import com.example.core.firebase.CloudProfile
import com.example.core.firebase.CloudProfileRepository
import com.example.core.model.AccentColor
import com.example.core.model.AppCategory
import com.example.core.model.AppCompatibility
import com.example.core.model.AppLanguage
import com.example.core.model.CatalogApp
import com.example.core.model.ClockStyle
import com.example.core.model.DesktopDensity
import com.example.core.model.DesktopWindowId
import com.example.core.model.DesktopWindowState
import com.example.core.model.DexSettings
import com.example.core.model.DexTab
import com.example.core.model.DexThemeMode
import com.example.core.model.DockPosition
import com.example.core.model.DrawerLayoutMode
import com.example.core.model.EnvironmentDiagnostics
import com.example.core.model.EnvironmentMode
import com.example.core.model.PlayUpdateMode
import com.example.core.model.WallpaperPreset
import com.example.core.model.WorkspaceProfile
import com.example.core.storage.DexPreferencesRepository
import com.example.core.strings.getDexStrings
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "DexViewModel"

data class DexUiState(
    val isReady: Boolean = false,
    val activeTab: DexTab = DexTab.DESKTOP,
    val settings: DexSettings = DexSettings(),
    val diagnostics: EnvironmentDiagnostics = EnvironmentDiagnostics(),
    val environmentMode: EnvironmentMode = EnvironmentMode.STANDALONE_PHONE_DESKTOP,
    val catalog: List<CatalogApp> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: AppCategory = AppCategory.ALL,
    val showHiddenApps: Boolean = false,
    val quickSettingsOpen: Boolean = false,
    val pendingUnsupportedApp: CatalogApp? = null,
    val pendingDrivingConfirmApp: CatalogApp? = null,
    val windows: List<DesktopWindowState> = DesktopWindowId.entries.map { DesktopWindowState(it) },
    val backupDialogText: String? = null,
    val backupDialogIsImport: Boolean = false,
    // Firebase AI Logic (Gemini) state
    val aiMessages: List<ChatTurn> = emptyList(),
    val aiLoading: Boolean = false,
    val aiError: String? = null,
    // Firebase Auth + Cloud Firestore sync state
    val signedInUid: String? = null,
    val signedInEmail: String? = null,
    val cloudProfiles: List<CloudProfile> = emptyList(),
    val cloudSyncBusy: Boolean = false,
    val cloudSyncError: String? = null,
)

class DexViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = DexPreferencesRepository(application.applicationContext)
    private val envMonitor = EnvironmentMonitor(application.applicationContext)
    private val catalogRepo = AppCatalogRepository(application.applicationContext)
    private val geminiRepo by lazy { GeminiAssistantRepository() }
    private val cloudRepo by lazy { CloudProfileRepository(application.applicationContext) }

    private val _uiState = MutableStateFlow(DexUiState())
    val uiState: StateFlow<DexUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var cloudObserveJob: Job? = null
    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        _uiState.update {
            it.copy(
                signedInUid = user?.uid,
                signedInEmail = user?.email,
                cloudSyncError = null,
            )
        }
        if (user != null && user.uid.isNotBlank()) {
            startObservingCloudProfiles(user.uid)
        } else {
            cloudObserveJob?.cancel()
            cloudObserveJob = null
            _uiState.update { it.copy(cloudProfiles = emptyList()) }
        }
    }

    init {
        envMonitor.start()
        runCatching {
            val auth = Firebase.auth
            auth.addAuthStateListener(authListener)
        }
        viewModelScope.launch {
            val initialSettings = prefsRepo.settingsFlow.first()
            val apps = withContext(Dispatchers.IO) { catalogRepo.loadCatalog() }
            _uiState.update { state ->
                state.copy(
                    isReady = true,
                    activeTab = initialSettings.startupTab,
                    settings = initialSettings,
                    catalog = apps,
                    environmentMode = envMonitor.resolveEnvironmentMode(
                        state.diagnostics,
                        initialSettings.drivingSafeMode,
                        initialSettings.autoCarModeSwitch,
                    ),
                )
            }
        }
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { newSettings ->
                _uiState.update { state ->
                    state.copy(
                        settings = newSettings,
                        environmentMode = envMonitor.resolveEnvironmentMode(
                            state.diagnostics,
                            newSettings.drivingSafeMode,
                            newSettings.autoCarModeSwitch,
                        ),
                    )
                }
            }
        }
        viewModelScope.launch {
            envMonitor.diagnostics.collect { diag ->
                _uiState.update { state ->
                    state.copy(
                        diagnostics = diag,
                        environmentMode = envMonitor.resolveEnvironmentMode(
                            diag,
                            state.settings.drivingSafeMode,
                            state.settings.autoCarModeSwitch,
                        ),
                    )
                }
            }
        }
    }

    override fun onCleared() {
        cloudObserveJob?.cancel()
        runCatching { Firebase.auth.removeAuthStateListener(authListener) }
        envMonitor.stop()
        super.onCleared()
    }

    private fun startObservingCloudProfiles(uid: String) {
        cloudObserveJob?.cancel()
        cloudObserveJob = viewModelScope.launch {
            cloudRepo.observeProfiles(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    _uiState.update {
                        it.copy(cloudSyncError = rootError.localizedMessage ?: "Failed to sync cloud profiles.")
                    }
                }
                .collect { profiles ->
                    _uiState.update { it.copy(cloudProfiles = profiles, cloudSyncError = null) }
                }
        }
    }

    fun uploadProfileToCloud(profile: WorkspaceProfile) {
        val uid = _uiState.value.signedInUid
        if (uid.isNullOrBlank()) {
            _uiState.update { it.copy(cloudSyncError = "Please sign in with Google first.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cloudSyncBusy = true, cloudSyncError = null) }
            val result = cloudRepo.uploadProfile(profile, _uiState.value.settings.language)
            _uiState.update { state ->
                state.copy(
                    cloudSyncBusy = false,
                    cloudSyncError = result.exceptionOrNull()?.localizedMessage,
                )
            }
            if (result.isSuccess) {
                emitMessage(getDexStrings(_uiState.value.settings.language).profileSavedMsg)
            }
        }
    }

    fun deleteCloudProfile(profileId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cloudSyncBusy = true, cloudSyncError = null) }
            val result = cloudRepo.deleteProfile(profileId)
            _uiState.update { state ->
                state.copy(
                    cloudSyncBusy = false,
                    cloudSyncError = result.exceptionOrNull()?.localizedMessage,
                )
            }
        }
    }

    fun sendAiPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _uiState.value.aiLoading) return
        val priorHistory = _uiState.value.aiMessages
        val userTurn = ChatTurn(id = "u_${UUID.randomUUID()}", isUser = true, text = trimmed)
        val modelTurnId = "m_${UUID.randomUUID()}"
        val placeholderTurn = ChatTurn(id = modelTurnId, isUser = false, text = "", isStreaming = true)

        _uiState.update { state ->
            state.copy(
                aiMessages = state.aiMessages + userTurn + placeholderTurn,
                aiLoading = true,
                aiError = null,
            )
        }

        viewModelScope.launch {
            try {
                val reply = geminiRepo.streamReply(
                    history = priorHistory,
                    userMessage = trimmed,
                    onChunk = { accumulated ->
                        _uiState.update { state ->
                            state.copy(
                                aiMessages = state.aiMessages.map { turn ->
                                    if (turn.id == modelTurnId) turn.copy(text = accumulated, isStreaming = true)
                                    else turn
                                },
                            )
                        }
                    },
                )
                if (reply.isNotBlank()) {
                    _uiState.update { state ->
                        state.copy(
                            aiLoading = false,
                            aiMessages = state.aiMessages.map { turn ->
                                if (turn.id == modelTurnId) turn.copy(text = reply, isStreaming = false)
                                else turn
                            },
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            aiLoading = false,
                            aiError = "Gemini returned an empty response.",
                            aiMessages = state.aiMessages.filterNot { it.id == modelTurnId },
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini streaming timed out after fallback attempt", e)
                _uiState.update { state ->
                    state.copy(
                        aiLoading = false,
                        aiError = "Request timed out. Please check your connection and try again.",
                        aiMessages = state.aiMessages.filterNot { it.id == modelTurnId && it.text.isBlank() },
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _uiState.update { state ->
                    state.copy(
                        aiLoading = false,
                        aiError = e.localizedMessage ?: "Gemini request failed.",
                        aiMessages = state.aiMessages.filterNot { it.id == modelTurnId && it.text.isBlank() },
                    )
                }
            }
        }
    }

    fun clearAiChat() {
        _uiState.update { it.copy(aiMessages = emptyList(), aiError = null, aiLoading = false) }
    }

    fun setCloudSyncError(message: String?) {
        _uiState.update { it.copy(cloudSyncError = message) }
    }

    fun selectTab(tab: DexTab) {
        _uiState.update { it.copy(activeTab = tab, quickSettingsOpen = false) }
    }

    fun toggleQuickSettings(open: Boolean? = null) {
        _uiState.update { it.copy(quickSettingsOpen = open ?: !it.quickSettingsOpen) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleShowHiddenApps() {
        _uiState.update { it.copy(showHiddenApps = !it.showHiddenApps) }
    }

    fun refreshDiagnostics(notify: Boolean = true) {
        envMonitor.refresh()
        if (notify) {
            emitMessage(getDexStrings(_uiState.value.settings.language).diagnosticsRefreshedMsg)
        }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) { catalogRepo.loadCatalog() }
            _uiState.update { it.copy(catalog = apps) }
        }
    }

    fun setVolumePercent(percent: Int) {
        envMonitor.setMusicVolumePercent(percent)
    }

    fun sendMediaPlayPause() = envMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun sendMediaNext() = envMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    fun sendMediaPrevious() = envMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)

    fun onAppClicked(app: CatalogApp) {
        val state = _uiState.value
        if (app.id == "shortcut_media") {
            openWindow(DesktopWindowId.MEDIA_DECK)
            selectTab(DexTab.DESKTOP)
            return
        }
        if (app.compatibility == AppCompatibility.UNSUPPORTED) {
            _uiState.update { it.copy(pendingUnsupportedApp = app) }
            return
        }
        if (state.settings.drivingSafeMode &&
            state.settings.confirmDistractingActions &&
            app.compatibility == AppCompatibility.PHONE_SIDE_ONLY
        ) {
            _uiState.update { it.copy(pendingDrivingConfirmApp = app) }
            return
        }
        executeLaunch(app)
    }

    fun confirmDrivingLaunch() {
        val app = _uiState.value.pendingDrivingConfirmApp ?: return
        _uiState.update { it.copy(pendingDrivingConfirmApp = null) }
        executeLaunch(app)
    }

    fun dismissDialogs() {
        _uiState.update {
            it.copy(
                pendingUnsupportedApp = null,
                pendingDrivingConfirmApp = null,
                backupDialogText = null,
            )
        }
    }

    fun launchAlternative(app: CatalogApp) {
        _uiState.update { it.copy(pendingUnsupportedApp = null) }
        val url = app.fallbackUrl ?: return
        val ok = catalogRepo.openUrl(url)
        val strings = getDexStrings(_uiState.value.settings.language)
        emitMessage(if (ok) "${strings.appLaunchedMsg}: ${app.label}" else strings.appLaunchFailedMsg)
    }

    fun forceLaunchOnPhone(app: CatalogApp) {
        _uiState.update { it.copy(pendingUnsupportedApp = null) }
        executeLaunch(app)
    }

    private fun executeLaunch(app: CatalogApp) {
        val ok = catalogRepo.launchApp(app)
        val strings = getDexStrings(_uiState.value.settings.language)
        if (ok) {
            emitMessage("${strings.appLaunchedMsg}: ${app.label}")
            updateSettings { current ->
                current.copy(recentAppIds = (listOf(app.id) + current.recentAppIds).distinct().take(12))
            }
        } else {
            emitMessage(strings.appLaunchFailedMsg)
        }
    }

    fun openUrl(url: String) {
        val ok = catalogRepo.openUrl(url)
        if (!ok) emitMessage(getDexStrings(_uiState.value.settings.language).appLaunchFailedMsg)
    }

    fun openWindow(id: DesktopWindowId) {
        if (_uiState.value.settings.drivingSafeMode && id != DesktopWindowId.MEDIA_DECK) {
            emitMessage(getDexStrings(_uiState.value.settings.language).parkedOnlyNotice)
            return
        }
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id == id) win.copy(isOpen = true, isMinimized = false) else win
                },
            )
        }
    }

    fun toggleMinimizeWindow(id: DesktopWindowId) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id == id) win.copy(isMinimized = !win.isMinimized) else win
                },
            )
        }
    }

    fun toggleExpandWindow(id: DesktopWindowId) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id == id) win.copy(isExpanded = !win.isExpanded) else win
                },
            )
        }
    }

    fun closeWindow(id: DesktopWindowId) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id == id) win.copy(isOpen = false, isMinimized = false, isExpanded = false) else win
                },
            )
        }
    }

    fun setThemeMode(mode: DexThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun setAccentColor(accent: AccentColor) = updateSettings { it.copy(accentColor = accent) }
    fun setWallpaperPreset(preset: WallpaperPreset) = updateSettings { it.copy(wallpaperPreset = preset) }
    fun setCustomWallpaperUri(uri: String?) = updateSettings {
        it.copy(
            customWallpaperUri = uri,
            wallpaperPreset = if (!uri.isNullOrBlank()) WallpaperPreset.CUSTOM else WallpaperPreset.COCKPIT,
        )
    }
    fun setSurfaceOpacity(value: Float) = updateSettings { it.copy(surfaceOpacity = value.coerceIn(0.45f, 1.0f)) }
    fun setIconSizeDp(value: Int) = updateSettings { it.copy(iconSizeDp = value.coerceIn(40, 72)) }
    fun setIconCornerRadiusDp(value: Int) = updateSettings { it.copy(iconCornerRadiusDp = value.coerceIn(6, 32)) }
    fun setFontScale(value: Float) = updateSettings { it.copy(fontScale = value.coerceIn(0.85f, 1.35f)) }
    fun setCardCornerRadiusDp(value: Int) = updateSettings { it.copy(cardCornerRadiusDp = value.coerceIn(8, 28)) }
    fun setDockHeightDp(value: Int) = updateSettings { it.copy(dockHeightDp = value.coerceIn(58, 92)) }
    fun setDockPosition(pos: DockPosition) = updateSettings { it.copy(dockPosition = pos) }
    fun setClockStyle(style: ClockStyle) = updateSettings { it.copy(clockStyle = style) }
    fun setDrawerLayout(layout: DrawerLayoutMode) = updateSettings { it.copy(drawerLayout = layout) }
    fun setDensity(density: DesktopDensity) = updateSettings { it.copy(density = density) }
    fun setReducedMotion(enabled: Boolean) = updateSettings { it.copy(reducedMotion = enabled) }
    fun setDrivingSafeMode(enabled: Boolean) = updateSettings { it.copy(drivingSafeMode = enabled) }
    fun setAutoCarModeSwitch(enabled: Boolean) = updateSettings { it.copy(autoCarModeSwitch = enabled) }
    fun setHighContrast(enabled: Boolean) = updateSettings { it.copy(highContrast = enabled) }
    fun setLargeButtonMode(enabled: Boolean) = updateSettings { it.copy(largeButtonMode = enabled) }
    fun setConfirmDistracting(enabled: Boolean) = updateSettings { it.copy(confirmDistractingActions = enabled) }
    fun setShowMediaWidget(enabled: Boolean) = updateSettings { it.copy(showMediaWidget = enabled) }
    fun setStartupTab(tab: DexTab) = updateSettings { it.copy(startupTab = tab) }
    fun setLanguage(lang: AppLanguage) = updateSettings { it.copy(language = lang) }
    fun setAutoCheckPlayUpdates(enabled: Boolean) = updateSettings { it.copy(autoCheckPlayUpdates = enabled) }
    fun setPreferredUpdateMode(mode: PlayUpdateMode) = updateSettings { it.copy(preferredUpdateMode = mode) }

    fun togglePinApp(appId: String) = updateSettings { current ->
        val updated = if (appId in current.pinnedAppIds) {
            current.pinnedAppIds.filterNot { it == appId }
        } else {
            (current.pinnedAppIds + appId).take(12)
        }
        current.copy(pinnedAppIds = updated)
    }

    fun toggleFavoriteApp(appId: String) = updateSettings { current ->
        val updated = if (appId in current.favoriteAppIds) current.favoriteAppIds - appId else current.favoriteAppIds + appId
        current.copy(favoriteAppIds = updated)
    }

    fun toggleHideApp(appId: String) = updateSettings { current ->
        val updated = if (appId in current.hiddenAppIds) current.hiddenAppIds - appId else current.hiddenAppIds + appId
        current.copy(hiddenAppIds = updated)
    }

    fun resetHiddenApps() = updateSettings { it.copy(hiddenAppIds = emptySet()) }

    fun saveWorkspaceProfile(name: String) {
        val clean = name.trim().take(36)
        if (clean.isEmpty()) return
        val s = _uiState.value.settings
        val profile = WorkspaceProfile(
            id = "profile_${UUID.randomUUID().toString().take(8)}",
            name = clean,
            themeMode = s.themeMode,
            accentColor = s.accentColor,
            density = s.density,
            dockPosition = s.dockPosition,
            wallpaperPreset = if (s.wallpaperPreset == WallpaperPreset.CUSTOM) WallpaperPreset.COCKPIT else s.wallpaperPreset,
            drivingSafeMode = s.drivingSafeMode,
            pinnedAppIds = s.pinnedAppIds,
        )
        updateSettings { current -> current.copy(profiles = current.profiles + profile) }
        emitMessage(getDexStrings(s.language).profileSavedMsg)
    }

    fun applyWorkspaceProfile(profile: WorkspaceProfile) {
        updateSettings { current ->
            current.copy(
                themeMode = profile.themeMode,
                accentColor = profile.accentColor,
                density = profile.density,
                dockPosition = profile.dockPosition,
                wallpaperPreset = profile.wallpaperPreset,
                drivingSafeMode = profile.drivingSafeMode,
                pinnedAppIds = profile.pinnedAppIds.ifEmpty { current.pinnedAppIds },
            )
        }
        emitMessage("${getDexStrings(_uiState.value.settings.language).profileAppliedMsg} (${profile.name})")
    }

    fun deleteWorkspaceProfile(profileId: String) {
        updateSettings { current ->
            if (current.profiles.size <= 1) current
            else current.copy(profiles = current.profiles.filterNot { it.id == profileId })
        }
    }

    fun openExportBackup() {
        val json = prefsRepo.exportToJson(_uiState.value.settings)
        _uiState.update { it.copy(backupDialogText = json, backupDialogIsImport = false) }
        emitMessage(getDexStrings(_uiState.value.settings.language).backupExportedMsg)
    }

    fun openImportBackup() {
        _uiState.update { it.copy(backupDialogText = "", backupDialogIsImport = true) }
    }

    fun submitImportBackup(rawJson: String) {
        val current = _uiState.value.settings
        val strings = getDexStrings(current.language)
        val parsed = prefsRepo.parseBackupJson(rawJson, current)
        parsed.onSuccess { restored ->
            updateSettings { restored }
            _uiState.update { it.copy(backupDialogText = null, backupDialogIsImport = false) }
            emitMessage(strings.backupImportedMsg)
        }.onFailure {
            emitMessage(strings.backupInvalidMsg)
        }
    }

    fun resetAllDefaults() {
        val lang = _uiState.value.settings.language
        viewModelScope.launch {
            prefsRepo.resetDefaults()
            emitMessage(getDexStrings(lang).resetDefaultsMsg)
        }
    }

    private fun updateSettings(transform: (DexSettings) -> DexSettings) {
        viewModelScope.launch { prefsRepo.updateSettings(transform) }
    }

    private fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }
}
