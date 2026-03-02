package com.notes.presentation.trash;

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
public final class TrashViewModel_Factory implements Factory<TrashViewModel> {
  private final Provider<NoteUseCases> noteUseCasesProvider;

  public TrashViewModel_Factory(Provider<NoteUseCases> noteUseCasesProvider) {
    this.noteUseCasesProvider = noteUseCasesProvider;
  }

  @Override
  public TrashViewModel get() {
    return newInstance(noteUseCasesProvider.get());
  }

  public static TrashViewModel_Factory create(
      javax.inject.Provider<NoteUseCases> noteUseCasesProvider) {
    return new TrashViewModel_Factory(Providers.asDaggerProvider(noteUseCasesProvider));
  }

  public static TrashViewModel_Factory create(Provider<NoteUseCases> noteUseCasesProvider) {
    return new TrashViewModel_Factory(noteUseCasesProvider);
  }

  public static TrashViewModel newInstance(NoteUseCases noteUseCases) {
    return new TrashViewModel(noteUseCases);
  }
}
