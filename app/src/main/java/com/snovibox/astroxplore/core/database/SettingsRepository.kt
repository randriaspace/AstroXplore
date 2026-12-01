package com.snovibox.astroxplore.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AccentColorTheme(
    val displayName: String,
    val subtitle: String,
    val seedColorHex: Long
) {
    ASTRO_BLUE("Astro Blue", "Default signature blue", 0xFF1D9BF0),
    SYSTEM_DYNAMIC("System Accent", "Follows device wallpaper", 0xFF1D9BF0),
    VIOLET("Nebula Violet", "Luminous cosmic violet", 0xFF7C4DFF),
    EMERALD("Jade Emerald", "Observatory emerald", 0xFF0D9488),
    AMBER_GOLD("Solar Amber", "Warm solar-flare gold", 0xFFD97706),
    CORAL_ROSE("Supernova Rose", "Vibrant coral-rose", 0xFFE11D48),
    INDIGO("Deep Indigo", "Cosmic twilight indigo", 0xFF4F46E5);

    companion object {
        fun fromStored(name: String?): AccentColorTheme? {
            if (name.isNullOrBlank()) return null
            return entries.firstOrNull { it.name == name }
        }
    }
}

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ACCENT_COLOR_THEME = stringPreferencesKey("accent_color_theme")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }.map { preferences ->
            val themeName = preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM)
        }

    val dynamicColorEnabled: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }.map { preferences ->
            val storedAccent = AccentColorTheme.fromStored(preferences[PreferencesKeys.ACCENT_COLOR_THEME])
            when {
                storedAccent != null -> storedAccent == AccentColorTheme.SYSTEM_DYNAMIC
                else -> preferences[PreferencesKeys.DYNAMIC_COLOR] ?: false
            }
        }

    val accentColorTheme: Flow<AccentColorTheme> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }.map { preferences ->
            val storedAccent = AccentColorTheme.fromStored(preferences[PreferencesKeys.ACCENT_COLOR_THEME])
            storedAccent ?: if (preferences[PreferencesKeys.DYNAMIC_COLOR] == true) {
                AccentColorTheme.SYSTEM_DYNAMIC
            } else {
                AccentColorTheme.ASTRO_BLUE
            }
        }

    val onboardingComplete: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }.map { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETE] ?: false
        }

    val appTourComplete: Flow<Boolean> = onboardingComplete

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DYNAMIC_COLOR] = enabled
            preferences[PreferencesKeys.ACCENT_COLOR_THEME] = if (enabled) {
                AccentColorTheme.SYSTEM_DYNAMIC.name
            } else {
                AccentColorTheme.ASTRO_BLUE.name
            }
        }
    }

    suspend fun setAccentColorTheme(theme: AccentColorTheme) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ACCENT_COLOR_THEME] = theme.name
            preferences[PreferencesKeys.DYNAMIC_COLOR] = (theme == AccentColorTheme.SYSTEM_DYNAMIC)
        }
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETE] = complete
        }
    }

    suspend fun setAppTourComplete(complete: Boolean) {
        setOnboardingComplete(complete)
    }
}
