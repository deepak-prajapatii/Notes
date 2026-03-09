package com.notes.data.mapper

import com.notes.data.local.NoteImageEntity
import com.notes.domain.model.NoteImage

fun NoteImageEntity.toDomain(): NoteImage =
    NoteImage(
        id = id,
        noteId = noteId,
        imagePath = imagePath,
        position = position,
    )

fun NoteImage.toEntity(): NoteImageEntity =
    NoteImageEntity(
        id = id,
        noteId = noteId,
        imagePath = imagePath,
        position = position,
    )
