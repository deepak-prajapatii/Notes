# NotesApp

A modern Android notes application built with **Jetpack Compose** and **Clean Architecture**, demonstrating production-grade patterns including MVI state management, multi-module design, Baseline Profiles, Compose recomposition stability, and a generic Retrofit networking layer.

## Architecture

The project follows **Clean Architecture** with strict dependency rules enforced through Gradle modules:

```
┌────────────────────────────────────────────────────────────┐
│                        :app                                │
│   MainActivity, Hilt DI modules, Application class         │
│   Depends on: core:common, domain, data, presentation      │
├────────────────────────────────────────────────────────────┤
│                    :presentation                           │
│   Compose UI, ViewModels, Navigation, Theme                │
│   Depends on: core:common, domain                          │
├────────────────────────────────────────────────────────────┤
│                       :data                                │
│   Room DB, Retrofit, Repositories, Mappers                 │
│   Depends on: core:common, domain                          │
├────────────────────────────────────────────────────────────┤
│                      :domain                               │
│   Use Cases, Models, Repository interfaces                 │
│   Depends on: core:common (pure Kotlin JVM)                │
├────────────────────────────────────────────────────────────┤
│                   :core:common                             │
│   Result, DispatcherProvider, EventBus, UiText             │
│   No Android dependencies (pure Kotlin JVM)                │
├────────────────────────────────────────────────────────────┤
│                    :benchmark                              │
│   Macrobenchmarks, Baseline Profile generation             │
│   Instruments :app (android-test module)                   │
└────────────────────────────────────────────────────────────┘
```

**Dependency rule:** Inner layers never depend on outer layers. The `:domain` and `:core:common` modules are pure Kotlin JVM with zero Android dependencies.

## Modules

### `:core:common`

Shared foundation used by every other module. Pure Kotlin JVM — no Android framework classes.

| File | Purpose |
|------|---------|
| `Result.kt` | Sealed class (`Success`, `Error`, `Loading`) with `map()`, `getOrNull()`, `getOrThrow()` |
| `DispatcherProvider.kt` | Coroutine dispatcher abstraction for testability |
| `DefaultDispatcherProvider.kt` | Production implementation wrapping `Dispatchers.Main/IO/Default/Unconfined` |
| `EventBus.kt` | Application-wide event system using `MutableSharedFlow` with 64-element buffer |
| `UiText.kt` | Sealed class for type-safe string resources (`DynamicString` / `StringResource`) |

### `:domain`

Business logic layer containing models, repository interfaces, use cases, and analytics contracts. Pure Kotlin JVM.

**Models:**
- `Note` — Core entity with title, content, timestamp, color, category, favorite/pin/lock/delete state, reminder time
- `NoteCategory` — Enum: PERSONAL, WORK, IDEAS, TODO, FINANCE, HEALTH, OTHER (each with display name and hex color)
- `NoteFilter` — Sealed class: All, Favorites, Trash, ByCategory
- `NoteOrder` / `OrderType` — Sorting configuration (Title/Date, Ascending/Descending)
- `ChecklistItem` — Sub-item with text, checked state, and position
- `NoteImage` — Image attachment with path and position
- `NetworkException` — Sealed exception hierarchy for typed error handling (Unauthorized, Forbidden, NotFound, Timeout, Server, NoInternet, Unknown)
- `ThemeMode` — Enum: SYSTEM, LIGHT, DARK

**Repository interfaces** define contracts that the data layer implements:
- `NoteRepository` — Local CRUD for notes, images, and checklist items (returns `Flow`s)
- `NoteRemoteRepository` — Remote API operations returning `Result<T>`
- `SettingsRepository` — Theme mode persistence
- `ReminderRepository` — Alarm scheduling and cancellation

