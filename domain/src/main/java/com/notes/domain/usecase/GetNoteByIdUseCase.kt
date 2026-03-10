package com.notes.domain.usecase

import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Retrieves a single [Note] by its [id][Note.id], returning `null` if not found. */
class GetNoteByIdUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(id: Long): Note? = repository.getNoteById(id)
    }
