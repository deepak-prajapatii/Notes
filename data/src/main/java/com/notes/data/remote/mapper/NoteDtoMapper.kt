package com.notes.data.remote.mapper

import com.notes.data.remote.model.NoteDto
import com.notes.domain.model.Note
import com.notes.domain.model.NoteCategory

/**
 * Maps [NoteDto] (network layer) to [Note] (domain layer).
 */
fun NoteDto.toDomain(): Note =
    Note(
        id = id,
        title = title,
        content = content,
        timestamp = timestamp,
        color = color,
        category = NoteCategory.fromName(category),
        isFavorite = isFavorite,
        isPinned = isPinned,
        isLocked = isLocked,
        isDeleted = isDeleted,
        deletedAt = deletedAt,
        reminderTime = reminderTime,
    )

/**
 * Maps [Note] (domain layer) to [NoteDto] (network layer).
 */
fun Note.toDto(): NoteDto =
    NoteDto(
        id = id,
        title = title,
        content = content,
        timestamp = timestamp,
        color = color,
        category = category.name,
        isFavorite = isFavorite,
        isPinned = isPinned,
        isLocked = isLocked,
        isDeleted = isDeleted,
        deletedAt = deletedAt,
        reminderTime = reminderTime,
    )
