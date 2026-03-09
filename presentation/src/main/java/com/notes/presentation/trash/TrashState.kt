package com.notes.presentation.trash

import androidx.compose.runtime.Immutable
import com.notes.domain.model.Note

@Immutable
data class TrashState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)
