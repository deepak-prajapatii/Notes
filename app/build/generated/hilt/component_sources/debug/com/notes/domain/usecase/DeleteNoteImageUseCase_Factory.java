package com.notes.domain.usecase;

import com.notes.domain.repository.NoteRepository;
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
public final class DeleteNoteImageUseCase_Factory implements Factory<DeleteNoteImageUseCase> {
  private final Provider<NoteRepository> repositoryProvider;

  public DeleteNoteImageUseCase_Factory(Provider<NoteRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public DeleteNoteImageUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static DeleteNoteImageUseCase_Factory create(
      javax.inject.Provider<NoteRepository> repositoryProvider) {
    return new DeleteNoteImageUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static DeleteNoteImageUseCase_Factory create(Provider<NoteRepository> repositoryProvider) {
    return new DeleteNoteImageUseCase_Factory(repositoryProvider);
  }

  public static DeleteNoteImageUseCase newInstance(NoteRepository repository) {
    return new DeleteNoteImageUseCase(repository);
  }
}
