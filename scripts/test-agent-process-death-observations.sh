#!/usr/bin/env bash
set -euo pipefail

source "$(dirname "${BASH_SOURCE[0]}")/agent-process-death-observations.sh"

MOCK_ADB_MODE=""
adb() {
  case "$MOCK_ADB_MODE" in
    process_absent) printf 'ABSENT\\n' ;;
    process_present) printf 'PRESENT\\n' ;;
    process_error) printf 'device offline\\n' >&2; return 1 ;;
    process_timeout) return 124 ;;
    process_unknown) printf 'unexpected\\n' ;;
    file_present) printf 'first.result\\nsecond.result\\n' ;;
    file_absent) printf 'another.result\\n' ;;
    file_error) printf 'run-as failed\\n' >&2; return 1 ;;
    file_timeout) return 124 ;;
    *) echo "Unexpected mock mode: $MOCK_ADB_MODE" >&2; return 2 ;;
  esac
}

assert_equals() {
  local expected="$1" actual="$2" label="$3"
  if [[ "$actual" != "$expected" ]]; then
    echo "$label: expected '$expected', got '$actual'" >&2
    exit 1
  fi
}

MOCK_ADB_MODE=process_absent
assert_equals ABSENT "$(observe_app_process_state com.aetherai.app)" "confirmed absent process"
MOCK_ADB_MODE=process_present
assert_equals PRESENT "$(observe_app_process_state com.aetherai.app)" "present process"
MOCK_ADB_MODE=process_timeout
[[ "$(observe_app_process_state com.aetherai.app)" == ERROR:* ]] || {
  echo "ADB timeout was incorrectly treated as process absence" >&2
  exit 1
}
MOCK_ADB_MODE=process_error
[[ "$(observe_app_process_state com.aetherai.app)" == ERROR:* ]] || {
  echo "ADB transport failure was incorrectly treated as process absence" >&2
  exit 1
}
MOCK_ADB_MODE=process_unknown
[[ "$(observe_app_process_state com.aetherai.app)" == ERROR:* ]] || {
  echo "Unexpected process-state response was accepted" >&2
  exit 1
}

MOCK_ADB_MODE=file_present
assert_equals PRESENT "$(observe_result_file_state com.aetherai.app no_backup first.result)" "present result file"
MOCK_ADB_MODE=file_absent
assert_equals ABSENT "$(observe_result_file_state com.aetherai.app no_backup first.result)" "absent result file"
MOCK_ADB_MODE=file_timeout
[[ "$(observe_result_file_state com.aetherai.app no_backup first.result)" == ERROR:* ]] || {
  echo "ADB timeout was incorrectly treated as result-file absence" >&2
  exit 1
}
MOCK_ADB_MODE=file_error
[[ "$(observe_result_file_state com.aetherai.app no_backup first.result)" == ERROR:* ]] || {
  echo "run-as failure was incorrectly treated as result-file absence" >&2
  exit 1
}

echo "Process-death observation tests passed."
