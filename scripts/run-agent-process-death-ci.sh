#!/usr/bin/env bash
set -euo pipefail

ROOT="$(pwd)"
ADB_BIN="$(command -v adb)"
adb() {
  local seconds="${ADB_TIMEOUT_SECONDS:-10}"
  timeout --signal=TERM --kill-after=2s "${seconds}s" "$ADB_BIN" "$@"
}
source "$ROOT/scripts/lib/android-emulator-readiness.sh"
test -f "$ROOT/AetherAI/settings.gradle.kts"
test -f "$ROOT/scripts/test-agent-process-death.sh"

# Keep readiness, unlock, installation and test execution inside this single
# Bash process. The emulator action tears down the device when its script ends.
# The emulator action owns the ADB server. Do not kill/restart it here:
# doing so can detach the booted emulator and destabilize Android system services.
# Recover transient offline ADB transports without killing the emulator-owned server.
if ! wait_for_android_emulator emulator-5554; then
  adb devices -l || true
  adb -s emulator-5554 logcat -d -v time -t 3000 2>/dev/null | tail -n 300 || true
  echo "Emulator did not become fully online after ADB reconnect attempts; process-death test not executed." >&2
  exit 1
fi

unlocked=false
for attempt in $(seq 1 20); do
  if ADB_TIMEOUT_SECONDS=10 adb -s emulator-5554 shell input keyevent 82 >/dev/null 2>&1; then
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

cd "$ROOT/AetherAI"
# Assemble separately from device installation. Gradle's install task has no retry
# boundary if Android's package service drops while the APK is being built.
bash ./gradlew assembleLiteDebug --project-prop=nousHostEmulator=true --no-daemon --console=plain --stacktrace
apk="$(find "$ROOT/AetherAI/app/build/outputs/apk/lite/debug" -maxdepth 1 -type f -name '*-lite-debug.apk' -print -quit)"
if [[ ! -s "$apk" ]]; then
  echo "Lite debug APK was not produced at the expected path: $apk" >&2
  exit 1
fi

# Derive the debug package from AGP's output metadata instead of assuming the
# release applicationId. Product-flavor and build-type suffixes are composed by
# AGP; this keeps the process-death harness aligned with the exact APK installed.
metadata_file="$ROOT/AetherAI/app/build/outputs/apk/lite/debug/output-metadata.json"
if [[ ! -s "$metadata_file" ]]; then
  echo "Lite debug output metadata is missing: $metadata_file" >&2
  exit 1
fi
package_id="$(jq -r '.applicationId // empty' "$metadata_file")"
if [[ -z "$package_id" ]]; then
  echo "Could not derive the Lite debug applicationId from $metadata_file" >&2
  cat "$metadata_file" >&2
  exit 1
fi
# A debug preview must remain side-by-side installable with the release app.
# This assertion intentionally fails if the debug suffix is removed.
if [[ "$package_id" == "com.aetherai.app.lite" || "$package_id" != com.aetherai.app.lite.* ]]; then
  echo "Lite debug applicationId is not isolated from the release package: $package_id" >&2
  exit 1
fi
# Use the resolved debug ID for every package-manager, launcher and run-as operation below.
echo "Derived Lite debug applicationId from AGP metadata: $package_id"

# Android 15 can expose a ready-looking device before PackageManager/StorageManager
# are stable. Re-probe after compilation and retry installation without rebuilding.
installed=false
last_install_output=""
for attempt in $(seq 1 3); do
  device_state="$(adb -s emulator-5554 get-state 2>/dev/null || true)"
  if [[ "$device_state" == "device" ]]; then
    last_install_output="$(timeout --signal=TERM --kill-after=2s 45s adb -s emulator-5554 shell pm install-create 2>&1 || true)"
    if [[ "$last_install_output" == *Success* ]]; then
      session_id="$(sed -nE 's/.*\[([0-9]+)\].*/\1/p' <<< "$last_install_output")"
      if [[ -n "$session_id" ]]; then
        timeout --signal=TERM --kill-after=2s 5s adb -s emulator-5554 shell pm install-abandon "$session_id" >/dev/null 2>&1 || true
        if ADB_TIMEOUT_SECONDS=120 adb -s emulator-5554 install -r -t "$apk"; then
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
  echo "Lite debug APK installation did not become reliable after 3 bounded attempts." >&2
  echo "Last install result: $last_install_output" >&2
  adb devices -l || true
  adb -s emulator-5554 logcat -d -v time -t 5000 2>/dev/null | tail -n 500 >&2 || true
  exit 1
fi
echo "Lite debug APK installed after post-build PackageManager readiness verification."
mkdir -p "$ROOT/AetherAI/app/build/reports"
log_file="$ROOT/AetherAI/app/build/reports/agent-process-death-host.log"
if ! bash "$ROOT/scripts/test-agent-process-death.sh" "$package_id" > "$log_file" 2>&1; then
  cat "$log_file"
  exit 1
fi
cat "$log_file"
