package com.notes.domain.usecase

import com.notes.domain.model.NoteImage
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Removes an image attachment from a note. */
class DeleteNoteImageUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(image: NoteImage) {
            repository.deleteImage(image)
        }
    }
