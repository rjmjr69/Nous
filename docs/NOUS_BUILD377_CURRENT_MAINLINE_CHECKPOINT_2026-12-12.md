# FORENSIC AUDIT REMEDIATION — December 12, 2026

**Authoritative source:** owner-uploaded `NOUS Forensic Code and GitHub Audit.md`, audited main commit `8e55ac3ed4d22be073891e35b7aa8b18297fa292`. Full finding-by-finding disposition is in `docs/NOUS_FORENSIC_AUDIT_REMEDIATION.md`; durable decisions are in `docs/DECISIONS.md`. Do not repeat the forensic investigation without new contrary evidence.

## Root causes that must remain visible
- The vault previously converted Keystore initialization and encrypted credential decryption failures into empty maps/objects. This could make existing secrets appear absent and permit unsafe overwrite. Empty is valid only when no encrypted or legacy record exists.
- CI used ambient Gradle instead of the repository checksum-pinned bootstrap; the custom ZIP extraction lacked path/symlink safety checks.
- Penpot workflow contained a contents:write job that committed generated output directly to main.
- Update installation accepted APKs without a published digest; Android signing continuity alone was the fallback.
- Process-death evidence was not green. Run #187 exposed app startup ANR due synchronous WorkManager reconciliation; Build369 moved reconciliation to a daemon executor. Run #191 was a workflow configuration error (missing required emulator action `script` input; test never ran). The fix is on PR #151; run #192 is the new validation attempt. Do not report pass until its host test actually executes and passes.
- Repository-level token defaults, secret scopes, required checks, stale-review dismissal and admin bypass are settings outside the current GitHub connector's available actions; they remain open until verified in GitHub settings.

## Current remediation checkpoint
- Draft PR #156 `security/audit-remediation-p0` ports fail-closed provider and linked-account reads, preserves encrypted records on read errors, pauses automatic restore after vault read failure, requires SHA-256 before APK installation, uses the checksum-pinned Gradle bootstrap, hardens ZIP extraction, removes Penpot auto-push, adds Dependabot/governance templates, and records all 16 audit findings. Exact-head build CI has not yet been recorded for PR #156; it is not merge-ready.
- PR #151 now contains emulator retry handling and runs the host process-death test in a separate step. Current validation run #192 (ID `49013380587`) is in progress; related Android CI #2773 (ID `49013380464`) is pending. PR #151 is still one commit behind current main and must be reconciled after test evidence.
- PR #155 GUI exact-head CI #2764 (ID `49012023721`) is in progress. PR #154 documentation exact-head CI #2766 (ID `49012064262`) is in progress.
- Main remains unchanged. No feature branch has been merged or deleted as part of this checkpoint.

## Merge and release gates
Never merge on branch labels or PR number. Require current-main ancestry, exact-head Full/Lite tests, lint, R8, APK size checks, relevant security/process-death tests, resolved review threads, final diff review, and mainline CI. APK evidence must bind build label, versionName/versionCode, source SHA, workflow run, artifact ID, SHA-256, signing type and owner-device acceptance. CI does not prove physical ARM64 device acceptance.

---
# CURRENT CHECKPOINT — December 12, 2026 (Build376 GUI merged; Build377 documentation sync)

