> **Mainline checkpoint — December 7, 2026:** PR #46, #47, #49, #50, #52 and #54 are merged to main; current main is Build305, version 1.10.292 / code 305. Draft PR #55 is Build306 at version 1.10.293 / code 306. Its initial test compilation issue was corrected in 4b9ef813a857f82d60941af5f926b86060719c03; fresh push #1953 and PR #1954 are running. PR #48's previous exact-head CI #1950 passed, but this last documentation update needs a fresh run.

> **Mainline integration — December 7, 2026:** PR #46, #47, #49, #50 and #52 are merged. Build305 PR #54 targets main at version 1.10.292 / code 305; exact-head PR CI #1938 is in progress. See [Build305 status](NOUS_BUILD305_STATUS_2026-12-07.md). Registry dispatch integration and device acceptance remain outstanding.

> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 28 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

# NOUS Mainline Integration Handoff — December 6, 2026

**PR:** https://github.com/rjmjr69/Nous/pull/44  
**Branch:** integration/build303-mainline-port-v2  
**Base:** main at 38fcb8d01fdf27aa9b75ff1f44deccf7bbba0678  
**Head:** 81fad346e25406e98d1397c1bc9ef406b5ec5ee1  
**Version:** 1.10.290 / code 303  
**Diff:** 24 files; 889 additions; 43 deletions  
**CI:** PR #47716339061 / run #1698 in progress.

## Purpose

This is a clean, main-based integration candidate for the validated Build296–303 Work Center and OpenRouter improvements. The historical feature chain has substantial ancestry divergence from main, so its PRs must not be merged wholesale.

## Mainline baseline

- Main has the committed AetherAI source tree.
- PR #32 merged the Signal Loom Work Center component, but MainActivity on main did not yet wire the dedicated Work Center destination.
- Main's OpenRouterModelCatalog already disables both redirect types.
- Main's OpenRouterEndpointCatalog did not yet disable redirects and did not include Build302 health metadata.
- Main's Model Manager did not yet display provider endpoint health.
- Main's mainline version metadata was Build285 (1.10.251/code285) before this integration.

## Integrated features

1. Welcome Workspace (Build296).
2. Dedicated Work Center overflow destination and owner-state refresh (Build298).
3. Work Center activity polish (Build299).
4. OpenRouter privacy disclosure (Build300).
5. Authenticated endpoint-catalog redirect rejection (Build301).
6. Endpoint health parsing and backwards-compatible cache persistence (Build302).
7. Model Manager endpoint health snapshot (Build303).

The branch uses selected feature files and hunks; it does not wholesale replace MainActivity. It preserves current mainline-only code while porting the intended UI and provider behavior.

## Safety invariants

- Free Only remains unchanged and default.
- Health metrics do not change provider selection, route order, fallback or zero-price verification.
- Raw status codes are shown literally; no undocumented status-code mapping.
- Missing/stale health data is shown as unavailable.
- Owner-only approvals, notes and Work Center data remain hidden from guest/locked sessions.
- Strict privacy disclosure does not claim account-level ZDR-only.
- Redirects are rejected on authenticated OpenRouter catalog requests.
- No new Android permissions, paid API behavior, external writes or background execution.
- Debug APKs are not release-signed.

## Exact-head validation

PR run #47716339061 is in progress. The integration must independently pass Full/Lite tests, Lint, APK assembly, metadata and artifacts. Do not rely on green runs from PRs #39–#43 because the integration is a new merge result against main.

## Physical-device acceptance

After CI, owner acceptance is still needed for:
- Work Center navigation and task navigation;
- 320/360/393 dp compact widths and large text;
- TalkBack labels and focus order;
- guest/owner separation and approval state;
- response-only pinch zoom;
- Model Manager endpoint health rows and stale/unavailable state;
- actual provider/model attribution;
- Pollinations image generation.

## Next

Monitor PR #44. Fix integration-only issues on this clean branch. Keep the stacked feature PRs intact. Do not merge without owner approval.


## Feature-stack validation completed — December 6, 2026, approximately 6:50 PM EST

Build303 PR #43 passed both exact-head events on c7c9f1d28e2f352bf66a0fefd69092410e9936f1: push #47715399345 / #1696 and PR #47715405341 / #1697. Each passed 602 Full and 602 Lite tests across 103 suites, zero failures/errors, Full/Lite Lint, debug APK assembly, source verification, metadata, source archive, diagnostics and artifact uploads.

Build302 PR #42 passed both exact-head events on 4b3f30a7156a48d32413677baee5394ad4064262: push #47714720766 / #1691 and PR #47714725780 / #1692. Each passed 598 Full and 598 Lite tests across 101 suites, zero failures/errors, Lint and APK assembly.

Build301 PR #41 passed both exact-head events on ab37d27251fac0909c582eaa6cc35709aa4fe341: push #47713572635 / #1687 and PR #47713578141 / #1688. Each passed 596 Full and 596 Lite tests across 101 suites, zero failures/errors, Lint and APK assembly.

These feature-stack results are source-level validation only. Clean mainline integration PR #44 still requires its own exact-head CI; PR run #47716339061 / #1698 is in progress.
