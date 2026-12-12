# NOUS — Current Project Status

**Status date:** December 12, 2026 (17:21 UTC evidence snapshot)  
**Repository:** [rjmjr69/Nous](https://github.com/rjmjr69/Nous)  
**Default branch:** `main`  
**Verified main commit:** `8175f20c092e2967199da545df99a7dbee99cccc` (Build371 documentation cleanup merged)  
**Latest successful main Android CI:** [run #2674](https://github.com/rjmjr69/Nous/actions/runs/48973248439)  
**Latest application build on main:** Build365 — Android 1.10.322, versionCode 335.

> This README is the current entry point. Historical checkpoint notes are preserved in [the December 12 README history archive](docs/NOUS_README_HISTORICAL_CHECKPOINTS_2026-12-12.md). PR-only changes are not merged application code.

## Current verified state

- PR #147 / Build371 documentation cleanup merged as `8175f20c092e2967199da545df99a7dbee99cccc`. The README and cleanup report were consolidated; 21 historical links were corrected; prior content was preserved.
- Main remains on Build365 application code. Build371 is documentation-only; no app version or APK release was created by its merge.
- Build373 PR #149 exact-head Android CI #2694 passed. Its Full/Lite debug APK archive is available for owner testing (ZIP SHA-256 `c397b15a82f11ebed8c318252b0257ebc6a6f69267fa9bc212fbe2b206d6a384`); it is not production-signed or uploaded to Dropbox. Build374 PR #150 extends credential recovery integrity and has exact-head Full/Lite CI #2739 in progress; CodeRabbit re-review is in progress.
- Build369 original PR #145 exact-head Android CI #2695 and process-death run #179 passed. Its mainline synchronization PR #151 has Android CI #2733 and process-death run #186 in progress after the app-startup ANR fix; CodeRabbit re-review is in progress.
- Build372 PR #148 exact-head CI #2682 passed and CodeRabbit approved; physical ARM64 lifecycle acceptance remains.
- Build376 PR #153 code-head CI #2709 passed and CodeRabbit approved; exact-head CI #2724 is running after changelog-only update. Full/Lite debug ZIP SHA-256 `54f5665ea0126c7db490405c7239055e56a8037c684e0b40b537d9cf77df3006` verified for owner testing, not release-signed or uploaded to Dropbox. Full/Lite debug APK ZIP is available for owner testing (SHA-256 `54f5665ea0126c7db490405c7239055e56a8037c684e0b40b537d9cf77df3006`); debug only, not release-signed or uploaded to Dropbox. Physical ARM64 acceptance remains.
- Build370 PR #146 CI #2681 passed but review identified recovery-integrity gaps; Build373 and Build374 are follow-up hardening, not merged releases.
- Eleven pull requests are open: #125, #128, #129, #145, #146, #148, #149, #150, #151, #152 and #153. Exact-head CI, independent review and device gates remain authoritative.
- Latest verified Dropbox Full/Lite APK archive remains Build280 run1178. Build373 and Build376 Full/Lite debug ZIPs are checksum-verified for owner testing but not uploaded to Dropbox; Build365 artifacts also remain outside Dropbox.

## Cleanup and branch safety

The live GitHub inventory contains 262 branch refs: feature 125, security 44, integration 22, docs 21, ui 9, deps 8, test 7, unprefixed 5, fix 4, chore 3, privacy 3, release 3, research 3, archive 2, agent 1, design 1 and migration 1. The count includes `main` and the three Penpot/chatgpt unprefixed refs. No branch refs were deleted or force-moved.

Four merged, unprotected branch refs compare as zero commits ahead of main and remain cleanup candidates pending tag, device-evidence and external-reference checks. The connected GitHub integration exposes no branch-delete action. Do not imitate deletion by force-moving refs to `main`.

## Product and security invariants

- Free Only is the default. Paid services, models, APIs and fallbacks require explicit owner approval.
- Owner-only access, least privilege, exact-action approval, bounded capability grants, durable idempotency and independent result verification remain mandatory.
- Credential, backup, journal and durable-agent state must fail closed on unreadable or unauthenticated data; never interpret corruption as an empty store or overwrite recoverable data.
- Credential recovery must validate backup-only credential counts before merging local state. Backup export must be blocked while aggregate credential-vault recovery or system-restore rollback is incomplete.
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

Build365 is the latest application build verified on main. Do not label PR-only work as merged, release-ready or device-accepted. For current APKs and exact checks, use the linked GitHub Actions evidence and verify artifact SHA-256 values before distribution or backup. Physical ARM64 acceptance remains separate from CI.
