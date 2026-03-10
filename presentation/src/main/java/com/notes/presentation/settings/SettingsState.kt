package com.notes.presentation.settings

import androidx.compose.runtime.Immutable
import com.notes.domain.model.ThemeMode

/**
 * UI state for the settings screen.
 *
 * Annotated with [@Immutable] to optimize Compose recomposition.
 */
@Immutable
data class SettingsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isLoading: Boolean = true,
    val error: String? = null,
)
