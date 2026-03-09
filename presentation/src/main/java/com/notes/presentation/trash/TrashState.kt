package com.notes.presentation.trash

import com.notes.domain.model.Note

data class TrashState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)
