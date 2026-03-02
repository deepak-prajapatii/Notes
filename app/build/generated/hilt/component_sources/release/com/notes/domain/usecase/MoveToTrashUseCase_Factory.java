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
public final class MoveToTrashUseCase_Factory implements Factory<MoveToTrashUseCase> {
  private final Provider<NoteRepository> repositoryProvider;

  public MoveToTrashUseCase_Factory(Provider<NoteRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public MoveToTrashUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static MoveToTrashUseCase_Factory create(
      javax.inject.Provider<NoteRepository> repositoryProvider) {
    return new MoveToTrashUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static MoveToTrashUseCase_Factory create(Provider<NoteRepository> repositoryProvider) {
    return new MoveToTrashUseCase_Factory(repositoryProvider);
  }

  public static MoveToTrashUseCase newInstance(NoteRepository repository) {
    return new MoveToTrashUseCase(repository);
  }
}
