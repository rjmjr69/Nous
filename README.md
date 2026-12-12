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
