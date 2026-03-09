package com.notes.data.remote.api

import com.notes.data.remote.model.ApiResponse
import com.notes.data.remote.model.NoteDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Retrofit service interface for Note API endpoints.
 *
 * Every method returns [Response]<[ApiResponse]<T>> so that
 * [com.notes.data.remote.BaseRepository.safeApiCall] can inspect
 * both the HTTP response and the API envelope.
 */
interface NoteApiService {
    @GET("notes")
    suspend fun getNotes(): Response<ApiResponse<List<NoteDto>>>

    @GET("notes/{id}")
    suspend fun getNoteById(
        @Path("id") id: Long,
    ): Response<ApiResponse<NoteDto>>

    @POST("notes")
    suspend fun createNote(
        @Body note: NoteDto,
    ): Response<ApiResponse<NoteDto>>

    @PUT("notes/{id}")
    suspend fun updateNote(
        @Path("id") id: Long,
        @Body note: NoteDto,
    ): Response<ApiResponse<NoteDto>>

    @DELETE("notes/{id}")
    suspend fun deleteNote(
        @Path("id") id: Long,
    ): Response<ApiResponse<Unit>>

    @PUT("notes/{id}/trash")
    suspend fun moveToTrash(
        @Path("id") id: Long,
    ): Response<ApiResponse<Unit>>

    @PUT("notes/{id}/restore")
    suspend fun restoreFromTrash(
        @Path("id") id: Long,
    ): Response<ApiResponse<Unit>>
}
