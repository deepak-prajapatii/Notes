package com.notes.data.mapper

import com.notes.data.local.ChecklistItemEntity
import com.notes.domain.model.ChecklistItem

/** Converts a Room [ChecklistItemEntity] to a domain [ChecklistItem]. */
fun ChecklistItemEntity.toDomain(): ChecklistItem =
    ChecklistItem(
        id = id,
        noteId = noteId,
        text = text,
        isChecked = isChecked,
        position = position,
    )

/** Converts a domain [ChecklistItem] to a Room [ChecklistItemEntity]. */
fun ChecklistItem.toEntity(): ChecklistItemEntity =
    ChecklistItemEntity(
        id = id,
        noteId = noteId,
        text = text,
        isChecked = isChecked,
        position = position,
    )
