# Coding guidelines

Rules for this codebase, for humans and agents alike. Durable project facts and commands live in `CLAUDE.md`.

## Formatting

- `.editorconfig` is the single source of truth for style. Kotlin: 4-space indent, max line length 120.
- Do not reformat unrelated code in a change.

## Kotlin

- Prefer immutability; `data class` for value types; expression bodies when they stay readable.
- Prefer `sealed interface` over `sealed class`; nest implementations inside the interface; use `data object` for singletons inside it.
- Exhaustive `when` over enums and sealed types: no `else` fallback, so refactors break at compile time.
- Update `Flow` state with `flow.update { it.copy(...) }`.
- Named arguments whenever a boolean or nullable positional could be misread.
- Multi-line parameter lists with a trailing comma once they no longer fit on one line.
- No wildcard imports.
- Nullability: never `!!`; handle the `null` case or make the type non-null upstream.
- `suspend` functions over callbacks. Rethrow `CancellationException`; never catch `Error`.

## Comments

- Code states *what*; a comment exists only to state *why*.
- No comment excusing a poor implementation or documenting a workaround: fix the implementation.
- Comments are legitimate for behavior outside our control (platform quirks, external contracts) and for non-obvious intent.
- KDoc only on public APIs where the signature does not tell the story.

## ViewModels

- Do not bootstrap state in `init {}`. Start with an `Idle` or `Loading` default and expose a `loadXxx()` function that the UI (or a test) calls.
- Model screen state as one sealed `UiState` interface (`Idle | Loading | Ready(...)`, plus error or empty states as needed). State must describe the whole screen at any moment.
- Public APIs use action verbs (`loadXxx`, `refresh`, `submit`), not `onXxx`. `onXxx` names are for callbacks.
- Public functions launch coroutines in `viewModelScope`. Internal and private helpers do not start coroutines.
- Persistent state goes in `StateFlow`. One-shot events (snackbar, navigation) go in `SharedFlow`, never in state.

## Data and errors

- Repositories expose `suspend` functions or `Flow`s; they never touch UI types.
- Failures become a typed error the ViewModel turns into `UiState.Error` with a retry action. Do not swallow exceptions silently.
- Network calls run off the main thread and have timeouts. Never catch `Throwable` or `Error`; rethrow `CancellationException`.
- Empty results are a distinct state (`Empty`), not an empty `Ready`.

## Compose UI

- Each screen has two composables: a stateful entry point (ViewModel obtained with `viewModel()`, `collectAsStateWithLifecycle()`) and a stateless one taking `(uiState, callbacks…)`. Previews and UI tests use the stateless one.
- Previews: one per meaningful `UiState` variant, in light and dark, through a `PreviewParameterProvider`.
- Extract sub-composables into a `component` package when a screen gets large enough that its tests or previews become hard.
- All user-facing text goes through string resources.
- Use Material 3 components and `MaterialTheme` roles rather than literal colors, shapes, and sizes where a token fits.
- Snackbar, not Toast, for in-app feedback.
- Every screen stays usable in landscape and with the largest font: what does not fit scrolls.
- Navigation is an event: never call a navigation callback while composing.

## Tests

- Tests use hand-written fakes; no mocking library.
- Names are backtick sentences in Given/When/Then form, with `// Given`, `// When`, `// Then` comments.
