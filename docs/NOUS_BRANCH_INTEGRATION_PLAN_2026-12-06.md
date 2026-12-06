# NOUS branch integration plan — December 6, 2026

## Current branch topology

- `main` remains untouched and still reports an older integrated build. The current Build270 feature line was previously compared as 1,566 commits ahead / 76 behind main. These are repository-history counts, not feature-completion percentages.
- Build270 is the verified base.
- Build271 (`feature/build271-semantic-tool-loop-guard`, 1.10.225/code271) passed CI #1052.
- Build272 (`feature/build272-owner-task-inbox`, 1.10.226/code272) passed CI #1061.
- Build273 (`feature/build273-pollinations-quest-only-guard`, 1.10.227/code273) passed CI #1067. Follow-up import-hardening run #1075 is at Lint.
- Build274 (`chore/build274-size-audit`) is a CI-only diagnostics branch based on Build270. Initial CI #1066 passed; corrected dependency report run #1073 is still active.
- Build275 (`feature/build275-approval-ttl-coordination`, 1.10.228/code275) passed CI #1070.
- Build276 (`feature/build276-adaptive-signal-loom`, 1.10.230/code276) is based on Build272. Patcher, validator and Full/Lite Android build/tests passed in #1071; CodeQL/Lint/artifact steps remain.
- Build277 is currently research/design preparation for an owner approval review surface. No production branch or consequential-action enablement is authorized yet.

## Important: these branches are not cumulative
Build271, Build273, Build275 and Build276 have different bases. A green CI result on each branch does not mean all features are present in one APK. Build276 carries Build272 but does not automatically include Build271, Build273 or Build275. Build274 does not modify app source.

## Why no direct merge now
A direct merge to `main` would cross a large, divergent history and could introduce unrelated workflow, documentation, generated CI or signing changes. A successful feature-branch CI run does not establish that the branch is safely integrated with main. No merge, force-push, rebase of main or release is authorized.

## Safe integration sequence

### Phase A — finish isolated feature acceptance
1. Confirm final end-to-end CI and artifacts for Build273 #1075, Build274 #1073 and Build276 #1071.
2. Preserve Build271/272/273/275/276 artifacts and reports separately.
3. Verify source archives and APK metadata; keep Dropbox sync on the existing connected Dropbox integration with fresh listing and exact size checks.
4. Run Build276 on a real phone in portrait/landscape and, if available, split-screen/tablet windows.

### Phase B — create a cumulative integration candidate
1. Create a new integration branch from the most recent fully verified source baseline after Build276 passes.
2. Port only source changes and tests from Build271 semantic duplicate-call guard, Build273 Pollinations Quest-only guard, Build275 approval TTL coordination and Build276 adaptive Signal Loom. Preserve Build272 task inbox/recovery.
3. Do not merge entire branch histories. Port the minimal source/test patch and required build metadata with explicit conflict review.
4. Apply Build274 dependency graph audit scripts as CI diagnostics, not app runtime code.
5. Run Full/Lite builds, complete unit suites, CodeQL, lint, APK Analyzer and artifact packaging.
6. Verify no new runtime dependencies were added and confirm Full/Lite JNI split.
7. Create a separate reviewable integration report; no merge to main without owner approval.

### Phase C — prepare the next user-visible capability
Build277 candidate: reusable owner approval review surface. It depends on Build275 and Build276 being green. The current runtime remains read-only and passes `AgentApprovalRequester { null }`; Build277 must not register external-write, destructive, financial or paid-provider tools. See `docs/NOUS_BUILD277_OWNER_APPROVAL_REVIEW_RESEARCH_2026-12-06.md`.

### Phase D — reconcile with main
1. Audit main-only commits and feature-branch commits by source path and intent.
2. Compare app source, workflow, signing, security and backup changes separately.
3. Identify the intended canonical integration base with the owner; do not discard or overwrite either side.
4. Prepare a reviewable pull request or narrowly scoped cherry-pick series with explicit conflict resolution and full CI.
5. Ask for owner approval before merging into main or signing/publishing a release.

## Product acceptance still outstanding
- Owner phone acceptance of the adaptive GUI and core chat.
- Actual provider/model/routing metadata validation against live provider responses.
- Owner approval review UI, then separate explicit authorization before any consequential tool integration.
- Pollinations image-generation acceptance with Quest-only account key.
- Connected-service acceptance and guest/owner security tests.
- Battery, storage, network and app-size tuning.
- Unsigned optimized release-like APK/AAB measurement.
- Release signing-key recovery/setup and publishing decisions.
