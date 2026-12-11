#!/usr/bin/env bash
set -euo pipefail

PKG="${1:-com.aetherai.app}"
COMPONENT="$PKG/.agent.AgentCrashProbeService"
RUN_ID="$(python3 -c 'import uuid; print(uuid.uuid4())')"
NO_BACKUP="no_backup"
FIRST_FILE="agent_process_death_probe_${RUN_ID}_first.result"
REPLAY_FILE="agent_process_death_probe_${RUN_ID}_replay.result"
CLEANUP_FILE="agent_process_death_probe_${RUN_ID}_cleanup.result"

cleanup_host() {
  set +e
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  adb shell run-as "$PKG" /system/bin/sh -c "rm -f $NO_BACKUP/agent_process_death_probe_${RUN_ID}*" >/dev/null 2>&1
}
trap cleanup_host EXIT

capture_diagnostics() {
  echo "--- crash-probe process ---" >&2
  adb shell pidof "$PKG:agent_crash_probe" >&2 || true
  echo "--- service state ---" >&2
  adb shell dumpsys activity services "$COMPONENT" 2>&1 | tail -n 100 >&2 || true
  echo "--- resumed activity state ---" >&2
  adb shell dumpsys activity activities 2>&1 | grep -E "mResumedActivity|topResumedActivity|ResumedActivity" | tail -n 30 >&2 || true
  echo "--- app no_backup directory ---" >&2
  adb shell run-as "$PKG" /system/bin/ls -la "$NO_BACKUP" >&2 || true
  echo "--- crash-probe logcat ---" >&2
  adb logcat -d -v time -t 5000 2>/dev/null | grep -E "AndroidRuntime|ActivityTaskManager|ActivityManager|MainActivity|AgentCrashProbeService|FATAL EXCEPTION|Process: $PKG|Permission Denial|Unable to start service|agent_crash_probe" | tail -n 300 >&2 || true
}

start_probe() {
  local action="$1"
  local service_output
  # Android 15+ restricts background service starts. Bring the app to the
  # foreground before each shell-triggered service start; the host remains
  # outside the app process and can still force-stop the entire package.
  local activity_output
  if ! activity_output="$(adb shell am start -n "$PKG/.MainActivity" 2>&1)"; then
    echo "Unable to request NOUS MainActivity launch: $activity_output" >&2
    capture_diagnostics
    return 1
  fi
  echo "$activity_output"
  local activity_ready=false
  local attempt
  for attempt in $(seq 1 90); do
    local resumed_state
    resumed_state="$(adb shell dumpsys activity activities 2>/dev/null | grep -E "mResumedActivity|topResumedActivity|ResumedActivity" || true)"
    if grep -Fq "$PKG/.MainActivity" <<<"$resumed_state"; then
      activity_ready=true
      break
    fi
    sleep 1
  done
  if [[ "$activity_ready" != true ]]; then
    echo "MainActivity did not become the resumed foreground activity within 90 seconds." >&2
    capture_diagnostics
    return 1
  fi
  echo "MainActivity is resumed; starting the host-controlled probe."
  if ! service_output="$(adb shell am startservice -n "$COMPONENT" --es probe_action "$action" --es run_id "$RUN_ID" 2>&1)"; then
    echo "Unable to start the debug-only crash-probe service:" >&2
    echo "$service_output" >&2
    capture_diagnostics
    return 1
  fi
  echo "$service_output"
  echo "Probe process PID: $(adb shell pidof "$PKG:agent_crash_probe" | tr -d '\\r')"
}

wait_for_result() {
  local file="$1"
  local attempt
  for attempt in $(seq 1 120); do
    if adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$file" >/dev/null 2>&1; then
      adb shell run-as "$PKG" /system/bin/cat "$NO_BACKUP/$file"
      return 0
    fi
    sleep 1
  done
  echo "Timed out waiting for $file" >&2
  capture_diagnostics
  return 1
}

assert_line() {
  local result="$1"
  local expected="$2"
  if ! grep -qx "$expected" <<<"$result"; then
    echo "Expected '$expected' in result:" >&2
    echo "$result" >&2
    return 1
  fi
}

echo "[1/5] Starting first app process and consequential handler."
start_probe first
first_result="$(wait_for_result "$FIRST_FILE")"
echo "$first_result"
assert_line "$first_result" "status=SUCCEEDED"
assert_line "$first_result" "state=DISPATCH_STARTED"
assert_line "$first_result" "handler_count=1"
assert_line "$first_result" "review_count=1"
FIRST_PID="$(adb shell pidof "$PKG:agent_crash_probe" | tr -d '\\r')"
if [[ -z "$FIRST_PID" ]]; then
  echo "The first crash-probe process exited before the host force-stop." >&2
  exit 1
fi
echo "First app process PID: $FIRST_PID"

echo "[2/5] Force-stopping the complete app package from the host."
adb shell am force-stop "$PKG"
for attempt in $(seq 1 30); do
  if ! adb shell pidof "$PKG:agent_crash_probe" >/dev/null 2>&1; then
    break
  fi
  sleep 1
done
if adb shell pidof "$PKG:agent_crash_probe" >/dev/null 2>&1; then
  echo "The isolated crash-probe process survived force-stop." >&2
  exit 1
fi

echo "[3/5] Starting a fresh app process and attempting the same task/step."
start_probe replay
replay_result="$(wait_for_result "$REPLAY_FILE")"
echo "$replay_result"
assert_line "$replay_result" "status=UNAVAILABLE"
assert_line "$replay_result" "state=DISPATCH_STARTED"
assert_line "$replay_result" "handler_count=1"
assert_line "$replay_result" "review_count=1"
assert_line "$replay_result" "replay=true"
SECOND_PID="$(adb shell pidof "$PKG:agent_crash_probe" | tr -d '\\r')"
if [[ -z "$SECOND_PID" || "$SECOND_PID" == "$FIRST_PID" ]]; then
  echo "The replay probe did not run in a newly created app process." >&2
  exit 1
fi
echo "Restarted app process PID: $SECOND_PID"

echo "[4/5] Cleaning only the isolated per-run journal and counter."
start_probe cleanup
cleanup_result="$(wait_for_result "$CLEANUP_FILE")"
echo "$cleanup_result"
assert_line "$cleanup_result" "status=CLEANED"

echo "[5/5] Process-death replay protection verified."
