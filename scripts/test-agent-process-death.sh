#!/usr/bin/env bash
set -euo pipefail

# CI pins the process-death device to API 30 AOSP ATD. API 35 default images
# repeatedly failed PackageManager install preflight before the app could run.

PKG="${1:-com.aetherai.app}"
COMPONENT="$PKG/.agent.AgentCrashProbeService"
RUN_ID="$(python3 -c 'import uuid; print(uuid.uuid4())')"
ADB_BIN="$(command -v adb)"
TIMEOUT_BIN=""
for candidate in "$(command -v timeout || true)" "$(command -v gtimeout || true)"; do
  [[ -n "$candidate" ]] || continue
  if "$candidate" --signal=TERM --kill-after=2s 1s true >/dev/null 2>&1; then
    TIMEOUT_BIN="$candidate"
    break
  fi
done
if [[ -z "$TIMEOUT_BIN" ]]; then
  echo "A compatible timeout utility (GNU coreutils timeout or gtimeout) is required for bounded ADB operations." >&2
  exit 2
fi
adb() {
  local seconds="${ADB_TIMEOUT_SECONDS:-10}"
  "$TIMEOUT_BIN" --signal=TERM --kill-after=2s "${seconds}s" "$ADB_BIN" "$@"
}

# Return PRESENT or ABSENT only after a successful ADB round-trip. Any timeout,
# transport failure, unexpected output or run-as failure is an explicit ERROR.
probe_file_state() {
  local file="$1"
  local output
  if output="$(adb shell run-as "$PKG" /system/bin/ls "$NO_BACKUP/$file" 2>&1)"; then
    printf 'PRESENT\n'
  elif grep -qi 'No such file or directory' <<<"$output"; then
    printf 'ABSENT\n'
  else
    printf 'ERROR: unexpected probe response or ADB failure: %s\n' "$output"
  fi
}
NO_BACKUP="no_backup"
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
  local attempt
  # Emulator images can spend over a minute starting system UI/telephony after boot.
  # Give the foreground probe bridge a bounded 90-second window before declaring a failure.
  for attempt in $(seq 1 90); do
    local launch_state
    launch_state="$(probe_file_state "$LAUNCH_FILE")"
    if [[ "$launch_state" == ERROR:* ]]; then
      echo "Could not verify foreground launcher result: $launch_state" >&2
      capture_diagnostics
      return 1
    fi
    if [[ "$launch_state" == "PRESENT" ]]; then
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
  local activity_output
  if ! activity_output="$(ADB_TIMEOUT_SECONDS=60 adb shell am start -W -n "$PKG/.agent.AgentCrashProbeLauncherActivity" --es probe_action "$action" --es run_id "$RUN_ID" 2>&1)"; then
    echo "Unable to launch the debug-only foreground probe bridge: $activity_output" >&2
    capture_diagnostics
    return 1
  fi
  echo "$activity_output"
  wait_for_launcher
  local attempt
  local probe_pid=""
  for attempt in $(seq 1 60); do
    probe_pid="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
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
      # A result-file read can time out after the existence probe succeeds. Do not
      # turn a failed cat into an empty successful command-substitution result.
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
FIRST_PID="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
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
SECOND_PID="$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
if [[ -z "$SECOND_PID" || "$SECOND_PID" == "$FIRST_PID" ]]; then
  echo "The replay probe did not run in a newly created app process." >&2
  exit 1
fi
echo "Restarted app process PID: $SECOND_PID"

echo "[4/5] Stopping the probe process and cleaning only this isolated host-test run."
adb shell am force-stop "$PKG"
adb shell run-as "$PKG" rm -f "$NO_BACKUP/$FIRST_FILE" "$NO_BACKUP/$REPLAY_FILE" "$NO_BACKUP/$CLEANUP_FILE" "$NO_BACKUP/$LAUNCH_FILE" 
FIRST_FILE_STATE="$(probe_file_state "$FIRST_FILE")"
if [[ "$FIRST_FILE_STATE" != "ABSENT" ]]; then
  echo "The isolated first-result file removal was not confirmed: $FIRST_FILE_STATE" >&2
  exit 1
fi
REPLAY_FILE_STATE="$(probe_file_state "$REPLAY_FILE")"
if [[ "$REPLAY_FILE_STATE" != "ABSENT" ]]; then
  echo "The isolated replay-result file removal was not confirmed: $REPLAY_FILE_STATE" >&2
  exit 1
fi

echo "[5/5] Process-death replay protection verified."
