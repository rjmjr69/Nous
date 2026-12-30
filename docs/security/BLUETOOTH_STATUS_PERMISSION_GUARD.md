# Bluetooth status permission guard

## Behavior

- Android 11 and earlier may read Bluetooth adapter enabled/name state without the Android 12 runtime `BLUETOOTH_CONNECT` permission.
- Android 12 and later read adapter state/name only when `BLUETOOTH_CONNECT` is already granted.
- If the runtime permission is absent, NOUS reports `Permission not granted` and does not access the adapter.
- If adapter access fails or the permission is revoked between the check and access, NOUS falls back to `Unavailable`.

## Scope and safety

- The manifest already declares `BLUETOOTH_CONNECT`; this change adds no new Android permission.
- It does not request the permission, scan, pair, connect, toggle Bluetooth, or read nearby-device data.
- It does not add `BLUETOOTH_SCAN` or a location permission.
- The change is a read-only guard for the existing system-status summary, not a Bluetooth control feature.

## Regression coverage

`BluetoothStatusAccessPolicy` tests that pre-Android-12 behavior remains available and Android 12+ is denied without `BLUETOOTH_CONNECT` and allowed when granted.
