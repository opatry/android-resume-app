#!/usr/bin/env bash

set -euo pipefail

cur_dir=$(cd "$(dirname "$0")"; pwd)

default_android_sdk_zip_version="10406996_latest"
android_sdk_zip_version=${1:-${default_android_sdk_zip_version}}

case $(uname -s) in
  Linux)
    os="linux"
  ;;
  Darwin)
    os="mac"
  ;;
  CYGWIN*|MINGW*)
    os="win"
  ;;
  *)
    echo "!! Unsupported OS $(uname -s)"
    exit 1
  ;;
esac

ANDROID_HOME="${ANDROID_HOME:-${cur_dir}/android-sdk}"

if [ ! -f "${ANDROID_HOME}/tools/bin/sdkmanager" ]; then
  # Download and unzip Android sdk
  echo "Downloading Android SDK '${android_sdk_zip_version}' for '${os}'"
  output_file="${cur_dir}/sdk-tools-${os}-${android_sdk_zip_version}.zip"
  curl "https://dl.google.com/android/repository/commandlinetools-${os}-${android_sdk_zip_version}.zip" --output "${output_file}"
  unzip -q "${output_file}" -d "${ANDROID_HOME}"
  rm "${output_file}"
fi

# Add Android binaries to PATH
export PATH="${ANDROID_HOME}/tools:${ANDROID_HOME}/tools/bin:${ANDROID_HOME}/platform-tools:${PATH}"

# Accept all licenses (source: http://stackoverflow.com/questions/38096225/automatically-accept-all-sdk-licences)
echo "Auto Accepting licenses"
mkdir -p "$ANDROID_HOME/licenses"
echo -e "\n8933bad161af4178b1185d1a37fbf41ea5269c55" > "${ANDROID_HOME}/licenses/android-sdk-license"
echo -e "\n84831b9409646a918e30573bab4c9c91346d8abd" > "${ANDROID_HOME}/licenses/android-sdk-preview-license"

# Update android sdk
echo "Downloading packages described by ${cur_dir}/package_file.txt"
cat "${cur_dir}/package_file.txt"

# the --package_file option seems broken right now, use a workaround in the meantime (see https://issuetracker.google.com/issues/66465833)
# ( sleep 5 && while [ 1 ]; do sleep 1; echo y; done ) | sdkmanager --package_file="${cur_dir}/package_file.txt"
while read -r pkg; do echo "y" | sdkmanager "${pkg}"; done <"${cur_dir}/package_file.txt" >> /dev/null
