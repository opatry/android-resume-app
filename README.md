# My Resume App for Android

This is a toy project used as a lab to test bleeding edge things.
It's also used to showcase the way I work as a software engineer (Android, Kotlin, Git, Test, CI...).
The resulting app (if any, anytime) should present my resume (experiences, skills, projects...).

## CI

  [![Main Status](https://github.com/opatry/android-resume-app/workflows/Main/badge.svg)](https://github.com/opatry/android-resume-app/actions)

  - App release build
  - Unit tests execution

## Play Store

Retrieve Keystore password, decrypt it using `_ci/decrypt_keystore.sh`.
Retrieve Fastlane's json key file and put it in `_ci/api-9064832520773894557-417132-bdc7875bde18.json`.

Publish the standard app (need to provide keystore secrets, see `app/build.gradle`):

```bash
./gradlew assembleRelease -Pci=true -Pplaystore.keystore.file=../../_ci/resume.keystore
bundle exec fastlane supply --apk app/build/outputs/apk/release/app-release.apk --track internal --metadata_path fastlane/metadata --package_name net.opatry.resume
```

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
