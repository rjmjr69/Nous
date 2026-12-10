# NOUS Build311 status — December 10, 2026

## Candidate

- Branch: `security/build311-provenance-overflow-latch`
- Base: Build309 exact-head source `5c350606484044cdaf8698128b8a95e57e0c7a9b`
- Version: 1.10.298 / versionCode 311.
- Draft PR #61: https://github.com/rjmjr69/Nous/pull/61.

## Security defect corrected

Build309's descriptor overflow path cleared the task provenance map but did not latch the task as overflowed. A later verified observation could repopulate the map and be treated as trusted, contrary to the documented task-lifetime fail-closed behavior.

## Implemented

- Added a task-scoped `overflowedTasks` latch for both overflow boundaries.
- Once either 128 distinct value hashes or 256 descriptors are exceeded, the task's provenance is cleared and all subsequent observations are ignored.
- All resolvable argument values for that task continue to resolve as UNKNOWN/UNKNOWN until `clear(taskId)` or `clearAll()`.
- Added regression tests for descriptor overflow and value-hash overflow; both prove that later PUBLIC observations remain UNKNOWN until task cleanup.
- Bumped version to 1.10.298 / code 311.
- Added the branch to committed-source CI push and PR base filters.
- Added `AetherAI/BUILD311_CHANGELOG.md`.

## Validation

- Build309 exact-head push #1993 and PR #1994 passed.
- Exact-head PR CI #2011 passed on merge commit `e2f7fa382c63f33a35874a28ca6ff820d517f0ea`.
- Full/Lite unit tests, Android Lint, debug APK assembly, source archive, diagnostics and artifact uploads passed.
- Full APK: `NOUS-v1.10.298-full-debug.apk`, 48 MB, SHA-256 `4fcede08ebd2a66f328d047be0d5e4c14071b24d47fa2123320bad505914893a`.
- Lite APK: `NOUS-v1.10.298-lite-debug.apk`, 26 MB, SHA-256 `d8ff7e6f4489aa8df777e2c15e3a285bf2a458d12d34543af0277271eb3bf2fe`.
- Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48612670921.
- Earlier push runs #2003 and #2006 were cancelled after newer commits; they are not counted as passes.
- No merge, release signing, distribution or device acceptance.
