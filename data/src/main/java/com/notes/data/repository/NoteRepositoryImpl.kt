package com.notes.data.repository

import com.notes.data.local.ChecklistItemDao
import com.notes.data.local.NoteDao
import com.notes.data.local.NoteImageDao
import com.notes.data.mapper.toDomain
import com.notes.data.mapper.toEntity
import com.notes.data.network.NetworkSimulator
import com.notes.domain.model.ChecklistItem
import com.notes.domain.model.Note
import com.notes.domain.model.NoteImage
import com.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

/**
 * Room-backed implementation of [NoteRepository].
 *
 * All write operations are wrapped with [NetworkSimulator] to simulate latency and
 * error conditions during development. Reactive queries use `onStart` to inject
 * simulated delays before the first emission.
 */
class NoteRepositoryImpl
    @Inject
    constructor(
        private val dao: NoteDao,
        private val imageDao: NoteImageDao,
        private val checklistItemDao: ChecklistItemDao,
        private val networkSimulator: NetworkSimulator,
    ) : NoteRepository {
        override fun getNotes(): Flow<List<Note>> =
            dao
                .getNotes()
                .onStart { networkSimulator.simulateNetworkDelay() }
                .map { entities -> entities.map { it.toDomain() } }

        override fun getTrashNotes(): Flow<List<Note>> =
            dao
                .getTrashNotes()
                .onStart { networkSimulator.simulateNetworkDelay() }
                .map { entities -> entities.map { it.toDomain() } }

        override suspend fun getNoteById(id: Long): Note? =
            networkSimulator.simulateNetworkCall {
                dao.getNoteById(id)?.toDomain()
            }

        override suspend fun insertNote(note: Note) {
            networkSimulator.simulateNetworkCall {
                dao.insertNote(note.toEntity())
            }
        }

        override suspend fun deleteNote(note: Note) {
            networkSimulator.simulateNetworkCall {
                dao.deleteNote(note.toEntity())
            }
        }

        override suspend fun moveToTrash(note: Note) {
            networkSimulator.simulateNetworkCall {
                dao.moveToTrash(note.id, System.currentTimeMillis())
            }
        }

        override suspend fun restoreFromTrash(note: Note) {
            networkSimulator.simulateNetworkCall {
                dao.restoreFromTrash(note.id)
            }
        }

        override suspend fun permanentDelete(note: Note) {
            networkSimulator.simulateNetworkCall {
                dao.deleteNote(note.toEntity())
            }
        }

        // Images
        override fun getImagesForNote(noteId: Long): Flow<List<NoteImage>> =
            imageDao
                .getImagesForNote(noteId)
                .onStart { networkSimulator.simulateNetworkDelay() }
                .map { entities -> entities.map { it.toDomain() } }

        override suspend fun insertImage(image: NoteImage) {
            networkSimulator.simulateNetworkCall {
                imageDao.insertImage(image.toEntity())
            }
        }

        override suspend fun deleteImage(image: NoteImage) {
            networkSimulator.simulateNetworkCall {
                imageDao.deleteImage(image.toEntity())
            }
        }

        // Checklists
        override fun getChecklistItems(noteId: Long): Flow<List<ChecklistItem>> =
            checklistItemDao
                .getItemsForNote(noteId)
                .onStart { networkSimulator.simulateNetworkDelay() }
                .map { entities -> entities.map { it.toDomain() } }

        override suspend fun insertChecklistItem(item: ChecklistItem) {
            networkSimulator.simulateNetworkCall {
                checklistItemDao.insertItem(item.toEntity())
            }
        }

        override suspend fun updateChecklistItem(item: ChecklistItem) {
            networkSimulator.simulateNetworkCall {
                checklistItemDao.updateItem(item.toEntity())
            }
        }

        override suspend fun deleteChecklistItem(item: ChecklistItem) {
            networkSimulator.simulateNetworkCall {
                checklistItemDao.deleteItem(item.toEntity())
            }
        }
    }
