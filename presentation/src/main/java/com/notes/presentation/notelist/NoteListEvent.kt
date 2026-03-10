package com.notes.presentation.notelist

import com.notes.domain.model.Note
import com.notes.domain.model.NoteFilter
import com.notes.domain.model.NoteOrder

/** User actions dispatched from the note list screen to [NoteListViewModel]. */
sealed class NoteListEvent {
    data class Order(
        val noteOrder: NoteOrder,
    ) : NoteListEvent()

    data class DeleteNote(
        val note: Note,
    ) : NoteListEvent()

    data class SearchQueryChanged(
        val query: String,
    ) : NoteListEvent()

    data class ToggleFavorite(
        val note: Note,
    ) : NoteListEvent()

    data class TogglePin(
        val note: Note,
    ) : NoteListEvent()

    data class FilterChanged(
        val filter: NoteFilter,
    ) : NoteListEvent()

    data object RestoreNote : NoteListEvent()

    data object ToggleOrderSection : NoteListEvent()

    data object ToggleFilterSection : NoteListEvent()

    data object Retry : NoteListEvent()

    data object DismissError : NoteListEvent()
}
