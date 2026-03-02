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
public final class GetNotesUseCase_Factory implements Factory<GetNotesUseCase> {
  private final Provider<NoteRepository> repositoryProvider;

  public GetNotesUseCase_Factory(Provider<NoteRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetNotesUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetNotesUseCase_Factory create(
      javax.inject.Provider<NoteRepository> repositoryProvider) {
    return new GetNotesUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static GetNotesUseCase_Factory create(Provider<NoteRepository> repositoryProvider) {
    return new GetNotesUseCase_Factory(repositoryProvider);
  }

  public static GetNotesUseCase newInstance(NoteRepository repository) {
    return new GetNotesUseCase(repository);
  }
}
