package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.firebase.configureAppCheck
import com.example.core.model.PlayUpdateMode
import com.example.core.update.PlayUpdateManager
import com.example.ui.desktop.AndroidDexApp
import com.example.ui.desktop.DexViewModel

class MainActivity : ComponentActivity() {

    private val dexViewModel: DexViewModel by viewModels()
    private lateinit var playUpdateManager: PlayUpdateManager

    private val playUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        playUpdateManager.onUpdateFlowResult(
            resultCode = result.resultCode,
            wasCancelled = result.resultCode == Activity.RESULT_CANCELED,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE setContent, ViewModels, or any Firebase call.
        configureAppCheck(this, intent)
        playUpdateManager = PlayUpdateManager(applicationContext)
        enableEdgeToEdge()
        setContent {
            val updateState by playUpdateManager.state.collectAsStateWithLifecycle()
            AndroidDexApp(
                viewModel = dexViewModel,
                updateState = updateState,
                onCheckForUpdate = {
                    playUpdateManager.checkForUpdates(
                        autoResumeImmediateLauncher = playUpdateLauncher,
                        silent = false,
                    )
                },
                onStartUpdate = { mode: PlayUpdateMode ->
                    playUpdateManager.startUpdate(mode, playUpdateLauncher)
                },
                onCompleteFlexibleUpdate = {
                    playUpdateManager.completeFlexibleUpdate()
                },
                onOpenPlayStore = {
                    PlayUpdateManager.openPlayStoreListing(this)
                },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        playUpdateManager.registerListener()
    }

    override fun onResume() {
        super.onResume()
        dexViewModel.refreshDiagnostics(notify = false)
        // Always check for stalled immediate updates or already-downloaded flexible updates.
        if (dexViewModel.uiState.value.settings.autoCheckPlayUpdates) {
            playUpdateManager.checkForUpdates(
                autoResumeImmediateLauncher = playUpdateLauncher,
                silent = true,
            )
        }
    }

    override fun onStop() {
        playUpdateManager.unregisterListener()
        super.onStop()
    }
}
