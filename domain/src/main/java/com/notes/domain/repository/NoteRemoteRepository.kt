package com.notes.domain.repository

import com.notes.core.common.result.Result
import com.notes.domain.model.Note

/**
 * Repository interface for remote (API) note operations.
 *
 * Separate from [NoteRepository] (local/Room) because:
 * - API calls are one-shot suspend functions, not reactive Flows
 * - All methods return [Result] to signal success/error without throwing
 * - Keeps existing local code untouched
 *
 * The domain layer sees only [Result] and domain models — no Retrofit dependency.
 */
interface NoteRemoteRepository {
    suspend fun getNotes(): Result<List<Note>>

    suspend fun getNoteById(id: Long): Result<Note?>

    suspend fun createNote(note: Note): Result<Note>

    suspend fun updateNote(note: Note): Result<Note>

    suspend fun deleteNote(id: Long): Result<Unit>

    suspend fun moveToTrash(id: Long): Result<Unit>

    suspend fun restoreFromTrash(id: Long): Result<Unit>
}
