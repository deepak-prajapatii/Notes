package com.notes.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Creates the notification channel on app startup and displays reminder notifications.
 *
 * The notification channel is created once in [com.notes.app.NotesApp.onCreate] with
 * [IMPORTANCE_HIGH][android.app.NotificationManager] so reminders are shown as heads-up.
 */
@Singleton
class NotificationHelper
    @Inject
    constructor(
        private val context: Context,
    ) {
        companion object {
            const val CHANNEL_ID = "note_reminders"
        }

        fun createNotificationChannel(
            channelName: String,
            channelDescription: String,
        ) {
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    channelName,
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = channelDescription
                    enableVibration(true)
                }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        fun showReminderNotification(
            noteId: Long,
            title: String,
            content: String,
            defaultTitle: String,
        ) {
            val intent =
                context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    putExtra("noteId", noteId)
                }

            val pendingIntent =
                PendingIntent.getActivity(
                    context,
                    noteId.toInt(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )

            val notification =
                NotificationCompat
                    .Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(title.ifBlank { defaultTitle })
                    .setContentText(content.take(100))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(noteId.toInt(), notification)
        }
    }
