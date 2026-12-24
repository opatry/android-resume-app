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
- No wildcard imports; import each symbol by name, including `LucideIcons` members.
- Nullability: never `!!`; handle the `null` case or make the type non-null upstream.
- `suspend` functions over callbacks. Rethrow `CancellationException`; never catch `Error`.

## Comments

- Code states *what*; a comment exists only to state *why*.
- No comment excusing a poor implementation or documenting a workaround: fix the implementation.
- Comments are legitimate for behavior outside our control (platform quirks, external contracts such as the JSON Resume payload) and for non-obvious intent in custom code.
- KDoc only on public APIs where the signature does not tell the story.

## Package layout

- `net.opatry.resume` root: `data/`, `di/`, `model/`, `presentation/`, `ui/`, plus the theme and components.
- `data/`: repositories, network mappers, DTO-to-model mapping. Only place that imports wire DTOs.
- `model/`: display and domain types the UI consumes.
- `presentation/<screen>/`: the ViewModel and its `UiState`. Non-Compose, so it is unit-testable.
- `ui/<screen>/`: `@Composable` screens only. A `presentation/` file must not import from `ui/`.
- `ui/component/`: what several screens share. What a single screen uses stays in its package.
- Rule that applies once it exists: one domain rule has one home (a `model/` property or function); consumers call it rather than re-deriving it.

## ViewModels

- Do not bootstrap state in `init {}`. Start with an `Idle` or `Loading` default and expose a `loadXxx()` function that the UI (or a test) calls.
- Model screen state as one sealed `UiState` interface (`Idle | Loading | Ready(...)`, plus `Empty` and `Error` where the screen can reach them). State must describe the whole screen at any moment.
- Public APIs use action verbs (`loadXxx`, `refresh`, `submit`), not `onXxx`. `onXxx` names are for callbacks.
- Public functions launch coroutines in `viewModelScope`. Internal and private helpers do not start coroutines.
- Persistent state goes in `StateFlow`. One-shot events (snackbar, navigation) go in `SharedFlow`, never in state.
- Derived flags (refreshing, can-submit) are computed here, not in composables.

## Data and errors

- Repositories expose `suspend` functions or `Flow`s; they never touch UI types.
- DTOs are wire-only: every property carries an explicit `@SerialName`, and only `data/` maps them.
- Failures become a typed error the ViewModel turns into `UiState.Error` with a retry action.
- No failure may be silent. A swallowed exception surfaces as typed state carrying its cause, and the catch site logs it. Catch `Exception`, rethrow `CancellationException`, let `Error` crash.
- A failed refresh keeps the data already shown and marks it stale; it does not blank the screen.
- Non-trivial mapping or sorting in a `Flow` runs on an explicit dispatcher (`flowOn`), not whatever dispatcher collects it.
- Network calls run off the main thread and have timeouts.
- Empty results are a distinct state (`Empty`), not an empty `Ready`.

## Compose UI

- Each screen has two composables: a stateful entry point (ViewModel obtained with `viewModel()` or `koinViewModel()`, `collectAsStateWithLifecycle()`) and a stateless one taking `(uiState, callbacks…)`. Previews and UI tests use the stateless one.
- Previews: one per meaningful `UiState` variant, in light only (the app is light only), through a `PreviewParameterProvider`.
- Extract sub-composables into a `component` package when a screen gets large enough that its tests or previews become hard.
- All user-facing text goes through string resources.
- Icons: Lucide only (`LucideIcons`). No `androidx.compose.material.icons` imports. In a button, use `ButtonIcon`, never a plain `Icon`: it draws the icon heavier, to match the label.
- Use Material 3 components and `MaterialTheme` roles rather than literal colors, shapes, and sizes where a token fits.
- Snackbar, not Toast, for in-app feedback.
- Every screen stays usable in landscape and with the largest font: what does not fit scrolls.
- Navigation is an event: never call a navigation callback while composing.
- A destination states its sheet role (section, detail, modal or dialog, see "Paper sheets" in `CLAUDE.md`), never a custom transition.

## Tests

- Our own classes are never mocked: tests use hand-written fakes and seams (lambdas such as `now = { }`).
- MockK is allowed only at the edges of the system, for what we do not own (Android framework, network, database), in the test of the thin class that wraps it. A mock only repeats what we believe about the platform: check the real behavior on a device too.
- Behavior-first: test what the app does through the seam it uses (ViewModel, repository, mapper). One behavior, one test; nominal and error cases are separate behaviors.
- Names are backtick sentences in Given/When/Then form: ``given A, when B, then C should D``. Use `// Given`, `// When`, `// Then` comments in the body. Name for the behavior, not the technique: ``given the network fails, when the feed opens, then it still shows the cached articles`` rather than ``testViewModelFetchError``.
- Assertions are falsifiable by a production bug alone. Expected values are independent literals, never recomputed from the code under test.
- "Nothing happens" needs a trip wire (a fake that throws past its limit), not a counter read at one instant.
- Coroutine tests use `runTest` (`kotlinx-coroutines-test`), never `runBlocking`.
- Compose UI tests are encouraged and run locally; CI does not need an emulator.
- Coverage floors are enforced by Kover (`./gradlew koverVerifyCoverage`, 95% for instructions, lines and branches). A new branch (null-safe call, elvis, `if`) needs its test in the same change. An exclusion in `build.gradle.kts` is acceptable only when all of these hold:
  - the code needs an Android runtime (framework components, Compose UI, generated code);
  - its decisions live in a tested function outside the excluded class;
  - the exclusion line has a comment naming the reason;
  - the user agreed to it before it is added: say so in the change description, and do not exclude code only to pass the floor.
