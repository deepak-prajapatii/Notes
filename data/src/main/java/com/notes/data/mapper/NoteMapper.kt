package com.notes.data.mapper

import com.notes.data.local.NoteEntity
import com.notes.domain.model.Note
import com.notes.domain.model.NoteCategory

/** Converts a Room [NoteEntity] to a domain [Note]. */
fun NoteEntity.toDomain(): Note =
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

/** Converts a domain [Note] to a Room [NoteEntity] for persistence. */
fun Note.toEntity(): NoteEntity =
    NoteEntity(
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
