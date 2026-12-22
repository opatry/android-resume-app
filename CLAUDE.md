# My Resume App — Android

Android app presenting my resume (experiences, skills, projects), built from a JSON Resume source. A toy project used as a lab for bleeding-edge Android and CI practices.
Coding rules are in @CODING_GUIDELINES.md. This file holds the durable project facts for Claude.

This repository is self-contained: it never assumes any other checkout exists on the machine.

## Modules

- `:app` — the application: main activity, navigation, Play Store identity (`net.opatry.resume`).
- `:design-system` — Compose theme, fonts, Lucide icons and shared components (`net.opatry.resume.designsystem`). Every Compose UI module depends on it.
- `:profile` — profile data.
- `:work-project` — work projects data.
- `:profile-ui` and `:work-project-ui` are View/XML based and will be removed: the app goes Compose-first and drops XML layouts. Do not add to them.
- `:json-resume` — JSON Resume model and loader (pure JVM).
- `:kravatar` — Gravatar helper.
- `:utils` — shared Kotlin utilities.

## Commands

```sh
./gradlew :app:assembleDebug                     # debug APK
./gradlew :app:testDebugUnitTest                 # JVM unit tests (all modules: ./gradlew test)
./gradlew :app:bundleRelease                     # release AAB (signed with the dev key off CI)
```

## Versioning and release

- The app version name lives in `gradle/libs.versions.toml`, key `app`. `app/build.gradle` reads it; the release tag is `v<app>`.
- The version code is computed by the Play Store workflow (`.github/workflows/play-store-publish.yml`) as `9 + run number` and passed as `-Pci.version.code`. Play rejects a code not above the last published one (9). Off CI the code is `1`, so a dev-machine bundle can never duplicate or regress a published code.
- Publishing: the workflow builds the AAB, uploads it as an artifact, and runs `_ci/playstore.sh` (fastlane `supply` from `fastlane/`). Options: track, binary, store assets, in-app update level, and tagging the release.

## Android CLI

Use the `android` CLI (see the `android-cli` skill) whenever it fits, instead of raw `adb` or ad hoc scripts:

- Install and launch a debug build: build with `./gradlew :app:assembleDebug` (APK at `app/build/outputs/apk/debug/app-debug.apk`), then `android install --device=<serial> <apk>` and `android run --device=<serial> --apks=<apk>`. Several devices can be attached at once, so always pass `--device`.
- Emulators: `android emulator list`, then `android emulator start <name>`; it returns once the device is ready, as `emulator-5554`.
- Inspect a running app: `android layout --device=<serial>` dumps the UI tree as JSON; `android screen capture --device=<serial> -o <file>` saves a PNG. Look at the PNG before acting on it. `--annotate` numbers the elements, and `android screen resolve --screenshot <png> --string "#<n>"` gives the coordinates of element n.
- Docs: `android docs search "<keywords>"`, then `android docs fetch kb://...`. The first search downloads the knowledge base.
- Device-free check of a debug build: the `apksim` skill (`.claude/skills/apksim/`).
- Keep captures out of the repository.

## Branding

- Brand reference: `design/brand.html`. The app is light only.
- The tie colour depends on the build type, orange for release and teal for debug: `brand_colors.xml` (main and debug) for the icon, `BrandTint` in `Color.kt` for Compose.
- Splash: the tie is tied from the knot down (`splash_tie.xml`, an animated vector, 700 ms) on `brand_splash`. `SplashExit.kt` keeps the splash until the tie has landed. Before Android 12 the icon is static.
- Never edit generated files: launcher drawables, `splash_tie.xml`, `splash_landing.xml`, `splash.xml`, `brand_colors.xml`, `design/icon/`, `.idea/icon*.svg` and the store images come from `tools/brand/generate-brand-assets.mjs --png`; `LucideIcons.kt` comes from `tools/lucide/generate-lucide-icons.mjs`. Changing a tint also means updating `BrandTint`.
- Icons come from `LucideIcons` only (stroke 1.75), titles use Familjen Grotesk, content uses Atkinson Hyperlegible Next. Fonts are bundled Latin subsets.
- Buttons: `PaperButton` for the main action (square, hard shadow, pushed flat while pressed), `PaperOutlinedButton` for the secondary one (square, 1.75 dp border). The folded corner is reserved for sheets.
- The APK drop page is built from `design/drop-template.html`.

## Facts that bite

- Dependency versions live in `gradle/libs.versions.toml`. Prefer a BOM when the library publishes one (Compose, Ktor, kotlinx-coroutines) and let it set the version.
- Build scripts are Kotlin DSL (`build.gradle.kts`, `settings.gradle.kts`), one per module. Versions and plugins come from `gradle/libs.versions.toml` only.
- minSdk is 26, the minimum for adaptive launcher icons. Launcher icons are adaptive XML only (`mipmap-anydpi-v26`); no bitmap launcher icons.
- Local (non-CI) builds always have versionCode 1: only the CI-computed code is ever uploaded.
- There is no remote API: the resume data is bundled with the app.
- Build and tests run in CI (`.github/workflows/`); keep them green.

## Compose and navigation

- The app is Compose-first. New screens are Compose; the XML view layer is being removed.
- Navigation uses Navigation 3 with Compose (see the `navigation-3` skill).

## Rules and skills

- Coding rules are in `CODING_GUIDELINES.md`; path-scoped rules for Kotlin and unit tests are in `.claude/rules/`.
- Skills in `.claude/skills/`: `mvvm-screen`, `android-platform`, `compose-motion`, `apksim`, `phone-artifact-drop`.

## Testing

- No mocking library: tests use hand-written fakes and assert on behavior (state, emitted events, stored data), not on calls.
- Every behavior change ships its test in the same change; a bug fix starts with a test that fails without the fix.

## Working with the agent (worktree flow)

Every task starts in a git worktree under `.claude/worktrees/` on its own branch, never by editing the main checkout. Work stays local: do not push.

1. Create the worktree on a task branch from `main`, and work only there. Name every git command with its target (`git -C <worktree> ...`) rather than `cd` chains.
2. Commit on the task branch; verify in the worktree before finishing. A finished task is a commit on its branch, and the agent reports that and stops.
3. Merging into local `main` is not part of finishing. Do it only when the user explicitly asks to merge or land the work. Then, from the main checkout: `git merge --no-ff <task>`, one merge commit per task.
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

- Do not add Claude co-author or attribution trailers to git commits.
- Do not add a "Generated with Claude Code" or similar footer to pull request bodies.
- Do not add a generated-by footer to GitHub issues, either.
