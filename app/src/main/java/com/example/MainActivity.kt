package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.NexusHubApp
import com.example.ui.NexusHubViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NexusHubViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_STOP -> {
                        val inPip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) isInPictureInPictureMode else false
                        viewModel.onAppStoppedLifecycle(isInPip = inPip)
                    }
                    Lifecycle.Event.ON_START -> {
                        viewModel.onAppStartedLifecycle()
                    }
                    else -> Unit
                }
            }
        )
        setContent {
            NexusHubApp(
                viewModel = viewModel,
                onRequestSystemPip = { enterSystemPip() }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT in Build.VERSION_CODES.O until Build.VERSION_CODES.S) {
            if (viewModel.uiState.value.floatingVideo.isVisible) {
                enterSystemPip()
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setSystemPipActive(isInPictureInPictureMode)
    }

    fun enterSystemPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val builder = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setAutoEnterEnabled(viewModel.uiState.value.floatingVideo.isVisible)
            }
            runCatching { enterPictureInPictureMode(builder.build()) }
        }
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return
        val action = incoming.action
        val dataString = incoming.dataString
        when {
            action == Intent.ACTION_ASSIST || incoming.getBooleanExtra(EXTRA_OPEN_VOICE_ASSISTANT, false) -> {
                viewModel.openVoiceAssistantFromSystem()
            }
            action == Intent.ACTION_VIEW && !dataString.isNullOrBlank() &&
                (dataString.startsWith("http://") || dataString.startsWith("https://")) -> {
                viewModel.openIncomingExternalUrl(dataString)
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_VOICE_ASSISTANT = "com.example.EXTRA_OPEN_VOICE_ASSISTANT"
    }
}
