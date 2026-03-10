package com.notes.data.mapper

import com.notes.data.local.NoteImageEntity
import com.notes.domain.model.NoteImage

/** Converts a Room [NoteImageEntity] to a domain [NoteImage]. */
fun NoteImageEntity.toDomain(): NoteImage =
    NoteImage(
        id = id,
        noteId = noteId,
        imagePath = imagePath,
        position = position,
    )

/** Converts a domain [NoteImage] to a Room [NoteImageEntity]. */
fun NoteImage.toEntity(): NoteImageEntity =
    NoteImageEntity(
        id = id,
        noteId = noteId,
        imagePath = imagePath,
        position = position,
    )
