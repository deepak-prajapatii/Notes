package com.notes.domain.usecase

import com.notes.domain.model.ChecklistItem
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

class DeleteChecklistItemUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(item: ChecklistItem) {
            repository.deleteChecklistItem(item)
        }
    }
