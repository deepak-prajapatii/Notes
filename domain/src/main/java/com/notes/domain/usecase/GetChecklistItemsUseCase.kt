package com.notes.domain.usecase

import com.notes.domain.model.ChecklistItem
import com.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetChecklistItemsUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        operator fun invoke(noteId: Long): Flow<List<ChecklistItem>> = repository.getChecklistItems(noteId)
    }
