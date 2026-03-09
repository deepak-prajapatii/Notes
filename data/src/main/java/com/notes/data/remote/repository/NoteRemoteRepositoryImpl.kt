package com.notes.data.remote.repository

import com.notes.core.common.result.Result
import com.notes.data.remote.BaseRepository
import com.notes.data.remote.api.NoteApiService
import com.notes.data.remote.mapper.toDomain
import com.notes.data.remote.mapper.toDto
import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRemoteRepository
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Retrofit-backed implementation of [NoteRemoteRepository].
 *
 * Extends [BaseRepository] to use [safeApiCall] for centralized error handling.
 * Each method is a single expression: `safeApiCall { ... }.map { ... }`.
 * The `.map()` uses [Result.map] from core/common to transform DTOs to domain models.
 */
class NoteRemoteRepositoryImpl
    @Inject
    constructor(
        private val api: NoteApiService,
        ioDispatcher: CoroutineDispatcher,
    ) : BaseRepository(ioDispatcher),
        NoteRemoteRepository {
        override suspend fun getNotes(): Result<List<Note>> =
            safeApiCall { api.getNotes() }.map { dtos ->
                dtos.map { it.toDomain() }
            }

        override suspend fun getNoteById(id: Long): Result<Note?> = safeApiCall { api.getNoteById(id) }.map { it.toDomain() }

        override suspend fun createNote(note: Note): Result<Note> = safeApiCall { api.createNote(note.toDto()) }.map { it.toDomain() }

        override suspend fun updateNote(note: Note): Result<Note> {
            val dto = note.toDto()
            return safeApiCall { api.updateNote(note.id, dto) }.map { it.toDomain() }
        }

        override suspend fun deleteNote(id: Long): Result<Unit> = safeApiCallUnit { api.deleteNote(id) }

        override suspend fun moveToTrash(id: Long): Result<Unit> = safeApiCallUnit { api.moveToTrash(id) }

        override suspend fun restoreFromTrash(id: Long): Result<Unit> = safeApiCallUnit { api.restoreFromTrash(id) }
    }
