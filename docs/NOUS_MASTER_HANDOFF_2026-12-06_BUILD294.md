# NOUS Master Handoff — 6 December 2026 — Build294

## Current objective
Consolidate the Android feature line (Build285–Build294) onto the hardened committed-source tree, validate it on Full and Lite variants, and only then merge the integrated source line to `main`. Keep the Penpot read-only plugin as a separate already-merged component.

## What is merged
- Penpot read-only bridge PR #8 is merged to `main` (`d6924af`); security hardening PR #15 was merged into its feature base first (`43c4369`). Run #43 passed the source revision; the only later changes were generated bundle and main-history synchronization. Pages remains disabled.
- Build294 stack merges are complete through Build286:
  - PR #20 → Build293/294 (`5810701`)
  - PR #18 → Build292 (`9d199e9`)
  - PR #17 → Build290 (`6798784`)
  - PR #14 → Build288 (`de653e8`)
  - PR #12 → Build286 (`649be89`)
- PR #10 remains open from Build286 to Build285. Updated exact-head CI run #1510 is in progress.

## Immediate work queue
1. **Finish PR #10 CI (#1510).** If it passes, update the PR description and merge into Build285. If it fails, inspect the diagnostics artifact, fix only the failing issue, and rerun exact-head CI.
2. **Finish PR #7 CI (#1506).** Source verification passed; Full/Lite tests, Lint and APK assembly are running. The prior positive-control failures were fixed by using a fresh single-use intent and an active-owner validator.
3. **Finish PR #22 CI (#1507).** This draft ports Build285 navigation, OpenRouter capability metadata and Pollinations Quest-only image generation onto PR #7's source tree. Review all test results and APK metadata before merging into PR #7.
4. **Reconcile OpenRouter privacy semantics.** Request-level `zdr=true` and `data_collection=deny` do not override account-level Safety Retention settings. Add a clear UI/handoff warning; do not claim zero retention unless account settings or a guardrail are configured and owner-verified.
5. **After PR #7 + #22 are stable, port the Build286–294 stack onto the committed-source integration branch.** Do not blindly merge the old Build285 branch. Port feature commits/file changes and resolve conflicts in MainActivity, provider catalog, provider clients, build config and workflow. Keep owner-security fixes.
6. **Update canonical docs and run a clean Full/Lite build from the final integration head.**
7. **Phone acceptance:** user installs debug APK and verifies response-only zoom, owner approval inbox, owner-private notes, compact navigation and real Pollinations image generation.

## Important branch relationships
- `main`: docs and Penpot read-only plugin are merged; Android source migration is not yet merged.
- `migration/build280-source-tree-ci`: PR #7, current source/security line.
- `integration/build285-features-onto-build280-source-tree`: PR #22, file-by-file Build285 port onto PR #7.
- `feature/build285-integrated-navigation-model-manager`: Build285 base for the feature stack.
- Build286/288/290/292/293/294 branches are stacked on the Build285 lineage; PR #10 is the final parent PR still open.

The Build285 and Build280 lines diverged. The PR #22 integration branch is intentionally not a wholesale merge of Build285; it ports the 23-file feature delta and preserves source-tree security changes.

## Provider/privacy facts to preserve
- OpenRouter free tier: 20 RPM, 50 requests/day; failed attempts count. The app enforces a local RPM window and daily reservations. It uses catalog-verified `:free` model IDs; the `openrouter/free` alias is not currently used.
- OpenRouter request-level filters: `provider.zdr=true`, `data_collection=deny`. Account-level Safety Retention can still apply on self-serve accounts unless the owner configures ZDR-only / disables Safety Retention through account privacy settings or a guardrail. NOUS cannot change or verify those settings.
- Pollinations device flow: `https://enter.pollinations.ai/api/device/code` and `/api/device/token`. Device flow returns a scoped `sk_` secret key. Optional `pk_` is only an app/client identifier. `GET /account/key` verifies `questPollenOnly`, key budget and model permissions. Paid-only models and paid-balance fallback are forbidden.
- Pollinations image response exposes `x-model-used`; model catalog is live and filters unhealthy/paid-only models. The app rejects unsupported MIME types and reports the actual model/request ID where available.
- All credential-bearing clients must disable redirects; do not forward bearer credentials to redirect targets.

## Hard safety gates
- Free Only default; no automatic paid fallback, no credit purchase, no paid API use without explicit owner authorization.
- Model output is never execution authority.
- Consequential writes require exact owner approval bound to the action envelope.
- Guest sessions cannot access owner approvals or private notes.
- No arbitrary shell, arbitrary file paths, unrestricted network writes, or background execution.
- No production signing or release publication without a separate explicit owner decision.

## Owner decision needed
The Build295 Signal Loom / Work Center Figma direction is ready for review but not implementation-approved. Ask the owner to approve that visual direction before replacing the current chat/Work Center GUI. The docs-only spec is on the docs branch; no production UI was changed for that proposal.
