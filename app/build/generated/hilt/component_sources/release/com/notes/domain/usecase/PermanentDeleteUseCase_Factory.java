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
public final class PermanentDeleteUseCase_Factory implements Factory<PermanentDeleteUseCase> {
  private final Provider<NoteRepository> repositoryProvider;

  public PermanentDeleteUseCase_Factory(Provider<NoteRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public PermanentDeleteUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static PermanentDeleteUseCase_Factory create(
      javax.inject.Provider<NoteRepository> repositoryProvider) {
    return new PermanentDeleteUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static PermanentDeleteUseCase_Factory create(Provider<NoteRepository> repositoryProvider) {
    return new PermanentDeleteUseCase_Factory(repositoryProvider);
  }

  public static PermanentDeleteUseCase newInstance(NoteRepository repository) {
    return new PermanentDeleteUseCase(repository);
  }
}
