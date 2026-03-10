package com.notes.presentation.addeditnote

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.notes.domain.analytics.AnalyticsEvents
import com.notes.domain.analytics.AnalyticsTracker
import com.notes.domain.model.ChecklistItem
import com.notes.domain.model.Note
import com.notes.domain.model.NoteCategory
import com.notes.domain.model.NoteImage
import com.notes.domain.usecase.NoteUseCases
import com.notes.presentation.R
import com.notes.presentation.base.BaseViewModel
import com.notes.presentation.util.ErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/** State for a single text field (title or content) with hint visibility tracking. */
@Immutable
data class NoteTextFieldState(
    val text: String = "",
    val hintResId: Int = 0,
    val isHintVisible: Boolean = true,
)

/** Tracks bold/italic/underline toggle state for the formatting toolbar. */
@Immutable
data class FormattingState(
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
)

/**
 * UI state for the add/edit note screen.
 *
 * Annotated with [@Immutable] to optimize Compose recomposition. See [NoteListState] for
 * a detailed explanation of how `@Immutable` impacts the Compose compiler.
 */
@Immutable
data class AddEditNoteState(
    val title: NoteTextFieldState = NoteTextFieldState(hintResId = R.string.hint_title),
    val content: NoteTextFieldState = NoteTextFieldState(hintResId = R.string.hint_content),
    val color: Int = Note.noteColors.random(),
    val category: NoteCategory = NoteCategory.PERSONAL,
    val isLocked: Boolean = false,
    val images: List<NoteImage> = emptyList(),
    val formatting: FormattingState = FormattingState(),
    val checklistItems: List<ChecklistItem> = emptyList(),
    val reminderTime: Long? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
)

/** One-time side effects emitted by [AddEditNoteViewModel]. */
sealed class UiEffect {
    data object SaveNote : UiEffect()

    data class ShowSnackbar(
        val message: String,
    ) : UiEffect()
}

