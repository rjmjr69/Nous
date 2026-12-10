# Build311 — provenance overflow fail-closed latch

**Version:** 1.10.298  
**Version code:** 311  
**Base:** Build309 provenance integrity and summary lineage

## Security issue found

Build309 correctly cleared a task's provenance map when descriptor count exceeded 256. However, the ledger did not remember that overflow had occurred. A later verified observation in the same task could repopulate the map, causing subsequent values to resolve as trusted again. That contradicted the documented fail-closed behavior for the lifetime of the task.

## Implemented

- Added a task-scoped overflow latch.
- After descriptor overflow, later observations for that task are ignored.
- All subsequent resolvable values for that task return UNKNOWN origin and UNKNOWN sensitivity.
- The latch is removed only by clear(taskId) or clearAll(), matching task cleanup.
- Added regression coverage that forces overflow, records a later PUBLIC value, verifies it still resolves UNKNOWN, then clears the task and verifies a fresh task lifecycle can record PUBLIC provenance normally.

## Scope and safety

- No raw content is persisted.
- No new tool, permission, provider, paid behavior or external-write scope.
- Existing 128-value-hash and 256-descriptor bounds remain.
- Overflow is now fail-closed until explicit task cleanup; it cannot silently recover trust during the same task.

## Validation

Exact-head Full/Lite tests, Android Lint and debug APK assembly pending.
