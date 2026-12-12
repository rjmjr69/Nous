# CURRENT CHECKPOINT — December 12, 2026 (Build375 documentation refresh)

> Verified main: `8175f20c092e2967199da545df99a7dbee99cccc`. Latest successful main Android CI: run #2674 (`48973248439`). Latest application build on main: Build365 / Android 1.10.322 / versionCode 335. Build371 is documentation-only and merged; Builds369, 370, 372, 373 and 374 remain unmerged engineering/security workstreams.

- **Open PRs (11):** #125 Build353 Compose BOM; #128 Build356 Tink/R8; #129 Build357 minimal GUI; #145 Build369 original process-death filter; #146 Build370 fail-closed vault; #148 Build372 Activity/Core; #149 Build373 credential recovery; #150 Build374 recovery atomicity; #151 Build369 current-main synchronization; #152 Build375 documentation refresh; #153 Build376 minimal current-main GUI.
- **PR #152 / Build375:** documentation-only status refresh; no Android source or app version changes. Count/heading findings have been corrected; CodeRabbit re-review is pending.
- **PR #147 / Build371:** merged as `8175f20c092e2967199da545df99a7dbee99cccc`. README and cleanup report consolidated, historical archives retained, 21 links corrected, CodeRabbit approved.
- **PR #145:** original exact-head Android CI #2695 and process-death run #179 passed. It is stale relative to main; PR #151 carries the same filter coverage onto current main.
- **PR #151:** exact-head Android CI #2708 passed; process-death run #182 is still running. CodeRabbit approved the latest workflow head. Previous run #180 failed before the test script due to hosted emulator ADB/offline and Broken-pipe startup failures. Workflow now skips the action's early animation-settings operation, extends boot allowance and pre-creates neutral diagnostics.
- **PR #146:** Build370 Android CI #2681 passed; review identified additional recovery integrity gaps. PR #149 and #150 are the follow-up hardening sequence.
- **PR #149:** Build373 exact-head Android CI #2694 passed. It protects credential snapshots, blocks ordinary writes to unreadable domains, validates linked accounts and gates owner-authorized recovery.
- **PR #150:** Build374 exact-head Full/Lite CI #2721 is running. New fixes validate backup-only counts before local merge, block export during incomplete aggregate rollback and propagate cold-start rollback failure into aggregate health for App Lock enabled/disabled. CodeRabbit re-review requested.
- **PR #148:** Build372 exact-head Android CI #2682 passed and CodeRabbit approved; physical ARM64 lifecycle acceptance remains.
- **PR #153:** Build376 exact-head Android CI #2709 passed Full/Lite tests, lint, R8, APK assembly, size budgets, source archive and SBOM uploads; CodeRabbit approved. Physical ARM64 phone/tablet acceptance remains.
- **Live branch count: 262 refs** (agent 1, archive 2, unprefixed 5, chore 3, deps 8, design 1, docs 21, feature 125, fix 4, integration 22, migration 1, privacy 3, release 3, research 3, security 44, test 7, ui 9).
- Four merged, unprotected zero-ahead refs remain cleanup candidates: integration/build303-mainline-port-v3 (#46), privacy/build320-openrouter-strict-request-policy-v3 (#72), security/build304-workcenter-owner-session-redaction-v2 (#52), security/build334-clean-mainline-port-v3 (#97). Tag, device-evidence and external-reference checks remain; no refs deleted.
- Dropbox's latest independently verified Full/Lite APK archive remains Build280 run1178. Build373 and Build376 Full/Lite debug ZIPs are downloaded and SHA-256 verified for owner testing but not uploaded to Dropbox; do not mark backup current.
- **No production release claim:** latest app on main remains Build365. CI on PRs does not update main or create a released app version.

## Cleanup safety

No branch refs were deleted or force-moved. Preserve Build178 snapshot, pre-integration main archive, active PR branches and unique feature/security history. Branch deletion requires review/automation/tag/device/external-reference checks, disposition of unique commits, a recoverable source archive and a fresh head check. Current GitHub connector has no branch-delete operation.
