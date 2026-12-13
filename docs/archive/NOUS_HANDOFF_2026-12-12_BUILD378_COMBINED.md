> Historical snapshot archived 2026-12-13. This file is not the live project pointer. Use [ACTIVE_HANDOFF.md](../ACTIVE_HANDOFF.md) and [agent-state.json](../agent-state.json) for current status.

# NOUS Build378 — agent continuation handoff
**Date:** 2026-12-13 UTC  
**Repository:** rjmjr69/Nous  
**Combined PR:** https://github.com/rjmjr69/Nous/pull/171  
**GUI follow-up:** PR #172 is superseded; its Crossfade is already included in PR #171. Do not merge PR #172 separately.

## Authoritative project state
- Main checkpoint: `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`; last integrated app source is Build376, version 1.10.322 / versionCode 335.
- Sole combined Build378 source branch: `integration/build377-appfunctions-mcp`, PR #171.
- Current code head before this handoff/ledger update: `e71192b21381f7455efa81a43a7575a074755452`; compare main: 135 ahead / 0 behind.
- Build identity: Build378, versionName 1.10.324, versionCode 378.
- GitHub reports mergeable, but merge state remains blocked by outstanding required checks/review settings. Do not merge until exact-head checks finish.
- The branch now includes versioned Full/Lite prerelease automation and CodeRabbit advisory configuration. No release has been published because the workflow only runs after successful main CI.


## Included work
1. **GUI and navigation:** Build377 compact chat/Tasks navigation, rounded 22dp header, low-amplitude 2.8-second logo halo, two tiny glints, static treatment when Android system animations are disabled, gradient composer edge and softly rounded assistant reply surfaces.
2. **Restore and vault security:** settings-only restore skips credential writes when Credentials is not selected; Retry catches rollback errors and preserves healthy drafts; device-local encrypted-vault replacement authority markers are excluded from portable backup; malformed legacy account residue cannot take an authenticated encrypted collection offline; legacy-only malformed data stays fail-closed; App Factory token draft publishes only after durable restore commit.
3. **Ordinary questions:** new coordinator executions remove orphaned tool-call/tool-result protocol transcript from earlier interrupted turns, preventing stale tool history from forcing an unavailable tool-capable route.
4. **Android AppFunctions:** default-off Connected assistants setting; only free read-only public web search and HTTPS source preview; owner UI unlock proof is process-local and must match the persisted owner session; each request captures the availability generation and cannot resume after off/on consent changes; capability list rechecks authorization before return.
5. **MCP trust registry:** encrypted owner-reviewed definition fingerprints include server, endpoint, tool name, description, input/output schemas and annotations. Corruption, lock and revocation fail closed. Approval is only a review record; generic remote MCP invocation remains disabled.

## Live workflow evidence — refreshed 2026-12-13 UTC

All current runs below are for exact candidate head `e71192b21381f7455efa81a43a7575a074755452`:
- Android CI #3000 / run `49045126099`: **in progress**.
- Agent Continuity #75 / run `49045125992`: **success**.
- Penpot Read-Only Bridge #176 / run `49045125998`: **in progress**.
- Process-death recovery #283 / run `49045126048`: **in progress**.
- Release workflow validation #10 / run `49045126044`: **success**.

Prior Android CI #2998/#2999 failed before Gradle because the source verifier expected the obsolete direct ChatTabContent invocation. Commit `e71192b` updates the verifier to require the current full-height Crossfade plus Column. Do not call those failures compile failures. Fresh Android CI #3000 is the first run after that correction.


## Superseded GUI follow-up

PR #172's 170ms primary-destination Crossfade and reduced-motion zero-duration behavior are already included in PR #171. The combined branch now wraps ChatTabContent in its own full-size Column and gives Crossfade the remaining screen height. Validate the combined layout, TalkBack, large font, reduced motion and transition stability on PR #171. Do not merge PR #172 separately; close it as superseded after #171 merges.


## Original PR disposition
- PR #166 (GUI/security), PR #169 (AppFunctions), and PR #170 (MCP trust) remain source evidence. Their changes are included in PR #171. Do not merge them independently.
- PR #170's trust-registry files were reconciled with the latest AppFunctions parent in merge commit 23004d07ed590be49ec82c4c4ee01fd8e0b39b1b.
- Keep the original PRs open until PR #171 is validated and merged; then close or mark them superseded with the final main SHA.

## Immediate next actions

