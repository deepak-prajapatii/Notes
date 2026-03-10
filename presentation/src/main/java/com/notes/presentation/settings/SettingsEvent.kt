package com.notes.presentation.settings

import com.notes.domain.model.ThemeMode

/** User actions dispatched from the settings screen to [SettingsViewModel]. */
sealed class SettingsEvent {
    data class ChangeTheme(
        val themeMode: ThemeMode,
    ) : SettingsEvent()
}
