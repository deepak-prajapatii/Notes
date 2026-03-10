package com.notes.domain.usecase

import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Flips [Note.isPinned] and persists the change. Pinned notes surface first in the list. */
class TogglePinUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(note: Note) {
            repository.insertNote(note.copy(isPinned = !note.isPinned))
        }
    }
