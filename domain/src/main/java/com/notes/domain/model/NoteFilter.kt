package com.notes.domain.model

sealed class NoteFilter {
    data object All : NoteFilter()

    data object Favorites : NoteFilter()

    data object Trash : NoteFilter()

    data class ByCategory(
        val category: NoteCategory,
    ) : NoteFilter()
}
