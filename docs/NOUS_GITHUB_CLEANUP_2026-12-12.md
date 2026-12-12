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

# NOUS GitHub cleanup report — December 12, 2026

**Repository:** `rjmjr69/Nous`  
**Current main:** `df31d810cff13178ae3494082b215d747e786321`  
**Latest main application build:** Build365 — Android 1.10.322 / versionCode 335  
**Latest successful main Android CI:** run #2674 (48973248439)  
**Branch count at Build371 audit time:** 257  
**Current open PRs (9):** #125, #126, #128, #129, #145, #146, #147, #148, #149

> This is the current cleanup summary. Superseded checkpoint snapshots are preserved in [the historical cleanup report archive](NOUS_GITHUB_CLEANUP_HISTORICAL_2026-12-12.md). Do not treat archived counts, SHAs or workflow statuses as current.

## Work completed in Build371

- Replaced the 517-line README with a 58-line current entry point and preserved the full previous README in `NOUS_README_HISTORICAL_CHECKPOINTS_2026-12-12.md`.
- Rewrote this 195-line report as a current cleanup summary; preserved its prior content in the dated historical archive.
- Updated the current branch inventory and branch-pruning audit with the final paginated branch count and current PR list.
- Compared fourteen pairs across twelve repeated-name branch families. All pairwise family comparisons diverged; branch names alone are not evidence of redundancy.
- Compared each family branch directly with main. Four unprotected refs have merged PRs and zero commits ahead of main; they are strong pointer-cleanup candidates pending release-tag, device-evidence and external-reference checks:
  - `integration/build303-mainline-port-v3` — PR #46 merged.
  - `privacy/build320-openrouter-strict-request-policy-v3` — PR #72 merged.
  - `security/build304-workcenter-owner-session-redaction-v2` — PR #52 merged.
  - `security/build334-clean-mainline-port-v3` — PR #97 merged.
- No branch refs were deleted or force-moved. The connected GitHub integration exposes ref updates but no branch-delete action. Do not simulate deletion by force-moving refs to main.

## Current branch inventory

| Prefix | Count | Prefix | Count |
| --- | ---: | --- | ---: |
| feature | 125 | security | 41 |
| integration | 22 | docs | 20 |
| ui | 8 | deps | 8 |
| test | 7 | unprefixed | 5 |
| fix | 4 | privacy | 3 |
| release | 3 | research | 3 |
| chore | 3 | archive | 2 |
| agent | 1 | design | 1 |
| migration | 1 | | |

Total at audit time: **257 branches**. The live inventory is now 258 after the Build373 security follow-up branch was opened.

## Active pull requests and gates

- #125 Build353 Compose BOM experiment — preserve until current-head Lite size and dependency validation are resolved.
- #126 Build354 Activity/Core refresh — preserve; physical ARM64 startup/navigation/back/launcher acceptance remains.
- #128 Build356 Tink/R8 narrowing — preserve; minified Lite AES-GCM and encrypted-grant persistence/restart acceptance remains.
- #129 Build357 minimal conversation-first GUI — preserve; owner phone/ARM64 visual and navigation acceptance remains.
- #145 Build369 process-death workflow completeness — latest exact-head Android CI #2688 and process-death run #178 are retrying after a cancelled attempt.
- #146 Build370 fail-closed credential vault — exact-head Android CI #2681 passed, but CodeRabbit requested changes on credential recovery and backup integrity. Build373 follow-up is PR #149.
- #147 Build371 documentation cleanup — four review findings corrected; CodeRabbit re-review requested.

- #148 Build372 Activity/Core stable refresh — exact-head Android CI #2682 passed and CodeRabbit approved; physical ARM64 lifecycle acceptance remains.
- #149 Build373 credential recovery integrity — exact-head Full/Lite CI #2694 is running; independent review requested.

## Mainline and backup status

- Main remains Build365 application code. Build369/370 are unmerged PRs and must not be described as released or merged.
- Dropbox's latest verified Full/Lite APK archive remains Build280 run1178.
- Build365 run #2674 has GitHub artifacts: APKs ID 16615994570 (67,880,710 bytes), source ID 16617030387 (2,622,092 bytes), diagnostics ID 16615774862 (90,378,201 bytes), and supply-chain evidence ID 16615864686 (67,985,855 bytes).
- Those artifacts have not yet been uploaded and independently verified in Dropbox. Do not mark Dropbox current.

## Deletion gate

A branch can be deleted only after:
1. No open PR, review, automation, tag/release, device-acceptance record or external workflow depends on it.
2. Its tip is an ancestor of main or all unique commits are merged or preserved in a verified archive.
3. Its source, test and security evidence remains recoverable.
4. The branch is unprotected and the exact head SHA is rechecked immediately before deletion.

The four branches above meet the merged-PR, unprotected and zero-ahead checks, but release-tag/device/external-reference checks remain. Actual deletion is blocked by the current connector's missing delete-ref capability. Keep them until a delete-capable GitHub UI/connection is used and the final checks pass.

## Documentation rule

Every code, configuration, dependency, UI, security, workflow or agent-policy change must record UTC timestamp, build, branch, commit SHA, requester/author, rationale, affected files, verification evidence, status, security implications and rollback. Keep README, roadmap, project map, branch inventory, build history and handoff synchronized.

## Source records

- [Branch-pruning audit](NOUS_GITHUB_BRANCH_PRUNE_AUDIT_2026-12-12.md)
- [Current README](../README.md)
- [Current branch inventory](NOUS_BRANCH_INVENTORY_2026-12-11.md)
- [Universal assistant roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Project map](NOUS_PROJECT_MAP.md)
- [Build history](NOUS_BUILD_HISTORY.md)
- [Continuation handoff](NOUS_CONTINUATION_HANDOFF_2026-12-11.md)
