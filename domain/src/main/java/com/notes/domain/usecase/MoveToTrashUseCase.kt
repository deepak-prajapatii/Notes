package com.notes.domain.usecase

import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Soft-deletes a note by moving it to the trash. */
class MoveToTrashUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(note: Note) {
            repository.moveToTrash(note)
        }
    }
