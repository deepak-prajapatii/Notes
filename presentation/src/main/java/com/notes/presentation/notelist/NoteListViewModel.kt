package com.notes.presentation.notelist

import com.notes.domain.model.Note
import com.notes.domain.usecase.NoteUseCases
import com.notes.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NoteListViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases
) : BaseViewModel<NoteListState, NoteListEvent, Nothing>(NoteListState()) {

    private var recentlyDeletedNote: Note? = null
    private val getNotesJob = JobHolder()

    init {
        getNotes()
    }

    override fun onEvent(event: NoteListEvent) {
        when (event) {
            is NoteListEvent.Order -> {
                updateState { copy(noteOrder = event.noteOrder) }
                getNotes()
            }
            is NoteListEvent.DeleteNote -> {
                launch {
                    noteUseCases.moveToTrash(event.note)
                    recentlyDeletedNote = event.note
                }
            }
            is NoteListEvent.RestoreNote -> {
                launch {
                    recentlyDeletedNote?.let { note ->
                        noteUseCases.restoreFromTrash(note)
                        recentlyDeletedNote = null
                    }
                }
            }
            is NoteListEvent.ToggleOrderSection -> {
                updateState { copy(isOrderSectionVisible = !isOrderSectionVisible) }
            }
            is NoteListEvent.ToggleFilterSection -> {
                updateState { copy(isFilterSectionVisible = !isFilterSectionVisible) }
            }
            is NoteListEvent.SearchQueryChanged -> {
                updateState { copy(searchQuery = event.query) }
            }
            is NoteListEvent.ToggleFavorite -> {
                launch { noteUseCases.toggleFavorite(event.note) }
            }
            is NoteListEvent.TogglePin -> {
                launch { noteUseCases.togglePin(event.note) }
            }
            is NoteListEvent.FilterChanged -> {
                updateState { copy(activeFilter = event.filter) }
                getNotes()
            }
        }
    }

    private fun getNotes() {
        collectFlow(
            flow = noteUseCases.getNotes(
                noteOrder = currentState.noteOrder,
                filter = currentState.activeFilter
            ),
            jobHolder = getNotesJob
        ) { notes -> copy(notes = notes) }
    }
}
