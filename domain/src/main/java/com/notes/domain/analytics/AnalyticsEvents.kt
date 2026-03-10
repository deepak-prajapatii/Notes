package com.notes.domain.analytics

/**
 * Centralized registry of analytics event names and parameter keys.
 *
 * Keeps event strings in one place so that ViewModels and the analytics
 * implementation always use consistent identifiers. Group events by feature area.
 */
object AnalyticsEvents {
    // Screen names
    object Screen {
        const val NOTE_LIST = "note_list"
        const val ADD_EDIT_NOTE = "add_edit_note"
        const val TRASH = "trash"
        const val SETTINGS = "settings"
    }

    // Note events
    const val NOTE_CREATED = "note_created"
    const val NOTE_UPDATED = "note_updated"
    const val NOTE_DELETED = "note_deleted"
    const val NOTE_RESTORED = "note_restored"
    const val NOTE_PERMANENTLY_DELETED = "note_permanently_deleted"
    const val NOTE_FAVORITED = "note_favorited"
    const val NOTE_UNFAVORITED = "note_unfavorited"
    const val NOTE_PINNED = "note_pinned"
    const val NOTE_UNPINNED = "note_unpinned"
    const val NOTE_LOCKED = "note_locked"
    const val NOTE_UNLOCKED = "note_unlocked"

    // Media events
    const val IMAGE_ADDED = "image_added"
    const val IMAGE_DELETED = "image_deleted"
    const val CHECKLIST_ITEM_ADDED = "checklist_item_added"
    const val CHECKLIST_ITEM_DELETED = "checklist_item_deleted"

    // Reminder events
    const val REMINDER_SET = "reminder_set"
    const val REMINDER_CANCELLED = "reminder_cancelled"

    // Filter/sort events
    const val FILTER_CHANGED = "filter_changed"
    const val ORDER_CHANGED = "order_changed"
    const val SEARCH_USED = "search_used"

    // Settings events
    const val THEME_CHANGED = "theme_changed"

    // Trash events
    const val TRASH_EMPTIED = "trash_emptied"

    // Param keys
    object Param {
        const val NOTE_ID = "note_id"
        const val NOTE_CATEGORY = "note_category"
        const val FILTER_TYPE = "filter_type"
        const val ORDER_TYPE = "order_type"
        const val THEME_MODE = "theme_mode"
        const val SEARCH_QUERY_LENGTH = "search_query_length"
    }
}
