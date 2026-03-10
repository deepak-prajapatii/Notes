package com.notes.domain.usecase

import com.notes.domain.model.InvalidNoteException
import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import javax.inject.Inject

/**
 * Validates and persists a new note.
 *
 * @throws InvalidNoteException if the title or content is blank.
 */
class AddNoteUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        @Throws(InvalidNoteException::class)
        suspend operator fun invoke(note: Note) {
            if (note.title.isBlank()) {
                throw InvalidNoteException("The title of the note can't be empty.")
            }
            if (note.content.isBlank()) {
                throw InvalidNoteException("The content of the note can't be empty.")
            }
            repository.insertNote(note)
        }
    }
