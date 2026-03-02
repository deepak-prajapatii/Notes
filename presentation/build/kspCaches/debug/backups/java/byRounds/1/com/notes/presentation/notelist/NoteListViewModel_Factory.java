package com.notes.presentation.notelist;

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
public final class NoteListViewModel_Factory implements Factory<NoteListViewModel> {
  private final Provider<NoteUseCases> noteUseCasesProvider;

  public NoteListViewModel_Factory(Provider<NoteUseCases> noteUseCasesProvider) {
    this.noteUseCasesProvider = noteUseCasesProvider;
  }

  @Override
  public NoteListViewModel get() {
    return newInstance(noteUseCasesProvider.get());
  }

  public static NoteListViewModel_Factory create(
      javax.inject.Provider<NoteUseCases> noteUseCasesProvider) {
    return new NoteListViewModel_Factory(Providers.asDaggerProvider(noteUseCasesProvider));
  }

  public static NoteListViewModel_Factory create(Provider<NoteUseCases> noteUseCasesProvider) {
    return new NoteListViewModel_Factory(noteUseCasesProvider);
  }

  public static NoteListViewModel newInstance(NoteUseCases noteUseCases) {
    return new NoteListViewModel(noteUseCases);
  }
}
