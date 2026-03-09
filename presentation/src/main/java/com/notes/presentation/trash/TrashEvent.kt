package com.notes.presentation.trash

import com.notes.domain.model.Note

sealed class TrashEvent {
    data class RestoreNote(
        val note: Note,
    ) : TrashEvent()

    data class PermanentDelete(
        val note: Note,
    ) : TrashEvent()

    data object EmptyTrash : TrashEvent()

    data object Retry : TrashEvent()

    data object DismissError : TrashEvent()
}
