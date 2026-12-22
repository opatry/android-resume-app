# My Resume App for Android

This is a toy project used as a lab to test bleeding edge things.
It's also used to showcase the way I work as a software engineer (Android, Kotlin, Git, Test, CI...).
The resulting app (if any, anytime) should present my resume (experiences, skills, projects...).

## CI

  [![Main Status](https://github.com/opatry/android-resume-app/workflows/Main/badge.svg)](https://github.com/opatry/android-resume-app/actions)

  - Unit tests and App release build (`.github/workflows/build.yml`)
  - Play Store publish (`.github/workflows/play-store-publish.yml`)

## Play Store

Releases are published by the `Play Store publish` workflow (manual dispatch): it computes the version code (`9 + run number`), builds the release AAB, tags `v<version>` on request, then runs `_ci/playstore.sh` (fastlane `supply`, configuration in `fastlane/`).
Locally, build a bundle with `./gradlew :app:bundleRelease`; publishing from a dev machine is discouraged, prefer the workflow.

# License

```
Copyright 2024 Olivier Patry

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
