package com.notes.data.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * [CoroutineWorker] that fires a reminder notification when its scheduled delay elapses.
 *
 * Input data keys: [KEY_NOTE_ID], [KEY_TITLE], [KEY_CONTENT].
 * Returns [Result.failure] if `noteId` is missing.
 */
class ReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    companion object {
        const val KEY_NOTE_ID = "note_id"
        const val KEY_TITLE = "title"
        const val KEY_CONTENT = "content"
    }

    override suspend fun doWork(): Result {
        val noteId = inputData.getLong(KEY_NOTE_ID, -1L)
        val title = inputData.getString(KEY_TITLE) ?: ""
        val content = inputData.getString(KEY_CONTENT) ?: ""

        if (noteId == -1L) return Result.failure()

        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.showReminderNotification(
            noteId = noteId,
            title = title,
            content = content,
            defaultTitle = "Note Reminder",
        )

        return Result.success()
    }
}
