package com.notes.domain.repository

/**
 * Contract for scheduling and cancelling note reminders.
 *
 * Implemented via WorkManager in the `:data` module's `ReminderRepositoryImpl`.
 */
interface ReminderRepository {
    /**
     * Schedules a one-time reminder notification.
     *
     * @param noteId used as the unique work tag for cancellation.
     * @param triggerAtMillis epoch millis when the reminder should fire.
     * @param title notification title.
     * @param content notification body.
     */
    fun scheduleReminder(
        noteId: Long,
        triggerAtMillis: Long,
        title: String,
        content: String,
    )

    /** Cancels a previously scheduled reminder for the given [noteId]. */
    fun cancelReminder(noteId: Long)
}
