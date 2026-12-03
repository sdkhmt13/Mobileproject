# Book Tracker

Book Tracker is an Android app for keeping track of your reading. You keep books on a personal shelf, mark each one as **Want to read**, **Reading** or **Done**, find new books in the Open Library catalog, and back up your shelf to a file.

Built with Kotlin and Jetpack Compose for the CSS 216 Mobile Application Development course at SDU (Weeks 12–14).

## Main features

- **Shelf** with filters All / Want / Reading / Done, saved in a Room database
- **Search** in the Open Library API with loading, empty and error states and a Retry button
- **Book covers** loaded from the internet with Coil
- **Book details**: cover, year, change status, delete with confirmation
- **Add a book manually** with form validation
- **Statistics**: how many books are in each status
- **Settings**: light / dark / system theme saved with DataStore
- **Backup**: export the shelf to a JSON file and import it back (advanced feature: File Storage)
- Everything is kept after the app is closed and reopened

## Screenshots

| Shelf (dark) | Search | No results | Error + Retry |
|---|---|---|---|
| ![Shelf](docs/screenshots/Screenshot_20261203_133722.png) | ![Search](docs/screenshots/Screenshot_20261203_133832.png) | ![No results](docs/screenshots/Screenshot_20261203_133851.png) | ![Error](docs/screenshots/Screenshot_20261203_133909.png) |

| Book details | Add book | Add book validation | Statistics |
|---|---|---|---|
| ![Details](docs/screenshots/Screenshot_20261203_133930.png) | ![Add book](docs/screenshots/Screenshot_20261203_133958.png) | ![Validation](docs/screenshots/Screenshot_20261203_134006.png) | ![Statistics](docs/screenshots/Screenshot_20261203_134024.png) |

| Settings and Backup (dark) | Empty shelf (dark) | Empty shelf (light) |
|---|---|---|
| ![Settings](docs/screenshots/Screenshot_20261203_134039.png) | ![Empty dark](docs/screenshots/Screenshot_20261203_134102.png) | ![Empty light](docs/screenshots/Screenshot_20261203_134114.png) |

## Technologies

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, ViewModel, StateFlow, sealed UI states |
| Navigation | Navigation Compose (routes in a `Screen` sealed class, `bookId` argument) |
| Networking | Retrofit, Gson, OkHttp (Open Library API) |
| Images | Coil |
| Local database | Room (Entity, DAO, Database) |
| Preferences | DataStore Preferences |
| Background work | Kotlin Coroutines, Flow, `Dispatchers.IO` |
| File storage | Storage Access Framework (`CreateDocument`, `OpenDocument`), Gson |
| Testing | JUnit unit tests, instrumented Room tests, manual checklist (`docs/TESTING.md`) |

## Architecture

- **View** (`ui/`): composables only show state and send user actions
- **ViewModel** (`viewmodel/`): UI state as `StateFlow`, logic, coroutines in `viewModelScope`
- **Model** (`data/`): repositories behind interfaces, so ViewModels don't know where data comes from
- `AppContainer` creates every repository once; `BookTrackerApplication` holds it

## Where each requirement is

| Requirement | Code |
|---|---|
| UI with Compose | `ui/screens/`, reusable `ui/components/` (`BookCard`, `BookCover`, `StatusChips`) |
| MVVM and state | `viewmodel/`, `ui/state/` |
| Navigation | `ui/navigation/Screen.kt`, `AppNavHost.kt` |
| API (Retrofit) | `data/remote/` |
| Room | `data/local/` |
| DataStore | `data/settings/SettingsRepository.kt` |
| Advanced feature: File Storage | `data/backup/`, `BackupViewModel`, Backup section in `SettingsScreen` |

## How to run

1. Open the project in Android Studio
2. Wait for Gradle sync
3. Run on an emulator or a phone with internet access (needed for search and covers)

## Tests

- Unit tests: `InMemoryBookRepositoryTest`, `SearchViewModelTest`, `ShelfBackupSerializerTest`, `BackupViewModelTest`
- Instrumented test (emulator): `BookDaoTest` for Room CRUD
- Manual test checklist: [`docs/TESTING.md`](docs/TESTING.md)

## Team and contributions

**Azat Seidakhmet** — data layer
- Week 12: `Book` model, repository, ViewModels for shelf, search and details
- Week 13: Room database (`BookEntity`, `BookDao`, `AppDatabase`, `RoomBookRepository`), `AppContainer`, `BookTrackerApplication`, DAO tests
- Week 14: backup file format and JSON serializer, reading and writing files on `Dispatchers.IO`, bulk insert in `BookDao`, backup tests

**Serikbol Askar** — screens and networking
- Week 12: Shelf and Search screens
- Week 13: Retrofit and Open Library API (`data/remote/`), search states Loading / Success / Empty / Error with Retry, `SearchViewModel` tests
- Week 14: backup UI (`BackupViewModel`, `BackupUiState`, Export / Import buttons with file pickers, Snackbar), MVVM check, search state on rotation, `BackupViewModel` tests

**Altynay Ibrayeva** — navigation, UI and integration
- Week 12: Navigation Compose (`Screen`, `AppNavHost`), Book Detail screen, reusable `BookCard` and `StatusChips`, theme
- Week 13: DataStore theme (`SettingsRepository`, Settings screen, theme in `MainActivity`), Coil covers (`BookCover`), Statistics and Add Book screens, delete confirmation
- Week 14: manual testing (`docs/TESTING.md`), bug fixes (double Back, double tap, "Book not found" flash), empty shelf state, app name and icon, README and screenshots
Commit history: GitHub → Insights → Contributors.