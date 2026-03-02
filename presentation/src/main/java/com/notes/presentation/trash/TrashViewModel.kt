package com.notes.presentation.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.domain.model.NoteFilter
import com.notes.domain.model.NoteOrder
import com.notes.domain.model.OrderType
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
class TrashViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases
) : ViewModel() {

    private val _state = MutableStateFlow(TrashState())
    val state: StateFlow<TrashState> = _state.asStateFlow()

    private var getTrashNotesJob: Job? = null

    init {
        getTrashNotes()
    }

    fun onEvent(event: TrashEvent) {
        when (event) {
            is TrashEvent.RestoreNote -> {
                viewModelScope.launch {
                    noteUseCases.restoreFromTrash(event.note)
                }
            }
            is TrashEvent.PermanentDelete -> {
                viewModelScope.launch {
                    noteUseCases.permanentDelete(event.note)
                }
            }
            is TrashEvent.EmptyTrash -> {
                viewModelScope.launch {
                    _state.value.notes.forEach { note ->
                        noteUseCases.permanentDelete(note)
                    }
                }
            }
        }
    }

    private fun getTrashNotes() {
        getTrashNotesJob?.cancel()
        getTrashNotesJob = noteUseCases.getNotes(
            noteOrder = NoteOrder.Date(OrderType.Descending),
            filter = NoteFilter.Trash
        )
            .onEach { notes ->
                _state.update { it.copy(notes = notes, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }
}
