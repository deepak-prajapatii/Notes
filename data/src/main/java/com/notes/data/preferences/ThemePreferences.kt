package com.notes.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.notes.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Persists the user's [ThemeMode] selection using Jetpack DataStore.
 *
 * Falls back to [ThemeMode.SYSTEM] if the stored value is missing or invalid.
 */
class ThemePreferences
    @Inject
    constructor(
        private val context: Context,
    ) {
        private val themeKey = stringPreferencesKey("theme_mode")

        val themeMode: Flow<ThemeMode> =
            context.dataStore.data.map { preferences ->
                val value = preferences[themeKey] ?: ThemeMode.SYSTEM.name
                try {
                    ThemeMode.valueOf(value)
                } catch (e: IllegalArgumentException) {
                    ThemeMode.SYSTEM
                }
            }

        suspend fun setThemeMode(mode: ThemeMode) {
            context.dataStore.edit { preferences ->
                preferences[themeKey] = mode.name
            }
        }
    }
