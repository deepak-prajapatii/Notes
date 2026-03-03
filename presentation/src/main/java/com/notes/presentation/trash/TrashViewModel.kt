package com.notes.presentation.trash

import com.notes.domain.model.NoteFilter
import com.notes.domain.model.NoteOrder
import com.notes.domain.model.OrderType
import com.notes.domain.usecase.NoteUseCases
import com.notes.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TrashViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases
) : BaseViewModel<TrashState, TrashEvent, Nothing>(TrashState()) {

    private val getTrashNotesJob = JobHolder()

    init {
        getTrashNotes()
    }

    override fun onEvent(event: TrashEvent) {
        when (event) {
            is TrashEvent.RestoreNote -> {
                launch { noteUseCases.restoreFromTrash(event.note) }
            }
            is TrashEvent.PermanentDelete -> {
                launch { noteUseCases.permanentDelete(event.note) }
            }
            is TrashEvent.EmptyTrash -> {
                launch {
                    currentState.notes.forEach { note ->
                        noteUseCases.permanentDelete(note)
                    }
                }
            }
        }
    }

    private fun getTrashNotes() {
        collectFlow(
            flow = noteUseCases.getNotes(
                noteOrder = NoteOrder.Date(OrderType.Descending),
                filter = NoteFilter.Trash
            ),
            jobHolder = getTrashNotesJob
        ) { notes -> copy(notes = notes, isLoading = false) }
    }
}
