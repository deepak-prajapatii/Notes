package com.notes.presentation.notelist

import androidx.compose.runtime.Immutable
import com.notes.domain.model.Note
import com.notes.domain.model.NoteFilter
import com.notes.domain.model.NoteOrder
import com.notes.domain.model.OrderType

@Immutable
data class NoteListState(
    val notes: List<Note> = emptyList(),
    val noteOrder: NoteOrder = NoteOrder.Date(OrderType.Descending),
    val activeFilter: NoteFilter = NoteFilter.All,
    val isOrderSectionVisible: Boolean = false,
    val isFilterSectionVisible: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)
