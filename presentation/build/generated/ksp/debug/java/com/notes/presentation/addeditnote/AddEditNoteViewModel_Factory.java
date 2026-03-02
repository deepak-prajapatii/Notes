package com.notes.presentation.addeditnote;

import androidx.lifecycle.SavedStateHandle;
import com.notes.domain.usecase.NoteUseCases;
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
public final class AddEditNoteViewModel_Factory implements Factory<AddEditNoteViewModel> {
  private final Provider<NoteUseCases> noteUseCasesProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public AddEditNoteViewModel_Factory(Provider<NoteUseCases> noteUseCasesProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.noteUseCasesProvider = noteUseCasesProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public AddEditNoteViewModel get() {
    return newInstance(noteUseCasesProvider.get(), savedStateHandleProvider.get());
  }

  public static AddEditNoteViewModel_Factory create(
      javax.inject.Provider<NoteUseCases> noteUseCasesProvider,
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider) {
    return new AddEditNoteViewModel_Factory(Providers.asDaggerProvider(noteUseCasesProvider), Providers.asDaggerProvider(savedStateHandleProvider));
  }

  public static AddEditNoteViewModel_Factory create(Provider<NoteUseCases> noteUseCasesProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new AddEditNoteViewModel_Factory(noteUseCasesProvider, savedStateHandleProvider);
  }

  public static AddEditNoteViewModel newInstance(NoteUseCases noteUseCases,
      SavedStateHandle savedStateHandle) {
    return new AddEditNoteViewModel(noteUseCases, savedStateHandle);
  }
}
