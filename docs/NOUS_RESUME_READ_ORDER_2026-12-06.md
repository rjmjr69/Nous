> **NOUS mainline checkpoint — December 7, 2026:** Merged to main: #46 Build303 integration, #47 OpenRouter Fastest routing, #49 actual serving-provider attribution, #50 credential-safe Pollinations HTTP, #52 Build304 owner-session privacy and verified-step checkpoints. Build305 PR #54 now targets main at version 1.10.292 / code 305; encrypted DataStore idempotency journal is implemented, registry dispatch integration remains pending. Exact-head PR CI #1938 is running. Keep automatic retries, external-write expansion, release signing and distribution disabled until the corresponding safety gates pass.

> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 28 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

# NOUS Resume Read Order — December 6, 2026 (Build299)

Use this index after a break. Always begin with the live status file because branches and CI can advance faster than static handoffs.

## Read in this order

1. [README](../README.md) — current quick links.
2. [Live status — Build299](NOUS_STATUS_2026-12-06_BUILD299.md) — exact PR heads, workflow runs, merges and next gates.
3. [Master handoff — Build299](NOUS_MASTER_HANDOFF_2026-12-06_BUILD299.md) — product invariants, workstreams and resume checklist.
4. [Roadmap to completion](NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md) — product gates and definition of done; read its live checkpoint first.
5. [Project map](NOUS_PROJECT_MAP.md) — architecture and branch topology; read its live checkpoint first.
6. [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) — long-term capabilities and safety requirements.
7. [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06.md) — current PR/branch relationships.
8. [Build history](NOUS_BUILD_HISTORY.md) — validation evidence and artifacts.
9. [Build299 changelog](../AetherAI/BUILD299_CHANGELOG.md) on `feature/build299-work-center-activity-polish`.
10. [Build295 Work Center design](NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md) — approved scope versus exploratory notes.
11. PRs #31, #29, #34, #37 and #38 — inspect exact current diffs and CI.

## Resume rules

- Confirm each branch's exact current head and final workflow conclusion before claiming success.
- PR #34 currently reports `mergeable=false`; reconcile before integration.
- PR #37 push/PR runs #1657/#1658 were in progress at the live checkpoint.
- PR #31 PR run #1651 passed; push #1650 was in progress.
- PR #38 is the replacement for stale PR #35; do not merge #35.
- Do not confuse merged Work Center component PR #32 with complete navigation wiring or phone acceptance.
- Do not return to the root-level ZIP / Build178 snapshot as a build source.
- Paid-provider use, external writes, new permissions, phone acceptance, signing and release publication remain owner gates.