**Main:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292` — Build376 minimal conversation-first GUI is merged through PR #153.
**Mainline CI:** run #2742 (`49006859064`) completed successfully on this exact main commit. Full/Lite unit tests, Android Lint, APK assembly, source archive, CycloneDX/SBOM supply-chain evidence, diagnostics and artifact uploads succeeded.
**Application version:** still Build365 — Android 1.10.322 / versionCode 335. Build376 is a UI-only change; no app version bump or production release is claimed.
**GUI:** idle welcome is now a quiet NOUS mark, short greeting and existing composer. Four primary destinations are Chat, Tasks, Research and Tools; Explore, History and Work Center are behind More. Settings remains available. All destinations are preserved. Physical ARM64 phone/tablet acceptance remains pending.
**Current Full/Lite APK artifact:** GitHub Actions artifact #16630853316 from run #2742, ZIP SHA-256 `39e4f2706220d637f7403829d5e453ca0ad0bc96a2ebcbd52cfe9c4468c5e702`. Full APK: 51,972,640 bytes, SHA-256 `bbeae144af8a96945055de65abd2e0293d5540b5725347a5c2f0af30d08932e4`. Lite APK: 29,142,650 bytes, SHA-256 `9c3dd071f3d11661d61fe43e4f90bb37747808d5bfce301cf2fc3365ea2d9979`. Both are debug/test builds, not production-signed.
**Open PRs (8):** #128, #129, #146, #148, #149, #150, #151 and #152. #145 was closed as superseded by #151; its branch remains preserved. #125 and #126 are closed with branches retained. #147 and #153 are merged.
**Security gates:** PR #150 Build374 exact-head Android CI #2743 passed, but CodeRabbit requested changes with unresolved credential-recovery/persistence findings; do not merge. PR #151 Build369 current-mainline sync passed Android CI #2741 and process-death test #187, but its latest CodeRabbit review still requests changes and automatic reviews are paused; obtain fresh review and resolve findings before merge. PR #149 Build373 CI #2694 passed, but its follow-up chain remains under review. No security PR is release-ready solely because CI is green.
**GitHub cleanup:** 262 branch refs across feature 125, security 44, integration 22, docs 21, ui 9, deps 8, test 7, unprefixed 5, fix 4, chore 3, privacy 3, release 3, research 3, archive 2, agent 1, design 1 and migration 1. No branch refs deleted. Four merged/unprotected zero-ahead branches remain candidates only after tag, device-evidence and external-reference checks. GitHub connector exposes no delete-ref operation; never simulate deletion by force-moving a branch.
**Dropbox:** existing Build376 archive through exact-head PR CI run #2724 is present at `/NOUS/Builds/APK/NOUS-Build376-Full-Lite-APKs-run2724.zip`, with supply-chain evidence and build diagnostics also present. Newer mainline run #2742 artifacts are on GitHub and the APKs have been extracted for the owner, but run #2742 has not yet been independently archived in Dropbox. Do not call Dropbox current through #2742 until upload and metadata verification complete.
**Owner acceptance needed:** install the Lite APK and inspect the compact phone layout, keyboard-open composer, landscape/tablet navigation rail and drawer; confirm all secondary destinations remain reachable through More. Record observations before another GUI polish pass.

---

# Build377 — current-mainline documentation and cleanup checkpoint

**Date:** 2026-12-12 UTC
**Branch:** `docs/build377-build376-current-mainline-sync`
**Base/main:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292`
**Scope:** Documentation-only; no Android source, app version, dependencies, permissions, credentials, routing, workflow policy or signing changes.

## Verified state
- Build376 PR #153 is merged to main as `8e55ac3ed4d22be073891e35b7aa8b18297fa292`.
- Mainline Android CI #2742 / run ID `49006859064` passed Full/Lite tests, Android Lint, APK assembly, source archive, CycloneDX/SBOM evidence, diagnostics and artifact uploads.
- Build376 did not bump app version: Build365 / Android 1.10.322 / versionCode 335 remains the current app version.
- Full/Lite debug APK artifact #16630853316 was retrieved and extracted. Full SHA-256: `bbeae144af8a96945055de65abd2e0293d5540b5725347a5c2f0af30d08932e4`; Lite SHA-256: `9c3dd071f3d11661d61fe43e4f90bb37747808d5bfce301cf2fc3365ea2d9979`.
- The Dropbox backup is verified through Build376 exact-head run #2724, not the newer mainline run #2742.
- Open PRs: #128, #129, #146, #148, #149, #150, #151 and #152. PR #145 was closed as superseded by #151, retaining its branch.

## Cleanup and security disposition
- Live branch inventory: 262 refs. No branch refs deleted.
- Four merged/unprotected zero-ahead branches remain candidates pending release-tag, device-evidence and external-reference checks.
- PR #150 has successful exact-head CI #2743 but CodeRabbit changes requested on credential recovery/persistence. Do not merge.
- PR #151 has successful Android CI #2741 and process-death run #187, but review changes remain and CodeRabbit automatic review is paused. Do not merge until fresh review and exact-head reconciliation.
- Physical ARM64 GUI acceptance remains pending.

## Documentation and rollback
Updated current status/checkpoint information in README, universal roadmap, project map, master handoff, build history, GitHub cleanup report and branch inventory. Historical content is retained below the new current checkpoint.
Rollback is a revert of this documentation-only branch/PR; no application data or runtime behavior is affected.
