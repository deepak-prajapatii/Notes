package com.notes.domain.usecase

import javax.inject.Inject

/**
 * Aggregate container for all note-related use cases.
 *
 * Injected as a single dependency into ViewModels so that constructors stay readable.
 * Hilt resolves each use case transitively.
 */
data class NoteUseCases
    @Inject
    constructor(
        val getNotes: GetNotesUseCase,
        val getNoteById: GetNoteByIdUseCase,
        val addNote: AddNoteUseCase,
        val deleteNote: DeleteNoteUseCase,
        val toggleFavorite: ToggleFavoriteUseCase,
        val togglePin: TogglePinUseCase,
        val toggleLock: ToggleLockUseCase,
        val moveToTrash: MoveToTrashUseCase,
        val restoreFromTrash: RestoreFromTrashUseCase,
        val permanentDelete: PermanentDeleteUseCase,
        val addNoteImage: AddNoteImageUseCase,
        val deleteNoteImage: DeleteNoteImageUseCase,
        val getNoteImages: GetNoteImagesUseCase,
        val getChecklistItems: GetChecklistItemsUseCase,
        val saveChecklistItem: SaveChecklistItemUseCase,
        val deleteChecklistItem: DeleteChecklistItemUseCase,
        val toggleChecklistItem: ToggleChecklistItemUseCase,
        val setReminder: SetReminderUseCase,
        val cancelReminder: CancelReminderUseCase,
    )
