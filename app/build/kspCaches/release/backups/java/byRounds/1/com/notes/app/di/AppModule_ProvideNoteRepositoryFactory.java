package com.notes.app.di;

import com.notes.data.local.NoteDatabase;
import com.notes.domain.repository.NoteRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class AppModule_ProvideNoteRepositoryFactory implements Factory<NoteRepository> {
  private final Provider<NoteDatabase> dbProvider;

  public AppModule_ProvideNoteRepositoryFactory(Provider<NoteDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public NoteRepository get() {
    return provideNoteRepository(dbProvider.get());
  }

  public static AppModule_ProvideNoteRepositoryFactory create(
      javax.inject.Provider<NoteDatabase> dbProvider) {
    return new AppModule_ProvideNoteRepositoryFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppModule_ProvideNoteRepositoryFactory create(Provider<NoteDatabase> dbProvider) {
    return new AppModule_ProvideNoteRepositoryFactory(dbProvider);
  }

  public static NoteRepository provideNoteRepository(NoteDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideNoteRepository(db));
  }
}