**Use cases** each encapsulate a single business operation:
- `GetNotesUseCase` — Retrieves notes with filtering (All/Favorites/ByCategory/Trash) and sorting (Title/Date, Asc/Desc). Pinned notes always surface first.
- `AddNoteUseCase` — Validates title/content are not blank before inserting
- `ToggleFavoriteUseCase`, `TogglePinUseCase`, `ToggleLockUseCase` — Single-responsibility toggles
- `MoveToTrashUseCase`, `RestoreFromTrashUseCase`, `PermanentDeleteUseCase` — Trash lifecycle
- `SetReminderUseCase`, `CancelReminderUseCase` — Reminder scheduling
- Image and checklist use cases for attachment management
- `NoteUseCases` — Aggregate data class injected into ViewModels

**Analytics:**
- `AnalyticsTracker` — Interface with `trackEvent()`, `trackScreen()`, `setUserProperty()`, `setUserId()`
- `AnalyticsEvents` — Centralized event/parameter constants

### `:data`

Implements all repository interfaces with concrete data sources.

**Local database (Room):**
- `NoteDatabase` — Room database (version 3) with migrations
- `NoteEntity`, `NoteImageEntity`, `ChecklistItemEntity` — Room entities with foreign key relationships (CASCADE delete)
- `NoteDao`, `NoteImageDao`, `ChecklistItemDao` — Data access objects
- `NoteMapper`, `NoteImageMapper`, `ChecklistItemMapper` — Entity-to-domain extension functions

**Remote API (Retrofit):**
- `ApiResponse<T>` — Generic envelope: `{ success: Boolean, data: T?, error: ApiError? }`
- `BaseRepository` — Abstract class providing `safeApiCall()` that maps every failure into `NetworkException` subtypes and returns `Result<T>`
- `NoteApiService` — Retrofit interface; every endpoint returns `Response<ApiResponse<T>>`
- `NoteDto` — Moshi-annotated network DTO with snake_case JSON fields
- `NoteDtoMapper` — DTO-to-domain conversion functions
- `NoteRemoteRepositoryImpl` — Extends `BaseRepository`, implements `NoteRemoteRepository`

**Error handling flow:**
```
Retrofit call → BaseRepository.safeApiCall() catches:
  SocketTimeoutException    → NetworkException.TimeoutException
  UnknownHostException      → NetworkException.NoInternetException
  ConnectException          → NetworkException.NoInternetException
  JsonDataException         → NetworkException.UnknownException
  HTTP 401                  → NetworkException.UnauthorizedException
  HTTP 403                  → NetworkException.ForbiddenException
  HTTP 404                  → NetworkException.NotFoundException
  HTTP 5xx                  → NetworkException.ServerException
  ApiResponse.success=false → maps error.code → NetworkException
  Any other Exception       → NetworkException.UnknownException
→ Returns Result<T>
→ ViewModel → ErrorMapper.mapToMessage() → user-friendly string
```

**Other data sources:**
- `ThemePreferences` — Jetpack DataStore for theme persistence
- `ReminderScheduler` — WorkManager-based alarm scheduling
- `ReminderWorker` — CoroutineWorker that fires notification
- `NotificationHelper` — Channel creation and notification display
- `NetworkSimulator` — Configurable delay and error injection for offline development
- `FirebaseAnalyticsTracker` — Firebase Analytics implementation
- `CompositeAnalyticsTracker` — Composite pattern allowing multiple analytics providers simultaneously

### `:presentation`

Compose UI layer following MVI (Model-View-Intent) pattern.

**Base architecture:**
- `BaseViewModel<STATE, EVENT, EFFECT>` — Abstract ViewModel providing `updateState()`, `emitEffect()`, `launch()` with structured concurrency

**Features (organized by package):**

| Feature | Screen | ViewModel | State | Events |
|---------|--------|-----------|-------|--------|
| Note List | `NoteListScreen` | `NoteListViewModel` | `NoteListState` | Order, Delete, Search, Filter, ToggleFavorite, TogglePin, Restore |
| Add/Edit Note | `AddEditNoteScreen` | `AddEditNoteViewModel` | `AddEditNoteState` | EnteredTitle, EnteredContent, ChangeColor, ChangeCategory, Save, ToggleLock, formatting, images, checklist, reminders |
| Trash | `TrashScreen` | `TrashViewModel` | `TrashState` | RestoreNote, PermanentDelete, EmptyTrash |
| Settings | `SettingsScreen` | `SettingsViewModel` | `SettingsState` | ChangeTheme |

