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

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideNoteDatabase(app: Application): NoteDatabase {
        return Room.databaseBuilder(
            app,
            NoteDatabase::class.java,
            NoteDatabase.DATABASE_NAME
        )
            .addMigrations(NoteDatabase.MIGRATION_1_2, NoteDatabase.MIGRATION_2_3)
            .build()
    }

    @Provides
    @Singleton
    fun provideNetworkSimulator(): NetworkSimulator {
        return NetworkSimulator()
    }

    @Provides
    @Singleton
    fun provideNoteRepository(
        db: NoteDatabase,
        networkSimulator: NetworkSimulator
    ): NoteRepository {
        return NoteRepositoryImpl(db.noteDao, db.noteImageDao, db.checklistItemDao, networkSimulator)
    }

    @Provides
    @Singleton
    fun provideThemePreferences(app: Application): ThemePreferences {
        return ThemePreferences(app)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(
        themePreferences: ThemePreferences,
        networkSimulator: NetworkSimulator
    ): SettingsRepository {
        return SettingsRepositoryImpl(themePreferences, networkSimulator)
    }

    @Provides
    @Singleton
    fun provideNotificationHelper(app: Application): NotificationHelper {
        return NotificationHelper(app)
    }

    @Provides
    @Singleton
    fun provideReminderScheduler(app: Application): ReminderScheduler {
        return ReminderScheduler(app)
    }

    @Provides
    @Singleton
    fun provideReminderRepository(reminderScheduler: ReminderScheduler): ReminderRepository {
        return ReminderRepositoryImpl(reminderScheduler)
    }

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider {
        return DefaultDispatcherProvider()
    }
}
