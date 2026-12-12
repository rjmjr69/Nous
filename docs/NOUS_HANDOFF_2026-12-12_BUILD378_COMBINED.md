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
