package com.notes.app.di

import android.app.Application
import androidx.room.Room
import com.notes.core.common.dispatcher.DefaultDispatcherProvider
import com.notes.core.common.dispatcher.DispatcherProvider
import com.notes.data.local.NoteDatabase
import com.notes.data.network.NetworkSimulator
import com.notes.data.notification.NotificationHelper
import com.notes.data.notification.ReminderScheduler
import com.notes.data.preferences.ThemePreferences
import com.notes.data.repository.NoteRepositoryImpl
import com.notes.data.repository.ReminderRepositoryImpl
import com.notes.data.repository.SettingsRepositoryImpl
import com.notes.domain.repository.NoteRepository
import com.notes.domain.repository.ReminderRepository
import com.notes.domain.repository.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing core singletons: Room database, local repositories,
 * preferences, notification helpers, and coroutine dispatchers.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideNoteDatabase(app: Application): NoteDatabase =
        Room
            .databaseBuilder(
                app,
                NoteDatabase::class.java,
                NoteDatabase.DATABASE_NAME,
            ).addMigrations(NoteDatabase.MIGRATION_1_2, NoteDatabase.MIGRATION_2_3)
            .build()

    @Provides
    @Singleton
    fun provideNetworkSimulator(): NetworkSimulator = NetworkSimulator()

    @Provides
    @Singleton
    fun provideNoteRepository(
        db: NoteDatabase,
        networkSimulator: NetworkSimulator,
    ): NoteRepository = NoteRepositoryImpl(db.noteDao, db.noteImageDao, db.checklistItemDao, networkSimulator)

    @Provides
    @Singleton
    fun provideThemePreferences(app: Application): ThemePreferences = ThemePreferences(app)

    @Provides
    @Singleton
    fun provideSettingsRepository(
        themePreferences: ThemePreferences,
        networkSimulator: NetworkSimulator,
    ): SettingsRepository = SettingsRepositoryImpl(themePreferences, networkSimulator)

    @Provides
    @Singleton
    fun provideNotificationHelper(app: Application): NotificationHelper = NotificationHelper(app)

    @Provides
    @Singleton
    fun provideReminderScheduler(app: Application): ReminderScheduler = ReminderScheduler(app)

    @Provides
    @Singleton
    fun provideReminderRepository(reminderScheduler: ReminderScheduler): ReminderRepository = ReminderRepositoryImpl(reminderScheduler)

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()
}
