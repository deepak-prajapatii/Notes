package com.notes.presentation.addeditnote

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.notes.domain.model.ChecklistItem
import com.notes.domain.model.InvalidNoteException
import com.notes.domain.model.Note
import com.notes.domain.model.NoteCategory
import com.notes.domain.model.NoteImage
import com.notes.domain.usecase.NoteUseCases
import com.notes.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class NoteTextFieldState(
    val text: String = "",
    val hint: String = "",
    val isHintVisible: Boolean = true
)

data class FormattingState(
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false
)

data class AddEditNoteState(
    val title: NoteTextFieldState = NoteTextFieldState(hint = "Title"),
    val content: NoteTextFieldState = NoteTextFieldState(hint = "Start writing..."),
    val color: Int = Note.noteColors.random(),
    val category: NoteCategory = NoteCategory.PERSONAL,
    val isLocked: Boolean = false,
    val images: List<NoteImage> = emptyList(),
    val formatting: FormattingState = FormattingState(),
    val checklistItems: List<ChecklistItem> = emptyList(),
    val reminderTime: Long? = null
)

sealed class UiEffect {
    data object SaveNote : UiEffect()
    data class ShowSnackbar(val message: String) : UiEffect()
}

@HiltViewModel
class AddEditNoteViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<AddEditNoteState, AddEditNoteEvent, UiEffect>(AddEditNoteState()) {

    private var currentNoteId: Long? = null
    private var existingIsFavorite: Boolean = false
    private var existingIsPinned: Boolean = false

    init {
        savedStateHandle.get<Long>("noteId")?.let { noteId ->
            if (noteId != -1L) {
                launch {
                    noteUseCases.getNoteById(noteId)?.also { note ->
                        currentNoteId = note.id
                        existingIsFavorite = note.isFavorite
                        existingIsPinned = note.isPinned
                        updateState {
                            copy(
                                title = title.copy(
                                    text = note.title,
                                    isHintVisible = note.title.isBlank()
                                ),
                                content = content.copy(
                                    text = note.content,
                                    isHintVisible = note.content.isBlank()
                                ),
                                color = note.color,
                                category = note.category,
                                isLocked = note.isLocked,
                                reminderTime = note.reminderTime
                            )
                        }
                    }
                    // Load images for this note
                    noteUseCases.getNoteImages(noteId)
                        .onEach { noteImages -> updateState { copy(images = noteImages) } }
                        .launchIn(viewModelScope)
                    // Load checklist items for this note
                    noteUseCases.getChecklistItems(noteId)
                        .onEach { items -> updateState { copy(checklistItems = items) } }
                        .launchIn(viewModelScope)
                }
            }
        }
        savedStateHandle.get<Int>("noteColor")?.let { color ->
            if (color != -1) {
                updateState { copy(color = color) }
            }
        }
    }

    override fun onEvent(event: AddEditNoteEvent) {
        when (event) {
            is AddEditNoteEvent.EnteredTitle -> {
                updateState { copy(title = title.copy(text = event.value)) }
            }
            is AddEditNoteEvent.ChangeTitleFocus -> {
                updateState {
                    copy(
                        title = title.copy(
                            isHintVisible = !event.focusState.isFocused && title.text.isBlank()
                        )
                    )
                }
            }
            is AddEditNoteEvent.EnteredContent -> {
                updateState { copy(content = content.copy(text = event.value)) }
            }
            is AddEditNoteEvent.ChangeContentFocus -> {
                updateState {
                    copy(
                        content = content.copy(
                            isHintVisible = !event.focusState.isFocused && content.text.isBlank()
                        )
                    )
                }
            }
            is AddEditNoteEvent.ChangeColor -> {
                updateState { copy(color = event.color) }
            }
            is AddEditNoteEvent.ChangeCategory -> {
                updateState { copy(category = event.category) }
            }
            is AddEditNoteEvent.ToggleLock -> {
                updateState { copy(isLocked = !isLocked) }
            }
            is AddEditNoteEvent.ToggleBold -> {
                updateState { copy(formatting = formatting.copy(isBold = !formatting.isBold)) }
            }
            is AddEditNoteEvent.ToggleItalic -> {
                updateState { copy(formatting = formatting.copy(isItalic = !formatting.isItalic)) }
            }
            is AddEditNoteEvent.ToggleUnderline -> {
                updateState { copy(formatting = formatting.copy(isUnderline = !formatting.isUnderline)) }
            }
            is AddEditNoteEvent.AddImage -> {
                launch {
                    val noteId = currentNoteId ?: return@launch
                    val position = currentState.images.size
                    noteUseCases.addNoteImage(
                        NoteImage(
                            noteId = noteId,
                            imagePath = event.imagePath,
                            position = position
                        )
                    )
                }
            }
            is AddEditNoteEvent.RemoveImage -> {
                launch {
                    currentState.images.find { it.id == event.imageId }?.let { image ->
                        noteUseCases.deleteNoteImage(image)
                    }
                }
            }
            // Checklist events
            is AddEditNoteEvent.AddChecklistItem -> {
                launch {
                    val noteId = currentNoteId ?: return@launch
                    val position = currentState.checklistItems.size
                    noteUseCases.saveChecklistItem(
                        ChecklistItem(
                            noteId = noteId,
                            text = "",
                            position = position
                        )
                    )
                }
            }
            is AddEditNoteEvent.RemoveChecklistItem -> {
                launch { noteUseCases.deleteChecklistItem(event.item) }
            }
            is AddEditNoteEvent.ToggleChecklistItem -> {
                launch { noteUseCases.toggleChecklistItem(event.item) }
            }
            is AddEditNoteEvent.UpdateChecklistItemText -> {
                launch {
                    noteUseCases.saveChecklistItem(event.item.copy(text = event.text))
                }
            }
            // Reminder events
            is AddEditNoteEvent.SetReminder -> {
                updateState { copy(reminderTime = event.timeMillis) }
            }
            is AddEditNoteEvent.ClearReminder -> {
                updateState { copy(reminderTime = null) }
            }
            is AddEditNoteEvent.SaveNote -> {
                launch {
                    try {
                        val noteId = currentNoteId ?: 0L
                        noteUseCases.addNote(
                            Note(
                                id = noteId,
                                title = currentState.title.text,
                                content = currentState.content.text,
                                timestamp = System.currentTimeMillis(),
                                color = currentState.color,
                                category = currentState.category,
                                isLocked = currentState.isLocked,
                                isFavorite = existingIsFavorite,
                                isPinned = existingIsPinned,
                                reminderTime = currentState.reminderTime
                            )
                        )
                        // Schedule or cancel reminder
                        val reminderTime = currentState.reminderTime
                        if (reminderTime != null && noteId > 0) {
                            noteUseCases.setReminder(
                                noteId = noteId,
                                triggerAtMillis = reminderTime,
                                title = currentState.title.text,
                                content = currentState.content.text
                            )
                        } else if (noteId > 0) {
                            noteUseCases.cancelReminder(noteId)
                        }
                        emitEffect(UiEffect.SaveNote)
                    } catch (e: InvalidNoteException) {
                        emitEffect(UiEffect.ShowSnackbar(e.message ?: "Couldn't save note"))
                    }
                }
            }
        }
    }
}
