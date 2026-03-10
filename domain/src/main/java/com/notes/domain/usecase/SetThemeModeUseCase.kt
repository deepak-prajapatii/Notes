package com.notes.domain.usecase

import com.notes.domain.model.ThemeMode
import com.notes.domain.repository.SettingsRepository
import javax.inject.Inject

/** Persists the user's preferred [ThemeMode] via [SettingsRepository]. */
class SetThemeModeUseCase
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) {
        suspend operator fun invoke(themeMode: ThemeMode) {
            settingsRepository.setThemeMode(themeMode)
        }
    }
