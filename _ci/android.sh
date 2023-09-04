#!/usr/bin/env bash

set -euo pipefail

cur_dir=$(cd "$(dirname "$0")"; pwd)
origin_dir=$(cd "${cur_dir}/.."; pwd)

. "${cur_dir}/utils.sh"

function capitalize()
{
  str=$1
  capital=$(tr '[:lower:]' '[:upper:]' <<< "${str:0:1}")
  echo "${capital}${str:1}"
}

flavor=${1:-""}
build_number=${2:-0}
git_commit=${3:-$(git rev-parse HEAD)}
git_branch=${4:-$(git rev-parse --abbrev-ref HEAD)}

short_commit=${git_commit:0:7}

info "flavor: '${YELLOW}${flavor}${RESET}'"
info "build_number: '${YELLOW}${build_number}${RESET}'"
info "git_commit: '${YELLOW}${git_commit}${RESET}'"
info "git_branch: '${YELLOW}${git_branch}${RESET}'"

# TODO flavors
# TODO release build
# gradle_task="assemble$(capitalize "$flavor")Release"
gradle_task="assembleDebug"

(
  step "Building application for '${YELLOW}${flavor}${RESET}' edition"

  app_dir="${origin_dir}/android"
  output_dir="${origin_dir}/artifacts"

  mkdir -p "${output_dir}"

  # build the application using Gradle
  cd "${app_dir}"

  ./gradlew --console=rich "${gradle_task}" # TODO lintRelease sonarqube -DbuildType=release

  # TODO flavors
  # output_file="${output_dir}/app-${flavor}-${build_number}-${short_commit}.apk"
  output_file="${output_dir}/app-${build_number}-${short_commit}.apk"

  # TODO use gradle to customize output filename
  # cp "app/build/outputs/apk/${flavor}/release/app-${flavor}-release.apk" "${output_file}"
  # TODO release build
  cp "app/build/outputs/apk/debug/app-debug.apk" "${output_file}"

  info "APK available '${YELLOW}${output_file}${RESET}'"
  step_done
)
