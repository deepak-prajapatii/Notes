package com.notes.domain.repository

import com.notes.domain.model.ChecklistItem
import com.notes.domain.model.Note
import com.notes.domain.model.NoteImage
import kotlinx.coroutines.flow.Flow

/**
 * Contract for local (Room) note persistence.
 *
 * Reactive queries return [Flow]s that automatically re-emit when the underlying
 * data changes. One-shot write operations are suspend functions.
 *
 * Implemented by `NoteRepositoryImpl` in the `:data` module.
 *
 * @see NoteRemoteRepository for the remote (API) counterpart.
 */
interface NoteRepository {
    /** Observes all non-deleted notes. */
    fun getNotes(): Flow<List<Note>>

    /** Observes all soft-deleted (trashed) notes. */
    fun getTrashNotes(): Flow<List<Note>>

    /** Returns a single note by [id], or `null` if not found. */
    suspend fun getNoteById(id: Long): Note?

    /** Inserts or replaces a note (upsert via `OnConflictStrategy.REPLACE`). */
    suspend fun insertNote(note: Note)

    /** Deletes a note from the database entirely. */
    suspend fun deleteNote(note: Note)

    /** Soft-deletes a note by setting `isDeleted = true` and recording `deletedAt`. */
    suspend fun moveToTrash(note: Note)

    /** Restores a trashed note by clearing `isDeleted` and `deletedAt`. */
    suspend fun restoreFromTrash(note: Note)

    /** Permanently removes a trashed note. Cannot be undone. */
    suspend fun permanentDelete(note: Note)

    // --- Images ---

    /** Observes all images attached to the note with [noteId]. */
    fun getImagesForNote(noteId: Long): Flow<List<NoteImage>>

    /** Inserts a new image attachment. */
    suspend fun insertImage(image: NoteImage)

    /** Deletes an image attachment. */
    suspend fun deleteImage(image: NoteImage)

    // --- Checklists ---

    /** Observes all checklist items for the note with [noteId]. */
    fun getChecklistItems(noteId: Long): Flow<List<ChecklistItem>>

    /** Inserts a new checklist item. */
    suspend fun insertChecklistItem(item: ChecklistItem)

    /** Updates an existing checklist item (e.g., toggling [ChecklistItem.isChecked]). */
    suspend fun updateChecklistItem(item: ChecklistItem)

    /** Deletes a checklist item. */
    suspend fun deleteChecklistItem(item: ChecklistItem)
}
