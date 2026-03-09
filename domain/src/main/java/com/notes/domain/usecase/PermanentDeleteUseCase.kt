package com.notes.domain.usecase

import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

class PermanentDeleteUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(note: Note) {
            repository.permanentDelete(note)
        }
    }