**Reusable components:** NoteCard (swipeable), SearchBar, FilterSection, OrderSection, CategoryPicker, FormattingToolbar, ImageAttachmentSection, ChecklistSection, DateTimePickerDialog, BiometricHelper

**Navigation:** `NavGraph` with Compose Navigation and analytics screen tracking via `Screen` sealed class routes.

**Theme:** Material3 with dynamic color support, light/dark schemes, and custom typography.

**Error mapping:** `ErrorMapper` translates domain exceptions into user-friendly strings/string resources.

### `:app`

Application entry point and dependency injection wiring.

- `NotesApp` — `@HiltAndroidApp` Application that creates the notification channel on startup
- `MainActivity` — `@AndroidEntryPoint` Activity with edge-to-edge display, theme mode observation, and NavGraph composition
- `AppModule` — Provides Room database, repositories, preferences, notification helpers, dispatchers
- `NetworkModule` — Provides Moshi, OkHttpClient (30s timeouts, logging interceptor), Retrofit, NoteApiService, NoteRemoteRepository
- `AnalyticsModule` — Provides FirebaseAnalytics, CompositeAnalyticsTracker (Strategy + Composite pattern for easy provider swapping)

### `:benchmark`

Macrobenchmark tests using AndroidX Benchmark library to measure real-world performance on physical devices or emulators.

**How it works:** The benchmark module is configured as an `android-test` module that instruments the `:app` target. It uses UI Automator to interact with the app from a separate process, measuring frame timing and startup latency without interfering with the app's runtime.

| File | What it measures | How it works |
|------|-----------------|--------------|
| `StartupBenchmark` | App startup latency in Cold, Warm, and Hot modes | **Cold**: process killed before each iteration (first launch). **Warm**: activity destroyed but process alive. **Hot**: activity paused/resumed. Uses `StartupTimingMetric` to capture time-to-initial-display. |
| `ScrollBenchmark` | Frame timing during LazyColumn scrolling | Targets the `note_list` testTag, performs fling down/up gestures, captures `FrameTimingMetric` to detect jank (dropped frames). |
| `NavigationBenchmark` | Frame timing during screen transitions | Measures NoteList→AddEditNote→back and NoteList→Trash→back navigation flows. Captures frame timing for animated transitions. |
| `BaselineProfileGenerator` | Generates Baseline Profiles for AOT compilation | Walks through all critical user journeys (startup, scroll, add note, filter, sort, trash) so the ART compiler can pre-compile hot code paths. The generated profile goes to `app/src/main/baseline-prof.txt`. |

**Running benchmarks:**
```bash
# Run all benchmarks
./gradlew :benchmark:connectedBenchmarkAndroidTest

# Generate Baseline Profile only
./gradlew :benchmark:pixel6Api33BenchmarkAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=BaselineProfile
```

**Baseline Profiles** improve startup by 20-40% by pre-compiling critical code paths with AOT compilation instead of relying on JIT at runtime. The `profileinstaller` library in the `:app` module ensures profiles are installed on first app launch.

## Compose Recomposition Stability

This project uses a two-pronged approach to ensure optimal Compose recomposition behavior:

### 1. `@Immutable` annotation on state classes

All UI state data classes are annotated with `@Immutable`, telling the Compose compiler that instances are deeply immutable after construction:

```kotlin
@Immutable
data class NoteListState(
    val notes: List<Note> = emptyList(),
    val noteOrder: NoteOrder = NoteOrder.Date(OrderType.Descending),
    val activeFilter: NoteFilter = NoteFilter.All,
    // ...
)
```

**What `@Immutable` does:** It is a contract to the Compose compiler that all public properties will never change after construction. When Compose sees an `@Immutable` parameter, it performs **reference equality** checks (`===`) instead of deep structural comparisons. If the reference hasn't changed, the composable is **skipped** entirely — no recomposition occurs.

**Where it's applied:**
- `NoteListState`, `AddEditNoteState`, `NoteTextFieldState`, `FormattingState`, `TrashState`, `SettingsState`

