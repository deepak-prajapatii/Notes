package com.notes.data.notification

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Schedules and cancels note reminders using [WorkManager].
 *
 * Each reminder is a [OneTimeWorkRequest][androidx.work.OneTimeWorkRequest] with an initial
 * delay calculated from the target trigger time. Work is enqueued with
 * [ExistingWorkPolicy.REPLACE] so re-scheduling the same note ID updates the existing reminder.
 */
@Singleton
class ReminderScheduler
    @Inject
    constructor(
        private val context: Context,
    ) {
        fun scheduleReminder(
            noteId: Long,
            triggerAtMillis: Long,
            title: String,
            content: String,
        ) {
            val delay = triggerAtMillis - System.currentTimeMillis()
            if (delay <= 0) return

            val inputData =
                Data
                    .Builder()
                    .putLong(ReminderWorker.KEY_NOTE_ID, noteId)
                    .putString(ReminderWorker.KEY_TITLE, title)
                    .putString(ReminderWorker.KEY_CONTENT, content)
                    .build()

            val workRequest =
                OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(inputData)
                    .addTag("reminder_$noteId")
                    .build()

            WorkManager
                .getInstance(context)
                .enqueueUniqueWork(
                    "reminder_$noteId",
                    ExistingWorkPolicy.REPLACE,
                    workRequest,
                )
        }

        fun cancelReminder(noteId: Long) {
            WorkManager
                .getInstance(context)
                .cancelUniqueWork("reminder_$noteId")
        }
    }
