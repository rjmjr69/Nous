#!/usr/bin/env bash
# Observation helpers for the process-death host probe.
# A failed ADB/remote command must never be interpreted as proof of absence.

observe_app_process_state() {
  local package="$1"
  local observation=""

  if ! observation="$(ADB_TIMEOUT_SECONDS=3 adb shell sh -c '
    pidof "$1" >/dev/null 2>&1
    result=$?
    case "$result" in
      0) printf "PRESENT\\n" ;;
      1) printf "ABSENT\\n" ;;
      *) printf "ERROR:%s\\n" "$result" ;;
    esac
  ' sh "$package" 2>&1)"; then
    printf 'ERROR:ADB process-state command failed: %s\\n' "$observation"
    return 0
  fi

  observation="${observation//$'\\r'/}"
  case "$observation" in
    PRESENT|ABSENT) printf '%s\\n' "$observation" ;;
    *) printf 'ERROR:unexpected process-state response: %s\\n' "$observation" ;;
  esac
}

observe_result_file_state() {
  local package="$1"
  local directory="$2"
  local filename="$3"
  local listing=""

  # Listing the parent directory first makes a successful empty listing meaningful;
  # a timeout, run-as failure, or inaccessible directory remains an ERROR.
  if ! listing="$(ADB_TIMEOUT_SECONDS=3 adb shell run-as "$package" /system/bin/ls -1 "$directory" 2>&1)"; then
    printf 'ERROR:ADB result-directory listing failed: %s\\n' "$listing"
    return 0
  fi

  listing="${listing//$'\\r'/}"
  if grep -Fqx -- "$filename" <<<"$listing"; then
    printf 'PRESENT\\n'
  else
    printf 'ABSENT\\n'
  fi
}
