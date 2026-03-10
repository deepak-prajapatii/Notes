package com.notes.presentation.trash

import android.content.Context
import com.notes.domain.analytics.AnalyticsEvents
import com.notes.domain.analytics.AnalyticsTracker
import com.notes.domain.model.NoteFilter
import com.notes.domain.model.NoteOrder
import com.notes.domain.model.OrderType
import com.notes.domain.usecase.NoteUseCases
import com.notes.presentation.base.BaseViewModel
import com.notes.presentation.util.ErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * ViewModel for the trash screen. Manages restore, permanent delete, and empty-all operations.
 */
@HiltViewModel
class TrashViewModel
    @Inject
    constructor(
        private val noteUseCases: NoteUseCases,
        private val analyticsTracker: AnalyticsTracker,
        @ApplicationContext private val context: Context,
    ) : BaseViewModel<TrashState, TrashEvent, Nothing>(TrashState()) {
        private val getTrashNotesJob = JobHolder()

        init {
            getTrashNotes()
        }

        override fun onEvent(event: TrashEvent) {
            when (event) {
                is TrashEvent.RestoreNote -> {
                    launch {
                        try {
                            noteUseCases.restoreFromTrash(event.note)
                            analyticsTracker.trackEvent(
                                AnalyticsEvents.NOTE_RESTORED,
                                mapOf(AnalyticsEvents.Param.NOTE_ID to event.note.id),
                            )
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
                        }
                    }
                }
                is TrashEvent.PermanentDelete -> {
                    launch {
                        try {
                            noteUseCases.permanentDelete(event.note)
                            analyticsTracker.trackEvent(
                                AnalyticsEvents.NOTE_PERMANENTLY_DELETED,
                                mapOf(AnalyticsEvents.Param.NOTE_ID to event.note.id),
                            )
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
                        }
                    }
                }
                is TrashEvent.EmptyTrash -> {
                    launch {
                        try {
                            currentState.notes.forEach { note ->
                                noteUseCases.permanentDelete(note)
                            }
                            analyticsTracker.trackEvent(AnalyticsEvents.TRASH_EMPTIED)
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
                        }
                    }
                }
                is TrashEvent.Retry -> getTrashNotes()
                is TrashEvent.DismissError -> updateState { copy(error = null) }
            }
        }

        private fun getTrashNotes() {
            updateState { copy(isLoading = true, error = null) }
            collectFlow(
                flow =
                    noteUseCases.getNotes(
                        noteOrder = NoteOrder.Date(OrderType.Descending),
                        filter = NoteFilter.Trash,
                    ),
                jobHolder = getTrashNotesJob,
                onError = { throwable ->
                    copy(isLoading = false, error = ErrorMapper.mapToMessage(throwable, context))
                },
            ) { notes -> copy(notes = notes, isLoading = false, error = null) }
        }
    }
