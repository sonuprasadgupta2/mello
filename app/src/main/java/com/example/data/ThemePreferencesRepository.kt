package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.PastelThemeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.melloDataStore by preferencesDataStore(name = "mello_theme_prefs")

enum class DarkModePreference(val key: String, val label: String) {
    Dark("Dark", "Balanced Dark"),
    System("System", "System Default"),
    Light("Light", "Soft Light");

    companion object {
        fun fromKey(key: String?): DarkModePreference {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: Dark
        }
    }
}

data class ThemePreferences(
    val pastelTheme: PastelThemeOption = PastelThemeOption.Lavender,
    val darkMode: DarkModePreference = DarkModePreference.Dark
)

class ThemePreferencesRepository(private val context: Context) {
    private val appContext = context.applicationContext

    val themePreferencesFlow: Flow<ThemePreferences> = appContext.melloDataStore.data.map { prefs ->
        ThemePreferences(
            pastelTheme = PastelThemeOption.fromKey(prefs[KEY_PASTEL_THEME]),
            darkMode = DarkModePreference.fromKey(prefs[KEY_BALANCED_DARK_MODE])
        )
    }

    suspend fun setPastelTheme(option: PastelThemeOption) {
        appContext.melloDataStore.edit { prefs ->
            prefs[KEY_PASTEL_THEME] = option.key
        }
    }

    suspend fun setDarkModePreference(mode: DarkModePreference) {
        appContext.melloDataStore.edit { prefs ->
            prefs[KEY_BALANCED_DARK_MODE] = mode.key
        }
    }

    private companion object {
        val KEY_PASTEL_THEME = stringPreferencesKey("pastel_theme_key")
        val KEY_BALANCED_DARK_MODE = stringPreferencesKey("balanced_dark_mode_v2")
    }
}
