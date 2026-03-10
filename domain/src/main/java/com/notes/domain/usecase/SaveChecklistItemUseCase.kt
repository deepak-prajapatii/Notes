package com.notes.domain.usecase

import com.notes.domain.model.ChecklistItem
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Inserts a new checklist item into the given note. */
class SaveChecklistItemUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(item: ChecklistItem) {
            repository.insertChecklistItem(item)
        }
    }
