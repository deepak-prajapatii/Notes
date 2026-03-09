package com.notes.domain.model

data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val timestamp: Long,
    val color: Int,
    val category: NoteCategory = NoteCategory.PERSONAL,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val reminderTime: Long? = null,
) {
    companion object {
        val noteColors =
            listOf(
                0xFFFFAB91.toInt(), // Peach
                0xFFFFCC80.toInt(), // Light Orange
                0xFFE6EE9C.toInt(), // Light Lime
                0xFF80DEEA.toInt(), // Light Cyan
                0xFFCF94DA.toInt(), // Light Purple
            )
    }
}

class InvalidNoteException(
    message: String,
) : Exception(message)
