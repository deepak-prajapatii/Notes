package com.notes.domain.usecase

import com.notes.domain.repository.ReminderRepository
import javax.inject.Inject

/** Schedules a one-time reminder notification for a note via [ReminderRepository]. */
class SetReminderUseCase
    @Inject
    constructor(
        private val reminderRepository: ReminderRepository,
    ) {
        operator fun invoke(
            noteId: Long,
            triggerAtMillis: Long,
            title: String,
            content: String,
        ) {
            reminderRepository.scheduleReminder(noteId, triggerAtMillis, title, content)
        }
    }
