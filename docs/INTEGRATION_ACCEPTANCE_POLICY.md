# NOUS Integration and Acceptance Policy

**Effective:** 2026-12-12 UTC  
**Applies to:** all NOUS contributors, coding agents, reviewers, CI workflows, and release operators.  
**Authority:** root `AGENTS.md`, the Agent Continuity Protocol, this policy and live GitHub evidence.


## Current forensic checkpoint — 2026-12-27T05:00:00Z

Live main: `112e4dbe94bca51975d0beaebeabbab14a146a21`, the merge commit for PR #345. The integrated application baseline remains Build396 / 1.10.342 / versionCode 396 / app source `b8192b8c1cf5da12113d2c55caa4c494c48263b3`. Exact-main Android `52052733399`, Docs Hygiene `52052733371`, Recovery Snapshot `52052733363`, process-death/no-replay `52052733415`, and Agent Continuity `52052733358` all passed on the resulting main SHA. Build396 artifacts are DEBUG_TEST_ONLY; Build380 remains the protected owner installation. No production release or Build396 device acceptance is claimed.

**PR #345 is merged** as `112e4dbe94bca51975d0beaebeabbab14a146a21`. The merge adds the Development Manager and recovery snapshot workflows, validator and tests. Its five post-merge main checks passed.

Current open candidates were validated against the preceding main `b1a036244cadbfd9f186e63c4476075d6d8ce308`, not the live merge commit. Their previous green checks are historical for those exact SHAs and do not establish current-main merge readiness:

- **#337 documentation freshness:** head `3ccf361dedee1f8b758726ad9a989e052f76c3e8`; Android `52051789598`, Docs `52051789593`, Continuity `52051789600` passed. It is 185 ahead / 30 behind live main. CodeRabbit reviews are COMMENTED; no approval.
- **#347 A2A workspace:** head `f127958983b2b934e8b63834622c056cefdb2707`; Android `52052145504`, Docs `52052145470`, Continuity `52052145484`, process-death `52052145557` passed. It is 5 ahead / 30 behind live main and remains draft.
- **#346 autonomous Gemini worker:** head `1ed8a6a309a8b4c2bdd4ff5dcdc3ab7e4f4446cf`; Android `52048600020`, Docs `52048600009`, Continuity `52048600057`, worker contract `52048600022` passed. It is 76 ahead / 30 behind live main; remains draft/disabled pending current-main reconciliation, independent security approval and owner credential/billing verification.
- **#344 OpenRouter OAuth state:** head `d3ef21ac183759a473231120200232c0cbba0872`; Android `52030317744`, Docs `52030317725`, Continuity `52030317698` passed. It is 4 ahead / 30 behind live main; CodeRabbit COMMENTED, independent security approval pending.

**Current clean docs candidate:** PR #348, branch `chore/docs-audit-mainline-20261227`, base live main `112e4dbe94bca51975d0beaebeabbab14a146a21`; code checkpoint before ledger refresh `03dc572aaa2e892249626c4e2cb5f58eda5e8373`; current exact SHA is the live PR #348 head and must be read from GitHub. The pre-README/project-map head `4f2d95b` passed Docs and Continuity while Android was in progress; subsequent README, project-map and ledger updates require fresh exact-head checks on the live PR head. Independent review remains pending.\n\n**Required next step:** reconcile each other candidate to live main `112e4dbe`, then rerun all applicable exact-head checks and request independent review on the resulting SHA. Do not reuse any of the above run IDs as proof for a rebased head. Preserve #283 as a divergent historical source branch; use #347 for the clean A2A port. PR #332's SMS per-provider-attempt implementation is integrated, but independent privacy review and owner Galaxy S23 acceptance remain pending.

## The non-negotiable definition

A change is not complete because it was coded, committed, documented, or passed CI on a feature branch. It is complete only at the level of evidence achieved:

| State | Required evidence | Claim permitted |
|---|---|---|
| Implemented | Changed source at exact branch + SHA | Implemented on branch |
| Branch-verified | Applicable CI passed on exact head SHA | Branch CI passed |
| Reviewed | Blocking findings resolved on same SHA | Reviewed |
| Merged | PR merged; GitHub merge SHA recorded | Merged to main |
| Mainline-verified | Main workflow passed on merge SHA | Integrated and mainline-verified |
| Artifact-verified | Mainline artifact tied to SHA; metadata/checksum inspected | Build artifact verified |
| Device-accepted | Physical device + OS + owner inspection recorded | Owner/device accepted |