1. Inspect Android CI #3000, Penpot #176 and process-death #283 to completion on the exact head above. If Gradle fails, classify the first causal error; do not treat a later cascade as root cause.
2. Verify Full/Lite unit tests, lint, R8, APK assembly, size budgets, CycloneDX SBOM, OSV output, artifact upload and package/signature metadata.
3. Obtain fresh CodeRabbit review on the current head. Treat review status as advisory; inspect each finding independently. The previous 16-finding review is tied to superseded `e47ddea`; its material findings have been addressed with code/tests. Dismiss that old review only after verifying the fixes.
4. Confirm owner-admin branch protection settings. The connected GitHub integration cannot read or mutate them; do not claim the settings were changed. If required approvals still block the solo maintainer, the owner must update the approval count or use an authorized admin bypass after all build/security gates pass.
5. Merge only PR #171 after exact-head checks and owner/security gates pass. Verify the merge SHA is reachable from main and Android CI passes on that exact main SHA.
6. Verify the automated tagged GitHub prerelease and both Full/Lite assets. Inspect build manifest, package IDs, version, signature, SHA-256 and source SHA.
7. Archive those exact mainline assets and evidence in Dropbox. Record owner-device acceptance separately; CI cannot substitute for physical ARM64 acceptance.


## Mandatory resume instructions
Read AGENTS.md, docs/AGENT_CONTINUITY_PROTOCOL.md, docs/INTEGRATION_ACCEPTANCE_POLICY.md, docs/GUI_RESEARCH_AND_DIRECTION.md, docs/agent-state.json and docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md before making changes. Use this handoff for exact current context. Never claim branch work is merged, never reuse checks from superseded heads, and never claim an APK is current without exact main-SHA provenance.


## Historical continuation update — superseded head 7653c410 (2026-12-12)

**Current combined source head before this handoff update:** `7653c410b6e424a88ce6ddeed58373b7a2f3f69a` on `integration/build377-appfunctions-mcp`, PR #171. Compare to main `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`: 116 ahead / 0 behind. GitHub reports mergeable, but merge state is blocked by required checks/review. Main remains Build376 (1.10.322 / code 335); no Build378 APK is yet validated.

### Current workflows and process inventory
- Android CI #2965 / run `49041805990`: in progress on exact source head `7653c410b6e424a88ce6ddeed58373b7a2f3f69a`.
- Process-death #264 / run `49041806019`: in progress on the same exact source head.
- Agent Continuity #56 / run `49041805997`: passed on the same exact source head.
- Penpot Read-Only Bridge #157 / run `49041806005`: pending on the same exact source head.
- Older Android CI #2960 and earlier candidate runs are superseded; do not treat them as exact-head release evidence. Separate PR #166 workflow #2956 failed one unit test, described below. Multiple queued/running workflows were visible; do not cancel healthy validation jobs just because a newer run exists unless they are confirmed redundant and no unique result would be lost.

### Defects fixed and ported into PR #171
- PR #166 Android CI #2956 completed 787 tests and failed exactly one test: `portableBackupsRejectDeviceLocalCredentialReplacementAuthorityMarkers`. The filter lowercased keys but did not normalize camelCase separators, allowing `providerReplacementAuthoritativeV1`. PR #171 now strips non-alphanumeric separators before comparing blocked keys and sensitive aliases. The regression assertions remain in the test suite.
- Retry UI previously trusted the callback's returned empty maps even when a vault domain remained unreadable. The combined candidate now rechecks provider and linked-account readability independently before publishing either map, preserving unsaved drafts when the corresponding domain still fails.
- PR #172's 170ms primary-destination Crossfade and truthful Connected Assistants copy were ported to PR #171. The Crossfade uses zero duration when Android reports system animations disabled. This is now part of the combined candidate; PR #172 is a dependent duplicate and must not be merged independently.

### Latest source commits in this continuation
- `74dc1756b464f219381affd91a56ceec254e4ca9`: ported reduced-motion-aware destination Crossfade and corrected assistant compatibility copy.
- `067a24f957d08955c7ac51635f538092e1d25333`: normalized sensitive preference aliases and device-local backup markers.
- `7653c410b6e424a88ce6ddeed58373b7a2f3f69a`: preserve credential drafts until each vault domain independently verifies readable after Retry.
- `585c154c8b7da11560f8e8a77452a610f0ec731e`: refreshed machine-readable agent state; this is a documentation-only follow-up commit and will trigger/advance exact-head validation.

