#!/usr/bin/env bash
set -euo pipefail

ADB_BIN="$(command -v adb)"
adb() {
  local seconds="${ADB_TIMEOUT_SECONDS:-10}"
  timeout --signal=TERM --kill-after=2s "${seconds}s" "$ADB_BIN" "$@"
}
# Polls use elapsed-time deadlines and each adb call has its own timeout in this child process.

PKG="${1:-com.aetherai.app}"
COMPONENT="$PKG/.agent.AgentCrashProbeService"
RUN_ID="$(python3 -c 'import uuid; print(uuid.uuid4())')"
NO_BACKUP="no_backup"
# ADB exit failures are not evidence that a process or file is absent.
source "$(dirname "${BASH_SOURCE[0]}")/agent-process-death-observations.sh"
FIRST_FILE="agent_process_death_probe_${RUN_ID}_first.result"
REPLAY_FILE="agent_process_death_probe_${RUN_ID}_replay.result"
CLEANUP_FILE="agent_process_death_probe_${RUN_ID}_cleanup.result"
LAUNCH_FILE="agent_process_death_probe_${RUN_ID}_launch.result"

cleanup_host() {
  set +e
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  adb shell run-as "$PKG" rm -f "$NO_BACKUP/$FIRST_FILE" "$NO_BACKUP/$REPLAY_FILE" "$NO_BACKUP/$CLEANUP_FILE" "$NO_BACKUP/$LAUNCH_FILE" >/dev/null 2>&1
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
  local deadline=$((SECONDS + 90))
  # Use a wall-clock deadline so per-command ADB timeouts cannot multiply the poll window.
  while (( SECONDS < deadline )); do
    if ADB_TIMEOUT_SECONDS=5 adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$LAUNCH_FILE" >/dev/null 2>&1; then
      local launch_result=""
      # File visibility can precede a completed adb read on a busy emulator. Retry
      # transient cat failures inside the same wall-clock deadline rather than exiting
      # under set -e or accepting an empty launch result.
      if ! launch_result="$(ADB_TIMEOUT_SECONDS=5 adb shell run-as "$PKG" /system/bin/cat "$NO_BACKUP/$LAUNCH_FILE" 2>/dev/null)"; then
        sleep 1
        continue
      fi
      if [[ -z "$launch_result" ]]; then
        sleep 1
        continue
      fi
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
  local activity_output
  if ! activity_output="$(ADB_TIMEOUT_SECONDS=60 adb shell am start -W -n "$PKG/.agent.AgentCrashProbeLauncherActivity" --es probe_action "$action" --es run_id "$RUN_ID" 2>&1)"; then
    echo "Unable to launch the debug-only foreground probe bridge: $activity_output" >&2
    capture_diagnostics
    return 1
  fi
  echo "$activity_output"
  wait_for_launcher
  local deadline=$((SECONDS + 60))
  local probe_pid=""
  while (( SECONDS < deadline )); do
    probe_pid="$(ADB_TIMEOUT_SECONDS=5 adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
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
  local deadline=$((SECONDS + 120))
  while (( SECONDS < deadline )); do
    if ADB_TIMEOUT_SECONDS=5 adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$file" >/dev/null 2>&1; then
      local result=""
      # A transient read timeout must not become a false empty result or terminate
      # the caller through set -e. Keep retrying only until the existing deadline.
      if result="$(ADB_TIMEOUT_SECONDS=5 adb shell run-as "$PKG" /system/bin/cat "$NO_BACKUP/$file" 2>/dev/null)" && [[ -n "$result" ]]; then
        printf '%s\n' "$result"
        return 0
      fi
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
FIRST_PID="$(ADB_TIMEOUT_SECONDS=5 adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
if [[ -z "$FIRST_PID" ]]; then
  echo "The first app process exited before the host force-stop." >&2
  exit 1
fi
echo "First app process PID: $FIRST_PID"

echo "[2/5] Force-stopping the complete app package from the host."
adb shell am force-stop "$PKG"
stop_deadline=$((SECONDS + 30))
process_state="PRESENT"
last_process_observation="not observed"
while (( SECONDS < stop_deadline )); do
  process_state="$(observe_app_process_state "$PKG")"
  case "$process_state" in
    ABSENT) break ;;
    PRESENT) last_process_observation="process is still present" ;;
    *) last_process_observation="$process_state" ;;
  esac
  sleep 1
done
if [[ "$process_state" != "ABSENT" ]]; then
  echo "Could not confirm that the app process stopped after force-stop: $last_process_observation" >&2
  capture_diagnostics
  exit 1
fi
# Confirm absence again after the polling loop; an ADB timeout or transport error is
# an observation failure, never a successful process-death assertion.
process_state="$(observe_app_process_state "$PKG")"
if [[ "$process_state" != "ABSENT" ]]; then
  echo "The app process absence could not be independently confirmed: $process_state" >&2
  capture_diagnostics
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
SECOND_PID="$(ADB_TIMEOUT_SECONDS=5 adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
if [[ -z "$SECOND_PID" || "$SECOND_PID" == "$FIRST_PID" ]]; then
  echo "The replay probe did not run in a newly created app process." >&2
  exit 1
fi
echo "Restarted app process PID: $SECOND_PID"

echo "[4/5] Stopping the probe process and cleaning only this isolated host-test run."
adb shell am force-stop "$PKG"
adb shell run-as "$PKG" rm -f "$NO_BACKUP/$FIRST_FILE" "$NO_BACKUP/$REPLAY_FILE" "$NO_BACKUP/$CLEANUP_FILE" "$NO_BACKUP/$LAUNCH_FILE" 
for result_file in "$FIRST_FILE" "$REPLAY_FILE" "$CLEANUP_FILE" "$LAUNCH_FILE"; do
  file_state="$(observe_result_file_state "$PKG" "$NO_BACKUP" "$result_file")"
  if [[ "$file_state" != "ABSENT" ]]; then
    echo "Could not confirm removal of isolated result file $result_file: $file_state" >&2
    capture_diagnostics
    exit 1
  fi
done

echo "[5/5] Process-death replay protection verified."
