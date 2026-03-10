package com.notes.domain.model

/**
 * Filter criteria applied by [com.notes.domain.usecase.GetNotesUseCase] to narrow the note list.
 *
 * Declared as stable (including all sealed subclasses) in `presentation/stability-config.txt`.
 */
sealed class NoteFilter {
    data object All : NoteFilter()

    data object Favorites : NoteFilter()

    data object Trash : NoteFilter()

    data class ByCategory(
        val category: NoteCategory,
    ) : NoteFilter()
}
