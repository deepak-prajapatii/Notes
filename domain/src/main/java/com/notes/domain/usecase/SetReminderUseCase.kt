package com.notes.domain.usecase

import com.notes.domain.repository.ReminderRepository
import javax.inject.Inject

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
