package com.notes.domain.usecase

import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/** Flips [Note.isFavorite] and persists the change. */
class ToggleFavoriteUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        suspend operator fun invoke(note: Note) {
            repository.insertNote(note.copy(isFavorite = !note.isFavorite))
        }
    }
