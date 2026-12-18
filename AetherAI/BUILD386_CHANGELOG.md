# NOUS Build386 — least-privilege messaging and device access

- Version: `1.10.332`
- Version code: `386`
- Branch: `feature/build386-permission-safety-20261218`
- Parent workstream: Build385 chat routing and first-run setup recovery

## Inherited Build385 fixes

- Unsupported Gemini Nano capability can now fail over to the next eligible owner-authorized route in buffered and streaming execution.
- Free Only and the owner's automatic-fallback preference remain enforced; streaming does not switch after partial output.
- Full first-run local-model setup is not marked seen until the owner dismisses or chooses an action.
- Lite receives a first-run provider setup explanation when no configured provider/account or valid custom endpoint exists; no automatic download, connection, model request or paid use.

## Permission-safety changes ported from focused PR #223

- Remove unused `RECEIVE_SMS`, `SEND_SMS`, `RECORD_AUDIO` and `SET_ALARM` manifest declarations.
- Keep `READ_SMS` only behind both NOUS holding Android's default Assistant role and the owner granting the runtime permission.
- Remove direct `SmsManager` sending from the command executor. All chat/voice/shortcut command entry paths use the same explicit editable owner confirmation; use the original app's notification reply action only while the owner session remains valid, otherwise open Android Messages with a draft that the owner must send there.
- Revalidate owner-session identity at confirmation and dispatch time; clear pending SMS confirmation when the owner session ends or guest mode starts.
- Gate Android 12+ Bluetooth adapter reads on `BLUETOOTH_CONNECT`; contain permission/security failures.
- Restrict legacy `BLUETOOTH` permission to API 30 and earlier.
- Add focused SMS policy/dispatcher tests, a Python source-contract guard for the manifest and owner-session flow, and extend emulator workflow path filters for permission-safety changes.

## Validation status

- Build386 Full/Lite unit tests, lint, minified debug APK size audit, APK metadata, artifact upload, process-death/no-replay, docs hygiene and continuity: pending.
- Build384 parent process-death/no-replay passed on the minified Lite debug APK; Build384 Android CI/size gate remains in progress.
- Build385 and Build386 have not yet been promoted to PR #230 or built.
- Galaxy S23 acceptance remains pending: first-run setup, AICore availability, normal question answering, free-provider failover, SMS role/permission prompts, owner-confirmed draft/reply behavior, and Bluetooth status.

No Build386 APK is claimed available until exact-head CI uploads it and package IDs, version, size, SHA-256 and signing identity are verified.
