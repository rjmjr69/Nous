#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
source "$ROOT/lib/android-emulator-readiness.sh"

test_tmp="$(mktemp -d)"
trap 'rm -rf "$test_tmp"' EXIT
printf '0\n' > "$test_tmp/state_reads"
printf '0\n' > "$test_tmp/reconnect_calls"
online_after=3
sleep() { :; }
adb() {
  if [[ "$1" == "reconnect" && "$2" == "offline" ]]; then
    local count
    count="$(cat "$test_tmp/reconnect_calls")"
    printf '%s\n' "$((count + 1))" > "$test_tmp/reconnect_calls"
    return 0
  fi
  if [[ "$1" == "-s" && "$3" == "get-state" ]]; then
    local count
    count="$(cat "$test_tmp/state_reads")"
    count=$((count + 1))
    printf '%s\n' "$count" > "$test_tmp/state_reads"
    if (( count >= online_after )); then printf 'device\n'; else printf 'offline\n'; fi
    return 0
  fi
  if [[ "$1" == "-s" && "$3" == "shell" && "$4" == "getprop" && "$5" == "sys.boot_completed" ]]; then
    printf '1\n'
    return 0
  fi
  return 0
}

ADB_BOOT_ATTEMPTS=5
ADB_BOOT_SLEEP_SECONDS=0
ADB_RECONNECT_EVERY=1
if ! wait_for_android_emulator emulator-5554; then
  echo "Expected emulator readiness after ADB reconnect." >&2
  exit 1
fi
[[ "$(cat "$test_tmp/reconnect_calls")" -ge 1 ]] || {
  echo "Expected offline reconnect to be attempted." >&2
  exit 1
}

printf '0\n' > "$test_tmp/state_reads"
printf '0\n' > "$test_tmp/reconnect_calls"
online_after=99
ADB_BOOT_ATTEMPTS=3
if wait_for_android_emulator emulator-5554; then
  echo "Unexpectedly accepted an emulator that never became ready." >&2
  exit 1
fi

echo "Emulator ADB readiness recovery policy tests passed."
