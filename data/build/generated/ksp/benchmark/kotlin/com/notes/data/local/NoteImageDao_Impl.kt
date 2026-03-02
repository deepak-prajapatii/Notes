package com.notes.`data`.local

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NoteImageDao_Impl(
  __db: RoomDatabase,
) : NoteImageDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNoteImageEntity: EntityInsertAdapter<NoteImageEntity>

  private val __deleteAdapterOfNoteImageEntity: EntityDeleteOrUpdateAdapter<NoteImageEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfNoteImageEntity = object : EntityInsertAdapter<NoteImageEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `note_images` (`id`,`note_id`,`image_path`,`position`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoteImageEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.noteId)
        statement.bindText(3, entity.imagePath)
        statement.bindLong(4, entity.position.toLong())
      }
    }
    this.__deleteAdapterOfNoteImageEntity = object : EntityDeleteOrUpdateAdapter<NoteImageEntity>()
        {
      protected override fun createQuery(): String = "DELETE FROM `note_images` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteImageEntity) {
        statement.bindLong(1, entity.id)
      }
    }
  }

  public override suspend fun insertImage(image: NoteImageEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfNoteImageEntity.insert(_connection, image)
  }

  public override suspend fun deleteImage(image: NoteImageEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __deleteAdapterOfNoteImageEntity.handle(_connection, image)
  }

  public override fun getImagesForNote(noteId: Long): Flow<List<NoteImageEntity>> {
    val _sql: String = "SELECT * FROM note_images WHERE note_id = ? ORDER BY position ASC"
    return createFlow(__db, false, arrayOf("note_images")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, noteId)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfNoteId: Int = getColumnIndexOrThrow(_stmt, "note_id")
        val _cursorIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "image_path")
        val _cursorIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _result: MutableList<NoteImageEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteImageEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpNoteId: Long
          _tmpNoteId = _stmt.getLong(_cursorIndexOfNoteId)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_cursorIndexOfImagePath)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_cursorIndexOfPosition).toInt()
          _item = NoteImageEntity(_tmpId,_tmpNoteId,_tmpImagePath,_tmpPosition)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
