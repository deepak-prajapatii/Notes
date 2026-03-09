package com.notes.data.remote.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Generic API response envelope.
 *
 * Every API endpoint wraps its payload in this structure:
 * - When [success] is `true`, [data] contains the response payload.
 * - When [success] is `false`, [error] contains the error details.
 */
@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
    @Json(name = "success") val success: Boolean,
    @Json(name = "data") val data: T?,
    @Json(name = "error") val error: ApiError?,
)

@JsonClass(generateAdapter = true)
data class ApiError(
    @Json(name = "code") val code: Int,
    @Json(name = "message") val message: String,
)
