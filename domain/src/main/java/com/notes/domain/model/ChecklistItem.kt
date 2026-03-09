package com.notes.domain.model

data class ChecklistItem(
    val id: Long = 0,
    val noteId: Long,
    val text: String,
    val isChecked: Boolean = false,
    val position: Int,
)
