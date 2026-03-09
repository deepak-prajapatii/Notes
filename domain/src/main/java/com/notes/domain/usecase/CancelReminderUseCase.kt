package com.notes.domain.usecase

import com.notes.domain.repository.ReminderRepository
import javax.inject.Inject

class CancelReminderUseCase
    @Inject
    constructor(
        private val reminderRepository: ReminderRepository,
    ) {
        operator fun invoke(noteId: Long) {
            reminderRepository.cancelReminder(noteId)
        }
    }
