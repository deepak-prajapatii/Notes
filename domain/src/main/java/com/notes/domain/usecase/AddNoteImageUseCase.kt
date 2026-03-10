package com.notes.domain.usecase

import com.notes.domain.model.NoteImage
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Inserts a new image attachment for a note. */
class AddNoteImageUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(image: NoteImage) {
            repository.insertImage(image)
        }
    }
