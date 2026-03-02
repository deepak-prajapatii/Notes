package com.notes.domain.repository

import com.notes.domain.model.Note
import com.notes.domain.model.NoteImage
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    fun getTrashNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    suspend fun insertNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun moveToTrash(note: Note)
    suspend fun restoreFromTrash(note: Note)
    suspend fun permanentDelete(note: Note)

    // Images
    fun getImagesForNote(noteId: Long): Flow<List<NoteImage>>
    suspend fun insertImage(image: NoteImage)
    suspend fun deleteImage(image: NoteImage)
}
