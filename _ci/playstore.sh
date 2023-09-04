#!/usr/bin/env bash

set -euo pipefail

origin=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd) || exit

# shellcheck disable=SC1091
. "${origin}/utils.sh"

aapt2_bin=$(find "${ANDROID_HOME}/build-tools" -path "*/aapt2" | tail -1)

# order is a "low-risk" priority
available_tracks=("internal" "alpha" "beta" "production")
default_track="${available_tracks[0]}"

build_type="release"

check_track() {
  # shellcheck disable=SC2076
  [[ " ${available_tracks[*]} " =~ " ${1} " ]] || (
    if [ -n "${2:-}" ]; then
      echo -e "${2}"
    fi
    local available_tracks_str="${available_tracks[*]}"
    # quick & dirty array join by ',' surrounded with quotes
    step_error "You must specify the track among: '${GREEN}${available_tracks_str// /${RESET}', '${GREEN}}${RESET}'"
  )
}

get_app_package() {
  ${aapt2_bin} dump packagename "${1}"
}

get_apk_info() {
  ${aapt2_bin} dump badging "${1}" | grep "^package: "
}

publish_apk() {
  local apk="${1:-}"
  [ -f "${apk}" ] || step_error "No APK found '${YELLOW}${apk}${RESET}'"

  local track="${2:-"${default_track}"}"
  check_track "${track}" "Invalid track '${YELLOW}${track}${RESET}'"

  app_package=$(get_app_package "${apk}")

  step "Publishing '${YELLOW}${apk}${RESET}' (${BLUE}${app_package}${RESET}) to '${PURPLE}${track}${RESET}' track"
  get_apk_info "${apk}"

  # TODO add parameter to enable upload of store assets (metadata, images, screenshots)

  bundle exec fastlane supply \
    --apk "${apk}" \
    --package_name "${app_package}" \
    --track "${track}" \
    --skip_upload_metadata true \
    --skip_upload_images true \
    --skip_upload_screenshots true
}

# assisted mode when called on dev machine with fzf installed
if [ $# -eq 0 ] && [ -z "${CI:-}" ] && command -v fzf &> /dev/null; then
  track=$(printf "%s\n" "${available_tracks[@]}" \
            | fzf --prompt "Choose the track to use" \
                  --height ~7 \
                  --layout=reverse-list \
                  || true)
  check_track "${track}"
else
  track="${1:-"${default_track}"}"
  check_track "${track}"
fi

apk="${origin}/../android/app/build/outputs/apk/${build_type}/app-${build_type}.apk"

if [ -z "${CI:-}" ]; then
  warn "Ensure you have updated your '${BLUE}${build_type}${RESET}' build and updated '${GREEN}versionCode${RESET}'."
  grep -H --color=auto 'versionCode' "${origin}/../android/app/build.gradle"
  [ -f "${apk}" ] && (
    echo "${apk} last modification date"
    echo -e "${GREEN}$(date -r "${apk}")${RESET}\n\n"
  )
fi

cd "$origin/../android"
publish_apk "${apk}" "${track}"
