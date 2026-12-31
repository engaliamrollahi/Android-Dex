package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.core.firebase.configureAppCheck
import com.example.ui.desktop.AndroidDexApp
import com.example.ui.desktop.DexViewModel

class MainActivity : ComponentActivity() {

    private val dexViewModel: DexViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE setContent, ViewModels, or any Firebase call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            AndroidDexApp(viewModel = dexViewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        dexViewModel.refreshDiagnostics(notify = false)
    }
}
