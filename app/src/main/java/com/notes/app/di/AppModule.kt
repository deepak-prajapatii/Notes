package com.notes.app.di

import android.app.Application
import androidx.room.Room
import com.notes.core.common.dispatcher.DefaultDispatcherProvider
import com.notes.core.common.dispatcher.DispatcherProvider
import com.notes.data.local.NoteDatabase
import com.notes.data.repository.NoteRepositoryImpl
import com.notes.domain.repository.NoteRepository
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
            .addMigrations(NoteDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideNoteRepository(db: NoteDatabase): NoteRepository {
        return NoteRepositoryImpl(db.noteDao, db.noteImageDao)
    }

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider {
        return DefaultDispatcherProvider()
    }
}
