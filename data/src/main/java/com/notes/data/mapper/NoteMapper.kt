package com.notes.data.mapper

import com.notes.data.local.NoteEntity
import com.notes.domain.model.Note
import com.notes.domain.model.NoteCategory

fun NoteEntity.toDomain(): Note {
    return Note(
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
        reminderTime = reminderTime
    )
}

fun Note.toEntity(): NoteEntity {
    return NoteEntity(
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
        reminderTime = reminderTime
    )
}
