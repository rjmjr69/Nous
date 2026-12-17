#!/usr/bin/env bash
# Wait for Android emulator transport and framework boot. This helper deliberately
# reconnects only offline transports; it never kills or restarts the emulator-owned ADB server.
wait_for_android_emulator() {
  local serial="${1:-emulator-5554}"
  local attempts="${ADB_BOOT_ATTEMPTS:-120}"
  local delay_seconds="${ADB_BOOT_SLEEP_SECONDS:-5}"
  local reconnect_every="${ADB_RECONNECT_EVERY:-4}"
  local attempt device_state boot_state

  [[ "$attempts" =~ ^[0-9]+$ ]] && (( attempts > 0 )) || attempts=120
  (( attempts <= 300 )) || attempts=300
  [[ "$reconnect_every" =~ ^[0-9]+$ ]] && (( reconnect_every > 0 )) || reconnect_every=4
  [[ "$delay_seconds" =~ ^[0-9]+([.][0-9]+)?$ ]] || delay_seconds=5
  awk -v delay="$delay_seconds" 'BEGIN { exit !(delay <= 60) }' || delay_seconds=5

  for ((attempt = 1; attempt <= attempts; attempt++)); do
    device_state="$(adb -s "$serial" get-state 2>/dev/null || true)"
    if [[ "$device_state" == "device" ]]; then
      boot_state="$(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -cd '[:print:]' || true)"
      if [[ "$boot_state" == "1" ]]; then
        return 0
      fi
    elif (( attempt % reconnect_every == 0 )); then
      adb reconnect offline >/dev/null 2>&1 || true
    fi
    sleep "$delay_seconds"
  done
  return 1
}
