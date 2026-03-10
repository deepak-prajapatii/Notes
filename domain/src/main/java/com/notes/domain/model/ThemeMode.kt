package com.notes.domain.model

/**
 * User's preferred theme setting, persisted via [com.notes.domain.repository.SettingsRepository].
 *
 * - [SYSTEM]: Follow the device's dark mode setting.
 * - [LIGHT]: Always use the light color scheme.
 * - [DARK]: Always use the dark color scheme.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}
