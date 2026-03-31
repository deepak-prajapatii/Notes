package com.notes.presentation.notelist

import androidx.compose.runtime.Immutable
import com.notes.core.common.text.UiText
import com.notes.domain.model.Note
import com.notes.domain.model.NoteFilter
import com.notes.domain.model.NoteOrder
import com.notes.domain.model.OrderType

/**
 * UI state for the note list screen.
 *
 * Annotated with [@Immutable] to signal the Compose compiler that all properties are
 * deeply immutable after construction. This enables the compiler to perform reference
 * equality (`===`) checks instead of structural comparisons, allowing composables to
 * be **skipped** when the state reference hasn't changed — dramatically reducing
 * unnecessary recompositions during scroll and filter operations.
 *
 * @see com.notes.presentation.notelist.NoteListViewModel
 */
@Immutable
data class NoteListState(
    val notes: List<Note> = emptyList(),
    val noteOrder: NoteOrder = NoteOrder.Date(OrderType.Descending),
    val activeFilter: NoteFilter = NoteFilter.All,
    val isOrderSectionVisible: Boolean = false,
    val isFilterSectionVisible: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: UiText? = null,
)
