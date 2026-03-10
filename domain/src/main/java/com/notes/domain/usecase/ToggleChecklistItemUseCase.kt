package com.notes.domain.usecase

import com.notes.domain.model.ChecklistItem
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Flips [ChecklistItem.isChecked] and persists the change. */
class ToggleChecklistItemUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(item: ChecklistItem) {
            repository.updateChecklistItem(item.copy(isChecked = !item.isChecked))
        }
    }
