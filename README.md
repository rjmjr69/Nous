# NOUS — Current Project Status

**Status date:** December 12, 2026 (18:04 UTC evidence snapshot)  
**Repository:** [rjmjr69/Nous](https://github.com/rjmjr69/Nous)  
**Default branch:** `main`  
**Verified main commit:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292` (Build376 minimal conversation-first GUI merged)  
**Latest successful main Android CI:** [run #2674](https://github.com/rjmjr69/Nous/actions/runs/48973248439)  
**Latest main CI:** [run #2742](https://github.com/rjmjr69/Nous/actions/runs/49006859064) is running.  
**Latest application build on main:** Build365 — Android 1.10.322, versionCode 335. Build376 is a UI change, not a version bump.

> This README is the current entry point. Historical checkpoint notes are preserved in [the December 12 README history archive](docs/NOUS_README_HISTORICAL_CHECKPOINTS_2026-12-12.md). PR-only changes are not merged application code.

## Current verified state

- PR #147 / Build371 documentation cleanup merged as `8175f20c092e2967199da545df99a7dbee99cccc`. The README and cleanup report were consolidated; 21 historical links were corrected; prior content was preserved.
- PR #153 / Build376 minimal GUI merged as `8e55ac3ed4d22be073891e35b7aa8b18297fa292` after exact-head Full/Lite CI #2724 passed and CodeRabbit approved. Idle welcome is conversation-first; the crowded action-card grid is removed; secondary destinations remain behind More. Main CI #2742 is running.
- Build374 PR #150 current head `44f3ba464c65f02dd605efc388dbd3aa01478fb6`; Full/Lite CI #2743 is running and independent re-review requested. The follow-up atomically commits the OpenRouter OAuth key and PKCE linked-account completion record, keeps credentials unpublished while restore rollback is incomplete, and adds validation tests. Not merged or device-accepted.
- Build369 mainline-sync PR #151 current head `0d451bf4abdb5133c67cbc057a22322d9512a97a`; Android CI #2741 and process-death run #187 are in progress. WorkManager reconciliation is serialized off the startup/UI thread. The stale duplicate synchronous-scheduler review finding was checked against the current source and resolved.
- Build375 documentation PR #152 exact-head CI #2740 passed and CodeRabbit approved. It remains open pending final merge; its status snapshot is being refreshed to include Build376's merge.
- Build372 PR #148 exact-head CI #2682 passed and CodeRabbit approved; current-main reconciliation and physical ARM64 lifecycle acceptance remain.
- Build373 PR #149 CI #2694 passed; Build370 PR #146 CI #2681 passed. Both remain unmerged and have follow-up recovery-integrity work in Build374.
- Nine PRs remain open: #128, #129, #145, #146, #148, #149, #150, #151 and #152. PRs #125 (obsolete Compose BOM experiment) and #126 (superseded Core KTX declaration) were closed; branches are preserved. PR #147 and PR #153 are merged.
- Dropbox backup is current through Build376 run #2724. The Full/Lite APK ZIP, source archive, CycloneDX/SHA256 supply-chain evidence and diagnostics archive are uploaded and size-verified: APKs at /NOUS/Builds/APK/NOUS-Build376-Full-Lite-APKs-run2724.zip; source at /NOUS/Builds/Source-Archives/NOUS-Build376-source-archive-run2724.zip; evidence and diagnostics at /NOUS/Builds/Diagnostics/NOUS-Build376-supply-chain-evidence-run2724.zip and NOUS-Build376-build-diagnostics-run2724.zip. All are debug/test artifacts, not release-signed.

## Cleanup and branch safety

The live GitHub inventory contains 262 branch refs: feature 125, security 44, integration 22, docs 21, ui 9, deps 8, test 7, unprefixed 5, fix 4, chore 3, privacy 3, release 3, research 3, archive 2, agent 1, design 1 and migration 1. No branch refs were deleted or force-moved.

Four merged, unprotected branch refs compare as zero commits ahead of main and remain cleanup candidates pending tag, device-evidence and external-reference checks. The connected GitHub integration exposes no branch-delete action. Do not imitate deletion by force-moving refs to `main`.

## Product and security invariants

- Free Only is the default. Paid services, models, APIs and fallbacks require explicit owner approval.
- Owner-only access, least privilege, exact-action approval, bounded capability grants, durable idempotency and independent result verification remain mandatory.
- Credential, backup, journal and durable-agent state must fail closed on unreadable or unauthenticated data; never interpret corruption as an empty store or overwrite recoverable data.
- Credential recovery must validate backup-only credential counts before merging local state. Backup export must be blocked while aggregate credential-vault recovery or system-restore rollback is incomplete.
- OpenRouter OAuth key and PKCE completion record must be committed as one encrypted credential transaction before the UI activates the session.
- Provider networking must retain SSRF/DNS-rebinding protections, redirect restrictions and secret redaction.
- GUI direction remains minimal, conversation-first, adaptive and context-revealed. Specialist destinations stay behind progressive disclosure.
- No claim of “hack-proof” security is made; use defense-in-depth and evidence-based security gates.

## Required documentation rule

Every code, configuration, dependency, UI, security, workflow or agent-policy change must be documented with UTC timestamp, build, branch, commit SHA, requester/author, rationale, affected files, verification evidence, status, security implications and rollback. Keep README, roadmap, project map, branch inventory, build history and handoff synchronized.

## Start here

1. [Current universal assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
2. [Project map](docs/NOUS_PROJECT_MAP.md)
3. [Development handoff](docs/NOUS_MASTER_HANDOFF.md)
4. [Build history](docs/NOUS_BUILD_HISTORY.md)
5. [Current branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-11.md)
6. [December 12 GitHub branch-pruning audit](docs/NOUS_GITHUB_BRANCH_PRUNE_AUDIT_2026-12-12.md)
7. [Security review checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md)
8. [Current GitHub cleanup report](docs/NOUS_GITHUB_CLEANUP_2026-12-12.md)

## Build and release evidence

Build365 remains the latest application version on main. Build376's merged UI change did not increment the app version. Do not label PR-only work as merged, release-ready or device-accepted. For current APKs and exact checks, use the linked GitHub Actions evidence and verify artifact SHA-256 values before distribution or backup. Physical ARM64 acceptance remains separate.