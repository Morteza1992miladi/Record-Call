package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.RecordCallRoot
import com.example.ui.theme.RecordCallTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.util.XiaomiHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntentExtras(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                viewModel.refreshDeviceHealth()
                viewModel.syncFolder()
            }

            // Prompt cleanly for permissions on very first launch if not granted yet
            LaunchedEffect(Unit) {
                viewModel.refreshDeviceHealth()
                if (!viewModel.deviceHealth.value.hasCorePermissions) {
                    permissionLauncher.launch(XiaomiHelper.getRequiredRuntimePermissions())
                }
            }

            RecordCallTheme(darkTheme = settings.darkThemeEnabled) {
                RecordCallRoot(
                    viewModel = viewModel,
                    onRequestPermissions = {
                        permissionLauncher.launch(XiaomiHelper.getRequiredRuntimePermissions())
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntentExtras(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDeviceHealth()
    }

    private fun handleIntentExtras(intent: Intent?) {
        val playId = intent?.getLongExtra(EXTRA_PLAY_RECORDING_ID, -1L) ?: -1L
        if (playId > 0L) {
            viewModel.openRecordingById(playId)
            intent?.removeExtra(EXTRA_PLAY_RECORDING_ID)
        }
    }

    companion object {
        const val EXTRA_PLAY_RECORDING_ID = "extra_play_recording_id"
    }
}
