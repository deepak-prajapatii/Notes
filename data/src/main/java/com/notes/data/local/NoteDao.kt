package com.notes.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Data access object for [NoteEntity] CRUD and soft-delete operations. */
@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE is_deleted = 0")
    fun getNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE is_deleted = 1")
    fun getTrashNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("UPDATE notes SET is_deleted = 1, deleted_at = :deletedAt WHERE id = :noteId")
    suspend fun moveToTrash(
        noteId: Long,
        deletedAt: Long,
    )

    @Query("UPDATE notes SET is_deleted = 0, deleted_at = NULL WHERE id = :noteId")
    suspend fun restoreFromTrash(noteId: Long)
}
