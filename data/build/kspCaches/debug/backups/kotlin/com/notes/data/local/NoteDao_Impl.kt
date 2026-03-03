package com.notes.`data`.local

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class NoteDao_Impl(
  __db: RoomDatabase,
) : NoteDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNoteEntity: EntityInsertAdapter<NoteEntity>

  private val __deleteAdapterOfNoteEntity: EntityDeleteOrUpdateAdapter<NoteEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfNoteEntity = object : EntityInsertAdapter<NoteEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `notes` (`id`,`title`,`content`,`timestamp`,`color`,`category`,`is_favorite`,`is_pinned`,`is_locked`,`is_deleted`,`deleted_at`,`reminder_time`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.content)
        statement.bindLong(4, entity.timestamp)
        statement.bindLong(5, entity.color.toLong())
        statement.bindText(6, entity.category)
        val _tmp: Int = if (entity.isFavorite) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmp_1: Int = if (entity.isPinned) 1 else 0
        statement.bindLong(8, _tmp_1.toLong())
        val _tmp_2: Int = if (entity.isLocked) 1 else 0
        statement.bindLong(9, _tmp_2.toLong())
        val _tmp_3: Int = if (entity.isDeleted) 1 else 0
        statement.bindLong(10, _tmp_3.toLong())
        val _tmpDeletedAt: Long? = entity.deletedAt
        if (_tmpDeletedAt == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpDeletedAt)
        }
        val _tmpReminderTime: Long? = entity.reminderTime
        if (_tmpReminderTime == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpReminderTime)
        }
      }
    }
    this.__deleteAdapterOfNoteEntity = object : EntityDeleteOrUpdateAdapter<NoteEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `notes` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindLong(1, entity.id)
      }
    }
  }

  public override suspend fun insertNote(note: NoteEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfNoteEntity.insert(_connection, note)
  }

  public override suspend fun deleteNote(note: NoteEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __deleteAdapterOfNoteEntity.handle(_connection, note)
  }

  public override fun getNotes(): Flow<List<NoteEntity>> {
    val _sql: String = "SELECT * FROM notes WHERE is_deleted = 0"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _cursorIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _cursorIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _cursorIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _cursorIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _cursorIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "is_favorite")
        val _cursorIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "is_pinned")
        val _cursorIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "is_locked")
        val _cursorIndexOfIsDeleted: Int = getColumnIndexOrThrow(_stmt, "is_deleted")
        val _cursorIndexOfDeletedAt: Int = getColumnIndexOrThrow(_stmt, "deleted_at")
        val _cursorIndexOfReminderTime: Int = getColumnIndexOrThrow(_stmt, "reminder_time")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_cursorIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_cursorIndexOfContent)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_cursorIndexOfTimestamp)
          val _tmpColor: Int
          _tmpColor = _stmt.getLong(_cursorIndexOfColor).toInt()
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_cursorIndexOfCategory)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpIsPinned: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_cursorIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp_1 != 0
          val _tmpIsLocked: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_cursorIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp_2 != 0
          val _tmpIsDeleted: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_cursorIndexOfIsDeleted).toInt()
          _tmpIsDeleted = _tmp_3 != 0
          val _tmpDeletedAt: Long?
          if (_stmt.isNull(_cursorIndexOfDeletedAt)) {
            _tmpDeletedAt = null
          } else {
            _tmpDeletedAt = _stmt.getLong(_cursorIndexOfDeletedAt)
          }
          val _tmpReminderTime: Long?
          if (_stmt.isNull(_cursorIndexOfReminderTime)) {
            _tmpReminderTime = null
          } else {
            _tmpReminderTime = _stmt.getLong(_cursorIndexOfReminderTime)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpTimestamp,_tmpColor,_tmpCategory,_tmpIsFavorite,_tmpIsPinned,_tmpIsLocked,_tmpIsDeleted,_tmpDeletedAt,_tmpReminderTime)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTrashNotes(): Flow<List<NoteEntity>> {
    val _sql: String = "SELECT * FROM notes WHERE is_deleted = 1"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _cursorIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _cursorIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _cursorIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _cursorIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _cursorIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "is_favorite")
        val _cursorIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "is_pinned")
        val _cursorIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "is_locked")
        val _cursorIndexOfIsDeleted: Int = getColumnIndexOrThrow(_stmt, "is_deleted")
        val _cursorIndexOfDeletedAt: Int = getColumnIndexOrThrow(_stmt, "deleted_at")
        val _cursorIndexOfReminderTime: Int = getColumnIndexOrThrow(_stmt, "reminder_time")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_cursorIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_cursorIndexOfContent)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_cursorIndexOfTimestamp)
          val _tmpColor: Int
          _tmpColor = _stmt.getLong(_cursorIndexOfColor).toInt()
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_cursorIndexOfCategory)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpIsPinned: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_cursorIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp_1 != 0
          val _tmpIsLocked: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_cursorIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp_2 != 0
          val _tmpIsDeleted: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_cursorIndexOfIsDeleted).toInt()
          _tmpIsDeleted = _tmp_3 != 0
          val _tmpDeletedAt: Long?
          if (_stmt.isNull(_cursorIndexOfDeletedAt)) {
            _tmpDeletedAt = null
          } else {
            _tmpDeletedAt = _stmt.getLong(_cursorIndexOfDeletedAt)
          }
          val _tmpReminderTime: Long?
          if (_stmt.isNull(_cursorIndexOfReminderTime)) {
            _tmpReminderTime = null
          } else {
            _tmpReminderTime = _stmt.getLong(_cursorIndexOfReminderTime)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpTimestamp,_tmpColor,_tmpCategory,_tmpIsFavorite,_tmpIsPinned,_tmpIsLocked,_tmpIsDeleted,_tmpDeletedAt,_tmpReminderTime)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNoteById(id: Long): NoteEntity? {
    val _sql: String = "SELECT * FROM notes WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _cursorIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _cursorIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _cursorIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _cursorIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _cursorIndexOfIsFavorite: Int = getColumnIndexOrThrow(_stmt, "is_favorite")
        val _cursorIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "is_pinned")
        val _cursorIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "is_locked")
        val _cursorIndexOfIsDeleted: Int = getColumnIndexOrThrow(_stmt, "is_deleted")
        val _cursorIndexOfDeletedAt: Int = getColumnIndexOrThrow(_stmt, "deleted_at")
        val _cursorIndexOfReminderTime: Int = getColumnIndexOrThrow(_stmt, "reminder_time")
        val _result: NoteEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_cursorIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_cursorIndexOfContent)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_cursorIndexOfTimestamp)
          val _tmpColor: Int
          _tmpColor = _stmt.getLong(_cursorIndexOfColor).toInt()
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_cursorIndexOfCategory)
          val _tmpIsFavorite: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfIsFavorite).toInt()
          _tmpIsFavorite = _tmp != 0
          val _tmpIsPinned: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_cursorIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp_1 != 0
          val _tmpIsLocked: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_cursorIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp_2 != 0
          val _tmpIsDeleted: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_cursorIndexOfIsDeleted).toInt()
          _tmpIsDeleted = _tmp_3 != 0
          val _tmpDeletedAt: Long?
          if (_stmt.isNull(_cursorIndexOfDeletedAt)) {
            _tmpDeletedAt = null
          } else {
            _tmpDeletedAt = _stmt.getLong(_cursorIndexOfDeletedAt)
          }
          val _tmpReminderTime: Long?
          if (_stmt.isNull(_cursorIndexOfReminderTime)) {
            _tmpReminderTime = null
          } else {
            _tmpReminderTime = _stmt.getLong(_cursorIndexOfReminderTime)
          }
          _result =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpTimestamp,_tmpColor,_tmpCategory,_tmpIsFavorite,_tmpIsPinned,_tmpIsLocked,_tmpIsDeleted,_tmpDeletedAt,_tmpReminderTime)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun moveToTrash(noteId: Long, deletedAt: Long) {
    val _sql: String = "UPDATE notes SET is_deleted = 1, deleted_at = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, deletedAt)
        _argIndex = 2
        _stmt.bindLong(_argIndex, noteId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun restoreFromTrash(noteId: Long) {
    val _sql: String = "UPDATE notes SET is_deleted = 0, deleted_at = NULL WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, noteId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