**`@Immutable` vs `@Stable`:**
- `@Immutable` = all properties are truly immutable (val only, no mutable internal state). Strongest guarantee — Compose can always skip recomposition if reference is the same.
- `@Stable` = values *can* change, but Compose will be notified through Snapshot state when they do. Weaker guarantee — suitable for classes with `MutableState` properties.

For data classes holding UI state (emitted as new instances via `StateFlow`), `@Immutable` is the correct choice.

### 2. Stability configuration file for cross-module types

The Compose compiler cannot infer stability for types from non-Compose modules (like the pure Kotlin JVM `:domain` module). The file `presentation/stability-config.txt` explicitly declares these types as stable:

```
// Domain models
com.notes.domain.model.Note
com.notes.domain.model.NoteCategory
com.notes.domain.model.NoteFilter
com.notes.domain.model.NoteOrder
// ... all domain types and sealed subclasses

// Collections
kotlin.collections.List
kotlin.collections.Set
kotlin.collections.Map
```

This is configured in `presentation/build.gradle.kts`:

```kotlin
composeCompiler {
    stabilityConfigurationFiles.add(
        project.layout.projectDirectory.file("stability-config.txt"),
    )
}
```

**Why this matters:** Without this configuration, every composable receiving a `Note` or `NoteFilter` parameter would recompose on every frame, because the Compose compiler treats unknown-stability types as **unstable** and never skips them. With the config file, the compiler knows these types are safe to skip, dramatically reducing unnecessary recompositions.

**How to verify:** Use Android Studio Layout Inspector → enable "Show Recomposition Counts" to see recomposition count vs skip count columns. High skip counts indicate stability is working correctly.

## Tech Stack

| Category | Library | Version |
|----------|---------|---------|
| Language | Kotlin | 2.1.0 |
| UI | Jetpack Compose (BOM) | 2025.01.01 |
| Design | Material3 | via Compose BOM |
| DI | Hilt | 2.54 |
| Database | Room | 2.7.0-alpha12 |
| Networking | Retrofit | 2.11.0 |
| HTTP Client | OkHttp | 4.12.0 |
| JSON | Moshi | 1.15.1 |
| Navigation | Navigation Compose | 2.8.5 |
| Async | Coroutines | 1.10.1 |
| Preferences | DataStore | 1.1.2 |
| Background | WorkManager | 2.10.0 |
| Analytics | Firebase Analytics | 33.7.0 (BOM) |
| Images | Coil | 2.7.0 |
| Biometric | AndroidX Biometric | 1.2.0-alpha05 |
| Benchmark | Macrobenchmark | 1.4.1 |
| Leak Detection | LeakCanary | 2.14 (debug only) |
| Code Formatting | Spotless + ktlint | 7.0.2 / 1.5.0 |
| Code Generation | KSP | 2.1.0-1.0.29 |
| Testing | JUnit, MockK, Turbine, Truth | 4.13.2, 1.13.13, 1.2.0, 1.4.4 |

## Code Quality

**Spotless** with **ktlint** enforces consistent formatting across all Kotlin and Gradle files:

```bash
# Check formatting
./gradlew spotlessCheck

# Auto-fix formatting
./gradlew spotlessApply
```

The `.editorconfig` includes a rule to allow non-standard function names for `@Composable` functions:
```
[*.{kt,kts}]
ktlint_function_naming_ignore_when_annotated_with = Composable
```

**LeakCanary** is included as a `debugImplementation` dependency for automatic memory leak detection during development.

**ProGuard/R8** rules are configured for release builds covering Room, Retrofit, OkHttp, and Moshi.

## Building and Running

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run unit tests
./gradlew test

# Run all tests including Android instrumented tests
./gradlew connectedAndroidTest

# Format code
./gradlew spotlessApply

# Run benchmarks (requires connected device)
./gradlew :benchmark:connectedBenchmarkAndroidTest
```

## Project Configuration

- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 35
- **Compile SDK:** 35
- **JVM Target:** 17
- **Kotlin:** 2.1.0 (includes automatic Compose lambda memoization)
- **Build System:** Gradle with version catalog (`gradle/libs.versions.toml`)