### Next actions
1. Refresh the PR #171 head after this documentation commit, then inspect its new exact-head Android CI, continuity, process-death and Penpot runs.
2. Inspect test reports, lint, R8, APK metadata/size, CycloneDX SBOM and OSV evidence; a green build alone is not enough if supply-chain stages are skipped.
3. Obtain a fresh independent review on PR #171. Review state is currently empty; no new approval has been recorded.
4. Continue parallel review of backup restore correctness, question routing and AppFunctions owner-session/revocation behavior. Verify data persistence after app restart on a physical ARM64 device; CI cannot substitute for this.
5. Merge PR #171 only after exact-head gates and review are green. Then verify main SHA, run release CI on main, inspect Full/Lite APK metadata, hashes and signature, and upload/share the exact artifacts through Dropbox.
6. Close/mark PRs #166, #169, #170 and #172 superseded only after the successful PR #171 merge; retain their unique historical evidence.

**Handoff rule:** no agent may claim a branch-only feature is integrated, a workflow passed on a different SHA, a backup import succeeded merely because a toast appeared, or an APK is current without matching merged-main provenance.


## Authoritative delivery remediation update — 2026-12-13 UTC

This section supersedes older status paragraphs above where they disagree with live GitHub.

- **Main:** `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`; latest integrated app remains Build376 / 1.10.322 / versionCode 335.
- **One candidate:** PR #171, `integration/build377-appfunctions-mcp`. Exact prior head `e47ddea23d6b7c8ec7ef69bddb77751c6ed468b9` passed Android CI #2970 (49041911417), continuity #61 (49041911406), Penpot #162 (49041911387), and process-death #269 (49041911381). These are not evidence for later commits.
- **Commit just added to candidate:** `0ccf3c8616c053cb04936ce71ffbd178096ca41e` adds `.github/workflows/release.yml` and `.coderabbit.yaml`. Release workflow publishes versioned Full/Lite installable APK preview assets only after successful main Android CI; it verifies APK identity/signatures, emits checksums and provenance, and uses a source-bound version/build/SHA tag. Manual dispatch builds and tests the same debug variants. No permanent release exists until this workflow runs successfully on main.
- CodeRabbit is now configured as advisory with `reviews.request_changes_workflow: false`; findings remain engineering input and must be independently dispositioned. The previous review included multiple major backup/security/UI findings and one external-input ReDoS observation. Do not dismiss a valid finding without a fix or written rationale.
- Android CI path filters and a syntax/action-pin validation step were added for the new release workflow in the follow-up commit; its exact-head run must be inspected after the commit lands.
- Branch protection is still an owner-admin gate. The connected GitHub integration returns 403 for the protection endpoint and exposes no protection mutation action. Required check enforcement, zero approval count for the solo-maintainer workflow, conversation resolution and admin enforcement remain **UNVERIFIED**. Do not state these settings were changed.

### Next exact action
Refresh PR #171's live head after the follow-up commit, inspect the exact-head Android CI, continuity, Penpot and process-death runs, then review and fix the valid CodeRabbit findings. Only merge after exact-head checks pass and the owner-admin protection configuration is verified. After merge, verify the new main SHA and successful main CI, confirm the automated GitHub prerelease and both APK assets, inspect manifest/checksums/signatures, then archive those exact assets in Dropbox. Physical device acceptance remains separate.


## Current remediation update — 2026-12-13 UTC

- Delivery pipeline: `.github/workflows/release.yml` now downloads APKs from the successful main CI run and creates a source-bound tagged prerelease with verified Full/Lite package/version/signature, SHA-256 and provenance. `.github/workflows/release-validation.yml` validates syntax and immutable action pins; exact-head run #10 passed.
- CodeRabbit: `.coderabbit.yaml` now uses supported settings only and sets `request_changes_workflow: false`. It remains advisory; material findings are independently tracked. The old review was on `e47ddea`, not the current head.
- Security/data integrity: full backup blocks unreadable credential domains and unresolved restore journals; consent is device-local; journal failures block writes; malformed legacy residue cannot take authenticated accounts offline; AppFunctions owner proof renews with owner sessions and durable writes run on IO; MCP approvals fail closed on failed commits and are serialized; HTML stripping avoids quadratic regex scans and cancellation propagates.
- UI/data integrity: Chat Crossfade now owns a full-size Column; provider Retry preserves the in-memory draft. The source verifier was updated to assert the current layout rather than the obsolete direct call.
- APK provenance ledger now requires Full/Lite package identity and explicit SHA-256 values or null when unknown. Build376 historical hashes remain null until its archive is extracted and hashed.
- Current candidate head before the ledger commit: `e71192b21381f7455efa81a43a7575a074755452`. Exact-head Android CI #3000, Penpot #176 and process-death #283 are in progress; continuity #75 and release validation #10 passed.
- Branch protection remains owner-admin only; current connected integration cannot read/change it. No branch deletion has been performed; pruning requires a dry-run inventory first.


