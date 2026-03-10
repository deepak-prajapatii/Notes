package com.notes.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Data access object for [NoteImageEntity] operations. */
@Dao
interface NoteImageDao {
    @Query("SELECT * FROM note_images WHERE note_id = :noteId ORDER BY position ASC")
    fun getImagesForNote(noteId: Long): Flow<List<NoteImageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(image: NoteImageEntity)

    @Delete
    suspend fun deleteImage(image: NoteImageEntity)
}
