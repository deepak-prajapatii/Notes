package com.notes.domain.usecase

import com.notes.domain.model.Note
import com.notes.domain.model.NoteFilter
import com.notes.domain.model.NoteOrder
import com.notes.domain.model.OrderType
import com.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Retrieves notes from the local database, applying filtering and sorting.
 *
 * Pinned notes always appear before unpinned notes regardless of the sort order.
 * The returned [Flow] re-emits whenever the underlying Room data changes.
 */
class GetNotesUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        /**
         * @param noteOrder sort field and direction (default: date descending).
         * @param filter subset of notes to return (default: all non-deleted).
         * @return a reactive [Flow] of filtered, sorted notes.
         */
        operator fun invoke(
            noteOrder: NoteOrder = NoteOrder.Date(OrderType.Descending),
            filter: NoteFilter = NoteFilter.All,
        ): Flow<List<Note>> {
            val source =
                when (filter) {
                    is NoteFilter.Trash -> repository.getTrashNotes()
                    else -> repository.getNotes()
                }

            return source.map { notes ->
                val filtered =
                    when (filter) {
                        is NoteFilter.All -> notes
                        is NoteFilter.Favorites -> notes.filter { it.isFavorite }
                        is NoteFilter.ByCategory -> notes.filter { it.category == filter.category }
                        is NoteFilter.Trash -> notes
                    }

                val sorted =
                    when (noteOrder.orderType) {
                        is OrderType.Ascending -> {
                            when (noteOrder) {
                                is NoteOrder.Title -> filtered.sortedBy { it.title.lowercase() }
                                is NoteOrder.Date -> filtered.sortedBy { it.timestamp }
                            }
                        }
                        is OrderType.Descending -> {
                            when (noteOrder) {
                                is NoteOrder.Title -> filtered.sortedByDescending { it.title.lowercase() }
                                is NoteOrder.Date -> filtered.sortedByDescending { it.timestamp }
                            }
                        }
                    }

                // Pinned notes always come first
                val pinned = sorted.filter { it.isPinned }
                val unpinned = sorted.filter { !it.isPinned }
                pinned + unpinned
            }
        }
    }
