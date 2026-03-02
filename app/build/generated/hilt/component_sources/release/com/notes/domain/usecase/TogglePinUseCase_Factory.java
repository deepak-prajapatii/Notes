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
public final class TogglePinUseCase_Factory implements Factory<TogglePinUseCase> {
  private final Provider<NoteRepository> repositoryProvider;

  public TogglePinUseCase_Factory(Provider<NoteRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public TogglePinUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static TogglePinUseCase_Factory create(
      javax.inject.Provider<NoteRepository> repositoryProvider) {
    return new TogglePinUseCase_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static TogglePinUseCase_Factory create(Provider<NoteRepository> repositoryProvider) {
    return new TogglePinUseCase_Factory(repositoryProvider);
  }

  public static TogglePinUseCase newInstance(NoteRepository repository) {
    return new TogglePinUseCase(repository);
  }
}
