#!/usr/bin/env bash
set -euo pipefail

ADB_BIN="$(command -v adb)"
adb() {
  local seconds="${ADB_TIMEOUT_SECONDS:-10}"
  timeout --signal=TERM --kill-after=2s "${seconds}s" "$ADB_BIN" "$@"
}
# All poll loops use elapsed-time deadlines (30/60/90/120 seconds) plus per-command ADB limits.

PKG="${1:-com.aetherai.app}"
COMPONENT="$PKG/.agent.AgentCrashProbeService"
RUN_ID="$(python3 -c 'import uuid; print(uuid.uuid4())')"
NO_BACKUP="no_backup"
FIRST_FILE="agent_process_death_probe_${RUN_ID}_first.result"
REPLAY_FILE="agent_process_death_probe_${RUN_ID}_replay.result"
CLEANUP_FILE="agent_process_death_probe_${RUN_ID}_cleanup.result"
LAUNCH_FILE="agent_process_death_probe_${RUN_ID}_launch.result"
SCHEDULER_PREPARE_FILE="agent_process_death_probe_${RUN_ID}_schedule_prepare.result"
SCHEDULER_VERIFY_FILE="agent_process_death_probe_${RUN_ID}_schedule_verify.result"
SCHEDULER_PREPARED=0
SCHEDULER_VERIFIED=0

cleanup_host() {
  set +e
  if [[ "$SCHEDULER_PREPARED" == "1" && "$SCHEDULER_VERIFIED" != "1" ]]; then
    echo "Attempting to restore the original scheduler policy after an interrupted host probe." >&2
    if start_probe cleanup >/dev/null 2>&1; then
      local cleanup_result
      cleanup_result="$(wait_for_result "$CLEANUP_FILE" 2>/dev/null)"
      echo "$cleanup_result" >&2
    fi
  fi
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  adb shell run-as "$PKG" rm -f "$NO_BACKUP/$FIRST_FILE" "$NO_BACKUP/$REPLAY_FILE" "$NO_BACKUP/$CLEANUP_FILE" "$NO_BACKUP/$LAUNCH_FILE" "$NO_BACKUP/$SCHEDULER_PREPARE_FILE" "$NO_BACKUP/$SCHEDULER_VERIFY_FILE" >/dev/null 2>&1
}
trap cleanup_host EXIT

