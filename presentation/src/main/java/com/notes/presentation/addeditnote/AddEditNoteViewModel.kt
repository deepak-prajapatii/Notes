package com.notes.presentation.addeditnote

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notes.domain.model.InvalidNoteException
import com.notes.domain.model.Note
import com.notes.domain.model.NoteCategory
import com.notes.domain.model.NoteImage
import com.notes.domain.usecase.NoteUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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

sealed class UiEvent {
    data object SaveNote : UiEvent()
    data class ShowSnackbar(val message: String) : UiEvent()
}

@HiltViewModel
class AddEditNoteViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _noteTitle = MutableStateFlow(NoteTextFieldState(hint = "Title"))
    val noteTitle: StateFlow<NoteTextFieldState> = _noteTitle.asStateFlow()

    private val _noteContent = MutableStateFlow(NoteTextFieldState(hint = "Start writing..."))
    val noteContent: StateFlow<NoteTextFieldState> = _noteContent.asStateFlow()

    private val _noteColor = MutableStateFlow(Note.noteColors.random())
    val noteColor: StateFlow<Int> = _noteColor.asStateFlow()

    private val _noteCategory = MutableStateFlow(NoteCategory.PERSONAL)
    val noteCategory: StateFlow<NoteCategory> = _noteCategory.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _images = MutableStateFlow<List<NoteImage>>(emptyList())
    val images: StateFlow<List<NoteImage>> = _images.asStateFlow()

    private val _formattingState = MutableStateFlow(FormattingState())
    val formattingState: StateFlow<FormattingState> = _formattingState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var currentNoteId: Long? = null
    private var existingIsFavorite: Boolean = false
    private var existingIsPinned: Boolean = false

    init {
        savedStateHandle.get<Long>("noteId")?.let { noteId ->
            if (noteId != -1L) {
                viewModelScope.launch {
                    noteUseCases.getNoteById(noteId)?.also { note ->
                        currentNoteId = note.id
                        existingIsFavorite = note.isFavorite
                        existingIsPinned = note.isPinned
                        _noteTitle.update {
                            it.copy(text = note.title, isHintVisible = note.title.isBlank())
                        }
                        _noteContent.update {
                            it.copy(text = note.content, isHintVisible = note.content.isBlank())
                        }
                        _noteColor.value = note.color
                        _noteCategory.value = note.category
                        _isLocked.value = note.isLocked
                    }
                    // Load images for this note
                    noteUseCases.getNoteImages(noteId).collect { noteImages ->
                        _images.value = noteImages
                    }
                }
            }
        }
        savedStateHandle.get<Int>("noteColor")?.let { color ->
            if (color != -1) {
                _noteColor.value = color
            }
        }
    }

    fun onEvent(event: AddEditNoteEvent) {
        when (event) {
            is AddEditNoteEvent.EnteredTitle -> {
                _noteTitle.update { it.copy(text = event.value) }
            }
            is AddEditNoteEvent.ChangeTitleFocus -> {
                _noteTitle.update {
                    it.copy(isHintVisible = !event.focusState.isFocused && it.text.isBlank())
                }
            }
            is AddEditNoteEvent.EnteredContent -> {
                _noteContent.update { it.copy(text = event.value) }
            }
            is AddEditNoteEvent.ChangeContentFocus -> {
                _noteContent.update {
                    it.copy(isHintVisible = !event.focusState.isFocused && it.text.isBlank())
                }
            }
            is AddEditNoteEvent.ChangeColor -> {
                _noteColor.value = event.color
            }
            is AddEditNoteEvent.ChangeCategory -> {
                _noteCategory.value = event.category
            }
            is AddEditNoteEvent.ToggleLock -> {
                _isLocked.update { !it }
            }
            is AddEditNoteEvent.ToggleBold -> {
                _formattingState.update { it.copy(isBold = !it.isBold) }
            }
            is AddEditNoteEvent.ToggleItalic -> {
                _formattingState.update { it.copy(isItalic = !it.isItalic) }
            }
            is AddEditNoteEvent.ToggleUnderline -> {
                _formattingState.update { it.copy(isUnderline = !it.isUnderline) }
            }
            is AddEditNoteEvent.AddImage -> {
                viewModelScope.launch {
                    val noteId = currentNoteId ?: return@launch
                    val position = _images.value.size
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
                viewModelScope.launch {
                    _images.value.find { it.id == event.imageId }?.let { image ->
                        noteUseCases.deleteNoteImage(image)
                    }
                }
            }
            is AddEditNoteEvent.SaveNote -> {
                viewModelScope.launch {
                    try {
                        noteUseCases.addNote(
                            Note(
                                id = currentNoteId ?: 0,
                                title = _noteTitle.value.text,
                                content = _noteContent.value.text,
                                timestamp = System.currentTimeMillis(),
                                color = _noteColor.value,
                                category = _noteCategory.value,
                                isLocked = _isLocked.value,
                                isFavorite = existingIsFavorite,
                                isPinned = existingIsPinned
                            )
                        )
                        _eventFlow.emit(UiEvent.SaveNote)
                    } catch (e: InvalidNoteException) {
                        _eventFlow.emit(UiEvent.ShowSnackbar(e.message ?: "Couldn't save note"))
                    }
                }
            }
        }
    }
}
