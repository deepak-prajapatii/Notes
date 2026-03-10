package com.notes.data.repository

import com.notes.data.network.NetworkSimulator
import com.notes.data.preferences.ThemePreferences
import com.notes.domain.model.ThemeMode
import com.notes.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

/** DataStore-backed implementation of [SettingsRepository] for theme preference persistence. */
class SettingsRepositoryImpl
    @Inject
    constructor(
        private val themePreferences: ThemePreferences,
        private val networkSimulator: NetworkSimulator,
    ) : SettingsRepository {
        override fun getThemeMode(): Flow<ThemeMode> =
            themePreferences.themeMode
                .onStart { networkSimulator.simulateNetworkDelay() }

        override suspend fun setThemeMode(themeMode: ThemeMode) {
            networkSimulator.simulateNetworkCall {
                themePreferences.setThemeMode(themeMode)
            }
        }
    }
