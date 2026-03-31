package com.notes.presentation.trash

import androidx.compose.runtime.Immutable
import com.notes.core.common.text.UiText
import com.notes.domain.model.Note

/**
 * UI state for the trash screen.
 *
 * Annotated with [@Immutable] to optimize Compose recomposition.
 */
@Immutable
data class TrashState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true,
    val error: UiText? = null,
)
