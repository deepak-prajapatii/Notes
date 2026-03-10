package com.notes.domain.usecase

import com.notes.domain.model.ThemeMode
import com.notes.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observes the user's preferred [ThemeMode], re-emitting on changes. */
class GetThemeModeUseCase
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) {
        operator fun invoke(): Flow<ThemeMode> = settingsRepository.getThemeMode()
    }