The word **integrated** is reserved for merged code whose post-merge mainline validation passed. If a later state is missing, say exactly which state is missing.

## Required evidence before merge

- Live comparison to current main, including ahead/behind, merge base, unique commits, changed files, and overlapping PRs.
- Dependency order and conflict review. Never merge overlapping vault, authorization, backup, persistence, or other state-machine work as independent PRs.
- All blocking review comments resolved or explicitly dispositioned with rationale.
- Exact-head CI after the last commit. Any subsequent commit invalidates prior CI and artifacts.
- Application/build-input changes: Full/Lite unit tests, lint, R8/minification, APK assembly, strict size budgets, source checks, SBOM/evidence, and targeted security/process-death tests as applicable.
- Documentation-only changes: once the docs-hygiene workflow is merged to main, require its check. Until then, run its checker and tests locally on the exact docs PR head; do not claim the hosted docs gate is active.
- Workflow-only changes: validate YAML, triggers, permissions, action pinning, least privilege, and affected workflow behavior.
- UI changes: prove the modified composable is used by the active screen and verify navigation, overflow, keyboard-open behavior, window resizing, accessibility, and state restoration.
- Final diff inspection and a rollback path.

## Required evidence after merge

1. Record PR number, merge timestamp, merge SHA, and changed application version metadata when applicable.
2. Verify the appropriate workflow on the exact merge SHA:
   - Application/build-input changes: Android CI must pass.
   - Documentation-only changes: docs-hygiene check must pass on the merge SHA once available.
   - Workflow-only changes: the changed workflow's applicable validation must pass on the merge SHA.
   A skipped, absent, cancelled, or stale applicable run is not a pass.
3. If the required mainline check fails, stop further feature merges. Repair or revert; rerun on the resulting main SHA.
4. For application/build-input changes, inspect mainline artifacts. The embedded/source manifest SHA must match main. Record run ID, artifact ID, Full/Lite filename, package ID, versionName, versionCode, size, SHA-256, and signing type.
5. For docs-only or workflow-only changes that do not alter APK inputs, record APK inspection as not applicable; do not trigger an unnecessary APK rebuild.
6. Physical device acceptance is a separate gate for user-visible behavior. Record device model, Android version, installed APK variant/hash, tested paths, and result.

## CI evidence integrity

- Freeze the branch during exact-head validation.
- Do not reuse a successful run from an earlier SHA, another PR, a prior build, or a different main commit.
- A cancelled run is neither a code failure nor a pass.
- Distinguish infrastructure failures from application test failures.
- A branch-only artifact cannot be delivered as a mainline build.
- If branch protection does not require the checks, report that governance gap. Never imply a workflow alone blocks a merge.

## Documentation and handoff

Every material change must have one durable record containing UTC date/time, branch, exact SHA, requester/author, what/why, affected paths, verification evidence, state reached, security impact, and rollback. Use one living Dropbox Paper continuation handoff, not one new handoff per agent/session. The handoff must begin with live main SHA and UTC audit time, list actual open/queued/running work, exact branch heads and last valid checks, unresolved blockers, failure diagnoses and the single next concrete action per workstream. Update the Project Control Center's top summary and Build History only when a verified build/integration state changes. A new agent resumes from that pointer and must not repeat settled investigations unless live evidence contradicts them. An explicit owner reprioritization supersedes the previous next action; preserve the old action in the queue and update `docs/agent-state.json` before switching. If Dropbox is unavailable, the GitHub state ledger is the durable fallback; commit it and reconcile it into the existing Paper handoff when Dropbox returns. Do not create competing handoff files.

## Release and backup gate

A release requires a signed version tag, versionCode/versionName increment, exact-main validation, Full and Lite APKs, SHA-256 manifest, SBOM, source archive, known-issues/upgrade notes, and explicit release authorization. Dropbox is current only after the exact artifacts have been uploaded and Dropbox metadata and checksums independently verified. Debug/test APKs must be labelled as such and never described as release-signed.

## Known current governance gap

The connected GitHub integration does not expose a branch-protection mutation action. The repository owner must configure required checks, stale-review dismissal, required conversation resolution, and admin bypass policy in GitHub settings. Until verified, checks are evidence but are not a guaranteed merge barrier.
