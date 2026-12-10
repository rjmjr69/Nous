# NOUS Build311 status — December 10, 2026

## Candidate

- Branch: `security/build311-provenance-overflow-latch`
- Base: Build309 exact-head source `5c350606484044cdaf8698128b8a95e57e0c7a9b`
- Version: 1.10.298 / versionCode 311.
- PR will be opened after source review.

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
- Build311 exact-head CI pending.
- No merge, release signing, distribution or device acceptance.
