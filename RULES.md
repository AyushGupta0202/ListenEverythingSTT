# Project Rules: ListenEverythingSTT

This file documents the key rules, conventions, and guidelines for developing and maintaining the ListenEverythingSTT Android app.

## 1. Project Structure
- Follow standard Android project structure: `app/src/main/java`, `app/src/main/res`, etc.
- Use feature-based package organization: `ui/`, `viewmodel/`, `repository/`, `domain/`, `model/`.
- Place all business logic interfaces in the `domain` package.
- Place all Compose UI code in the `ui` package, organized by screen/feature. Each screen's UI package should contain its own ViewModel and related classes.
- Place all repository implementations in the `repository` package.

## 2. Architecture
- Use MVVM (Model-View-ViewModel) architecture.
- All UI state is managed via ViewModels and exposed as `StateFlow`.
- Use dependency injection for ViewModels that require repositories or other dependencies (see custom factory usage in `MainActivity.kt`).
- Keep UI composables stateless where possible; state is provided via ViewModel.

## 3. Dependencies
- Use Jetpack Compose for all UI.
- Required dependencies (see `build.gradle.kts` and `libs.versions.toml`):
  - `androidx.compose.ui:ui`
  - `androidx.compose.material3:material3`
  - `androidx.compose.material:material-icons-extended`
  - `androidx.navigation:navigation-compose`
  - `androidx.compose.foundation:foundation`
  - `androidx.lifecycle:lifecycle-runtime-ktx`
  - `androidx.activity:activity-compose`
- Use the Compose BOM for version alignment.
- Add new dependencies to `libs.versions.toml` and reference them in `build.gradle.kts`.

## 4. Coding Conventions
- Use Kotlin idioms and Jetpack Compose best practices.
- Use `by remember { mutableStateOf(...) }` for local Compose state, with `import androidx.compose.runtime.getValue` and `setValue`.
- Use `collectAsState()` to observe `StateFlow` in Compose.
- Use `LaunchedEffect` for side effects in Compose.
- Use `@Composable` annotation for all composable functions.
- Use Material3 components and theming.
- Use `SnackbarHost` and `rememberSnackbarHostState` for user feedback.
- Use `Modifier` for all layout and UI adjustments.
- Use `NavHost` and `composable` for navigation.
- Use `Icons.Default.*` for standard Material icons.

## 5. Testing
- Place unit tests in `app/src/test/java`.
- Place instrumentation tests in `app/src/androidTest/java`.
- Test ViewModels, repositories, and key UI composables.

## 6. Documentation
- Document all public classes, interfaces, and composables with KDoc.
- Update `README.md` and `ARCHITECTURE.md` as the project evolves.
- Track micro-tasks and progress in `TASKS.md`.

## 7. Version Control
- Use Git for version control.
- Commit messages should be clear and reference the feature, bug, or task.
- Do not commit generated files or local build artifacts.

## 8. Contribution
- Follow these rules for all new code.
- Review and update this file as the project evolves.

## 9. ViewModel
- Remove the `viewmodel` package. All ViewModel classes should reside in their respective screen's UI package. 