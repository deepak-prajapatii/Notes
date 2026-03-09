package com.notes.domain.model

data class NoteImage(
    val id: Long = 0,
    val noteId: Long,
    val imagePath: String,
    val position: Int,
)
