# Speech to Text App: Architecture

## Design Principles
- Clean Architecture
- SOLID Principles
- Interface-driven abstraction (no base classes)
- Separation of Concerns
- Testability
- Scalability

## Layers
- **UI Layer**: Activities, Composables, ViewModels
  - Presents data to the user and handles user interactions
  - Communicates with ViewModels only
- **Domain Layer**: Use Cases, Interfaces
  - Contains business logic and core abstractions
  - Defines interfaces for audio recording, speech recognition, and transcription storage
- **Data Layer**: Repositories, Data Sources
  - Implements domain interfaces
  - Handles data persistence, network, and platform APIs

## Key Interfaces (Domain Layer)
- `AudioRecorder`
  - Starts, stops, and manages audio recording
  - Emits audio data as a stream or buffer
- `SpeechRecognizer`
  - Accepts audio input and produces transcribed text
  - Supports callbacks or flows for real-time results and errors
- `TranscriptionRepository`
  - Stores, retrieves, and manages transcription data
  - Abstracts local and remote storage

## Relationships
- UI interacts with ViewModel
- ViewModel depends on domain interfaces (injected)
- Data layer implements domain interfaces
- No base classes: all abstractions via interfaces for maximum flexibility and testability

## Dependency Injection
- Use constructor injection for all dependencies
- No service locators or static singletons

## File Structure
- `ui/` - UI components and screens. Subpackages will be created for all screens (e.g., `ui/main/`, `ui/history/`, `ui/settings/`).
- `viewmodel/` - ViewModels
- `repository/` - Data handling
- `model/` - Data models
- `domain/` - Use cases and interfaces

## UI/UX Decisions
- **Navigation:** Single-activity Compose Navigation with a bottom navigation bar for Main, History, and Settings screens.
- **Screen Structure:**
  - `MainScreen`: Record/Stop button, live transcription display, animated button color.
  - `HistoryScreen`: List of transcriptions, delete option.
  - `SettingsScreen`: Basic settings (e.g., dark mode toggle).
- **Theming:** Material 3 theming with light/dark support and animated color transitions.
- **Animations:** Button color animates on record/stop. Transitions are handled by Compose Navigation.
- **Responsiveness:** Layouts use Compose's flexible Box/Column/Row and padding for adaptive UI.
- **Extensibility:** Each screen is a separate composable for easy extension and testing.

## State Management Approach
- **ViewModels:**
  - `MainViewModel`: Manages recording state, speech recognition, and live transcription for the main screen.
  - `HistoryViewModel`: Manages the list of transcriptions and deletion for the history screen.
  - `SettingsViewModel`: Manages app settings state (e.g., dark mode toggle).
- **State Exposure:** All ViewModels expose state using `StateFlow` for reactive UI updates.
- **Lifecycle:** ViewModels use `viewModelScope` for coroutine management and are lifecycle-aware.
- **Integration:** Each screen observes its ViewModel's state and triggers actions via ViewModel methods.
- **Repository Injection:** ViewModels receive repositories via constructor injection (manual factory for now). The current implementation uses an in-memory repository for transcriptions, which can be replaced with persistent storage in the future.

## Error Handling and User Feedback
- **Error State:** Each ViewModel exposes an error StateFlow<String?> for user-facing errors. Errors are set on failure and cleared on user dismissal.
- **Feedback State:** ViewModels (e.g., HistoryViewModel) expose a feedback StateFlow<String?> for success messages (e.g., deletion).
- **UI Display:** Errors and feedback are shown to the user via Snackbars in the UI. Dismissal handlers clear the state in the ViewModel.
- **Coverage:** All major user-facing error scenarios (recording, recognition, repository) are handled and surfaced to the user.

## Export/Share Transcription Feature
- **Options:** Users can share transcriptions as plain text via the system share sheet (e.g., to messaging, email, notes apps).
- **UI Integration:** Each transcription in HistoryScreen has a share icon button. Tapping it triggers the share intent.
- **Implementation:** MainActivity handles the share intent and provides user feedback via Snackbar.
- **Extensibility:** The feature can be extended to support file export in the future.

## Testing Approach and Coverage
- **Unit Tests:**
  - ViewModels: MainViewModel, HistoryViewModel, SettingsViewModel (state, actions, error handling)
  - Repository: TranscriptionRepositoryImpl (save, get, delete)
- **UI Tests:**
  - Composables: MainScreen, HistoryScreen, SettingsScreen (to be added)
- **Instrumentation Tests:**
  - End-to-end flow (record, transcribe, save, share) (to be added)
- **Tools:** JUnit, Mockito, Turbine, kotlinx.coroutines.test
- **Coverage:** Core business logic and state management are covered by unit tests. UI and instrumentation tests can be expanded as needed.

## Performance and Battery Optimizations
- **Resource Management:** AudioRecord and SpeechRecognizer resources are released promptly in finally/awaitClose blocks to avoid leaks and battery drain.
- **Efficient State Management:** State is managed with StateFlow and only the necessary state is passed to each composable, minimizing recompositions.
- **Compose UI:** Stateless composables and localized state reduce unnecessary recompositions.
- **Audio Buffering:** AudioRecord uses the minimum buffer size for the configured sample rate, optimizing memory and CPU usage.
- **Coroutines:** All long-running operations (recording, recognition) are run in coroutines on Dispatchers.IO or viewModelScope for efficiency.

## UI Polish and Animation Approach
- **Record Button:** Animated scale and ripple effect on press for tactile feedback.
- **List Items:** AnimatedVisibility with fade/slide for item removal in history list.
- **Action Icons:** Ripple feedback on share/delete actions for better interactivity.
- **Settings:** Improved spacing, section headers, and outlined buttons for dropdowns.
- **Accessibility:** Refined color usage and contrast for better accessibility.
- **Consistency:** Spacing and alignment reviewed across all screens for a polished look.

## MVI (Model-View-Intent) Architecture

The app uses the MVI pattern for all screens (Main, History, Settings):

- **ViewState:** Immutable data class representing the UI state for a screen (e.g., `MainViewState`, `HistoryViewState`, `SettingsViewState`).
- **ViewIntent:** Sealed class representing all user actions/events for a screen (e.g., `MainViewIntent`, `HistoryViewIntent`, `SettingsViewIntent`).
- **ViewModel:** Exposes a `StateFlow<ViewState>`, processes Intents via a `processIntent` function, and updates state accordingly. All business logic and state transitions are handled here.
- **Composable (View):** Consumes the state and renders the UI. Sends user actions as Intents to the ViewModel.

### Benefits
- Unidirectional data flow for predictable state management
- Clear separation of UI, state, and business logic
- Easy to test and maintain

### File Structure Example
- `ui/main/MainContract.kt` — defines `MainViewState` and `MainViewIntent`
- `ui/main/MainViewModel.kt` — implements MVI ViewModel for Main screen
- `ui/main/MainScreen.kt` — Composable that renders state and sends intents

The same pattern is used for History and Settings screens. 