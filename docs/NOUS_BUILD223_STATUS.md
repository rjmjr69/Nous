# NOUS Build223 — Agent Task Center

**Target:** NOUS 1.10.177 / versionCode 223  
**Branch:** `feature/build223-agent-task-orchestration`  
**Base:** Build222 documentation head `f7f9793da3fde479f4d1a219669d33a7b5d17d5e`

## Scope

Build223 turns the existing owner-only Tasks destination into a recent task history view. Each entry displays its goal, status, progress summary, verified-step count and last-updated time.

## Safety and behavior

- History loading runs the existing process-scoped recovery guard first.
- Stale active or approval-waiting tasks are changed to `INTERRUPTED_NEEDS_REVIEW`.
- Tasks are never automatically replayed or resumed.
- Approval grants, session IDs, credentials, tool arguments and tool outputs remain outside the checkpoint schema.
- History is available only through the existing owner-task access gate; guest sessions receive no task history.
- Removal is allowed only for terminal or interrupted entries. Active task states cannot be removed from the UI.
- Existing encrypted checkpoint storage, 20-record cap and seven-day TTL remain unchanged.

## Implementation

- `ci/patch_build223.py` applies the source changes to the exact source ZIP selected by CI.
- `.github/workflows/build.yml` includes the feature branch and applies the Build223 patch after Build222 validation.
- Regression tests cover ordering of completed/interrupted history and deletion semantics.
- No new dependencies are introduced.

## Verification state

- GitHub Actions run #594 / ID `47247342032`: **SUCCESS** on head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`.
- All source patch and validation steps completed; Build223 patch and validator passed.
- APK build and unit tests passed: **54 suites / 258 tests / 0 failures / 0 errors / 0 skipped**.
- CodeQL initialization and analysis step completed successfully; advisory Android Lint completed. Do not interpret this as a zero-alert guarantee.
- APK: NOUS 1.10.177 / versionCode 223; 46,061,554 bytes (43.93 MiB); SHA-256 `196e47a8fac2170529d7212222f2469ec528d516fc32d9ba7856df80cb5901a9`.
- GitHub artifact: APK `15795281786`; patched source `15792819836`; diagnostics `15795426429`. All were downloaded and inspected.
- Dropbox archive verified:
  - `/NOUS/Builds/APK/Build223-debug-APK-run594.zip`
  - `/NOUS/Builds/Source-Archives/Build223-patched-source-run594.zip`
  - `/NOUS/Builds/Diagnostics/Build223-diagnostics-run594.zip`
- Physical-device acceptance remains outstanding: owner/guest isolation, Keystore persistence, Activity recreation and actual process death. APK is a debug build, not a release build.

## Handoff

Continue from branch `feature/build223-agent-task-orchestration`. Run #594 is verified; use it as the Build223 CI baseline. Do not merge into main without reviewing the complete diff and CI evidence. Dropbox Build222 archives remain the previous verified fallback; Build223 artifacts should be transferred only after a successful run.


## Current handoff snapshot — 2026-12-04

- Current feature branch head: `b1618fd375d8eb8cff8b4805959ac00f2bab827a`.
- Build223 patch implementation commit: `f40388a82b6f72083768dfa52d72cf6f354b3b8b`; workflow integration commit: `c765bc4176b15b84fdb0e5517c57028e44c1306d`; final removal-policy correction: `b1618fd375d8eb8cff8b4805959ac00f2bab827a`.
- Latest CI: run #594 / ID `47247342032`, currently in progress at handoff preparation. URL: https://github.com/rjmjr69/Nous/actions/runs/47247342032.
- Important: CI workflow uses a ZIP source archive and deterministic patch scripts. Do not edit only a local extracted source and assume GitHub will build it; change `ci/patch_build223.py` and preserve the workflow application step.
- Before any PR/merge: inspect run #594 and the complete branch diff. Keep this branch isolated until successful CI and review.


## Verified completion update — 2026-12-04

Build223 run #594 is complete and successful. The APK, patched source and diagnostics have been archived to Dropbox as listed above. The next development branch is `feature/build224-durable-agent-jobs`; do not restart or recreate Build223 work.
