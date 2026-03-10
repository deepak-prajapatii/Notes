package com.notes.data.repository

import com.notes.data.notification.ReminderScheduler
import com.notes.domain.repository.ReminderRepository
import javax.inject.Inject

/** Delegates reminder scheduling to [ReminderScheduler] (WorkManager). */
class ReminderRepositoryImpl
    @Inject
    constructor(
        private val reminderScheduler: ReminderScheduler,
    ) : ReminderRepository {
        override fun scheduleReminder(
            noteId: Long,
            triggerAtMillis: Long,
            title: String,
            content: String,
        ) {
            reminderScheduler.scheduleReminder(noteId, triggerAtMillis, title, content)
        }

        override fun cancelReminder(noteId: Long) {
            reminderScheduler.cancelReminder(noteId)
        }
    }
