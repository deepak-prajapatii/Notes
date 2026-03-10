package com.notes.domain.usecase

import com.notes.domain.model.NoteImage
import com.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observes all image attachments for the given [noteId]. */
class GetNoteImagesUseCase
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) {
        operator fun invoke(noteId: Long): Flow<List<NoteImage>> = repository.getImagesForNote(noteId)
    }
