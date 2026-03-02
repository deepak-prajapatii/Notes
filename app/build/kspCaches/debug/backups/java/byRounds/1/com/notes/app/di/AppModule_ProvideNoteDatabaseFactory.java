package com.notes.app.di;

import android.app.Application;
import com.notes.data.local.NoteDatabase;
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
public final class AppModule_ProvideNoteDatabaseFactory implements Factory<NoteDatabase> {
  private final Provider<Application> appProvider;

  public AppModule_ProvideNoteDatabaseFactory(Provider<Application> appProvider) {
    this.appProvider = appProvider;
  }

  @Override
  public NoteDatabase get() {
    return provideNoteDatabase(appProvider.get());
  }

  public static AppModule_ProvideNoteDatabaseFactory create(
      javax.inject.Provider<Application> appProvider) {
    return new AppModule_ProvideNoteDatabaseFactory(Providers.asDaggerProvider(appProvider));
  }

  public static AppModule_ProvideNoteDatabaseFactory create(Provider<Application> appProvider) {
    return new AppModule_ProvideNoteDatabaseFactory(appProvider);
  }

  public static NoteDatabase provideNoteDatabase(Application app) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideNoteDatabase(app));
  }
}
