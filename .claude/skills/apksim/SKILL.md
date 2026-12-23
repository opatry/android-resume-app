---
name: apksim
description: Reference for running a debug APK in apksim, a native emulator-free Android runtime launched through the android CLI. Covers what it can and cannot do, launch flags, driving a running instance (screenshot, tap, key, view dump, logcat), and running several instances in parallel without collisions. Use first whenever the app has to be looked at or driven (screens, navigation, tap flows, loading states), before starting an emulator.
---

# apksim

apksim runs an APK natively on Linux x86_64 or macOS arm64 as one process with one window (API 37). No emulator,
no system UI. It is experimental: check its behavior before relying on a result.

Invoke it through the `android` CLI as `android apksim`. Examples set `ANDROID_CLI_APKSIM=1`; keep it.

## When to use it

The default for looking at the app: see "Checking the UI" in `CLAUDE.md`.

Seen working on this app's debug build (December 2026):

- Launch to the first screen, with the resume fetched over the host network.
- Tabs, opening a job sheet, `key BACK`, the contact modal, About and the developer tools.
- A page turn held half way: `input down`, `move`, `move`, `screenshot`, `up`.
- Rotation with `rotate left|right`: landscape, activity recreated.
- The "Slow, 5 seconds" resume mock and the loading skeleton. "Restart the app" ends the run: launch the same
  instance again without `--fresh`, the armed mock is still there.

Not shown, use an emulator or a device:

- Splash: a screenshot before the first frame is black.
- Predictive back: a swipe from the edge is a plain drag. Use `key BACK`.
- Animation timing and smoothness: a screenshot takes about half a second, so a burst catches a movement only by
  chance.
- Notifications, system UI, the on-screen keyboard, performance.
- Links and intents into other apps (see below).

Not tried: the other resume mocks, connectivity loss, font scale, `mailto` links, `adbd`, parallel runs.

**Links leave the sandbox.** An `https` link tapped in the app is opened on the host machine, in the user's own
browser. Do not tap a link; check the logcat line `startActivity:` if one was tapped.

## Build

```bash
./gradlew :app:assembleDebug
```

The APK is `app/build/outputs/apk/debug/app-debug.apk`. Confirm the file name after the build.

## Launch

```bash
ANDROID_CLI_APKSIM=1 android apksim -- app/build/outputs/apk/debug/app-debug.apk --headless --instance <name> --timeout 60
```

Flags:
- `--headless`: no window.
- `--instance NAME`: data sandbox at `~/.apksim/run/NAME`. Default is the package name.
- `--timeout SEC`: stop after SEC seconds; exit code 124.
- `--fresh`: wipe the app's data first, to start from the first screen.
- `--activity NAME`: start a specific activity instead of the launcher one.
- `-- --es KEY VALUE` / `--ei KEY N` / `--ez KEY true|false`: extras on the launch intent.
- `--system-bars`: show fake status and navigation bars.

Exit codes: 0 finished or closed, 1 crashed, 2 could not start, 3 ANR, 124 timeout.

The run stays in the foreground while the app runs. Background it to keep the shell free.

## Drive a running instance

Every command takes the instance name. Without one, it picks "the only running one", which is ambiguous when
several run.

```bash
ANDROID_CLI_APKSIM=1 android apksim -- screenshot <name> /absolute/path/out.png
ANDROID_CLI_APKSIM=1 android apksim -- ctl <name> dump-views
ANDROID_CLI_APKSIM=1 android apksim -- input <name> tap X Y
ANDROID_CLI_APKSIM=1 android apksim -- input <name> swipe X1 Y1 X2 Y2 [MS]
ANDROID_CLI_APKSIM=1 android apksim -- input <name> key BACK
ANDROID_CLI_APKSIM=1 android apksim -- input <name> text "hello"
ANDROID_CLI_APKSIM=1 android apksim -- input <name> state
ANDROID_CLI_APKSIM=1 android apksim -- logcat <name>
ANDROID_CLI_APKSIM=1 android apksim -- ctl <name> quit
```

- Coordinates are display pixels of the screenshot, not dp. Read the size from the first screenshot.
- Screenshots are large: write them to the scratchpad or a temp dir, never the repository.
- `help <command>` lists the rest: `install`, `uninstall`, `list`, `reset`, `instances`, `input ... scroll|pinch`,
  `rotate`, `am`, `dumpsys`.

## adb (`adbd`)

```bash
ANDROID_CLI_APKSIM=1 android apksim -- adbd --instance <name> --headless --no-register --port <unique-port>
```

- Runs in the foreground until Ctrl-C, and stops the apps it started when it stops.
- `--no-register` keeps it off the shared adb server; `--port N` gives each instance its own port.

## Parallel instances

- The default instance name is the package name, identical for every build of the app. Two runs on different
  builds without `--instance` share one data sandbox. Give each run its own `--instance`, and pass the same name
  to every later command.
- Use `--headless --timeout` for each run.
- `--debug` uses JDWP port 8700 by default; `--jdwp-port N` gives each run its own.
- Stop only processes you started. Find them by instance name or exact command line; other sessions' runs can be
  active alongside yours.
- Each agent's Gradle build contends for CPU, memory and the Gradle daemon.

## Known noise

The launch log may show `AconfigStorageReadException` and `android.xr` warnings from the framework. They are
harmless when the app runs. Exit code 2 is the signal that the app did not start.
