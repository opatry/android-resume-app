# My Resume App — Android

Android app presenting my resume (experiences, skills, projects), built from a JSON Resume source. A toy project used as a lab for bleeding-edge Android and CI practices.
Coding rules are in @CODING_GUIDELINES.md. This file holds the durable project facts for Claude.

This repository is self-contained: it never assumes any other checkout exists on the machine.

## Modules

- `:app` — the application: `MainActivity` (Compose), `ResumeApp`, the resume screen, Play Store identity (`net.opatry.resume`).
- `:design-system` — Compose theme, fonts, Lucide icons and shared components (`net.opatry.resume.designsystem`). Every Compose UI module depends on it.
- `:json-resume` — JSON Resume wire model and Ktor loader (pure JVM, package `net.opatry.json.resume`). DTOs live here and never reach the UI.
- `:diagnostics` — `AppLogger` interface (screens, breadcrumb events, caught errors), pure JVM (package `net.opatry.resume.diagnostics`). The implementations live in `:app`: release sends to Crashlytics, debug to Logcat. Only published builds, the ones given `ci.version.code`, report crashes and upload their mapping file.

The legacy View/XML modules (`:profile`, `:profile-ui`, `:work-project`, `:work-project-ui`, `:kravatar`, `:utils`) were removed. Do not reintroduce XML layouts.

## Commands

```sh
./gradlew :app:assembleDebug                     # debug APK
./gradlew :app:testDebugUnitTest                 # JVM unit tests (all modules: ./gradlew test)
./gradlew koverXmlReportCoverage koverLogCoverage koverVerifyCoverage   # coverage report + floors
./gradlew :app:bundleRelease                     # release AAB (signed with the dev key off CI)
```

## Developer tools

