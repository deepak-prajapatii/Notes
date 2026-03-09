package com.notes.domain.repository

interface ReminderRepository {
    fun scheduleReminder(
        noteId: Long,
        triggerAtMillis: Long,
        title: String,
        content: String,
    )

    fun cancelReminder(noteId: Long)
}
