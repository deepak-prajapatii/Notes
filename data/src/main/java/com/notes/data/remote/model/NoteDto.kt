package com.notes.data.remote.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Network data transfer object for [com.notes.domain.model.Note].
 * Uses snake_case JSON field names matching the API contract.
 */
@JsonClass(generateAdapter = true)
data class NoteDto(
    @Json(name = "id") val id: Long,
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "timestamp") val timestamp: Long,
    @Json(name = "color") val color: Int,
    @Json(name = "category") val category: String,
    @Json(name = "is_favorite") val isFavorite: Boolean,
    @Json(name = "is_pinned") val isPinned: Boolean,
    @Json(name = "is_locked") val isLocked: Boolean,
    @Json(name = "is_deleted") val isDeleted: Boolean,
    @Json(name = "deleted_at") val deletedAt: Long?,
    @Json(name = "reminder_time") val reminderTime: Long?,
)
