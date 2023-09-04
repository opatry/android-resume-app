#!/usr/bin/env bash

RESET="\033[0m"
RED="\033[0;31m"
RED_BOLD="\033[1;31m"
GREEN="\033[0;32m"
GREEN_BOLD="\033[1;32m"
YELLOW="\033[0;33m"
YELLOW_BOLD="\033[1;33m"
BLUE="\033[0;34m"
BLUE_BOLD="\033[1;34m"
PURPLE="\033[0;35m"
PURPLE_BOLD="\033[1;35m"

function step_done()
{
  echo -e " ✅  Done\n"
}

function step_error()
{
  echo -e " ❌  ${RED_BOLD}Error${RESET} ($1)\n"
  exit 1
}

function step()
{
  echo -e " 🏃 $1"
}

function info()
{
  echo -e " ℹ️  $1"
}

function warn()
{
  echo -e "⚠️ $1"
}
