package com.notes.domain.usecase;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class NoteUseCases_Factory implements Factory<NoteUseCases> {
  private final Provider<GetNotesUseCase> getNotesProvider;

  private final Provider<GetNoteByIdUseCase> getNoteByIdProvider;

  private final Provider<AddNoteUseCase> addNoteProvider;

  private final Provider<DeleteNoteUseCase> deleteNoteProvider;

  private final Provider<ToggleFavoriteUseCase> toggleFavoriteProvider;

  private final Provider<TogglePinUseCase> togglePinProvider;

  private final Provider<ToggleLockUseCase> toggleLockProvider;

  private final Provider<MoveToTrashUseCase> moveToTrashProvider;

  private final Provider<RestoreFromTrashUseCase> restoreFromTrashProvider;

  private final Provider<PermanentDeleteUseCase> permanentDeleteProvider;

  private final Provider<AddNoteImageUseCase> addNoteImageProvider;

  private final Provider<DeleteNoteImageUseCase> deleteNoteImageProvider;

  private final Provider<GetNoteImagesUseCase> getNoteImagesProvider;

  private final Provider<GetChecklistItemsUseCase> getChecklistItemsProvider;

  private final Provider<SaveChecklistItemUseCase> saveChecklistItemProvider;

  private final Provider<DeleteChecklistItemUseCase> deleteChecklistItemProvider;

  private final Provider<ToggleChecklistItemUseCase> toggleChecklistItemProvider;

  private final Provider<SetReminderUseCase> setReminderProvider;

  private final Provider<CancelReminderUseCase> cancelReminderProvider;

  public NoteUseCases_Factory(Provider<GetNotesUseCase> getNotesProvider,
      Provider<GetNoteByIdUseCase> getNoteByIdProvider, Provider<AddNoteUseCase> addNoteProvider,
      Provider<DeleteNoteUseCase> deleteNoteProvider,
      Provider<ToggleFavoriteUseCase> toggleFavoriteProvider,
      Provider<TogglePinUseCase> togglePinProvider, Provider<ToggleLockUseCase> toggleLockProvider,
      Provider<MoveToTrashUseCase> moveToTrashProvider,
      Provider<RestoreFromTrashUseCase> restoreFromTrashProvider,
      Provider<PermanentDeleteUseCase> permanentDeleteProvider,
      Provider<AddNoteImageUseCase> addNoteImageProvider,
      Provider<DeleteNoteImageUseCase> deleteNoteImageProvider,
      Provider<GetNoteImagesUseCase> getNoteImagesProvider,
      Provider<GetChecklistItemsUseCase> getChecklistItemsProvider,
      Provider<SaveChecklistItemUseCase> saveChecklistItemProvider,
      Provider<DeleteChecklistItemUseCase> deleteChecklistItemProvider,
      Provider<ToggleChecklistItemUseCase> toggleChecklistItemProvider,
      Provider<SetReminderUseCase> setReminderProvider,
      Provider<CancelReminderUseCase> cancelReminderProvider) {
    this.getNotesProvider = getNotesProvider;
    this.getNoteByIdProvider = getNoteByIdProvider;
    this.addNoteProvider = addNoteProvider;
    this.deleteNoteProvider = deleteNoteProvider;
    this.toggleFavoriteProvider = toggleFavoriteProvider;
    this.togglePinProvider = togglePinProvider;
    this.toggleLockProvider = toggleLockProvider;
    this.moveToTrashProvider = moveToTrashProvider;
    this.restoreFromTrashProvider = restoreFromTrashProvider;
    this.permanentDeleteProvider = permanentDeleteProvider;
    this.addNoteImageProvider = addNoteImageProvider;
    this.deleteNoteImageProvider = deleteNoteImageProvider;
    this.getNoteImagesProvider = getNoteImagesProvider;
    this.getChecklistItemsProvider = getChecklistItemsProvider;
    this.saveChecklistItemProvider = saveChecklistItemProvider;
    this.deleteChecklistItemProvider = deleteChecklistItemProvider;
    this.toggleChecklistItemProvider = toggleChecklistItemProvider;
    this.setReminderProvider = setReminderProvider;
    this.cancelReminderProvider = cancelReminderProvider;
  }

  @Override
  public NoteUseCases get() {
    return newInstance(getNotesProvider.get(), getNoteByIdProvider.get(), addNoteProvider.get(), deleteNoteProvider.get(), toggleFavoriteProvider.get(), togglePinProvider.get(), toggleLockProvider.get(), moveToTrashProvider.get(), restoreFromTrashProvider.get(), permanentDeleteProvider.get(), addNoteImageProvider.get(), deleteNoteImageProvider.get(), getNoteImagesProvider.get(), getChecklistItemsProvider.get(), saveChecklistItemProvider.get(), deleteChecklistItemProvider.get(), toggleChecklistItemProvider.get(), setReminderProvider.get(), cancelReminderProvider.get());
  }

  public static NoteUseCases_Factory create(javax.inject.Provider<GetNotesUseCase> getNotesProvider,
      javax.inject.Provider<GetNoteByIdUseCase> getNoteByIdProvider,
      javax.inject.Provider<AddNoteUseCase> addNoteProvider,
      javax.inject.Provider<DeleteNoteUseCase> deleteNoteProvider,
      javax.inject.Provider<ToggleFavoriteUseCase> toggleFavoriteProvider,
      javax.inject.Provider<TogglePinUseCase> togglePinProvider,
      javax.inject.Provider<ToggleLockUseCase> toggleLockProvider,
      javax.inject.Provider<MoveToTrashUseCase> moveToTrashProvider,
      javax.inject.Provider<RestoreFromTrashUseCase> restoreFromTrashProvider,
      javax.inject.Provider<PermanentDeleteUseCase> permanentDeleteProvider,
      javax.inject.Provider<AddNoteImageUseCase> addNoteImageProvider,
      javax.inject.Provider<DeleteNoteImageUseCase> deleteNoteImageProvider,
      javax.inject.Provider<GetNoteImagesUseCase> getNoteImagesProvider,
      javax.inject.Provider<GetChecklistItemsUseCase> getChecklistItemsProvider,
      javax.inject.Provider<SaveChecklistItemUseCase> saveChecklistItemProvider,
      javax.inject.Provider<DeleteChecklistItemUseCase> deleteChecklistItemProvider,
      javax.inject.Provider<ToggleChecklistItemUseCase> toggleChecklistItemProvider,
      javax.inject.Provider<SetReminderUseCase> setReminderProvider,
      javax.inject.Provider<CancelReminderUseCase> cancelReminderProvider) {
    return new NoteUseCases_Factory(Providers.asDaggerProvider(getNotesProvider), Providers.asDaggerProvider(getNoteByIdProvider), Providers.asDaggerProvider(addNoteProvider), Providers.asDaggerProvider(deleteNoteProvider), Providers.asDaggerProvider(toggleFavoriteProvider), Providers.asDaggerProvider(togglePinProvider), Providers.asDaggerProvider(toggleLockProvider), Providers.asDaggerProvider(moveToTrashProvider), Providers.asDaggerProvider(restoreFromTrashProvider), Providers.asDaggerProvider(permanentDeleteProvider), Providers.asDaggerProvider(addNoteImageProvider), Providers.asDaggerProvider(deleteNoteImageProvider), Providers.asDaggerProvider(getNoteImagesProvider), Providers.asDaggerProvider(getChecklistItemsProvider), Providers.asDaggerProvider(saveChecklistItemProvider), Providers.asDaggerProvider(deleteChecklistItemProvider), Providers.asDaggerProvider(toggleChecklistItemProvider), Providers.asDaggerProvider(setReminderProvider), Providers.asDaggerProvider(cancelReminderProvider));
  }

  public static NoteUseCases_Factory create(Provider<GetNotesUseCase> getNotesProvider,
      Provider<GetNoteByIdUseCase> getNoteByIdProvider, Provider<AddNoteUseCase> addNoteProvider,
      Provider<DeleteNoteUseCase> deleteNoteProvider,
      Provider<ToggleFavoriteUseCase> toggleFavoriteProvider,
      Provider<TogglePinUseCase> togglePinProvider, Provider<ToggleLockUseCase> toggleLockProvider,
      Provider<MoveToTrashUseCase> moveToTrashProvider,
      Provider<RestoreFromTrashUseCase> restoreFromTrashProvider,
      Provider<PermanentDeleteUseCase> permanentDeleteProvider,
      Provider<AddNoteImageUseCase> addNoteImageProvider,
      Provider<DeleteNoteImageUseCase> deleteNoteImageProvider,
      Provider<GetNoteImagesUseCase> getNoteImagesProvider,
      Provider<GetChecklistItemsUseCase> getChecklistItemsProvider,
      Provider<SaveChecklistItemUseCase> saveChecklistItemProvider,
      Provider<DeleteChecklistItemUseCase> deleteChecklistItemProvider,
      Provider<ToggleChecklistItemUseCase> toggleChecklistItemProvider,
      Provider<SetReminderUseCase> setReminderProvider,
      Provider<CancelReminderUseCase> cancelReminderProvider) {
    return new NoteUseCases_Factory(getNotesProvider, getNoteByIdProvider, addNoteProvider, deleteNoteProvider, toggleFavoriteProvider, togglePinProvider, toggleLockProvider, moveToTrashProvider, restoreFromTrashProvider, permanentDeleteProvider, addNoteImageProvider, deleteNoteImageProvider, getNoteImagesProvider, getChecklistItemsProvider, saveChecklistItemProvider, deleteChecklistItemProvider, toggleChecklistItemProvider, setReminderProvider, cancelReminderProvider);
  }

  public static NoteUseCases newInstance(GetNotesUseCase getNotes, GetNoteByIdUseCase getNoteById,
      AddNoteUseCase addNote, DeleteNoteUseCase deleteNote, ToggleFavoriteUseCase toggleFavorite,
      TogglePinUseCase togglePin, ToggleLockUseCase toggleLock, MoveToTrashUseCase moveToTrash,
      RestoreFromTrashUseCase restoreFromTrash, PermanentDeleteUseCase permanentDelete,
      AddNoteImageUseCase addNoteImage, DeleteNoteImageUseCase deleteNoteImage,
      GetNoteImagesUseCase getNoteImages, GetChecklistItemsUseCase getChecklistItems,
      SaveChecklistItemUseCase saveChecklistItem, DeleteChecklistItemUseCase deleteChecklistItem,
      ToggleChecklistItemUseCase toggleChecklistItem, SetReminderUseCase setReminder,
      CancelReminderUseCase cancelReminder) {
    return new NoteUseCases(getNotes, getNoteById, addNote, deleteNote, toggleFavorite, togglePin, toggleLock, moveToTrash, restoreFromTrash, permanentDelete, addNoteImage, deleteNoteImage, getNoteImages, getChecklistItems, saveChecklistItem, deleteChecklistItem, toggleChecklistItem, setReminder, cancelReminder);
  }
}