Debug builds only, under About: resume answer mocks (`MockAnswer`, applied by an interceptor on the app's `HttpClient` to one request only, so the retry of an error screen always reaches the source), reset of the saved resume, and the design system catalogue. Their code is in `app/src/debug` and their tests in `app/src/testDebug`; `app/src/release` holds the empty stand-ins.

## Versioning and release

- The app version name lives in `gradle/libs.versions.toml`, key `app`. `app/build.gradle` reads it; the release tag is `v<app>`.
- The version code is computed by the Play Store workflow (`.github/workflows/play-store-publish.yml`) as `9 + run number` and passed as `-Pci.version.code`. Play rejects a code not above the last published one (9). Off CI the code is `1`, so a dev-machine bundle can never duplicate or regress a published code.
- Publishing: the workflow builds the AAB and runs `_ci/playstore.sh` (fastlane `supply` from `fastlane/`). Options: track, binary, store assets, in-app update level, and tagging the release.
- In-app update level: feature and bugfix are offered as a flexible update, hotfix as an immediate one, none is not offered. Play counts the priority of every version between the installed one and the latest, on any track: a hotfix published on internal as a test also reaches the production users who skip it.

## Checking the UI

Take the first of these that can show what changed, and load the `apksim` skill before the second:

1. JVM tests, for logic and state.
2. apksim, the default for looking at the app: layout, navigation, tap and swipe flows, rotation, loading states. No emulator, one command to launch.
3. An emulator or a device, only for what apksim cannot show: splash, predictive back, animation timing, notifications, links and intents into other apps, system bars and IME, connectivity loss, performance.

Say which one you used, and what was left unchecked. An `https` link tapped in apksim opens in the browser of the host machine: do not tap links.

## Android CLI

Use the `android` CLI (see the `android-cli` skill) whenever it fits, instead of raw `adb` or ad hoc scripts:

- Install and launch a debug build: build with `./gradlew :app:assembleDebug` (APK at `app/build/outputs/apk/debug/app-debug.apk`), then `android install --device=<serial> <apk>` and `android run --device=<serial> --apks=<apk>`. Several devices can be attached at once, so always pass `--device`.
- Emulators: `android emulator list`, then `android emulator start <name>`; it returns once the device is ready, as `emulator-5554`.
- Inspect a running app: `android layout --device=<serial>` dumps the UI tree as JSON; `android screen capture --device=<serial> -o <file>` saves a PNG. Look at the PNG before acting on it. `--annotate` numbers the elements, and `android screen resolve --screenshot <png> --string "#<n>"` gives the coordinates of element n.
- Docs: `android docs search "<keywords>"`, then `android docs fetch kb://...`. The first search downloads the knowledge base.
- The emulator and inspection commands below are for step 3 of "Checking the UI".
- Keep captures out of the repository.

## Branding

- Brand reference: `design/brand.html`. The app is light only.
- The tie colour depends on the build type, orange for release and teal for debug: `brand_colors.xml` (main and debug) for the icon, `BrandTint` in `Color.kt` for Compose.
- Splash: the tie is tied from the knot down (`splash_tie.xml`, an animated vector, 700 ms) on `brand_splash`. `SplashExit.kt` keeps the splash until the tie has landed. Before Android 12 the icon is static.
- Never edit generated files: launcher drawables, `splash_tie.xml`, `splash_landing.xml`, `splash.xml`, `brand_colors.xml`, `design/icon/`, `.idea/icon*.svg` and the store icon come from `tools/brand/generate-brand-assets.mjs --png`; `LucideIcons.kt` comes from `tools/lucide/generate-lucide-icons.mjs`. Changing a tint also means updating `BrandTint`.
- Icons come from `LucideIcons` only (stroke 1.75; the selected tab and the icons in buttons are drawn heavier, with `HEAVY_STROKE`: use `ButtonIcon` in a button; what Lucide lacks is drawn in its style in `tools/lucide/custom/`), titles use Familjen Grotesk, content uses Atkinson Hyperlegible Next. Fonts are bundled Latin subsets.
- Buttons: `PaperButton` for the main action (hard shadow, pushed flat while pressed, its left side a little shorter, top and bottom edges slanted), `PaperOutlinedButton` for the secondary one (square, 1.75 dp border). The folded corner is reserved for sheets. Action buttons wrap their content and are centred on the sheet.
- An empty or error state always has an icon: `StatusMessage` requires one. A section without content gets no tab, and a resume with a single section gets no bottom bar.
- The first load shows `ProfileSkeleton`, then `ProfileReveal` cross-fades each item in reading order; its strips must keep the layout of `ProfileSection`. Other unknown waits use `PaperclipIndicator`, never a Material progress indicator. A known progress uses `PaperProgressBar`; no screen shows one yet, only the design system catalogue of the developer tools. Prototype of the loading states and the photo placeholder: `design/loading-and-photo.html`.
- Easter egg: a double tap on the photo draws glasses and a moustache in black ink (`PhotoDoodle`), a tap fades them out. One pen width for every stroke. The strokes are placed on the face of the actual photo: a new photo means new coordinates.
- The profile reads from who I am to what I like: photo, name and location, job title, summary, languages, contact button, interests as chips, About button last. Education closes the Career tab (`Route.Work`), in years only, and its rows lead nowhere. An interest without keywords shows its name, and a language without a fluency shows alone. The contact sheet lists the social links in the order of the JSON Resume source, then the website.
- A company or project without a known logo gets a `PaperInitial`, its cut and colour picked from the position in the list. Built with `-Pstore.screenshots=true`, the app shows it for every logo of another company; my own apps keep their icon.
- The app and the store listing are in English and French (`values-fr`, `fastlane/metadata/android/fr-FR`): a new text needs both. Exception: the English-only notice for English readers (`english_notice_*`) is `translatable="false"`. The resume content is in French only for now, whatever the app language: the JSON Resume source holds a single language. The label of a tab must stay short, or the bottom bar cuts it.
- The store screenshots and the feature graphic, which also opens the README, come from `tools/store/generate-store-screenshots.mjs`, fed with captures of a release build made with `-Pstore.screenshots=true`, which stay out of the repository.
- The APK drop page is built from `design/drop-template.html`.

## Paper sheets

Every screen is a sheet of paper on the desk (`design-system/.../paper/`, prototype in `design/paper.html`). A screen states what it is, its `SheetRole`, and never picks a movement:

| Role | Meaning | Movement | Folded corner | How |
|---|---|---|---|---|
| `Section` | a peer, such as a tab | horizontal, slides aside | no | `sectionSheet(order)` metadata |
| `Detail` | one step deeper, in the back stack | vertical, tossed on, falls off on back | yes, tap to dismiss | `detailSheet()` metadata, or `pagedDetailSheet()` with a `PaperPager` when it has siblings |
| `Modal` | a short task over the screen, not in the back stack | thrown up from the bottom edge, rests askew | yes, tap to dismiss | `ModalPaperSheet` |
| `Dialog` | a question to answer before going on, not in the back stack | comes down from the top edge, rests askew | no, its buttons answer | `PaperDialog` |

- `PaperNavDisplay` applies the roles and predictive back. `SheetMotion` holds the movements as pure functions of a progress, so a gesture can seek them.
- Jobs and projects are paged: one sheet per item, side by side on the desk, following the finger (`SheetMotion.turn`). The opened sheet lands alone, then the edges of the previous and next ones slip in; on back they withdraw first. The route keeps the item that was opened, the page being read lives in the `PagerState`.
- At rest only one screen is composed, plus the previous and next sheets of a paged detail. The two blank edges around it, and the sheet seen through a folded corner, are drawn rectangles. This relies on the top right corner of a section staying blank.
- The bottom bar (`PaperBar`) lies on the desk, under the sheets: a detail covers it. Its slip follows transitions through `SectionPresence`: it lands before the sheet on a tap and trails behind a back gesture.
- Tabs inside a sheet are `PaperTabs` (the Material tab row over a paper divider, text only). `PaperBar` stays the bottom bar of the sections.
- What is clipped to a sheet does not scroll: the photo of the profile stays with the name and location, and the rest slides under them. `HeaderPin` holds that state and `pinnedPaper` draws the hard shadow, which grows with the scroll. A header taller than half the sheet scrolls away instead.
- What sticks out of a section, such as the paperclip, is also drawn in the `pile` slot of `PaperNavDisplay`, so it does not pop in when that section comes back.
- A short message is a `PaperSnackbar`: a dark slip that `PaperSnackbarHost` slides up from the bottom edge, placed above the bottom bar. Show it with `showPaperSnackbar`, icon and action optional. It is the Material `Snackbar` under its own host, since `SnackbarHost` can only fade and grow. A `ModalPaperSheet` is another window: a slip over it needs a host inside it. Prototype: `design/snackbar.html`.
- A question that must be answered (confirm, warn) is a `PaperDialog`, never a Material `AlertDialog`; a choice in a list is a `ModalPaperSheet`. `onConfirm` acts at once, `onDismiss` comes once the sheet has gone, whatever the answer: remove the dialog there. No screen uses it yet, only the design system catalogue.
- External links go through `LocalUriHandler` (`LinkUriHandler`): mail to a mail app, a web link to the installed app that owns it, else a Custom Tab.
- A web address inside the text of a job or a project is a link (`LinkedText`), even a bare domain: the platform `Linkify` finds it, so the resume needs no markup. A link is underlined by a slanted pen stroke and highlighted while pressed: style any other link with `paperLinkStyles` in a `LinkedText`, never with `TextDecoration`.
- Phones only for now: no rail, no list-detail layout.

## Facts that bite

- Dependency versions live in `gradle/libs.versions.toml`. Prefer a BOM when the library publishes one (Compose, Ktor, kotlinx-coroutines) and let it set the version.
- Build scripts are Kotlin DSL (`build.gradle.kts`, `settings.gradle.kts`), one per module. Versions and plugins come from `gradle/libs.versions.toml` only.
- Root `build.gradle.kts` must declare every versioned plugin alias (`apply false`) before a module applies it (AGP 9).
- minSdk is 26, the minimum for adaptive launcher icons. Launcher icons are adaptive XML only (`mipmap-anydpi-v26`); no bitmap launcher icons.
- Local (non-CI) builds always have versionCode 1: only the CI-computed code is ever uploaded.
- Serialization is kotlinx-serialization only (no Gson, no Moshi). Every wire DTO property carries an explicit `@SerialName`, even when it matches the Kotlin name: the annotation is the contract. The shared `Json` mapper uses `ignoreUnknownKeys = true`.
- The resume is fetched at runtime, not bundled. The source is the hosted JSON Resume at `https://jsonresume.org/@opatry.json` (HTTP 200, `application/json`, same content as the registry profile), kept in the `resume_source_url` string (`res/values/urls.xml`), wrapped as `ResumeSourceUrl` and injected into the repository. The `jsonresume.org/api` docs were not confirmed, so the endpoint is not a documented, stable API yet. Handle failures.
- The fetch must handle loading, error and empty states. After a network failure, it runs again when `ConnectionMonitor` says the connection is back, while the app is visible.
- A new module with tests is added to `koverProjects` in the root `build.gradle.kts`, or its coverage is not checked.
- Build, tests and coverage checks run in CI (`.github/workflows/`); keep them green.
- Before every commit, run `./gradlew test koverVerifyCoverage` and make sure it passes. It is the same gate as CI. Coverage floor: 95% for instructions, lines and branches (`build.gradle.kts`). Branch coverage has very little margin, so every new branch needs its test in the same change.

## Tech stack

- Kotlin 2.4, Jetpack Compose (BOM) with Material 3, `activity-compose`, `core-splashscreen`. No XML views.
- Navigation: Navigation 3 through `PaperNavDisplay`. Keys are in `presentation/navigation/Route.kt`: `Route.Section` (tab roots) and `Route.Detail`. `TopLevelBackStack` keeps the start section below the others, so back returns to it without a `BackHandler`.
- Network: Ktor client (CIO engine, `ktor-client-content-negotiation` with kotlinx.serialization JSON). Coil 3 for images.
- Dependency injection: Koin 4 with the Compiler Plugin (`di/`). See the DI rules below.
- Crash reporting: Firebase Crashlytics, release builds only.

## Architecture

Plain MVVM, no use cases, no repository interfaces, no clean-architecture layers beyond the chain below. The sibling projects (`book-reading-android`, `family-app`) use the same shape; their rules are adopted here.

Layer chain, one direction only:

`:json-resume` (wire DTO) → `data/` (repository + mappers) → `model/` (display/domain types) → `presentation/` (ViewModel + `UiState`) → `ui/` (`@Composable` screens only)

- DTOs never reach the UI. All DTO ⇄ model mapping lives in `data/`.
- A ViewModel must not import from `ui/`. Colors and palettes stay in the theme, not in the ViewModel.
- Screen state is one sealed `UiState` for the whole screen (`Idle | Loading | Ready | Empty | Error`). It describes the screen at any moment; derived flags are computed in the ViewModel.
- Repositories expose `suspend` functions or `Flow`s. A `suspend refresh()` fetches, maps and stores, then publishes.
- Failures are typed and carried in `UiState.Error` with a retry action. Nothing fails silently: the catch site logs the cause as well. A failed refresh keeps whatever data is already shown and says it is stale.
- If a cache is added, it is the single source of truth: screens observe the cache, and the network only writes through it. Until then, the repository owns the network call directly.
- Network: one Ktor `HttpClient` per app, injected, never created inside a composable.

DI rules:
- Koin 4 Compiler Plugin DSL only: plugin `io.insert-koin.compiler.plugin`, BOM `koin-bom`, `koin-core` + `koin-android`. No Hilt, no Dagger, no Koin annotations, no KSP.
- One module per feature file in `di/`, composed into `appModule` via `includes()`. Declare modules leaf-first: top-level vals initialize in order and `includes()` captures eagerly.
- Required collaborators must be real constructor parameters: defaulted parameters are invisible to the graph.
- One ViewModel per screen exposing `StateFlow<UiState>`, obtained with `koinViewModel()`.

Fixed under this architecture (were crashes): leaving the app from an open pane section (#55, keys survive process death), launching without network (#56, typed error with retry), and the `runBlocking` fetch on the main thread (#57, suspend call in `viewModelScope`).

## Rules and skills

- Coding rules are in `CODING_GUIDELINES.md`; path-scoped rules for Kotlin and unit tests are in `.claude/rules/`.
- Skills in `.claude/skills/`: `mvvm-screen`, `android-platform`, `compose-motion`, `apksim`, `phone-artifact-drop`.

## Testing

- Our own classes are never mocked: tests use hand-written fakes and seams (lambdas for clock or connectivity). MockK is allowed only at the edges of the system (Android framework, network, database), in the test of the class that wraps them, such as `AndroidConnectionMonitorTest`.
- Behavior-first: a test drives a realistic scenario through the seam the app uses (ViewModel, repository, mapper) and asserts an outcome the product depends on. Per-function unit tests only for branchy pure logic or to localize a failure.
- No tautological assertions: expected values are independent literals, never recomputed from the input the code under test received.
- "Nothing happens" claims need a trip wire (a fake that throws once the limit is passed), not a counter read at one instant.
- Fixture lock: a committed snapshot of the live resume JSON is decoded by a test; its name says so (prefix `fixture lock - …`). The snapshot is anonymised: when refreshing it, replace every personal detail, company, school and project with fictional ones.
- Coroutine tests use `kotlinx-coroutines-test` (`runTest`), never `runBlocking`.
- Every behavior change ships its test in the same change; a bug fix starts with a test that fails without the fix.
- Test names are backtick sentences in Given/When/Then form (`` given A, when B, then C should D ``), with `// Given`, `// When`, `// Then` comments in the body.
- Coverage floors are enforced by Kover. An exclusion in `build.gradle.kts` is acceptable only when the code needs an Android runtime, its decisions live in a tested function outside the excluded class, the exclusion line has a comment naming the reason, and the user agreed to it before it is added. Do not exclude code only to pass the floor.

## Working with the agent (worktree flow)

Every task starts in a git worktree under `.claude/worktrees/` on its own branch, never by editing the main checkout. Work stays local: do not push.

1. Create the worktree on a task branch from `main`, and work only there. Name every git command with its target (`git -C <worktree> ...`) rather than `cd` chains.
2. Commit on the task branch; verify in the worktree before finishing. A finished task is a commit on its branch, and the agent reports that and stops.
3. Merging into local `main` is not part of finishing. Do it only when the user explicitly asks to merge or land the work. Then: refresh `main` in the main checkout, rebase the task branch onto it (`git -C <worktree> rebase main`, re-verify after resolving any conflict), and merge from the main checkout with `git merge --no-ff <task>`, one merge commit per task.
4. Clean up only after a requested merge, in this order:
   - `git worktree remove <worktree-path>`. It refuses a dirty worktree, so unfinished work is never lost.
   - `git branch -d <task>`. Run it after the removal, since git refuses to delete a branch still checked out in a worktree. Lowercase `-d` refuses anything not merged into `main`.
   - If an empty directory remains under `.claude/worktrees/`, `rmdir` it. Never `rm -r`.
5. Check with `git worktree list` and `git branch --merged main` that no landed worktree or branch is left behind. Stashes are shared across worktrees: never use bare `git stash` or `git stash pop`.

### Branch ownership and ambiguity

- Only rebase, rename, reset or delete a branch or worktree that this session created. For anything else, list the candidates and ask which one the user means.
- When a request could apply to more than one branch, worktree, file or commit, ask before acting. Do not pick the most likely one.
- Check `git worktree list` and `git branch` at the start of a session, so you know which branches are yours.

## Attribution

- The copyright years of `LICENSE` and `README.md` stay identical, from 2018 to the current year. A change made in a new year updates both.

- Do not add Claude co-author or attribution trailers to git commits.
- Do not add a "Generated with Claude Code" or similar footer to pull request bodies.
- Do not add a generated-by footer to GitHub issues, either.
