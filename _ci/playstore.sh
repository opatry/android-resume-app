#!/usr/bin/env bash

set -euo pipefail

# requirements on Fastlane documentation
export LC_ALL=en_US.UTF-8
export LANG=en_US.UTF-8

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
  if [[ ! " ${available_tracks[*]} " =~ " ${1} " ]]; then
    if [ -n "${2:-}" ]; then
      echo -e "${2}"
    fi
    local available_tracks_str="${available_tracks[*]}"
    # quick & dirty array join by ',' surrounded with quotes
    step_error "You must specify the track among: '${GREEN}${available_tracks_str// /${RESET}', '${GREEN}}${RESET}'"
  fi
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

  metadata_path="${origin}/../android/fastlane/metadata/android"

  app_package=$(get_app_package "${apk}")

  step "Publishing '${YELLOW}${apk}${RESET}' (${BLUE}${app_package}${RESET}) to '${MAGENTA}${track}${RESET}' track"
  get_apk_info "${apk}"

  supply_args=(
    --package_name "${app_package}"
    --track "${track}"
    --metadata_path "${metadata_path}"
  )

  if [ "${upload_binary}" = true ]; then
    supply_args+=(--apk "${apk}")
  else
    supply_args+=(
      --skip_upload_apk true
      --skip_upload_changelogs true
    )
  fi

  if [ "${upload_store_assets}" = false ]; then
    supply_args+=(
      --skip_upload_metadata true
      --skip_upload_images true
      --skip_upload_screenshots true
    )
  fi

  bundle exec fastlane supply "${supply_args[@]}"
}

# assisted mode when called on dev machine with fzf installed
if [ $# -eq 0 ] && [ -z "${CI:-}" ] && command -v fzf &> /dev/null; then
  track=$(printf "%s\n" "${available_tracks[@]}" \
            | fzf --prompt "Choose the track to use" \
                  --height ~7 \
                  --layout=reverse-list \
                  || true)
  check_track "${track}"
  
  upload_binary=$(ask_yn_choice "${MAGENTA_BOLD}Publish APK (including associated changelog)?${RESET}")
  upload_store_assets=$(ask_yn_choice "${MAGENTA_BOLD}Publish Store assets (descriptions, images & screenshots)?${RESET}")
else
  track="${1:-"${default_track}"}"
  check_track "${track}"

  upload_binary=${2:-true}
  upload_store_assets=${3:-false}
fi

apk="${origin}/../android/app/build/outputs/apk/${build_type}/app-${build_type}.apk"

if [ -z "${CI:-}" ] && [ "${upload_binary}" = true ]; then
  warn "Ensure you have updated your '${BLUE}${build_type}${RESET}' build and updated '${GREEN}versionCode${RESET}'."
  grep -H --color=auto 'versionCode' "${origin}/../android/app/build.gradle"
  if [ -f "${apk}" ]; then
    echo "${apk} last modification date"
    echo -e "${GREEN}$(date -r "${apk}")${RESET}\n\n"
  fi
fi

[ "${upload_binary}" = false ] && [ "${upload_store_assets}" = false ] && warn "Neither binary nor assets will be published."

cd "$origin/../android"

bundle exec fastlane run validate_play_store_json_key

publish_apk "${apk}" "${track}"
