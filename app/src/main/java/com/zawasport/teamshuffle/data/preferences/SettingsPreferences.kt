package com.zawasport.teamshuffle.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "team_shuffle_settings")

@Singleton
class SettingsPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val dynamicColorKey = booleanPreferencesKey("dynamic_color")
    private val playersSeededKey = booleanPreferencesKey("players_seeded")
    private val onboardingDoneKey = booleanPreferencesKey("onboarding_done")

    val isDarkTheme: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        prefs[darkThemeKey]
    }

    val useDynamicColor: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[dynamicColorKey] ?: false
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[onboardingDoneKey] ?: false
    }

    suspend fun setDarkTheme(enabled: Boolean?) {
        context.dataStore.edit { prefs ->
            if (enabled == null) {
                prefs.remove(darkThemeKey)
            } else {
                prefs[darkThemeKey] = enabled
            }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[dynamicColorKey] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[onboardingDoneKey] = completed
        }
    }

    suspend fun isPlayersSeeded(): Boolean {
        var seeded = false
        context.dataStore.edit { prefs ->
            seeded = prefs[playersSeededKey] ?: false
            if (!seeded) {
                prefs[playersSeededKey] = true
            }
        }
        return seeded
    }
}
