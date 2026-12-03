package com.codeatlas.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeatlas.app.domain.model.ProgressState
import com.codeatlas.app.ui.navigation.AppNavHost
import com.codeatlas.app.ui.theme.AppTheme
import com.codeatlas.app.ui.theme.rememberIsDarkTheme

/**
 * Single-activity Compose host: edge-to-edge bars, theme sync and global haptics.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val appContainer = (application as MainApplication).container
        setContent {
            val progress by appContainer.progressRepository.progress
                .collectAsStateWithLifecycle(initialValue = ProgressState())
            val isDarkTheme = rememberIsDarkTheme(progress.themeMode)

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            val systemHaptics = LocalHapticFeedback.current
            val effectiveHaptics = if (progress.haptics) systemHaptics else NoOpHapticFeedback

            CompositionLocalProvider(LocalHapticFeedback provides effectiveHaptics) {
                AppTheme(themeMode = progress.themeMode) {
                    AppNavHost(appContainer = appContainer)
                }
            }
        }
    }
}

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}
