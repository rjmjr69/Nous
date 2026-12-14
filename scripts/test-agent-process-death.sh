#!/usr/bin/env bash
set -euo pipefail

ADB_BIN="$(command -v adb)"
adb() {
  local seconds="${ADB_TIMEOUT_SECONDS:-10}"
  timeout --signal=TERM --kill-after=2s "${seconds}s" "$ADB_BIN" "$@"
}

PKG="${1:-com.aetherai.app}"
COMPONENT="$PKG/.agent.AgentCrashProbeService"
RUN_ID="$(python3 -c 'import uuid; print(uuid.uuid4())')"
NO_BACKUP="no_backup"
FIRST_FILE="agent_process_death_probe_${RUN_ID}_first.result"
REPLAY_FILE="agent_process_death_probe_${RUN_ID}_replay.result"
CLEANUP_FILE="agent_process_death_probe_${RUN_ID}_cleanup.result"
LAUNCH_FILE="agent_process_death_probe_${RUN_ID}_launch.result"
JOURNAL_FILE="agent_process_death_probe_${RUN_ID}.json"
COUNTER_FILE="agent_process_death_probe_${RUN_ID}.count"

cleanup_host() {
  set +e
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  adb shell run-as "$PKG" rm -f "$NO_BACKUP/$FIRST_FILE" "$NO_BACKUP/$REPLAY_FILE" "$NO_BACKUP/$CLEANUP_FILE" "$NO_BACKUP/$LAUNCH_FILE" "$NO_BACKUP/$JOURNAL_FILE" "$NO_BACKUP/$COUNTER_FILE" >/dev/null 2>&1
}
trap cleanup_host EXIT

capture_diagnostics() {
  echo "--- app process ---" >&2
  adb shell pidof "$PKG" >&2 || true
  echo "--- service state ---" >&2
  adb shell dumpsys activity services "$COMPONENT" 2>&1 | tail -n 100 >&2 || true
  echo "--- resumed activity state ---" >&2
  adb shell dumpsys activity activities 2>&1 | grep -E "mResumedActivity|topResumedActivity|ResumedActivity" | tail -n 30 >&2 || true
  echo "--- app no_backup directory ---" >&2
  adb shell run-as "$PKG" /system/bin/ls -la "$NO_BACKUP" >&2 || true
  echo "--- crash-probe logcat ---" >&2
  adb logcat -d -v time -t 5000 2>/dev/null | grep -E "AndroidRuntime|ActivityTaskManager|ActivityManager|MainActivity|AgentCrashProbeService|FATAL EXCEPTION|Process: $PKG|Permission Denial|Unable to start service|agent_crash_probe" | tail -n 300 >&2 || true
}

wait_for_launcher() {
  local attempt
  for attempt in $(seq 1 30); do
    if adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$LAUNCH_FILE" >/dev/null 2>&1; then
      local launch_result
      launch_result="$(adb shell run-as "$PKG" /system/bin/cat "$NO_BACKUP/$LAUNCH_FILE")"
      echo "$launch_result"
      if ! grep -qx "status=STARTED" <<<"$launch_result"; then
        echo "The foreground launcher could not start the probe service." >&2
        capture_diagnostics
        return 1
      fi
      return 0
    fi
    sleep 1
  done
  echo "Timed out waiting for the foreground probe launcher result." >&2
  capture_diagnostics
  return 1
}

start_probe() {
  local action="$1"
  local action_result
  case "$action" in
    first) action_result="$FIRST_FILE" ;;
    replay) action_result="$REPLAY_FILE" ;;
    *) echo "Unsupported process-death probe action: $action" >&2; return 1 ;;
  esac
  # A previous launch result must never satisfy the next process handshake.
  adb shell run-as "$PKG" /system/bin/rm -f "$NO_BACKUP/$LAUNCH_FILE" "$NO_BACKUP/$action_result"
  local activity_output
  if ! activity_output="$(adb shell am start -n "$PKG/.agent.AgentCrashProbeLauncherActivity" --es probe_action "$action" --es run_id "$RUN_ID" 2>&1)"; then
    echo "Unable to launch the debug-only foreground probe bridge: $activity_output" >&2
    capture_diagnostics
    return 1
  fi
  echo "$activity_output"
  wait_for_launcher
  local attempt
  local probe_pid=""
  for attempt in $(seq 1 30); do
    probe_pid="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\\r' || true)"
    if [[ -n "$probe_pid" ]]; then break; fi
    sleep 1
  done
  if [[ -z "$probe_pid" ]]; then
    echo "Foreground launcher accepted the request but the app process did not start." >&2
    capture_diagnostics
    return 1
  fi
  echo "Probe process PID: $probe_pid"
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
FIRST_PID="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\\r' || true)"
if [[ -z "$FIRST_PID" ]]; then
  echo "The first app process exited before the host force-stop." >&2
  exit 1
fi
echo "First app process PID: $FIRST_PID"

echo "[2/5] Force-stopping the complete app package from the host."
adb shell am force-stop "$PKG"
for attempt in $(seq 1 30); do
  if ! adb shell pidof "$PKG" >/dev/null 2>&1; then
    break
  fi
  sleep 1
done
if adb shell pidof "$PKG" >/dev/null 2>&1; then
  echo "The app process survived force-stop." >&2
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
SECOND_PID="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\\r' || true)"
if [[ -z "$SECOND_PID" || "$SECOND_PID" == "$FIRST_PID" ]]; then
  echo "The replay probe did not run in a newly created app process." >&2
  exit 1
fi
echo "Restarted app process PID: $SECOND_PID"

echo "[4/5] Stopping the probe process and cleaning only this isolated host-test run."
adb shell am force-stop "$PKG"
adb shell run-as "$PKG" rm -f "$NO_BACKUP/$FIRST_FILE" "$NO_BACKUP/$REPLAY_FILE" "$NO_BACKUP/$CLEANUP_FILE" "$NO_BACKUP/$LAUNCH_FILE" "$NO_BACKUP/$JOURNAL_FILE" "$NO_BACKUP/$COUNTER_FILE"
if adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$FIRST_FILE" >/dev/null 2>&1; then
  echo "The isolated first-result file was not removed." >&2
  exit 1
fi
if adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$REPLAY_FILE" >/dev/null 2>&1; then
  echo "The isolated replay-result file was not removed." >&2
  exit 1
fi

echo "[5/5] Process-death replay protection verified."
