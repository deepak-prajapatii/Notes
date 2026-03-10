package com.notes.app.di

import com.notes.core.common.dispatcher.DispatcherProvider
import com.notes.data.remote.api.NoteApiService
import com.notes.data.remote.repository.NoteRemoteRepositoryImpl
import com.notes.domain.repository.NoteRemoteRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt module providing networking singletons: Moshi, OkHttpClient (30s timeouts, body logging),
 * Retrofit, [NoteApiService], and [NoteRemoteRepository].
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideMoshi(): Moshi =
        Moshi
            .Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                },
            ).build()

    @Provides
    @Singleton
    fun provideRetrofit(
        client: OkHttpClient,
        moshi: Moshi,
    ): Retrofit =
        Retrofit
            .Builder()
            .baseUrl("https://api.example.com/v1/") // TODO: Replace with actual base URL
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    @Singleton
    fun provideNoteApiService(retrofit: Retrofit): NoteApiService = retrofit.create(NoteApiService::class.java)

    @Provides
    @Singleton
    fun provideNoteRemoteRepository(
        api: NoteApiService,
        dispatcherProvider: DispatcherProvider,
    ): NoteRemoteRepository = NoteRemoteRepositoryImpl(api, dispatcherProvider.io)
}
