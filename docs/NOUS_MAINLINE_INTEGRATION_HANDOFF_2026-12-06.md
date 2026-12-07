> **LIVE STATUS — December 6, 2026:** Main remains Build285. PR #46 v3 exact-head push #47728421558 and PR #47728426389 both passed Full/Lite tests, Lint, debug APKs, metadata, source archive and diagnostics. PR #47 Fastest routing (#47728063425), PR #49 selected-provider attribution (#47728781818) and PR #50 credential-safe HTTP (#47728996265) passed their PR workflows. PR #48 updates 19 GitHub docs. PR #44 stale, #45 included in #46, #29 unsafe and superseded by #50. Three current Dropbox Paper docs were updated and re-read. All PRs remain draft/open; no merge, signing or phone acceptance claimed.

---

> **LIVE STATE — December 6, 2026:** Main remains Build285. PR #46 v3 is the preferred integration candidate (27 ahead / 0 behind, head `451c5864c60984330c3cf6781daaeeef58032ddc`); exact-head push #47728421558 and PR #47728426389 both passed all workflow steps and produced Full/Lite APK, source archive and diagnostics artifacts. PR #47 Fastest routing PR run #47728063425 passed. PR #49 selected-provider attribution head `1911e50dea06c11bcfad9dc1cf53f8b592eb6dc7`, run #47728781818 in progress. PR #50 credential-safe redirect policy head `c191c48bd65872d08e5d3d46328506b7f33bae6c`, run #47728996265 in progress. PR #48 synchronizes 19 GitHub project documents. PR #44 stale, #45 included in #46, #29 unsafe and superseded by #50. Dropbox current Paper docs revision 5. Build303/302 exact-head CI passed both events. No merges, signing or phone acceptance claimed.

---

> **LIVE STATE — December 6, 2026:** Main remains Build285. PR #46 v3 is the preferred integration candidate (27 ahead / 0 behind, head `451c5864c60984330c3cf6781daaeeef58032ddc`); exact-head push #47728421558 and PR #47728426389 in progress. PR #47 Fastest routing run #47728063425 in progress. PR #49 selected-provider attribution head `1911e50dea06c11bcfad9dc1cf53f8b592eb6dc7`, run #47728781818 pending. PR #50 centralized credential-safe redirect policy head `c191c48bd65872d08e5d3d46328506b7f33bae6c`, run #47728996265 in progress. PR #48 docs sync updated. PR #44 stale, #45 included in #46, #29 unsafe and superseded by #50. Dropbox current Paper docs are revision 4. Build303/302 exact-head CI passed both events. No merges, signing or phone acceptance claimed.

---

> **LIVE CHECKPOINT — December 6, 2026:** Main remains Build285. Preferred integration PR #46 is at head `451c5864c60984330c3cf6781daaeeef58032ddc`, 27 ahead / 0 behind, with exact-head push #47728421558 and PR #47728426389 in progress. It combines the Build296–303 selective port with Work Center and welcome accessibility. PR #44 v2 is stale/superseded (24 ahead / 31 behind). PR #45 GUI-only is included in #46. PR #47 Fastest-to-latency routing fix is in CI (#47728063425). PR #49 selected-provider attribution is latest at `722d656855693e2523de49f305c4cc514cc9daf7`; poll for exact-head CI. PR #48 synchronizes 15 GitHub docs. Three current Dropbox Paper docs were created and populated; old Markdown copies remain uneditable via Paper. Build303/302 exact-head CI passed both events. No merges, signing or device acceptance claimed.

---

> **LIVE STATE — December 6, 2026:** PR #46 is the refreshed main-based integration candidate (27 ahead / 0 behind, head `a55683db35200fbdf07bcae81233676981c201e7`); exact-head PR CI #47727968604 is in progress and push #47727942566 pending. It combines Build296–303 source changes with the Work Center accessibility improvements from PR #45. PR #44 is stale (24 ahead / 31 behind) and superseded. PR #45's CI #47727678495 is in progress; its changes are included in #46. PR #47 adds the missing OpenRouter Fastest -> latency sort; PR CI #47728063425 is in progress. Build303 (602 Full/Lite) and Build302 (598 Full/Lite) passed both exact-head events; Build301 passed both (596 each). Main remains Build285. No PR is merged or release-signed.
>
> Agent executor cancellation/approval timeout/verification bounds and owner-only recovery are already present on main. Pollinations phone image acceptance remains open. Dropbox recovery files can be fetched but cannot be edited through Paper (“Document is unavailable”); do not claim Dropbox mirrors are synchronized.

---

> **LIVE STATUS REFRESH — December 6, 2026:** Main head `cd8c5cbef80cf54dd0a249710c083f1c7d581856`; main app metadata remains Build285 / 1.10.251 / code285. Build303 exact-head push #47715399345 and PR #47715405341 passed (602 Full/Lite tests each, 103 suites each, Lint and debug APKs). Build302 push #47714720766 and PR #47714725780 passed (598 Full/Lite each, 101 suites each, Lint and APKs). Build301 both events passed (596 Full/Lite each). PR #44 exact head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1` passed PR run #47716339061, but branch is now 24 ahead / 31 behind current main; stale, draft/open, not merge-ready. Reconcile and rerun exact-head CI. No merge, release signing or phone acceptance claimed. Current active draft PR list and product invariants are recorded in the README live checkpoint.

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
