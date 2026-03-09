package com.notes.presentation.settings

import com.notes.domain.model.ThemeMode

sealed class SettingsEvent {
    data class ChangeTheme(
        val themeMode: ThemeMode,
    ) : SettingsEvent()
}
