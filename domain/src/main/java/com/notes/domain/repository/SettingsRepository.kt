package com.notes.domain.repository

import com.notes.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Contract for persisting user settings.
 *
 * Currently manages only theme preference; additional settings (e.g., default sort order,
 * notification preferences) can be added here as the app evolves.
 *
 * Implemented by `SettingsRepositoryImpl` in the `:data` module using Jetpack DataStore.
 */
interface SettingsRepository {
    /** Observes the current [ThemeMode], re-emitting on changes. */
    fun getThemeMode(): Flow<ThemeMode>

    /** Persists the user's preferred [themeMode]. */
    suspend fun setThemeMode(themeMode: ThemeMode)
}