## Delivery and security follow-up — 2026-12-13 UTC

**Current candidate head:** `fbc28518870ec37262830670446c9e6c46c94e53` on PR #171. Main remains `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`; this is not integrated yet.

### Verified code changes in this update
- Release automation now rejects successful workflow runs unless the source event is a same-repository `push` to `main`. This closes the fork PR named `main` path that could otherwise feed untrusted APKs into a privileged `workflow_run` release job.
- Manual release dispatch is restricted to the `main` ref and resolves a successful Android CI push for that exact SHA. It reuses that run's APKs, committed source archive and supply-chain/SBOM evidence; it no longer provides a reduced validation route that skips R8/SBOM/OSV.
- Existing tag target SHA is checked independently of release existence. A stale/mismatched tag is rejected before assets are uploaded.
- Release assets now include source archive and checksum, build manifest, CycloneDX SBOM, supply-chain build evidence and evidence checksums alongside Full/Lite APKs and APK signature/checksum evidence.
- HTML active-content stripping now validates full tag-name boundaries during token search. Prefix lookalikes such as `<script-widget>` and false closing prefixes such as `</scripture>` no longer corrupt readable text or terminate script removal. Regression tests cover both.

### Exact-head validation
Five workflows were queued on this precise head: Android CI #3010 (49051533439), Agent Continuity #85 (49051533465), Penpot #186 (49051533404), process-death #293 (49051533411), and release validation #20 (49051533427). They were in progress when this handoff was written; do not infer success from earlier Build378 heads.

### Merge gates still open
PR #171 is mergeable at Git level but GitHub reports merge state `blocked`. The older CodeRabbit CHANGES_REQUESTED review is on a superseded SHA; latest comments have been examined and valid HTML/release findings fixed, but a fresh review is required. Do not dismiss old review state until all its findings are dispositioned and owner authorization is clear. Branch protection is not verified: the connected integration returns 403 for protection reads. Do not claim the protection settings were changed. Physical-device acceptance and Dropbox archival of exact merged-main artifacts remain outstanding.


## Further review remediation — 2026-12-13 UTC

The latest exact source before this ledger refresh is `f3a52769aac7fac8978bdf363e8bb096ec757291` (PR #171, 156 commits ahead of main, zero behind). Main remains `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`.

- AppFunctions availability state now stores the deny flag and generation under one synchronized transition. A new request denies first; a successful enable can clear the deny state only while its generation is current, and the durable commit runs on Dispatchers.IO. Added a concurrent stale-enable-versus-disable regression test.
- Ordinary provider-key and linked-account writes now fail closed while an unresolved restore journal can replay old preferences. The authenticated restore path can write during its own transaction; tests cover both paths and terminal-journal recovery.
- MainActivity credential-read callbacks now report actual vault read failures only; unresolved journal state remains a separate overall health condition. This avoids rejecting a valid authenticated backup merely because a rollback journal is active during the restore itself.
- Android CI path filters no longer rebuild Full/Lite APKs for documentation-only changes. The continuity workflow remains responsible for docs/ledger validation.
- The source verifier now requires the ChatTabContent invocation inside the Chat destination, not just a declaration anywhere in MainActivity. A standalone regression test is run by Android CI.

### Exact-head checks
At the time of this update, Android CI #3014 (49051807623) and process-death #297 (49051807648) were pending; Penpot #190 (49051807664) was in progress; release validation #24 (49051807625) passed. Continuity #89 failed because the state ledger used an unsupported status string; the allowed value `INTEGRATION_CANDIDATE_CHECKS_RUNNING` is now recorded and must be rechecked on the refreshed ledger commit. Do not use stale run results as exact-head evidence.

The PR is still GitHub-blocked. CodeRabbit findings have been checked against current source, but fresh review and owner-admin branch protection verification remain outstanding. No branch deletion, review dismissal, protection bypass or main merge is claimed in this checkpoint.
