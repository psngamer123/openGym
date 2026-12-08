package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.configureAppCheck
import com.example.notifications.RestTimerNotificationController
import com.example.ui.navigation.OpenGymRoot
import com.example.ui.theme.OpenGymTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        val app = application as OpenGymApplication
        MainViewModel.Factory(applicationContext, app.gymRepository, app.catalogRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModel, or Firebase call
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        handleLaunchIntent(intent)
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                runCatching {
                    attemptAutoSignIn(
                        context = this@MainActivity,
                        credentialManager = CredentialManager.create(this@MainActivity),
                        onAuthSuccess = { viewModel.refreshCloudAccount() },
                        onUnauthenticated = {},
                        scope = lifecycleScope
                    )
                }
            }
            OpenGymTheme(
                language = uiState.settings.language,
                themePreset = uiState.settings.themePreset,
                gradientCards = uiState.settings.gradientCards
            ) {
                OpenGymRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        if (intent == null) return
        val openActive = intent.getBooleanExtra(RestTimerNotificationController.EXTRA_OPEN_ACTIVE_WORKOUT, false)
        val startRoutineId = intent.getStringExtra(RestTimerNotificationController.EXTRA_START_ROUTINE_ID)
        if (openActive || !startRoutineId.isNullOrBlank()) {
            viewModel.handleExternalLaunchIntent(
                openActiveWorkout = openActive,
                startRoutineId = startRoutineId
            )
            intent.removeExtra(RestTimerNotificationController.EXTRA_OPEN_ACTIVE_WORKOUT)
            intent.removeExtra(RestTimerNotificationController.EXTRA_START_ROUTINE_ID)
        }
    }
}
