# NOUS Build378 — agent continuation handoff
**Date:** 2026-12-12 UTC  
**Repository:** rjmjr69/Nous  
**Combined PR:** https://github.com/rjmjr69/Nous/pull/171  
**GUI follow-up:** https://github.com/rjmjr69/Nous/pull/172

## Authoritative project state
- Main checkpoint: d4e5adbcf14ac20e2be0045ac2134fd35b4acea0; last integrated app source is Build376, version 1.10.322 / versionCode 335.
- Combined Build378 source branch: integration/build377-appfunctions-mcp.
- App source commit before the handoff-ledger commit: a5f8379375b132ea2bcfb59251a9396c19ed0094.
- Current branch head at handoff: 1f0f3eaa85e3386ce8c8dac6a1be33f97338c30d.
- Build identity: Build378, versionName 1.10.324, versionCode 378.
- Compare to main at source commit: 110 ahead / 0 behind. Verify live values before acting.
- GitHub raw PR API reports the candidate mergeable, with mergeable_state=blocked while required checks are running. Do not merge yet.

## Included work
1. **GUI and navigation:** Build377 compact chat/Tasks navigation, rounded 22dp header, low-amplitude 2.8-second logo halo, two tiny glints, static treatment when Android system animations are disabled, gradient composer edge and softly rounded assistant reply surfaces.
2. **Restore and vault security:** settings-only restore skips credential writes when Credentials is not selected; Retry catches rollback errors and preserves healthy drafts; device-local encrypted-vault replacement authority markers are excluded from portable backup; malformed legacy account residue cannot take an authenticated encrypted collection offline; legacy-only malformed data stays fail-closed; App Factory token draft publishes only after durable restore commit.
3. **Ordinary questions:** new coordinator executions remove orphaned tool-call/tool-result protocol transcript from earlier interrupted turns, preventing stale tool history from forcing an unavailable tool-capable route.
4. **Android AppFunctions:** default-off Connected assistants setting; only free read-only public web search and HTTPS source preview; owner UI unlock proof is process-local and must match the persisted owner session; each request captures the availability generation and cannot resume after off/on consent changes; capability list rechecks authorization before return.
5. **MCP trust registry:** encrypted owner-reviewed definition fingerprints include server, endpoint, tool name, description, input/output schemas and annotations. Corruption, lock and revocation fail closed. Approval is only a review record; generic remote MCP invocation remains disabled.

## Live workflow evidence at handoff
All runs below are for the exact PR #171 head listed above:
- Agent Continuity #49 / 49041038356: **success**.
- Penpot Read-Only Bridge #150 / 49041038364: **success**.
- Android CI #2958 / 49041038351: **in progress**; committed-source verification passed and the Full/Lite test, lint, R8 and APK build stage is running.
- Process-death recovery #259 / 49041038369: **in progress**; emulator process-death test is running.
Do not report APKs, SBOM/OSV, process-death or device acceptance as passed until those jobs finish and their artifacts/reports are inspected.

## Dependent GUI refinement
PR #172 (branch feature/gui-fluid-transitions-build378) adds a 170ms crossfade between primary destinations and uses zero duration when Android reports system animations disabled. It is based on PR #171 and is not included in the Build378 source head above. It has no main-targeting workflow evidence yet. Integrate only after PR #171 validates; verify TalkBack, large font, reduced-motion and transition stability.

## Original PR disposition
- PR #166 (GUI/security), PR #169 (AppFunctions), and PR #170 (MCP trust) remain source evidence. Their changes are included in PR #171. Do not merge them independently.
- PR #170's trust-registry files were reconciled with the latest AppFunctions parent in merge commit 23004d07ed590be49ec82c4c4ee01fd8e0b39b1b.
- Keep the original PRs open until PR #171 is validated and merged; then close or mark them superseded with the final main SHA.

## Immediate next actions
1. Inspect Android CI #2958 and process-death #259 to completion. If Gradle fails, classify the first causal error; do not treat a later cascade as root cause.
2. If Full/Lite tests, lint, R8 and assembly pass, inspect APK metadata and size budgets, then inspect CycloneDX SBOM and OSV output. Confirm the exact source SHA and version 1.10.324 / 378.
3. Get fresh review on PR #171. Resolve all new findings with code/tests, then rerun exact-head checks.
4. Integrate PR #172's crossfade only after its parent candidate validates, then rerun relevant exact-head CI.
5. Merge PR #171 only after all required checks and review approval. Verify the resulting main SHA and that the same Build378 source is present on main.
6. Build Full/Lite from the exact merged-main SHA. Inspect package IDs, version, signature type, APK sizes and SHA-256. Deliver via a verified Dropbox share link and archive the exact release evidence.
7. Record owner device acceptance separately: physical ARM64 question routing, restore values and persistence after restart, GUI/navigation/accessibility, and Android 16+ AppFunctions default-off, owner lock, external invocation and revocation.

## Mandatory resume instructions
Read AGENTS.md, docs/AGENT_CONTINUITY_PROTOCOL.md, docs/INTEGRATION_ACCEPTANCE_POLICY.md, docs/GUI_RESEARCH_AND_DIRECTION.md, docs/agent-state.json and docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md before making changes. Use this handoff for exact current context. Never claim branch work is merged, never reuse checks from superseded heads, and never claim an APK is current without exact main-SHA provenance.


## Late continuation update — exact-head integration and GUI motion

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
