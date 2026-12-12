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

- Further Build377 GUI refinement on current head 0996ee544d233b1597d80741b334d498ee2df6a6 replaces four always-visible routing chips with one compact dropdown and defaults chat tips off while retaining the existing setting to enable them. Android package identity remains versionCode 377 / versionName 1.10.323. Exact-head CI #2763 (49011991763) is pending; no APK from an earlier/superseded head is valid for delivery.
# CANONICAL DIAGNOSIS & PREVENTION — December 12, 2026

Carry this diagnosis forward; do not repeat the investigation without new contrary evidence.

- Build376 CI passed, but owner acceptance failed: its visible GUI changes were limited to idle welcome/navigation; the active chat header remained unchanged and the owner reported the installed app looked identical.
- Build376 was mislabeled at the Android package level: Gradle still declared versionCode 335 / versionName 1.10.322. Every APK must be checked against its build label, versionName, versionCode, source SHA, CI run, artifact ID, size, SHA-256 and signing type.
- PR-only features are not in the app until merged to main and included in a new exact-main build. A branch's build number or green CI does not ship it.
- Security PRs #146, #149 and #150 are a dependent credential-vault/recovery series with overlapping SecureKeyVault and restore logic. #150 is 89 commits ahead / 2 behind main; unresolved recovery/persistence review findings remain. Do not merge the layers independently or by PR-number order.
- PR #151 is a separate lifecycle/process-death stream (16 ahead / 1 behind); it needs exact-head Android CI, process-death validation and review.
- Build377 PR #155 fixes the active chat header/navigation and package identity, and its More-selection review finding was corrected in follow-up code/tests. Its latest exact-head CI must pass before APK delivery.
- CI does not prove physical ARM64 handset GUI acceptance or hardware-backed Keystore recovery. Record owner/device acceptance separately.
- Merge gate: exact current-main ancestry, resolved review findings, exact-head Full/Lite tests, lint, R8, APK budgets, relevant process-death/security tests, final diff review, then mainline CI. Keep main unchanged until all applicable gates pass.
- APK gate: prove the active chat path changed, verify Android package metadata, download the artifact from the exact passing head, checksum it, and explicitly mark device acceptance pending until owner confirmation. Never call the app hack-proof; state verified controls and residual risks.

Build376 source: 8e55ac3ed4d22be073891e35b7aa8b18297fa292; CI #2742 passed; package metadata 1.10.322 / code 335. Build377 PR #155 base: 8e55ac3ed4d22be073891e35b7aa8b18297fa292. Original CI #2757 was cancelled by same-branch concurrency after follow-up commits; it was not a test failure. Follow-up commits: 2d117aa90a6ad522716d4dcfc9f7449540231967 and 0996ee544d233b1597d80741b334d498ee2df6a6. Fresh exact-head CI run #2758 (49011651614) is running on the corrected head.

---

# NOUS — Current Project Status

**Status date:** December 12, 2026  
**Repository:** [rjmjr69/Nous](https://github.com/rjmjr69/Nous)  
**Default branch:** `main`  
**Verified main commit:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292`  
**Latest successful main Android CI:** [run #2742](https://github.com/rjmjr69/Nous/actions/runs/49006859064)  
**Latest application build:** Build365 — Android 1.10.322, versionCode 335.

> This README is the current entry point. Historical checkpoint notes formerly mixed into this file are preserved in [the December 12 README history archive](docs/NOUS_README_HISTORICAL_CHECKPOINTS_2026-12-12.md). Use the dated status records as historical evidence, not as current state.

## Current verified state

- Main CI run #2674 passed Full/Lite tests, lint, R8, APK assembly, size budgets and CycloneDX SBOM generation.
- Main remains on Build365 application code; Build370 is a separate, unmerged security PR and does not represent a released or merged build.
- Build369 process-death workflow coverage is under review. Its Android CI run #2672 passed; dedicated process-death run #177 was still running at the latest check.
- Build370 fail-closed credential-vault hardening is PR #146. Exact-head Android CI run #2681 was still running at the latest check.
- Build371 branch-pruning audit is PR #147. It compares repeated-name branch families and preserves all history; no branch deletion or force-move has occurred.
- Eight pull requests are open: #128, #129, #146, #148, #149, #150, #151 and #152. PR #145 is closed as superseded by #151; its branch is preserved. PR #147 and #153 are merged; #125 and #126 are closed with branches retained. Their independent review, exact-head CI, device and size gates remain authoritative.
- The latest verified Dropbox APK archive remains Build280 Full/Lite run1178. Build365 mainline artifacts are available from GitHub Actions but are not yet verified in Dropbox.

## Cleanup and branch safety

The live inventory is 262 refs. The Build371 audit's four zero-ahead merged/unprotected refs remain candidates only after release-tag, device-evidence and external-reference checks. Four merged, unprotected branch refs compare as zero commits ahead of main and are strong cleanup candidates pending release-tag, device-evidence and external-reference checks. Other reviewed branches retain unique commits. No ref has been deleted.

A branch may be removed only after its PR/review dependencies, unique commits, tests/device evidence and recoverable source archive have been checked. The connected GitHub integration currently exposes no branch-delete action. Do not imitate deletion by force-moving refs to `main`.

## Product and security invariants

- Free Only is the default. Paid services, models, APIs and fallbacks require explicit owner approval.
- Owner-only access, least privilege, exact-action approval, bounded capability grants, durable idempotency and independent result verification remain mandatory.
- Credential, backup, journal and durable-agent state must fail closed on unreadable or unauthenticated data; never interpret corruption as an empty store or overwrite recoverable data.
- Provider networking must retain SSRF/DNS-rebinding protections, redirect restrictions and secret redaction.
- GUI direction remains minimal, conversation-first, adaptive and context-revealed. Specialist destinations stay behind progressive disclosure.
- No claim of “hack-proof” security is made; use defense-in-depth and evidence-based security gates.

## Required documentation rule

Every code, configuration, dependency, UI, security, workflow or agent-policy change must be documented with UTC timestamp, build, branch, commit SHA, requester/author, rationale, affected files, verification evidence, status, security implications and rollback. Keep README, roadmap, project map, branch inventory, build history and handoff synchronized.

## Start here

1. [Current universal assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
2. [Project map](docs/NOUS_PROJECT_MAP.md)
3. [Development handoff](docs/NOUS_CONTINUATION_HANDOFF_2026-12-11.md)
4. [Build history](docs/NOUS_BUILD_HISTORY.md)
5. [Current branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-11.md)
6. [December 12 GitHub branch-pruning audit](docs/NOUS_GITHUB_BRANCH_PRUNE_AUDIT_2026-12-12.md)
7. [Security review checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md)
8. [Current GitHub cleanup report](docs/NOUS_GITHUB_CLEANUP_2026-12-12.md)

## Build and release evidence

Build365 remains the latest application version on main (Android 1.10.322 / versionCode 335); Build376 is a UI-only change with no version bump. Do not label PR-only work as merged, release-ready or device-accepted. For current APKs and exact checks, use the GitHub Actions run linked above and verify the artifact SHA-256 values before distribution or backup. Physical ARM64 acceptance remains separate from CI.

## Historical records

Historical build checkpoints, branch counts, CI run IDs, prior integration plans and superseded workstream notes are retained in the dated docs and the README history archive. New current-state updates belong at the top of the relevant canonical document; do not append another conflicting “current checkpoint” to an old snapshot.
