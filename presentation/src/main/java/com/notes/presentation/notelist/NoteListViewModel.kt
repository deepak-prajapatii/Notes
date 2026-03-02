package com.notes.presentation.notelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.domain.model.Note
import com.notes.domain.usecase.NoteUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteListViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases
) : ViewModel() {

    private val _state = MutableStateFlow(NoteListState())
    val state: StateFlow<NoteListState> = _state.asStateFlow()

    private var recentlyDeletedNote: Note? = null
    private var getNotesJob: Job? = null

    init {
        getNotes()
    }

    fun onEvent(event: NoteListEvent) {
        when (event) {
            is NoteListEvent.Order -> {
                _state.update { it.copy(noteOrder = event.noteOrder) }
                getNotes()
            }
            is NoteListEvent.DeleteNote -> {
                viewModelScope.launch {
                    noteUseCases.moveToTrash(event.note)
                    recentlyDeletedNote = event.note
                }
            }
            is NoteListEvent.RestoreNote -> {
                viewModelScope.launch {
                    recentlyDeletedNote?.let { note ->
                        noteUseCases.restoreFromTrash(note)
                        recentlyDeletedNote = null
                    }
                }
            }
            is NoteListEvent.ToggleOrderSection -> {
                _state.update { it.copy(isOrderSectionVisible = !it.isOrderSectionVisible) }
            }
            is NoteListEvent.ToggleFilterSection -> {
                _state.update { it.copy(isFilterSectionVisible = !it.isFilterSectionVisible) }
            }
            is NoteListEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
            }
            is NoteListEvent.ToggleFavorite -> {
                viewModelScope.launch {
                    noteUseCases.toggleFavorite(event.note)
                }
            }
            is NoteListEvent.TogglePin -> {
                viewModelScope.launch {
                    noteUseCases.togglePin(event.note)
                }
            }
            is NoteListEvent.FilterChanged -> {
                _state.update { it.copy(activeFilter = event.filter) }
                getNotes()
            }
        }
    }

    private fun getNotes() {
        getNotesJob?.cancel()
        getNotesJob = noteUseCases.getNotes(
            noteOrder = _state.value.noteOrder,
            filter = _state.value.activeFilter
        )
            .onEach { notes ->
                _state.update { it.copy(notes = notes) }
            }
            .launchIn(viewModelScope)
    }
}
