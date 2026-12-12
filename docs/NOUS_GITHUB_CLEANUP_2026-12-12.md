# NOUS GitHub cleanup report — December 12, 2026

**Repository:** `rjmjr69/Nous`  
**Current main:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292`  
**Latest main application build:** Build365 — Android 1.10.322 / versionCode 335  
**Latest successful main Android CI:** run #2674 (48973248439); main CI #2742 is running  
**Branch count at Build371 audit time:** 257  
**Current open PRs (9):** #128, #129, #145, #146, #148, #149, #150, #151, #152

> This is the current cleanup summary. Superseded checkpoint snapshots are preserved in [the historical cleanup report archive](NOUS_GITHUB_CLEANUP_HISTORICAL_2026-12-12.md). Do not treat archived counts, SHAs or workflow statuses as current.

## Additional stale-PR cleanup

- Closed PR #125: its Compose BOM 2025.06.01 proposal is obsolete; current official stable BOM is 2026.12.00. Branch retained.
- Closed PR #126: superseded by #148, which uses Core 1.19.1 after AndroidX moved Kotlin extensions into the Core artifact. Branch retained.

## Latest mainline milestone — Build376

- PR #153 merged as `8e55ac3ed4d22be073891e35b7aa8b18297fa292` after exact-head Full/Lite CI #2724 passed and CodeRabbit approved.
- The welcome screen is now conversation-first; the crowded action-card grid is removed; secondary destinations remain accessible through More. Main CI #2742 is running.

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
| feature | 125 | security | 44 |
| integration | 22 | docs | 21 |
| ui | 9 | deps | 8 |
| test | 7 | unprefixed | 5 |
| fix | 4 | privacy | 3 |
| release | 3 | research | 3 |
| chore | 3 | archive | 2 |
| agent | 1 | design | 1 |
| migration | 1 | | |

Total: **262 refs** (includes main and five unprefixed refs).

## Active pull requests and gates

- #125 Build353 Compose BOM experiment — preserve until current-head Lite size and dependency validation are resolved.
- #128 Build356 Tink/R8 narrowing — preserve; minified Lite AES-GCM and encrypted-grant persistence/restart acceptance remains.
- #129 Build357 minimal conversation-first GUI — preserve; owner phone/ARM64 visual and navigation acceptance remains.
- #145 Build369 process-death workflow completeness — original exact-head Android CI #2695 and process-death run #179 passed; the branch is stale relative to main. PR #151 synchronizes the workflow to current main.
- #146 Build370 fail-closed credential vault — exact-head Android CI #2681 passed, but review requested recovery-integrity changes. Follow-ups are PR #149 Build373 and PR #150 Build374.
- #148 Build372 Activity/Core stable refresh — exact-head Android CI #2682 passed and CodeRabbit approved; physical ARM64 lifecycle acceptance remains.
- #149 Build373 credential recovery integrity — exact-head Full/Lite CI #2694 passed; follow-up review findings are addressed in Build374 PR #150.
- #150 Build374 credential recovery atomicity — latest exact-head Full/Lite CI #2739 is running; backup-only recovery-count, incomplete-rollback export and typed cold-start/unlock rollback-health guards added; CodeRabbit re-review is in progress.
- #151 Build369 process-death workflow mainline sync — Android CI #2708 passed and process-death run #182 is running. CodeRabbit approved the latest workflow head. Prior run #180 failed during emulator startup before the test script executed; workflow startup/diagnostics were hardened.
- #152 Build375 documentation refresh — README, handoff, roadmap, project map, branch inventory, cleanup report and build history synchronized; documentation-only, no application changes; CI #2729 is running. CodeRabbit count/purpose, historical-heading and inventory-run findings were corrected; re-review pending.
- #153 Build376 minimal conversation-first GUI — welcome action cards removed, adaptive navigation reduced to four primary destinations plus More, and legacy navigation constant/helper removed; CI #2709 passed and CodeRabbit approved. Full/Lite APK ZIP is available for owner testing (SHA-256 `54f5665ea0126c7db490405c7239055e56a8037c684e0b40b537d9cf77df3006`); debug only, not release-signed or uploaded to Dropbox. Physical ARM64 phone/tablet acceptance remains.

## Mainline and backup status

- Main remains Build365 application code. Build369, Build370, Build372, Build373 and Build374 are unmerged PRs and must not be described as released or merged. Build371 is documentation-only and is merged.
- Dropbox backup is current through Build376 run #2724. The Full/Lite APK ZIP, source archive, CycloneDX/SHA256 supply-chain evidence and diagnostics archive are uploaded and size-verified: APKs at /NOUS/Builds/APK/NOUS-Build376-Full-Lite-APKs-run2724.zip; source at /NOUS/Builds/Source-Archives/NOUS-Build376-source-archive-run2724.zip; evidence and diagnostics at /NOUS/Builds/Diagnostics/NOUS-Build376-supply-chain-evidence-run2724.zip and NOUS-Build376-build-diagnostics-run2724.zip. All are debug/test artifacts, not release-signed.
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
