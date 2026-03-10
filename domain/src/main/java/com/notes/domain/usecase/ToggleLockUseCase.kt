package com.notes.domain.usecase

import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Flips [Note.isLocked] and persists the change. Locked notes require biometric auth. */
class ToggleLockUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(note: Note) {
            repository.insertNote(note.copy(isLocked = !note.isLocked))
        }
    }
