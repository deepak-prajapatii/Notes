package com.notes.data.repository

import com.notes.data.local.NoteDao
import com.notes.data.local.NoteImageDao
import com.notes.data.mapper.toDomain
import com.notes.data.mapper.toEntity
import com.notes.domain.model.Note
import com.notes.domain.model.NoteImage
import com.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao,
    private val imageDao: NoteImageDao
) : NoteRepository {

    override fun getNotes(): Flow<List<Note>> {
        return dao.getNotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTrashNotes(): Flow<List<Note>> {
        return dao.getTrashNotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getNoteById(id: Long): Note? {
        return dao.getNoteById(id)?.toDomain()
    }

    override suspend fun insertNote(note: Note) {
        dao.insertNote(note.toEntity())
    }

    override suspend fun deleteNote(note: Note) {
        dao.deleteNote(note.toEntity())
    }

    override suspend fun moveToTrash(note: Note) {
        dao.moveToTrash(note.id, System.currentTimeMillis())
    }

    override suspend fun restoreFromTrash(note: Note) {
        dao.restoreFromTrash(note.id)
    }

    override suspend fun permanentDelete(note: Note) {
        dao.deleteNote(note.toEntity())
    }

    // Images
    override fun getImagesForNote(noteId: Long): Flow<List<NoteImage>> {
        return imageDao.getImagesForNote(noteId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertImage(image: NoteImage) {
        imageDao.insertImage(image.toEntity())
    }

    override suspend fun deleteImage(image: NoteImage) {
        imageDao.deleteImage(image.toEntity())
    }
}