@HiltViewModel
class AddEditNoteViewModel
    @Inject
    constructor(
        private val noteUseCases: NoteUseCases,
        private val analyticsTracker: AnalyticsTracker,
        savedStateHandle: SavedStateHandle,
        @ApplicationContext private val context: Context,
    ) : BaseViewModel<AddEditNoteState, AddEditNoteEvent, UiEffect>(AddEditNoteState()) {
        private var currentNoteId: Long? = null
        private var existingIsFavorite: Boolean = false
        private var existingIsPinned: Boolean = false

        init {
            savedStateHandle.get<Long>("noteId")?.let { noteId ->
                if (noteId != -1L) {
                    updateState { copy(isLoading = true) }
                    launch {
                        try {
                            noteUseCases.getNoteById(noteId)?.also { note ->
                                currentNoteId = note.id
                                existingIsFavorite = note.isFavorite
                                existingIsPinned = note.isPinned
                                updateState {
                                    copy(
                                        title =
                                            title.copy(
                                                text = note.title,
                                                isHintVisible = note.title.isBlank(),
                                            ),
                                        content =
                                            content.copy(
                                                text = note.content,
                                                isHintVisible = note.content.isBlank(),
                                            ),
                                        color = note.color,
                                        category = note.category,
                                        isLocked = note.isLocked,
                                        reminderTime = note.reminderTime,
                                        isLoading = false,
                                    )
                                }
                            } ?: updateState { copy(isLoading = false) }
                            // Load images for this note
                            noteUseCases
                                .getNoteImages(noteId)
                                .onEach { noteImages -> updateState { copy(images = noteImages) } }
                                .launchIn(viewModelScope)
                            // Load checklist items for this note
                            noteUseCases
                                .getChecklistItems(noteId)
                                .onEach { items -> updateState { copy(checklistItems = items) } }
                                .launchIn(viewModelScope)
                        } catch (e: Exception) {
                            updateState {
                                copy(
                                    isLoading = false,
                                    error = ErrorMapper.mapToMessage(e, context),
                                )
                            }
                        }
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
                            title =
                                title.copy(
                                    isHintVisible = !event.focusState.isFocused && title.text.isBlank(),
                                ),
                        )
                    }
                }
                is AddEditNoteEvent.EnteredContent -> {
                    updateState { copy(content = content.copy(text = event.value)) }
                }
                is AddEditNoteEvent.ChangeContentFocus -> {
                    updateState {
                        copy(
                            content =
                                content.copy(
                                    isHintVisible = !event.focusState.isFocused && content.text.isBlank(),
                                ),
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
                        try {
                            noteUseCases.addNoteImage(
                                NoteImage(
                                    noteId = noteId,
                                    imagePath = event.imagePath,
                                    position = position,
                                ),
                            )
                            analyticsTracker.trackEvent(
                                AnalyticsEvents.IMAGE_ADDED,
                                mapOf(AnalyticsEvents.Param.NOTE_ID to noteId),
                            )
                        } catch (e: Exception) {
                            emitEffect(UiEffect.ShowSnackbar(ErrorMapper.mapToMessage(e, context)))
                        }
                    }
                }
                is AddEditNoteEvent.RemoveImage -> {
                    launch {
                        try {
                            currentState.images.find { it.id == event.imageId }?.let { image ->
                                noteUseCases.deleteNoteImage(image)
                            }
                        } catch (e: Exception) {
                            emitEffect(UiEffect.ShowSnackbar(ErrorMapper.mapToMessage(e, context)))
                        }
                    }
                }
                // Checklist events
                is AddEditNoteEvent.AddChecklistItem -> {
                    launch {
                        val noteId = currentNoteId ?: return@launch
                        val position = currentState.checklistItems.size
                        try {
                            noteUseCases.saveChecklistItem(
                                ChecklistItem(
                                    noteId = noteId,
                                    text = "",
                                    position = position,
                                ),
                            )
                            analyticsTracker.trackEvent(
                                AnalyticsEvents.CHECKLIST_ITEM_ADDED,
                                mapOf(AnalyticsEvents.Param.NOTE_ID to noteId),
                            )
                        } catch (e: Exception) {
                            emitEffect(UiEffect.ShowSnackbar(ErrorMapper.mapToMessage(e, context)))
                        }
                    }
                }
                is AddEditNoteEvent.RemoveChecklistItem -> {
                    launch {
                        try {
                            noteUseCases.deleteChecklistItem(event.item)
                        } catch (e: Exception) {
                            emitEffect(UiEffect.ShowSnackbar(ErrorMapper.mapToMessage(e, context)))
                        }
                    }
                }
                is AddEditNoteEvent.ToggleChecklistItem -> {
                    launch {
                        try {
                            noteUseCases.toggleChecklistItem(event.item)
                        } catch (e: Exception) {
                            emitEffect(UiEffect.ShowSnackbar(ErrorMapper.mapToMessage(e, context)))
                        }
                    }
                }
                is AddEditNoteEvent.UpdateChecklistItemText -> {
                    launch {
                        try {
                            noteUseCases.saveChecklistItem(event.item.copy(text = event.text))
                        } catch (e: Exception) {
                            emitEffect(UiEffect.ShowSnackbar(ErrorMapper.mapToMessage(e, context)))
                        }
                    }
                }
                // Reminder events
                is AddEditNoteEvent.SetReminder -> {
                    updateState { copy(reminderTime = event.timeMillis) }
                    analyticsTracker.trackEvent(AnalyticsEvents.REMINDER_SET)
                }
                is AddEditNoteEvent.ClearReminder -> {
                    updateState { copy(reminderTime = null) }
                    analyticsTracker.trackEvent(AnalyticsEvents.REMINDER_CANCELLED)
                }
                is AddEditNoteEvent.SaveNote -> {
                    updateState { copy(isSaving = true) }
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
                                    reminderTime = currentState.reminderTime,
                                ),
                            )
                            // Schedule or cancel reminder
                            val reminderTime = currentState.reminderTime
                            if (reminderTime != null && noteId > 0) {
                                noteUseCases.setReminder(
                                    noteId = noteId,
                                    triggerAtMillis = reminderTime,
                                    title = currentState.title.text,
                                    content = currentState.content.text,
                                )
                            } else if (noteId > 0) {
                                noteUseCases.cancelReminder(noteId)
                            }
                            updateState { copy(isSaving = false) }
                            analyticsTracker.trackEvent(
                                if (currentNoteId != null) {
                                    AnalyticsEvents.NOTE_UPDATED
                                } else {
                                    AnalyticsEvents.NOTE_CREATED
                                },
                                mapOf(
                                    AnalyticsEvents.Param.NOTE_CATEGORY to currentState.category.name,
                                ),
                            )
                            emitEffect(UiEffect.SaveNote)
                        } catch (e: Exception) {
                            updateState { copy(isSaving = false) }
                            emitEffect(UiEffect.ShowSnackbar(ErrorMapper.mapToMessage(e, context)))
                        }
                    }
                }
            }
        }
    }
