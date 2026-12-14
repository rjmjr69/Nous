#!/usr/bin/env bash
set -euo pipefail

ROOT="${GITHUB_WORKSPACE:-$(pwd)}"
test -f "$ROOT/AetherAI/settings.gradle.kts"
test -f "$ROOT/scripts/test-agent-process-death.sh"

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