capture_diagnostics() {
  echo "--- app process ---" >&2
  adb shell pidof "$PKG" >&2 || true
  echo "--- last Android ANR trace (including app main-thread stack) ---" >&2
  ADB_TIMEOUT_SECONDS=20 adb shell dumpsys activity lastanr 2>&1 | tail -n 500 >&2 || true
  echo "--- app process exit history ---" >&2
  local exit_info
  exit_info="$(ADB_TIMEOUT_SECONDS=20 adb shell dumpsys activity exit-info "$PKG" 2>&1 || true)"
  printf '%s\\n' "$exit_info" | tail -n 160 >&2
  # ApplicationExitInfo may retain a compressed process-start ANR trace even when
  # dumpsys activity lastanr reports no foreground ANR. Try to pull only the
  # Android-owned trace path reported for this package; failure is diagnostic-only.
  local trace_path
  trace_path="$(sed -n 's/.*trace=\\([^[:space:]]*\\.gz\\).*/\\1/p' <<< "$exit_info" | head -n 1)"
  if [[ "$trace_path" == /data/system/procexitstore/anr_*.gz ]]; then
    local trace_file="${TMPDIR:-/tmp}/nous-process-exit-${RUN_ID}.gz"
    echo "--- retained app process ANR trace: $trace_path ---" >&2
    if ADB_TIMEOUT_SECONDS=20 adb pull "$trace_path" "$trace_file" >&2; then
      if gzip -t "$trace_file" >/dev/null 2>&1; then
        echo "--- app process ANR stack (bounded excerpt) ---" >&2
        gzip -cd "$trace_file" | head -c 262144 | strings | head -n 240 >&2 || true
      else
        echo "Retrieved process-exit trace was not a valid gzip stream." >&2
      fi
    else
      echo "Process-exit ANR trace was not readable through adb; its path is retained above." >&2
    fi
    rm -f "$trace_file"
  fi
  echo "--- guest CPU and memory pressure ---" >&2
  adb shell cat /proc/pressure/cpu /proc/pressure/memory /proc/pressure/io 2>&1 | tail -n 80 >&2 || true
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
  # Use a wall-clock deadline: per-command ADB timeouts must not multiply the poll window.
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
  adb shell run-as "$PKG" rm -f "$NO_BACKUP/$LAUNCH_FILE" >/dev/null 2>&1 || true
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
while (( SECONDS < stop_deadline )); do
  if ! ADB_TIMEOUT_SECONDS=3 adb shell pidof "$PKG" >/dev/null 2>&1; then    break
  fi
  sleep 1
done
if ADB_TIMEOUT_SECONDS=3 adb shell pidof "$PKG" >/dev/null 2>&1; then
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
SECOND_PID="$(ADB_TIMEOUT_SECONDS=5 adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
if [[ -z "$SECOND_PID" || "$SECOND_PID" == "$FIRST_PID" ]]; then
  echo "The replay probe did not run in a newly created app process." >&2
  exit 1
fi
echo "Restarted app process PID: $SECOND_PID"

echo "[4/5] Stopping the probe process and cleaning only this isolated host-test run."
start_probe cleanup
cleanup_result="$(wait_for_result "$CLEANUP_FILE")"
echo "$cleanup_result"
assert_line "$cleanup_result" "status=CLEANED"
assert_line "$cleanup_result" "scheduler_restored=true"
adb shell am force-stop "$PKG"
adb shell run-as "$PKG" rm -f "$NO_BACKUP/$FIRST_FILE" "$NO_BACKUP/$REPLAY_FILE" "$NO_BACKUP/$CLEANUP_FILE" "$NO_BACKUP/$LAUNCH_FILE" 
if adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$FIRST_FILE" >/dev/null 2>&1; then
  echo "The isolated first-result file was not removed." >&2
  exit 1
fi
if adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$REPLAY_FILE" >/dev/null 2>&1; then
  echo "The isolated replay-result file was not removed." >&2
  exit 1
fi

echo "[5/8] Agent process-death replay protection verified."

echo "[6/8] Persist a heartbeat policy and pending reconciliation marker without scheduling work."
adb shell am force-stop "$PKG"
# Arm cleanup before the service can persist its test policy. If the probe process dies
# between the policy commit and result-file publication, EXIT cleanup still restores it.
SCHEDULER_PREPARED=1
start_probe schedule_prepare
scheduler_prepare_result="$(wait_for_result "$SCHEDULER_PREPARE_FILE")"
echo "$scheduler_prepare_result"
assert_line "$scheduler_prepare_result" "status=PENDING"
assert_line "$scheduler_prepare_result" "pending=true"
PREPARE_PID="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
if [[ -z "$PREPARE_PID" ]]; then
  echo "The scheduler preparation process exited before force-stop." >&2
  exit 1
fi

echo "[7/8] Force-stop the app and relaunch; Application startup must reconcile WorkManager."
adb shell am force-stop "$PKG"
scheduler_stop_deadline=$((SECONDS + 30))
while (( SECONDS < scheduler_stop_deadline )); do
  if ! ADB_TIMEOUT_SECONDS=3 adb shell pidof "$PKG" >/dev/null 2>&1; then break; fi
  sleep 1
done
if adb shell pidof "$PKG" >/dev/null 2>&1; then
  echo "The scheduler preparation process survived force-stop." >&2
  exit 1
fi
start_probe schedule_verify
scheduler_verify_result="$(wait_for_result "$SCHEDULER_VERIFY_FILE")"
echo "$scheduler_verify_result"
assert_line "$scheduler_verify_result" "status=SUCCEEDED"
assert_line "$scheduler_verify_result" "pending=false"
assert_line "$scheduler_verify_result" "policy_enabled=true"
assert_line "$scheduler_verify_result" "interval_minutes=15"
SCHEDULER_VERIFIED=1
if [[ "$scheduler_verify_result" != *"work_state=ENQUEUED"* && "$scheduler_verify_result" != *"work_state=RUNNING"* ]]; then
  echo "Expected an enqueued or running periodic heartbeat after process restart:" >&2
  echo "$scheduler_verify_result" >&2
  exit 1
fi
VERIFY_PID="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
if [[ -z "$VERIFY_PID" || "$VERIFY_PID" == "$PREPARE_PID" ]]; then
  echo "Scheduler recovery did not run in a new app process." >&2
  exit 1
fi

echo "[8/8] Scheduler recovery verified; original policy restored and host probe files cleaned on exit."
