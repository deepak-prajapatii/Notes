package com.notes.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NoteDatabase_Impl : NoteDatabase() {
  private val _noteDao: Lazy<NoteDao> = lazy {
    NoteDao_Impl(this)
  }

  public override val noteDao: NoteDao
    get() = _noteDao.value

  private val _noteImageDao: Lazy<NoteImageDao> = lazy {
    NoteImageDao_Impl(this)
  }

  public override val noteImageDao: NoteImageDao
    get() = _noteImageDao.value

  private val _checklistItemDao: Lazy<ChecklistItemDao> = lazy {
    ChecklistItemDao_Impl(this)
  }

  public override val checklistItemDao: ChecklistItemDao
    get() = _checklistItemDao.value

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(3,
        "e9eb98794241ed810f31c521c8646a73", "8d50d728d25e77498e561ca1eebe4171") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `color` INTEGER NOT NULL, `category` TEXT NOT NULL, `is_favorite` INTEGER NOT NULL, `is_pinned` INTEGER NOT NULL, `is_locked` INTEGER NOT NULL, `is_deleted` INTEGER NOT NULL, `deleted_at` INTEGER, `reminder_time` INTEGER)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `note_images` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `note_id` INTEGER NOT NULL, `image_path` TEXT NOT NULL, `position` INTEGER NOT NULL, FOREIGN KEY(`note_id`) REFERENCES `notes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_note_images_note_id` ON `note_images` (`note_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `checklist_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `note_id` INTEGER NOT NULL, `text` TEXT NOT NULL, `is_checked` INTEGER NOT NULL, `position` INTEGER NOT NULL, FOREIGN KEY(`note_id`) REFERENCES `notes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_checklist_items_note_id` ON `checklist_items` (`note_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'e9eb98794241ed810f31c521c8646a73')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `notes`")
        connection.execSQL("DROP TABLE IF EXISTS `note_images`")
        connection.execSQL("DROP TABLE IF EXISTS `checklist_items`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsNotes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNotes.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("content", TableInfo.Column("content", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("color", TableInfo.Column("color", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("is_favorite", TableInfo.Column("is_favorite", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("is_pinned", TableInfo.Column("is_pinned", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("is_locked", TableInfo.Column("is_locked", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("is_deleted", TableInfo.Column("is_deleted", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("deleted_at", TableInfo.Column("deleted_at", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("reminder_time", TableInfo.Column("reminder_time", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNotes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNotes: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoNotes: TableInfo = TableInfo("notes", _columnsNotes, _foreignKeysNotes,
            _indicesNotes)
        val _existingNotes: TableInfo = read(connection, "notes")
        if (!_infoNotes.equals(_existingNotes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notes(com.notes.data.local.NoteEntity).
              | Expected:
              |""".trimMargin() + _infoNotes + """
              |
              | Found:
              |""".trimMargin() + _existingNotes)
        }
        val _columnsNoteImages: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNoteImages.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNoteImages.put("note_id", TableInfo.Column("note_id", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNoteImages.put("image_path", TableInfo.Column("image_path", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNoteImages.put("position", TableInfo.Column("position", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNoteImages: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysNoteImages.add(TableInfo.ForeignKey("notes", "CASCADE", "NO ACTION",
            listOf("note_id"), listOf("id")))
        val _indicesNoteImages: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesNoteImages.add(TableInfo.Index("index_note_images_note_id", false,
            listOf("note_id"), listOf("ASC")))
        val _infoNoteImages: TableInfo = TableInfo("note_images", _columnsNoteImages,
            _foreignKeysNoteImages, _indicesNoteImages)
        val _existingNoteImages: TableInfo = read(connection, "note_images")
        if (!_infoNoteImages.equals(_existingNoteImages)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |note_images(com.notes.data.local.NoteImageEntity).
              | Expected:
              |""".trimMargin() + _infoNoteImages + """
              |
              | Found:
              |""".trimMargin() + _existingNoteImages)
        }
        val _columnsChecklistItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsChecklistItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChecklistItems.put("note_id", TableInfo.Column("note_id", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChecklistItems.put("text", TableInfo.Column("text", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChecklistItems.put("is_checked", TableInfo.Column("is_checked", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChecklistItems.put("position", TableInfo.Column("position", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysChecklistItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysChecklistItems.add(TableInfo.ForeignKey("notes", "CASCADE", "NO ACTION",
            listOf("note_id"), listOf("id")))
        val _indicesChecklistItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesChecklistItems.add(TableInfo.Index("index_checklist_items_note_id", false,
            listOf("note_id"), listOf("ASC")))
        val _infoChecklistItems: TableInfo = TableInfo("checklist_items", _columnsChecklistItems,
            _foreignKeysChecklistItems, _indicesChecklistItems)
        val _existingChecklistItems: TableInfo = read(connection, "checklist_items")
        if (!_infoChecklistItems.equals(_existingChecklistItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |checklist_items(com.notes.data.local.ChecklistItemEntity).
              | Expected:
              |""".trimMargin() + _infoChecklistItems + """
              |
              | Found:
              |""".trimMargin() + _existingChecklistItems)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "notes", "note_images",
        "checklist_items")
  }

  public override fun clearAllTables() {
    super.performClear(true, "notes", "note_images", "checklist_items")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(NoteDao::class, NoteDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(NoteImageDao::class, NoteImageDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ChecklistItemDao::class, ChecklistItemDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }
}
