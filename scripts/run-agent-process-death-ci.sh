#!/usr/bin/env bash
set -euo pipefail

ROOT="${GITHUB_WORKSPACE:-$(pwd)}"
test -f "$ROOT/AetherAI/settings.gradle.kts"
test -f "$ROOT/scripts/test-agent-process-death.sh"

# The emulator action executes each script line separately. Keep readiness,
# unlock, and device operations in this single Bash process.
ready=false
for attempt in $(seq 1 120); do
  adb reconnect device >/dev/null 2>&1 || true
  device_state="$(adb devices | awk '$1 == "emulator-5554" {print $2; exit}')"
  boot_state=""
  if [[ "$device_state" == "device" ]]; then
    boot_state="$(adb -s emulator-5554 shell getprop sys.boot_completed 2>/dev/null || true)"
    boot_state="${boot_state//# Android 15 can expose the package-manager Binder before StorageManager is ready.
# Probe the actual install-session path, then abandon the empty session before APK install.
storage_ready=false
last_install_session_output=""
for attempt in $(seq 1 60); do
  # A package-manager Binder call can hang while StorageManager is starting.
  # Bound every probe so the readiness loop itself always makes progress.
  if last_install_session_output="$(timeout --signal=TERM --kill-after=2s 5s adb shell pm install-create 2>&1)" && [[ "$last_install_session_output" == *Success* ]]; then
    session_id="$(sed -nE 's/.*\[([0-9]+)\].*/\1/p' <<<"$last_install_session_output")"
    if [[ -n "$session_id" ]]; then
      timeout --signal=TERM --kill-after=2s 5s adb shell pm install-abandon "$session_id" >/dev/null 2>&1 || true
      storage_ready=true
      break
    fi
    last_install_session_output="Success response did not include a parseable session ID: $last_install_session_output"
  fi
  sleep 2
done

if [[ "$storage_ready" != true ]]; then
  echo "Android package installer/storage services did not become ready for install-session creation." >&2
  echo "Last pm install-create output: ${last_install_session_output:-<none>}" >&2
  adb logcat -d -v time -t 3000 2>/dev/null | tail -n 300 >&2 || true
  exit 1
fi
echo "Android package installer and storage services are ready."

bash "$ROOT/AetherAI/gradlew" -p "$ROOT/AetherAI" installFullDebug -PnousHostEmulator=true --no-daemon --console=plain --stacktrace
mkdir -p "$ROOT/AetherAI/app/build/reports"
log_file="$ROOT/AetherAI/app/build/reports/agent-process-death-host.log"
if ! bash "$ROOT/scripts/test-agent-process-death.sh" com.aetherai.app > "$log_file" 2>&1; then
  cat "$log_file"
  exit 1
fi
cat "$log_file"
\\r'/}"
  fi
  if [[ "$device_state" == "device" && "$boot_state" == "1" ]]; then ready=true; break; fi
  sleep 5
done
if [[ "$ready" != true ]]; then
  adb devices -l || true
  adb logcat -d -v time -t 3000 2>/dev/null | tail -n 300 || true
  echo "Emulator did not become fully online; process-death test not executed." >&2
  exit 1
fi
unlocked=false
for attempt in $(seq 1 20); do
  if adb -s emulator-5554 shell input keyevent 82 >/dev/null 2>&1; then unlocked=true; break; fi
  sleep 3
done
if [[ "$unlocked" != true ]]; then
  adb logcat -d -v time -t 3000 2>/dev/null | tail -n 300 || true
  echo "Emulator input service remained unavailable after boot." >&2
  exit 1
fi
adb -s emulator-5554 shell settings put global window_animation_scale 0 || true
adb -s emulator-5554 shell settings put global transition_animation_scale 0 || true
adb -s emulator-5554 shell settings put global animator_duration_scale 0 || true

# Android 15 can expose the package-manager Binder before StorageManager is ready.
# Probe the actual install-session path, then abandon the empty session before APK install.
storage_ready=false
last_install_session_output=""
for attempt in $(seq 1 60); do
  # A package-manager Binder call can hang while StorageManager is starting.
  # Bound every probe so the readiness loop itself always makes progress.
  if last_install_session_output="$(timeout --signal=TERM --kill-after=2s 5s adb shell pm install-create 2>&1)" && [[ "$last_install_session_output" == *Success* ]]; then
    session_id="$(sed -nE 's/.*\[([0-9]+)\].*/\1/p' <<<"$last_install_session_output")"
    if [[ -n "$session_id" ]]; then
      timeout --signal=TERM --kill-after=2s 5s adb shell pm install-abandon "$session_id" >/dev/null 2>&1 || true
      storage_ready=true
      break
    fi
    last_install_session_output="Success response did not include a parseable session ID: $last_install_session_output"
  fi
  sleep 2
done

if [[ "$storage_ready" != true ]]; then
  echo "Android package installer/storage services did not become ready for install-session creation." >&2
  echo "Last pm install-create output: ${last_install_session_output:-<none>}" >&2
  adb logcat -d -v time -t 3000 2>/dev/null | tail -n 300 >&2 || true
  exit 1
fi
echo "Android package installer and storage services are ready."

bash "$ROOT/AetherAI/gradlew" -p "$ROOT/AetherAI" installFullDebug -PnousHostEmulator=true --no-daemon --console=plain --stacktrace
mkdir -p "$ROOT/AetherAI/app/build/reports"
log_file="$ROOT/AetherAI/app/build/reports/agent-process-death-host.log"
if ! bash "$ROOT/scripts/test-agent-process-death.sh" com.aetherai.app > "$log_file" 2>&1; then
  cat "$log_file"
  exit 1
fi
cat "$log_file"
