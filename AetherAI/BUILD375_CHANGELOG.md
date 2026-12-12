# Build375 — repository status and handoff synchronization

**Branch:** `docs/build375-dec12-project-status-refresh`  
**Base:** main at `8175f20c092e2967199da545df99a7dbee99cccc`  
**Date:** 2026-12-12  
**Scope:** Documentation-only status synchronization. No Android source, dependency, permission, provider, signing, app-version or release-artifact change.

## Purpose

Bring the repository's current entry points into agreement after the Build371 merge and the Build369/Build370/Build372/Build373/Build374 follow-up workstreams. This prevents stale branch counts, PR states, CI evidence and backup status from being treated as current.

## Updated records

- `README.md`: verified main SHA, latest app build, active PRs, branch count, security invariants and handoff links.
- `docs/NOUS_BRANCH_INVENTORY_2026-12-11.md`: current 262-ref inventory and eleven open PRs, including this PR #152 and Build376 PR #153; records Build371 merge and current CI gates.
- `docs/NOUS_GITHUB_CLEANUP_2026-12-12.md`: reconciled branch table, removed merged/closed PRs from active list, added Build374 and Build369 mainline-sync status.
- `docs/NOUS_MASTER_HANDOFF.md`, `docs/NOUS_PROJECT_MAP.md`, `docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`: current engineering checkpoint and explicit non-merged/device-acceptance gates.
- `docs/NOUS_BUILD_HISTORY.md`: same current state and exact PR/CI evidence.

## Verification snapshot

- Main: `8175f20c092e2967199da545df99a7dbee99cccc`.
- Latest successful main Android CI: #2674 (`48973248439`).
- Latest application build on main: Build365 / Android 1.10.322 / versionCode 335.
- Build371 PR #147 merged.
- Build373 PR #149 exact-head CI #2694 passed.
- Build374 PR #150 exact-head CI #2739 is running; typed cold-start rollback-health propagation and owner-unlock recovery handling are included; independent review re-requested.
- Build369 mainline-sync PR #151 Android CI #2733 and process-death run #186 are running after moving WorkManager reconciliation off the startup/UI threads; CodeRabbit approved the latest workflow head. The previous process-death run #182 reached the app but the foreground probe timed out with an ANR; WorkManager reconciliation was moved off the startup/UI threads.
- Live branch inventory: 262 refs; eleven open PRs: #125, #128, #129, #145, #146, #148, #149, #150, #151, #152 and #153.
- Dropbox's latest independently verified Full/Lite APK archive remains Build280 run1178; Build365, Build373 and Build376 artifacts are not uploaded to Dropbox. Build373/376 Full/Lite ZIPs were downloaded and SHA-256 verified for owner testing, but remain outside Dropbox.

- Build376 PR #153 exact-head code-head CI #2709 passed and CodeRabbit approved; exact-head CI #2724 is running after a changelog-only update. Its Full/Lite debug ZIP is checksum-verified (`54f5665ea0126c7db490405c7239055e56a8037c684e0b40b537d9cf77df3006`) for owner testing but not uploaded to Dropbox; physical ARM64 acceptance remains.

## Acceptance

This PR is documentation-only. Review all cross-links and confirm each exact SHA/run remains accurate before merging. No app build, APK, release or physical-device acceptance is claimed.
