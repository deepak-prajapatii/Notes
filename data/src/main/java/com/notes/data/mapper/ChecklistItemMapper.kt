package com.notes.data.mapper

import com.notes.data.local.ChecklistItemEntity
import com.notes.domain.model.ChecklistItem

fun ChecklistItemEntity.toDomain(): ChecklistItem {
    return ChecklistItem(
        id = id,
        noteId = noteId,
        text = text,
        isChecked = isChecked,
        position = position
    )
}

fun ChecklistItem.toEntity(): ChecklistItemEntity {
    return ChecklistItemEntity(
        id = id,
        noteId = noteId,
        text = text,
        isChecked = isChecked,
        position = position
    )
}
