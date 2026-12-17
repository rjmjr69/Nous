#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
source "$ROOT/lib/android-emulator-readiness.sh"

state_reads=0
online_after=3
reconnect_calls=0
sleep() { :; }
adb() {
  if [[ "$1" == "reconnect" && "$2" == "offline" ]]; then
    reconnect_calls=$((reconnect_calls + 1))
    return 0
  fi
  if [[ "$1" == "-s" && "$3" == "get-state" ]]; then
    state_reads=$((state_reads + 1))
    if (( state_reads >= online_after )); then printf 'device\n'; else printf 'offline\n'; fi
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
[[ "$reconnect_calls" -ge 1 ]] || { echo "Expected offline reconnect to be attempted." >&2; exit 1; }

state_reads=0
online_after=99
reconnect_calls=0
ADB_BOOT_ATTEMPTS=3
if wait_for_android_emulator emulator-5554; then
  echo "Unexpectedly accepted an emulator that never became ready." >&2
  exit 1
fi

echo "Emulator ADB readiness recovery policy tests passed."
