package com.notes.app

import android.app.Application
import com.notes.data.notification.NotificationHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application entry point. Initializes Hilt DI and creates the reminder notification channel.
 */
@HiltAndroidApp
class NotesApp : Application() {
    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onCreate() {
        super.onCreate()
        notificationHelper.createNotificationChannel(
            channelName = getString(com.notes.presentation.R.string.reminder_channel_name),
            channelDescription = getString(com.notes.presentation.R.string.reminder_channel_description),
        )
    }
}
