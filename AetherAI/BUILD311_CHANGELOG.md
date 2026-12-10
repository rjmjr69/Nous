# Build311 — provenance overflow fail-closed latch

**Version:** 1.10.298  
**Version code:** 311  
**Base:** Build309 provenance integrity and summary lineage

## Security issue found

Build309 correctly cleared a task's provenance map when descriptor count exceeded 256. However, the ledger did not remember that overflow had occurred. A later verified observation in the same task could repopulate the map, causing subsequent values to resolve as trusted again. That contradicted the documented fail-closed behavior for the lifetime of the task.

## Implemented

- Added a task-scoped overflow latch.
- After either the 128-value-hash or 256-descriptor bound is exceeded, later observations for that task are ignored.
- All subsequent resolvable values for that task return UNKNOWN origin and UNKNOWN sensitivity.
- The latch is removed only by clear(taskId) or clearAll(), matching task cleanup.
- Added regression coverage for both descriptor overflow and value-hash overflow, including a later PUBLIC observation that must remain UNKNOWN until task cleanup.

## Scope and safety

- No raw content is persisted.
- No new tool, permission, provider, paid behavior or external-write scope.
- Existing 128-value-hash and 256-descriptor bounds remain.
- Overflow is now fail-closed until explicit task cleanup; it cannot silently recover trust during the same task.

## Validation

Exact-head PR CI #2011 passed on merge commit `e2f7fa382c63f33a35874a28ca6ff820d517f0ea`.

- Full/Lite unit tests, Android Lint, debug APK assembly, source archive, diagnostics and artifact uploads passed.
- Full APK: `NOUS-v1.10.298-full-debug.apk`, 48 MB, SHA-256 `4fcede08ebd2a66f328d047be0d5e4c14071b24d47fa2123320bad505914893a`.
- Lite APK: `NOUS-v1.10.298-lite-debug.apk`, 26 MB, SHA-256 `d8ff7e6f4489aa8df777e2c15e3a285bf2a458d12d34543af0277271eb3bf2fe`.
- Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48612670921

Earlier push runs #2003 and #2006 were cancelled after additional source and base synchronization changes; they are not counted as passes. Physical-device acceptance remains separate.
