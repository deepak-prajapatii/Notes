package com.notes.domain.usecase

import com.notes.domain.model.ChecklistItem
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Removes a checklist item from a note. */
class DeleteChecklistItemUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(item: ChecklistItem) {
            repository.deleteChecklistItem(item)
        }
    }
