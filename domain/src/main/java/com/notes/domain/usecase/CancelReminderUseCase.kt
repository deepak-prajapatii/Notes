package com.notes.domain.usecase

import com.notes.domain.repository.ReminderRepository
import javax.inject.Inject

/** Cancels a previously scheduled reminder for the given [noteId]. */
class CancelReminderUseCase
    @Inject
    constructor(
        private val reminderRepository: ReminderRepository,
    ) {
        operator fun invoke(noteId: Long) {
            reminderRepository.cancelReminder(noteId)
        }
    }
