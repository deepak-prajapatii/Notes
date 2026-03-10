package com.notes.presentation.addeditnote

import androidx.compose.ui.focus.FocusState
import com.notes.domain.model.ChecklistItem
import com.notes.domain.model.NoteCategory

/** User actions dispatched from the add/edit note screen to [AddEditNoteViewModel]. */
sealed class AddEditNoteEvent {
    data class EnteredTitle(
        val value: String,
    ) : AddEditNoteEvent()

    data class ChangeTitleFocus(
        val focusState: FocusState,
    ) : AddEditNoteEvent()

    data class EnteredContent(
        val value: String,
    ) : AddEditNoteEvent()

    data class ChangeContentFocus(
        val focusState: FocusState,
    ) : AddEditNoteEvent()

    data class ChangeColor(
        val color: Int,
    ) : AddEditNoteEvent()

    data class ChangeCategory(
        val category: NoteCategory,
    ) : AddEditNoteEvent()

    data class AddImage(
        val imagePath: String,
    ) : AddEditNoteEvent()

    data class RemoveImage(
        val imageId: Long,
    ) : AddEditNoteEvent()

    data object ToggleLock : AddEditNoteEvent()

    data object ToggleBold : AddEditNoteEvent()

    data object ToggleItalic : AddEditNoteEvent()

    data object ToggleUnderline : AddEditNoteEvent()

    data object SaveNote : AddEditNoteEvent()

    // Checklist events
    data object AddChecklistItem : AddEditNoteEvent()

    data class RemoveChecklistItem(
        val item: ChecklistItem,
    ) : AddEditNoteEvent()

    data class ToggleChecklistItem(
        val item: ChecklistItem,
    ) : AddEditNoteEvent()

    data class UpdateChecklistItemText(
        val item: ChecklistItem,
        val text: String,
    ) : AddEditNoteEvent()

    // Reminder events
    data class SetReminder(
        val timeMillis: Long,
    ) : AddEditNoteEvent()

    data object ClearReminder : AddEditNoteEvent()
}
