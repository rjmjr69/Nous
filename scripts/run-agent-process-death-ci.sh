#!/usr/bin/env bash
set -euo pipefail

ROOT="$(pwd)"
ADB_BIN="$(command -v adb)"
adb() {
  local seconds="${ADB_TIMEOUT_SECONDS:-10}"
  timeout --signal=TERM --kill-after=2s "${seconds}s" "$ADB_BIN" "$@"
}
test -f "$ROOT/AetherAI/settings.gradle.kts"
test -f "$ROOT/scripts/test-agent-process-death.sh"

# Keep readiness, unlock, installation and test execution inside this single
# Bash process. The emulator action tears down the device when its script ends.
# Let the emulator action finish its own post-boot setup before probing ADB.
sleep 20
# Recover the host ADB daemon once if the emulator was left in an offline state.
ADB_TIMEOUT_SECONDS=10 adb kill-server >/dev/null 2>&1 || true
ADB_TIMEOUT_SECONDS=20 adb start-server
adb reconnect offline >/dev/null 2>&1 || true
adb devices -l || true
sleep 5
ready=false
for attempt in $(seq 1 120); do
  device_state="$(adb -s emulator-5554 get-state 2>/dev/null || true)"
  boot_state=""
  if [[ "$device_state" == "device" ]]; then
    boot_state="$(timeout --signal=TERM --kill-after=2s 5s adb -s emulator-5554 shell getprop sys.boot_completed 2>/dev/null | tr -cd '[:print:]' || true)"
  fi
  if [[ "$device_state" == "device" && "$boot_state" == "1" ]]; then
    ready=true
    break
  fi
  sleep 5
done

if [[ "$ready" != true ]]; then
  adb devices -l || true
  adb -s emulator-5554 logcat -d -v time -t 3000 2>/dev/null | tail -n 300 || true
  echo "Emulator did not become fully online; process-death test not executed." >&2
  exit 1
fi

unlocked=false
for attempt in $(seq 1 20); do
  if timeout --signal=TERM --kill-after=2s 10s adb -s emulator-5554 shell input keyevent 82 >/dev/null 2>&1; then
    unlocked=true
    break
  fi
  sleep 3
done
if [[ "$unlocked" != true ]]; then
  adb -s emulator-5554 logcat -d -v time -t 3000 2>/dev/null | tail -n 300 || true
  echo "Emulator input service remained unavailable after boot." >&2
  exit 1
fi

export ANDROID_SERIAL=emulator-5554
adb -s emulator-5554 shell settings put global window_animation_scale 0 || true
adb -s emulator-5554 shell settings put global transition_animation_scale 0 || true
adb -s emulator-5554 shell settings put global animator_duration_scale 0 || true

# The APK is assembled before emulator boot so Gradle cannot starve Android
# system services during app startup and the process-death probe.
apk="$(find "$ROOT/AetherAI/app/build/outputs/apk/full/debug" -maxdepth 1 -type f -name '*-full-debug.apk' -print -quit)"
if [[ ! -s "$apk" ]]; then
  echo "Full debug APK was not produced at the expected path: $apk" >&2
  exit 1
fi

# Android 15 can expose a ready-looking device before PackageManager/StorageManager
# are stable. Re-probe after compilation and retry installation without rebuilding.
installed=false
last_install_output=""
for attempt in $(seq 1 10); do
  device_state="$(adb -s emulator-5554 get-state 2>/dev/null || true)"
  if [[ "$device_state" == "device" ]]; then
    last_install_output="$(timeout --signal=TERM --kill-after=2s 5s adb -s emulator-5554 shell pm install-create 2>&1 || true)"
    if [[ "$last_install_output" == *Success* ]]; then
      session_id="$(sed -nE 's/.*\[([0-9]+)\].*/\1/p' <<< "$last_install_output")"
      if [[ -n "$session_id" ]]; then
        timeout --signal=TERM --kill-after=2s 5s adb -s emulator-5554 shell pm install-abandon "$session_id" >/dev/null 2>&1 || true
        if ADB_TIMEOUT_SECONDS=70 adb -s emulator-5554 install -r -t "$apk"; then
          installed=true
          break
        else
          last_install_output="adb install failed after PackageManager preflight succeeded."
        fi
      else
        last_install_output="PackageManager returned success without a parseable install session ID: $last_install_output"
      fi
    fi
  else
    last_install_output="ADB device state is '$device_state'."
    adb reconnect offline >/dev/null 2>&1 || true
  fi
  sleep 3
done

if [[ "$installed" != true ]]; then
  echo "Full debug APK installation did not become reliable after 10 attempts." >&2
  echo "Last install result: $last_install_output" >&2
  adb devices -l || true
  adb -s emulator-5554 logcat -d -v time -t 5000 2>/dev/null | tail -n 500 >&2 || true
  exit 1
fi
echo "Full debug APK installed after post-build PackageManager readiness verification."
mkdir -p "$ROOT/AetherAI/app/build/reports"
log_file="$ROOT/AetherAI/app/build/reports/agent-process-death-host.log"
if ! bash "$ROOT/scripts/test-agent-process-death.sh" com.aetherai.app > "$log_file" 2>&1; then
  cat "$log_file"
  exit 1
fi
cat "$log_file"
