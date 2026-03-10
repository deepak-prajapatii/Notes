package com.notes.presentation.notelist

import android.content.Context
import com.notes.domain.analytics.AnalyticsEvents
import com.notes.domain.analytics.AnalyticsTracker
import com.notes.domain.model.Note
import com.notes.domain.usecase.NoteUseCases
import com.notes.presentation.base.BaseViewModel
import com.notes.presentation.util.ErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * ViewModel for the note list screen following MVI pattern.
 *
 * Manages note retrieval with filtering/sorting, trash operations with undo support,
 * and favorite/pin toggles. Analytics events are tracked for each user action.
 */
@HiltViewModel
class NoteListViewModel
    @Inject
    constructor(
        private val noteUseCases: NoteUseCases,
        private val analyticsTracker: AnalyticsTracker,
        @ApplicationContext private val context: Context,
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
                        try {
                            noteUseCases.moveToTrash(event.note)
                            recentlyDeletedNote = event.note
                            analyticsTracker.trackEvent(
                                AnalyticsEvents.NOTE_DELETED,
                                mapOf(AnalyticsEvents.Param.NOTE_ID to event.note.id),
                            )
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
                        }
                    }
                }
                is NoteListEvent.RestoreNote -> {
                    launch {
                        try {
                            recentlyDeletedNote?.let { note ->
                                noteUseCases.restoreFromTrash(note)
                                recentlyDeletedNote = null
                            }
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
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
                    launch {
                        try {
                            noteUseCases.toggleFavorite(event.note)
                            analyticsTracker.trackEvent(
                                if (event.note.isFavorite) {
                                    AnalyticsEvents.NOTE_UNFAVORITED
                                } else {
                                    AnalyticsEvents.NOTE_FAVORITED
                                },
                                mapOf(AnalyticsEvents.Param.NOTE_ID to event.note.id),
                            )
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
                        }
                    }
                }
                is NoteListEvent.TogglePin -> {
                    launch {
                        try {
                            noteUseCases.togglePin(event.note)
                            analyticsTracker.trackEvent(
                                if (event.note.isPinned) {
                                    AnalyticsEvents.NOTE_UNPINNED
                                } else {
                                    AnalyticsEvents.NOTE_PINNED
                                },
                                mapOf(AnalyticsEvents.Param.NOTE_ID to event.note.id),
                            )
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
                        }
                    }
                }
                is NoteListEvent.FilterChanged -> {
                    updateState { copy(activeFilter = event.filter) }
                    analyticsTracker.trackEvent(
                        AnalyticsEvents.FILTER_CHANGED,
                        mapOf(AnalyticsEvents.Param.FILTER_TYPE to event.filter::class.simpleName.orEmpty()),
                    )
                    getNotes()
                }
                is NoteListEvent.Retry -> getNotes()
                is NoteListEvent.DismissError -> updateState { copy(error = null) }
            }
        }

        private fun getNotes() {
            updateState { copy(isLoading = true, error = null) }
            collectFlow(
                flow =
                    noteUseCases.getNotes(
                        noteOrder = currentState.noteOrder,
                        filter = currentState.activeFilter,
                    ),
                jobHolder = getNotesJob,
                onError = { throwable ->
                    copy(isLoading = false, error = ErrorMapper.mapToMessage(throwable, context))
                },
            ) { notes -> copy(notes = notes, isLoading = false, error = null) }
        }
    }
