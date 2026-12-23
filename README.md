[![Build & Test](https://github.com/opatry/android-resume-app/actions/workflows/build.yml/badge.svg)](https://github.com/opatry/android-resume-app/actions/workflows/build.yml)
![Coverage 97%](https://img.shields.io/badge/Coverage-97%25-rgb%2860%2C179%2C113%29)

<details>
<summary>📊 Note about coverage…</summary>

The coverage only counts the code meant to be covered by JVM unit tests: data, models, view models, navigation state, diagnostics and the JSON Resume client.
It says nothing about the screens.

This avoids the ["broken window" effect](https://blog.codinghorror.com/the-broken-window-theory/): 43% or 56% both read as low, so nobody tries to improve them, while a figure close to 100% is worth keeping there.
The build fails below 95%.

*Excluded:*

- Compose screens and the whole design system: they need an Android runtime. Their pure logic (sheet movements, list position, date format) has unit tests, but is not counted either.
- Activity, application and splash screen
- Dependency injection modules and navigation route keys
- Logcat and Crashlytics loggers

See [`build.gradle.kts`](build.gradle.kts#L28-L45) for the exact list.
</details>

---

<div align="center">
<img src="fastlane/metadata/android/en-US/images/featureGraphic.png" alt="Olivier Patry: Resume & Lab" width="640">
</div>

# Olivier Patry: Resume & Lab

My resume on digital paper, and my lab for modern Android development.

This Android app is my resume, and also a sample of my work: rather than describe how I build Android apps, I would like you to hold one.
Every screen is a sheet of digital paper on a desk. Sheets slide, turn and fall off as you browse.

It is also where I test ideas and keep up with what is new in Android: Kotlin, Jetpack Compose, Material 3, Navigation 3, a design system made for the app, automated tests and continuous delivery to Google Play.

<div align="center">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_profile.png" alt="My resume is an app: the profile" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_work.png" alt="My career so far: the jobs" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_projects.png" alt="Apps I’ve been involved in: the projects" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4_browse.png" alt="Browse it like paper: from one project to the next" width="24%">
<br>
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5_skills.png" alt="From Kotlin to coaching: the skills" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6_contact.png" alt="Let’s talk: the contact sheet" width="24%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7_about.png" alt="It’s also my Android lab: about the app" width="24%">
</div>

[![Get Olivier Patry: Resume & Lab on Google Play](assets/GetItOnGooglePlay_Badge_Web_color_English.png)](https://play.google.com/store/apps/details?id=net.opatry.resume)

## Build and run

Requirements:

- A recent Android Studio (the project uses Android Gradle Plugin 9.5), with Android SDK platform 37.2.
- JDK 21. Android Studio bundles one; on the command line, install it yourself.

In Android Studio, open the project, pick the `app` configuration and run it on a device or emulator (Android 8.0 or later).

From the command line, tell Gradle where the SDK is (`ANDROID_HOME`, or `sdk.dir` in `local.properties`), connect a device or start an emulator, then:

```sh
./gradlew :app:installDebug
```

Run the unit tests with `./gradlew test`.

No account or secret is needed: debug builds use a placeholder Firebase configuration and the committed development keystore.
The resume is downloaded at launch, so the device needs a network connection.

## Branding

Icon, colours, type and icons are described in the [brand reference](design/brand.html) (open it in a browser from a local checkout).
Release builds wear an orange tie, debug builds a teal one.

- `node tools/brand/generate-brand-assets.mjs --png` regenerates the launcher icon, the IDE icon and the store icon.
- `node tools/store/generate-store-screenshots.mjs <captures folder> [locale]` regenerates the store screenshots and the feature graphic from captures of a release build made with `./gradlew :app:assembleRelease -Pstore.screenshots=true`.
- `node tools/lucide/generate-lucide-icons.mjs` regenerates the [Lucide](https://lucide.dev) icon set.

## JSON Resume MCP server

The app shows the resume hosted on [JSON Resume](https://jsonresume.org).
Its [MCP server](https://jsonresume.org/mcp) lets an AI assistant read and edit that resume, at `https://jsonresume.org/mcp` (Streamable HTTP, OAuth or API key).

For Claude Code:

1. Add the server (add `--scope user` to have it in all your projects):

   ```sh
   claude mcp add --transport http jsonresume https://jsonresume.org/mcp
   ```

2. Start `claude`, run `/mcp`, pick `jsonresume` and sign in from the browser.

To use an API key instead of OAuth, create one in the [account settings](https://jsonresume.org/dashboard/settings#api-keys) (it is shown only once) and add `--header "Authorization: Bearer jr_…"` to the command above.
Never commit the key.

For other clients (Claude app, ChatGPT, Cursor, Gemini CLI, VS Code, Codex...), follow the [setup page](https://jsonresume.org/mcp).

Some tools write to the account: what they save to the resume is what the app fetches next.

## CI

  - Unit tests and App release build (`.github/workflows/build.yml`)
  - Play Store publish (`.github/workflows/play-store-publish.yml`)

## Play Store

Releases are published by the `Play Store publish` workflow (manual dispatch): it computes the version code (`9 + run number`), builds the release AAB, tags `v<version>` on request, then runs `_ci/playstore.sh` (fastlane `supply`, configuration in `fastlane/`).
Locally, build a bundle with `./gradlew :app:bundleRelease`; publishing from a dev machine is discouraged, prefer the workflow.

# License

The MIT license below covers the source code. It does not cover company and product logos, which belong to their owners.

```
Copyright 2018-2026 Olivier Patry

Permission is hereby granted, free of charge, to any person obtaining
a copy of this software and associated documentation files (the "Software"),
to deal in the Software without restriction, including without limitation
the rights to use, copy, modify, merge, publish, distribute, sublicense,
and/or sell copies of the Software, and to permit persons to whom the Software
is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY
CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE
OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
```
