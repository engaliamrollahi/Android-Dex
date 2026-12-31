package com.example.core.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.example.core.model.PlayUpdateMode
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "PlayUpdateManager"

/**
 * Immutable UI representation of Google Play's lightweight (delta/split-AAB) In-App Update flow.
 */
sealed interface PlayUpdateUiState {
    data object Idle : PlayUpdateUiState
    data object Checking : PlayUpdateUiState
    data object UpToDate : PlayUpdateUiState

    data class UpdateAvailable(
        val availableVersionCode: Int,
        val clientVersionStalenessDays: Int?,
        val updatePriority: Int,
        val isFlexibleAllowed: Boolean,
        val isImmediateAllowed: Boolean,
    ) : PlayUpdateUiState

    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytesToDownload: Long,
    ) : PlayUpdateUiState {
        val progressFraction: Float
            get() = if (totalBytesToDownload > 0L) {
                (bytesDownloaded.toFloat() / totalBytesToDownload.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
    }

    data object Downloaded : PlayUpdateUiState
    data object Installing : PlayUpdateUiState

    /**
     * Expected on side-loaded debug builds, emulators without Play Store, or apps not yet published on Play.
     */
    data class Unavailable(val detail: String) : PlayUpdateUiState
    data class Failed(val detail: String) : PlayUpdateUiState
}

/**
 * Official Google Play In-App Updates coordinator.
 *
 * Uses Play Store's native binary delta patching and Android App Bundle (AAB) split delivery
 * to minimize download sizes without requiring REQUEST_INSTALL_PACKAGES or any custom APK loader.
 */
class PlayUpdateManager(private val context: Context) {

    private val appUpdateManager: AppUpdateManager by lazy {
        AppUpdateManagerFactory.create(context.applicationContext)
    }

    private val _state = MutableStateFlow<PlayUpdateUiState>(PlayUpdateUiState.Idle)
    val state: StateFlow<PlayUpdateUiState> = _state.asStateFlow()

    private var cachedUpdateInfo: AppUpdateInfo? = null
    private var listenerRegistered = false

    private val installStateListener = InstallStateUpdatedListener { installState ->
        handleInstallState(installState)
    }

    fun registerListener() {
        if (listenerRegistered) return
        runCatching {
            appUpdateManager.registerListener(installStateListener)
            listenerRegistered = true
        }.onFailure { err ->
            Log.w(TAG, "Unable to register Play InstallStateUpdatedListener", err)
        }
    }

    fun unregisterListener() {
        if (!listenerRegistered) return
        runCatching {
            appUpdateManager.unregisterListener(installStateListener)
            listenerRegistered = false
        }.onFailure { err ->
            Log.w(TAG, "Unable to unregister Play InstallStateUpdatedListener", err)
        }
    }

    /**
     * Queries Google Play for available delta/split updates and handles stalled or downloaded states.
     */
    fun checkForUpdates(
        autoResumeImmediateLauncher: ActivityResultLauncher<IntentSenderRequest>? = null,
        silent: Boolean = false,
    ) {
        if (!silent) {
            _state.value = PlayUpdateUiState.Checking
        }
        runCatching {
            appUpdateManager.appUpdateInfo
                .addOnSuccessListener { info ->
                    cachedUpdateInfo = info
                    when {
                        info.installStatus() == InstallStatus.DOWNLOADED -> {
                            _state.value = PlayUpdateUiState.Downloaded
                        }
                        info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                            if (autoResumeImmediateLauncher != null &&
                                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                            ) {
                                startUpdateFlow(info, PlayUpdateMode.IMMEDIATE, autoResumeImmediateLauncher)
                            } else {
                                _state.value = PlayUpdateUiState.Installing
                            }
                        }
                        info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                            _state.value = PlayUpdateUiState.UpdateAvailable(
                                availableVersionCode = info.availableVersionCode(),
                                clientVersionStalenessDays = info.clientVersionStalenessDays(),
                                updatePriority = info.updatePriority(),
                                isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                                isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                            )
                        }
                        else -> {
                            _state.value = PlayUpdateUiState.UpToDate
                        }
                    }
                }
                .addOnFailureListener { error ->
                    val message = error.localizedMessage.orEmpty()
                    Log.w(TAG, "Play in-app update check unavailable: $message")
                    val isStoreUnavailable = isPlayStoreUnavailableError(message)
                    if (isStoreUnavailable) {
                        _state.value = PlayUpdateUiState.Unavailable(
                            detail = extractFriendlyError(error),
                        )
                    } else if (!silent) {
                        _state.value = PlayUpdateUiState.Failed(extractFriendlyError(error))
                    }
                }
        }.onFailure { error ->
            Log.w(TAG, "Play UpdateManager invocation failed", error)
            if (!silent) {
                _state.value = PlayUpdateUiState.Unavailable(extractFriendlyError(error))
            }
        }
    }

    /**
     * Launches Google Play's official update sheet using either Flexible (background delta download)
     * or Immediate (full-screen update) mode.
     */
    fun startUpdate(
        mode: PlayUpdateMode,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
    ): Boolean {
        val info = cachedUpdateInfo ?: run {
            checkForUpdates(autoResumeImmediateLauncher = null, silent = false)
            return false
        }
        return startUpdateFlow(info, mode, launcher)
    }

    private fun startUpdateFlow(
        info: AppUpdateInfo,
        preferredMode: PlayUpdateMode,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
    ): Boolean {
        val targetType = when {
            preferredMode == PlayUpdateMode.FLEXIBLE && info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) ->
                AppUpdateType.FLEXIBLE
            preferredMode == PlayUpdateMode.IMMEDIATE && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) ->
                AppUpdateType.IMMEDIATE
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            else -> return false
        }
        return runCatching {
            val options = AppUpdateOptions.newBuilder(targetType).build()
            appUpdateManager.startUpdateFlowForResult(info, launcher, options)
        }.onFailure { error ->
            Log.e(TAG, "Failed to launch Play update flow", error)
            _state.value = PlayUpdateUiState.Failed(extractFriendlyError(error))
        }.getOrDefault(false)
    }

    /**
     * Completes a downloaded Flexible update. Triggers Play's verified restart & install flow.
     */
    fun completeFlexibleUpdate() {
        runCatching {
            _state.value = PlayUpdateUiState.Installing
            appUpdateManager.completeUpdate()
                .addOnFailureListener { err ->
                    Log.e(TAG, "completeUpdate() failed", err)
                    _state.value = PlayUpdateUiState.Failed(extractFriendlyError(err))
                }
        }.onFailure { err ->
            Log.e(TAG, "completeUpdate() threw", err)
            _state.value = PlayUpdateUiState.Failed(extractFriendlyError(err))
        }
    }

    fun onUpdateFlowResult(resultCode: Int, wasCancelled: Boolean) {
        if (wasCancelled) {
            // Re-check gently so the user can retry without losing availability info.
            val info = cachedUpdateInfo
            if (info != null && info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                _state.value = PlayUpdateUiState.UpdateAvailable(
                    availableVersionCode = info.availableVersionCode(),
                    clientVersionStalenessDays = info.clientVersionStalenessDays(),
                    updatePriority = info.updatePriority(),
                    isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                    isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                )
            } else {
                _state.value = PlayUpdateUiState.Idle
            }
        } else if (resultCode == android.app.Activity.RESULT_OK) {
            Log.i(TAG, "User accepted Play in-app update flow")
        }
    }

    private fun handleInstallState(installState: InstallState) {
        when (installState.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                _state.value = PlayUpdateUiState.Downloading(
                    bytesDownloaded = installState.bytesDownloaded(),
                    totalBytesToDownload = installState.totalBytesToDownload(),
                )
            }
            InstallStatus.DOWNLOADED -> {
                _state.value = PlayUpdateUiState.Downloaded
            }
            InstallStatus.INSTALLING -> {
                _state.value = PlayUpdateUiState.Installing
            }
            InstallStatus.INSTALLED -> {
                _state.value = PlayUpdateUiState.UpToDate
            }
            InstallStatus.FAILED -> {
                val code = installState.installErrorCode()
                _state.value = PlayUpdateUiState.Failed(installErrorLabel(code))
            }
            InstallStatus.CANCELED -> {
                _state.value = PlayUpdateUiState.Idle
            }
            else -> Unit
        }
    }

    private fun extractFriendlyError(error: Throwable): String {
        val msg = error.localizedMessage.orEmpty()
        return when {
            msg.contains("-10") || msg.contains("ERROR_APP_NOT_OWNED", ignoreCase = true) ->
                "ERROR_APP_NOT_OWNED"
            msg.contains("-6") || msg.contains("ERROR_INSTALL_NOT_ALLOWED", ignoreCase = true) ->
                "ERROR_INSTALL_NOT_ALLOWED"
            msg.contains("-3") || msg.contains("ERROR_API_NOT_AVAILABLE", ignoreCase = true) ->
                "ERROR_API_NOT_AVAILABLE"
            msg.contains("Play Store", ignoreCase = true) || msg.contains("not installed", ignoreCase = true) ->
                "PLAY_STORE_UNAVAILABLE"
            msg.isNotBlank() -> msg
            else -> "UPDATE_UNAVAILABLE"
        }
    }

    private fun isPlayStoreUnavailableError(message: String): Boolean =
        message.contains("-10") ||
            message.contains("-3") ||
            message.contains("-6") ||
            message.contains("ERROR_APP_NOT_OWNED", ignoreCase = true) ||
            message.contains("ERROR_API_NOT_AVAILABLE", ignoreCase = true) ||
            message.contains("ERROR_INSTALL_NOT_ALLOWED", ignoreCase = true) ||
            message.contains("Play Store", ignoreCase = true) ||
            message.contains("Bind", ignoreCase = true)

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes <= 0L) return "0 KB"
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            return if (mb >= 1.0) {
                String.format(Locale.US, "%.1f MB", mb)
            } else {
                String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
            }
        }

        fun installErrorLabel(errorCode: Int): String = when (errorCode) {
            InstallErrorCode.ERROR_API_NOT_AVAILABLE -> "ERROR_API_NOT_AVAILABLE"
            InstallErrorCode.ERROR_APP_NOT_OWNED -> "ERROR_APP_NOT_OWNED"
            InstallErrorCode.ERROR_DOWNLOAD_NOT_PRESENT -> "ERROR_DOWNLOAD_NOT_PRESENT"
            InstallErrorCode.ERROR_INSTALL_NOT_ALLOWED -> "ERROR_INSTALL_NOT_ALLOWED"
            InstallErrorCode.ERROR_INSTALL_UNAVAILABLE -> "ERROR_INSTALL_UNAVAILABLE"
            InstallErrorCode.ERROR_INTERNAL_ERROR -> "ERROR_INTERNAL_ERROR"
            InstallErrorCode.ERROR_INVALID_REQUEST -> "ERROR_INVALID_REQUEST"
            InstallErrorCode.ERROR_PLAY_STORE_NOT_FOUND -> "ERROR_PLAY_STORE_NOT_FOUND"
            else -> "ERROR_CODE_$errorCode"
        }

        fun openPlayStoreListing(context: Context): Boolean {
            val pkg = context.packageName
            val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$pkg"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return try {
                context.startActivity(marketIntent)
                true
            } catch (_: ActivityNotFoundException) {
                runCatching { context.startActivity(webIntent) }.isSuccess
            }
        }
    }
}
