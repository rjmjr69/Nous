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
