package com.zawasport.teamshuffle.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zawasport.teamshuffle.data.preferences.SettingsPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val darkTheme: Boolean? = false,
    val useDynamicColor: Boolean = false,
    val onboardingCompleted: Boolean? = null,
    val loaded: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsPreferences: SettingsPreferences,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsPreferences.isDarkTheme,
        settingsPreferences.useDynamicColor,
        settingsPreferences.onboardingCompleted,
    ) { darkTheme, dynamicColor, onboardingDone ->
        SettingsUiState(
            darkTheme = darkTheme,
            useDynamicColor = dynamicColor,
            onboardingCompleted = onboardingDone,
            loaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState(),
    )

    fun setDarkTheme(enabled: Boolean?) {
        viewModelScope.launch {
            settingsPreferences.setDarkTheme(enabled)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsPreferences.setDynamicColor(enabled)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsPreferences.setOnboardingCompleted(true)
        }
    }
}
