# Notes Android App - Implementation Plan

## Tech Stack
- **Kotlin** + **Jetpack Compose** (Material 3)
- **Room** database for persistence
- **Hilt** for dependency injection
- **Coroutines + Flow** for async/reactive
- **MVVM** + **Clean Architecture** (3 layers)

## Architecture: Clean Architecture

```
┌─────────────────────────────────────────────────┐
│  Presentation Layer (Compose + ViewModels)      │
│  ┌───────────┐  ┌───────────┐  ┌────────────┐   │
│  │ NoteList  │  │ AddEdit   │  │ Components │   │
│  │ Screen+VM │  │ Screen+VM │  │ (Reusable) │   │
│  └─────┬─────┘  └─────┬─────┘  └────────────┘   │
├────────┼──────────────┼─────────────────────────┤
│  Domain Layer (Pure Kotlin - No Android deps)   │
│  ┌─────┴──────────────┴─────┐                   │
│  │      Use Cases            │                  │
│  │  GetNotes, AddNote, etc.  │                  │
│  └─────┬─────────────────────┘                  │
│  ┌─────┴─────────────────────┐                  │
│  │  Repository Interfaces     │                 │
│  │  + Domain Models           │                 │
│  └─────┬─────────────────────┘                  │
├────────┼────────────────────────────────────────┤
│  Data Layer (Room + Repository Impl)            │
│  ┌─────┴─────────────────────┐                  │
│  │  Repository Implementation │                 │
│  │  + DAO + Entity + Mapper   │                 │
│  └───────────────────────────┘                  │
└─────────────────────────────────────────────────┘
```

## Package Structure
```
com.notes.app/
├── NotesApp.kt                    # @HiltAndroidApp Application class
├── MainActivity.kt                # Single Activity, Compose entry
├── data/
│   ├── local/
│   │   ├── NoteDatabase.kt        # Room database
│   │   ├── NoteDao.kt             # Data Access Object
│   │   └── NoteEntity.kt          # Room entity
│   ├── mapper/
│   │   └── NoteMapper.kt          # Entity <-> Domain model
│   └── repository/
│       └── NoteRepositoryImpl.kt  # Repository implementation
├── domain/
│   ├── model/
│   │   ├── Note.kt                # Domain model
│   │   └── NoteOrder.kt           # Sort sealed class
│   ├── repository/
│   │   └── NoteRepository.kt      # Repository interface
│   └── usecase/
│       ├── AddNoteUseCase.kt
│       ├── DeleteNoteUseCase.kt
│       ├── GetNotesUseCase.kt
│       ├── GetNoteByIdUseCase.kt
│       └── NoteUseCases.kt        # Wrapper for all use cases
├── presentation/
│   ├── components/
│   │   ├── NoteCard.kt            # Note item card
│   │   ├── OrderSection.kt        # Sort options UI
│   │   └── SearchBar.kt           # Search input
│   ├── navigation/
│   │   ├── Screen.kt              # Route sealed class
│   │   └── NavGraph.kt            # Navigation graph
│   ├── notelist/
│   │   ├── NoteListEvent.kt       # UI events sealed class
│   │   ├── NoteListState.kt       # UI state data class
│   │   ├── NoteListViewModel.kt   # ViewModel
│   │   └── NoteListScreen.kt      # Compose screen
│   ├── addeditnote/
│   │   ├── AddEditNoteEvent.kt
│   │   ├── AddEditNoteViewModel.kt
│   │   └── AddEditNoteScreen.kt
│   └── theme/
│       ├── Color.kt
│       ├── Type.kt
│       └── Theme.kt
└── di/
    ├── AppModule.kt               # Room, Repository bindings
    └── UseCaseModule.kt           # UseCase bindings
```

## Features (v1)
1. **Note List Screen**: View all notes in cards, search bar, sort by date/title (asc/desc), swipe-to-delete with undo, FAB to add
2. **Add/Edit Screen**: Title + content fields, auto-save timestamp, validation, back navigation
3. **Search**: Real-time filtering by title and content
4. **Sort**: By date created, date modified, title (ascending/descending)

## Key Dependencies (libs.versions.toml)
- AGP 8.8.0, Kotlin 2.1.0, KSP 2.1.0-1.0.29
- Compose BOM 2025.01.01, Room 2.7.0, Hilt 2.54
- Navigation Compose 2.8.5, Lifecycle 2.8.7
- Coroutines 1.10.1
- Testing: JUnit 4.13.2, MockK 1.13.13, Turbine 1.2.0, Truth 1.4.4

## Files to Create (~35 files)
All Gradle/build configs, Android Manifest, all source files, theme, and test files.

## UI Design
- Material 3 with dynamic colors
- Warm color palette (amber/orange accent)
- Card-based note list with elevation
- Smooth enter/exit animations
- Clean typography hierarchy
