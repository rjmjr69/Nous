# NOUS Forensic Project Audit — 2026-12-18

## Status and purpose

This is the first evidence-backed audit checkpoint, not a declaration that the entire repository has been exhaustively audited. The audit exists to prevent workstream drift, duplicated implementations, and regressions. No unrelated feature work is authorized by this document.

## Verified repository snapshot

- Repository: `rjmjr69/Nous`
- Main SHA at inspection: `40a2357c6f42c8086fbd89515502a6fa19c1250c`
- PR #210 branch: `feature/unified-capability-catalog-20261216`
- PR #210 pre-fix head: `97a1d96131198044daa4a6a6f944d7f6d5e31349`
- Targeted UI fix commit: `451c25cc292b8ed9b49718b68b2c63684da1303a`
- PR #210 remains Draft and was reported non-mergeable at inspection. Do not merge based on this audit checkpoint.
- User-confirmed functional baseline: Build380 Full, versionName `1.10.326`, versionCode `380`. User tested ordinary Q&A successfully. The reported defect was the offline-model guide's bottom action controls overlapping. The screenshots supplied 2026-12-18 show the guide dialog and local-AI setup prompt. Treat Build380 Full as the functional baseline; do not substitute Build378 or the later Build387 regression.

## Verified scale and structure on main

A recursive Git tree inspection returned 704 entries (tree not marked truncated):
- 126 main-source Kotlin files, approximately 2.03 MB.
- 129 Kotlin test files, approximately 664 KB.
- 123 files under `docs/`.
- Eight GitHub workflow files, including Android build, release validation, docs hygiene, continuity, and process-death recovery.

This is a mature codebase with substantial existing functionality. New systems should not be created before the existing implementation and its tests are mapped.

## Existing architecture already present

The main source and project documentation show established implementations for:
- Provider catalog, provider adapters, routing and quota policies.
- Trusted agent tool registry/executor, authorization envelopes, task state/checkpoint persistence, idempotency, and capability policy.
- Owner access/approval and capability grant controls.
- Local-device model import/download/runtime, hardware/backend selection, and Gemini Nano/AICore provider integration.
- Adaptive window/navigation policies and Signal Loom work-center policies.
- Encrypted credential vault, backup/restore, and restore verification.

These are not blank areas. Any new work in these domains must identify the existing owner class/API and extend it rather than introduce a parallel system.

## Confirmed UI defect and targeted correction

Source location: `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt`, local-model guide dialog around lines 9740–9990 (line numbers may shift after commits).

Root cause:
- The guide used an AlertDialog `confirmButton` slot containing a vertical Column (download + import).
- Its separate `dismissButton` slot contained a horizontal Row (Benefits + a second Close).
- AlertDialog arranges these action slots side-by-side. This combination overflowed/collided on the user's narrow handset.
- The dialog title already contained a Close control, so the bottom Close was redundant.

Targeted change committed as `451c25cc292b8ed9b49718b68b2c63684da1303a`:
- All three remaining actions are now in one full-width vertical Column.
- Download is the full-width primary action; Import and Benefits are full-width text actions.
- The title Close remains the single close action.
- Model download, import, provider selection, and setup logic are not intentionally changed by this patch.
- This is a source change only until exact-head CI and physical-device retest complete. Do not describe it as handset-verified.

## High-confidence project risks found so far

1. **Branch/PR sprawl:** At inspection the repository had at least 100 branches on the first branches API page and 22 open PRs. This is an integration and continuity risk. The counts are a snapshot, not a claim that all branches were fully enumerated.
2. **Mainline drift:** Main SHA `40a2357c6f42c8086fbd89515502a6fa19c1250c` differs from PR #210's base SHA `6c360b88e494770e09a364e6989e048a12eaa951`. PR #210 must be rebased/reconciled against current main before merge-readiness can be assessed.
3. **Oversized integration surface:** PR #210 is a broad feature/GUI integration branch, not a narrowly scoped close-button fix. Do not treat the targeted fix as approval of the entire PR.
4. **Startup/provider default risk:** The PR contains tests that explicitly expect a fresh install and missing cloud credentials to resolve to `gemini_nano`. The Gemini Nano provider checks runtime availability at request time and can return unavailable/downloadable states. This is a meaningful product-behavior decision, not a harmless fallback. It must be evaluated against the user's device and the Build380 known-good Q&A behavior before changing defaults.
5. **Optional local model UX must stay optional:** The setup prompt offers import and a 347 MB Qwen3 starter download. Downloads require an explicit choice and the code describes Wi-Fi-first behavior. Preserve consent and avoid presenting model import as mandatory for ordinary chat.
6. **UI action-slot pattern:** The guide demonstrates a reusable Compose risk: do not place a multi-action Row in AlertDialog dismissButton beside a multi-action Column in confirmButton on compact screens. Audit other AlertDialogs for the same pattern.

## Rules for the remainder of the audit

- Do not add a new provider/router/executor/navigation framework without proving the existing one cannot satisfy the requirement.
- Every proposed fix must cite: current source owner, exact defect, smallest safe change, regression tests, and affected branches/PRs.
- Preserve Build380 Full's successful ordinary Q&A as a release acceptance criterion.
- Separate code CI, APK artifact creation, installation, and physical-device acceptance. They are four distinct evidence levels.
- No PR merge until branch is reconciled to current main, exact-head CI passes, review requirements are met, and scope is reviewed.
- Every source/directive change must be documented with commit SHA, build/version impact, tests, and artifact references.
- Avoid starting multiple overlapping branches for the same subsystem. Prefer finishing, integrating, or explicitly closing superseded work.

## Remaining audit work (not yet complete)

- Enumerate every open PR and branch; map each to subsystem, base/head SHA, changed files, CI state, review state, and duplicate/overlap relationships.
- Compare every active PR to current main and identify conflicts, stale bases, abandoned branches, and superseded implementations.
- Trace the end-to-end ordinary chat request path from UI submission through routing/provider selection, streaming/error mapping, and rendering. Build a failure matrix for network, quota, missing credentials, AICore unavailable, local model missing, cancellation, and empty response.
- Audit first-run/setup prompt triggers, persisted preferences, and upgrade behavior so the setup prompt does not reappear incorrectly or disappear when it should be shown.
- Audit local model download/import, checksum, cancellation, lifecycle, and close/back behavior.
- Review the large MainActivity composable for responsibility boundaries and repeated dialog patterns; do not split/refactor solely for aesthetics.
- Map existing tests to critical acceptance criteria and identify missing instrumentation/physical-device coverage.
- Audit backup/restore, owner security, permission grants, data retention, background work, battery/network behavior, Full/Lite build differences, APK size, and release signing/provenance.
- Produce a prioritized remediation matrix (P0/P1/P2) with one authoritative workstream per fix and explicit merge gates.

## Immediate next acceptance test

On the user's handset, install the APK built from a CI run tied to commit `451c25cc292b8ed9b49718b68b2c63684da1303a` (or its later exact-head descendant), then verify:
1. Guide dialog opens and content scrolls.
2. Download, Import, and Benefits controls are vertically separated and tappable at the bottom.
3. Title Close dismisses the guide.
4. Download confirmation still distinguishes Wi-Fi from explicit mobile-data choice.
5. Cancel download still cancels work; closing the guide does not silently cancel an active download.
6. Ordinary chat still answers the same simple questions that passed on Build380 Full.

Until this is completed, mark the patch **source committed / device retest pending**.
