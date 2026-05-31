package com.zawasport.teamshuffle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zawasport.teamshuffle.ui.navigation.TeamShuffleNavHost
import com.zawasport.teamshuffle.ui.screens.onboarding.OnboardingScreen
import com.zawasport.teamshuffle.ui.theme.TeamShuffleTheme
import com.zawasport.teamshuffle.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        var keepSplash = true
        splashScreen.setKeepOnScreenCondition { keepSplash }

        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()

            if (settingsState.loaded) {
                keepSplash = false
            }

            TeamShuffleTheme(
                darkTheme = settingsState.darkTheme ?: systemDark,
                dynamicColor = settingsState.useDynamicColor,
            ) {
                when (settingsState.onboardingCompleted) {
                    null -> Unit
                    false -> OnboardingScreen(onFinish = settingsViewModel::completeOnboarding)
                    true -> TeamShuffleNavHost()
                }
            }
        }
    }
}
