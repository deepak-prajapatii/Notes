package com.notes.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room database for local note persistence.
 *
 * Schema version history:
 * - **v1**: Base notes table (id, title, content, timestamp, color).
 * - **v2**: Added category, favorite, pin, lock, soft-delete columns + note_images table.
 * - **v3**: Added reminder_time column + checklist_items table.
 */
@Database(
    entities = [NoteEntity::class, NoteImageEntity::class, ChecklistItemEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class NoteDatabase : RoomDatabase() {
    abstract val noteDao: NoteDao
    abstract val noteImageDao: NoteImageDao
    abstract val checklistItemDao: ChecklistItemDao

    companion object {
        const val DATABASE_NAME = "notes_db"

        val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN category TEXT NOT NULL DEFAULT 'PERSONAL'")
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_favorite INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_locked INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE notes ADD COLUMN deleted_at INTEGER")
                    db.execSQL(
                        """CREATE TABLE IF NOT EXISTS note_images (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        note_id INTEGER NOT NULL,
                        image_path TEXT NOT NULL,
                        position INTEGER NOT NULL,
                        FOREIGN KEY(note_id) REFERENCES notes(id) ON DELETE CASCADE
                    )""",
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_note_images_note_id ON note_images(note_id)")
                }
            }

        val MIGRATION_2_3 =
            object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    // Reminders
                    db.execSQL("ALTER TABLE notes ADD COLUMN reminder_time INTEGER")

                    // Checklists
                    db.execSQL(
                        """CREATE TABLE IF NOT EXISTS checklist_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        note_id INTEGER NOT NULL,
                        text TEXT NOT NULL,
                        is_checked INTEGER NOT NULL DEFAULT 0,
                        position INTEGER NOT NULL,
                        FOREIGN KEY(note_id) REFERENCES notes(id) ON DELETE CASCADE
                    )""",
                    )
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_checklist_items_note_id ON checklist_items(note_id)")
                }
            }
    }
}
