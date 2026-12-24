# Android permission safety and owner-confirmed messaging

Date: 2026-12-17  
Status: implementation ported onto Build381 in stacked PR #234; exact-head CI pending  
Branch: `integration/android-permission-safety-build381-20261217`  
Code head: Build381 GUI base `59d10e77f82d353e667ef24dbd1f0cdded1575ab` plus permission-safety commits  
Base: stacked on the validated Build381 GUI candidate; will be rebased onto main after PR #230 merges

## Goals

1. Remove unnecessary sensitive permissions and avoid first-launch permission sweeps.
2. Make full SMS inbox access an explicit optional capability gated by Android's default Assistant role and READ_SMS.
3. Use Android's system SMS composer for drafts instead of direct SmsManager sends.
4. Make notification replies visible, editable, owner-confirmed and bound to the same owner session.
5. Prevent Android 12+ Bluetooth status reads from touching protected adapter state without BLUETOOTH_CONNECT.
6. Preserve the distinction between Android permission, default role, NOUS owner session and per-action approval.

## Implementation

### SMS inbox access

- `SmsAccessPolicy.canReadInbox` requires both `ROLE_ASSISTANT` and READ_SMS.
- `SmsAccessPolicy.shouldRequestReadPermission` never requests READ_SMS before the Assistant role is held.
- `DeviceCapabilities.hasReadSmsPermission` and `readSmsInbox` now enforce the role gate.
- `PhoneCommandExecutor.ReadTexts` requests only READ_SMS, and only when the owner explicitly asks to read texts while NOUS is the selected Assistant.
- Notification Access remains available for recent incoming message notifications when the Assistant role or READ_SMS is unavailable.
- The app no longer declares RECEIVE_SMS or SEND_SMS. No SmsManager send path remains. READ_SMS is still a restricted permission and requires distribution-policy review.

### Message dispatch

- `SmsActionDispatcher` validates the phone number, body length (700 characters), control characters and owner-session identity.
- If a current notification RemoteInput reply handle exists, it uses that action only after the owner confirms the exact editable preview. The underlying helper rechecks owner-session identity and consumes the one-time reply handle.
- If the RemoteInput handle is unavailable but a verified phone number exists, it opens ACTION_SENDTO with the draft. The app reports that the draft is not sent and the owner must tap Send in Messages.
- Invalid recipients, blank/oversized content, control characters, stale reply handles without a verified number, and owner-session changes fail closed.
- MainActivity now displays the previously missing SMS confirmation dialog, captures the owner-session ID when the draft is prepared, and separates Contacts permission requests from SMS permission requests.

### Bluetooth status

- `BluetoothStatusAccessPolicy` requires BLUETOOTH_CONNECT for adapter state/name access on API 31+.
- `DeviceCapabilities.readSystemStatus` returns "Permission not granted" when unavailable and wraps the protected read defensively.
- Legacy BLUETOOTH declaration is limited to API 30.

### Manifest reduction

Removed:
- SEND_SMS — no direct-send implementation is retained.
- RECEIVE_SMS — no SMS_RECEIVED receiver exists.
- SET_ALARM — current Clock integration only opens the alarm list.
- RECORD_AUDIO — current speech recognition delegates to Android's system recognizer.

Retained with task-time behavior:
- READ_SMS — only under default Assistant role and owner request.
- ACCESS_LOCAL_NETWORK — target SDK 37 local-device capability; do not request until a user-selected LAN endpoint is actually used.
- BLUETOOTH_CONNECT — no prompt for status; require only for an actual Bluetooth task.
- CAMERA — retained for the current flashlight/torch path pending a focused device permission verification.
- CALL_PHONE, READ_CONTACTS and location — only for explicit tasks, with owner review/confirmation.

## Regression tests

- `AndroidPermissionUsagePolicyTest`: Assistant role + READ_SMS matrix; Bluetooth API 30/31 permission matrix.
- `SmsActionDispatcherTest`: notification reply success, expired reply fallback, composer handoff, invalid recipient, owner-session change, blank/oversized/control-character content and inactive owner.
- Existing role, notification and phone command tests remain part of Full/Lite CI.

## Remaining gates

- Exact-head Full/Lite tests, Android Lint, R8, APK assembly, size, SBOM and OSV.
- Process-death/no-replay, docs hygiene and agent continuity.
- Device test on Galaxy S23 Ultra: no READ_SMS prompt before Assistant role; permission denial falls back to Notification Access; owner confirms notification reply; expired reply opens Messages draft; composer does not send automatically; owner lock/session change blocks dispatch; Bluetooth status does not crash without BLUETOOTH_CONNECT.
- Independent review of Play policy and remaining manifest permissions before merge.
- PR #234 and exact-head workflow results must be recorded before calling this feature complete.

## Follow-on

After this slice is validated, add contextual assistant-role opt-in UI, Sharesheet as an EXTERNAL_WRITE capability with exact-content preview and owner approval, then Bluetooth connection and local-network adapters.
