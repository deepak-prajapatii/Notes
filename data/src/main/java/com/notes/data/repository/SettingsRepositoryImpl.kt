package com.notes.data.repository

import com.notes.data.preferences.ThemePreferences
import com.notes.domain.model.ThemeMode
import com.notes.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val themePreferences: ThemePreferences
) : SettingsRepository {

    override fun getThemeMode(): Flow<ThemeMode> {
        return themePreferences.themeMode
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        themePreferences.setThemeMode(themeMode)
    }
}
