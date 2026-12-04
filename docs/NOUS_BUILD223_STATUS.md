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

- Local patch syntax: passed (`py_compile`).
- Patch application against a fresh Build222 source archive: passed.
- Static inspection confirmed version bump and expected runtime/UI/test symbols.
- GitHub Actions run #594 is currently in progress. Runs #592 and #593 were cancelled by the workflow's branch concurrency policy after newer source commits arrived. Compilation, unit tests, CodeQL, lint and APK artifact results must be read from completed run #594 before declaring Build223 CI-verified.
- Physical-device acceptance remains outstanding: owner/guest isolation, Keystore persistence, Activity recreation and actual process death.

## Handoff

Continue from branch `feature/build223-agent-task-orchestration`. First inspect run #592 to completion and repair any failures. Do not merge into main without reviewing the complete diff and CI evidence. Dropbox Build222 archives remain the previous verified fallback; Build223 artifacts should be transferred only after a successful run.


## Current handoff snapshot — 2026-12-04

- Current feature branch head: `b1618fd375d8eb8cff8b4805959ac00f2bab827a`.
- Build223 patch implementation commit: `f40388a82b6f72083768dfa52d72cf6f354b3b8b`; workflow integration commit: `c765bc4176b15b84fdb0e5517c57028e44c1306d`; final removal-policy correction: `b1618fd375d8eb8cff8b4805959ac00f2bab827a`.
- Latest CI: run #594 / ID `47247342032`, currently in progress at handoff preparation. URL: https://github.com/rjmjr69/Nous/actions/runs/47247342032.
- Important: CI workflow uses a ZIP source archive and deterministic patch scripts. Do not edit only a local extracted source and assume GitHub will build it; change `ci/patch_build223.py` and preserve the workflow application step.
- Before any PR/merge: inspect run #594 and the complete branch diff. Keep this branch isolated until successful CI and review.
