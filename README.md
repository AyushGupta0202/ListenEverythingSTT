# ListenEverythingSTT

The most formidable and impressive Speech-to-Text app for Android, built with Kotlin and modern best practices.

## Features
- Real-time speech recognition
- Clean, modern UI with Jetpack Compose
- Modular, scalable architecture
- Easy export and sharing of transcriptions
- Customizable settings
- Offline and online recognition support (future)

## Architecture
- Clean Architecture with strict separation of concerns
- **MVI (Model-View-Intent) pattern used throughout all screens**
- Interface-driven abstraction (no base classes)
- Layers: UI, Domain, Data
- Dependency injection via constructor injection

### MVI Pattern in This Project
- **Model (ViewState):** Immutable data class representing the UI state for each screen (e.g., `MainViewState`, `HistoryViewState`, `SettingsViewState`).
- **View (Composable):** Consumes the state and renders the UI. Sends user actions as Intents to the ViewModel.
- **Intent:** Sealed class representing all user actions/events for a screen (e.g., `MainViewIntent`, `HistoryViewIntent`, `SettingsViewIntent`).
- **ViewModel:** Exposes a `StateFlow<ViewState>`, processes Intents via a `processIntent` function, and updates state accordingly. All business logic and state transitions are handled here.

**Benefits:**
- Unidirectional data flow for predictable state management
- Clear separation of UI, state, and business logic
- Easy to test and maintain

**See the `ui/main/`, `ui/history/`, and `ui/settings/` packages for examples of MVI contracts, ViewModels, and Composables.**

See `ARCHITECTURE.md` for details.

## Getting Started
1. Clone the repository
2. Open in Android Studio
3. Build and run on a device or emulator (minSdk 30, targetSdk 35)

## Permissions
- RECORD_AUDIO: For capturing audio input
- INTERNET: For online speech recognition

## Contributing
Contributions are welcome! Please see `TASKS.md` for current progress and open tasks.

## License
MIT 