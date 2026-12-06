# NOUS Status — 6 December 2026 — Build294 integration checkpoint

**Canonical checkpoint:** Build294 feature stack is consolidated through the Build286 branch; Build285-to-Build280 source-tree integration is underway. No Android feature stack has been merged to `main` yet.

## Main branch
- Penpot read-only bridge PR #8 merged to `main` as `d6924af`; hardening PR #15 was first merged into its base branch as `43c4369`.
- Penpot workflow run #43 passed on source revision `f996561`; the generated standalone bundle was committed by the guarded publication workflow. Pages upload/deploy was skipped because GitHub Pages is not enabled. No public deployment is claimed.
- Documentation checkpoint PR #21 is merged.
- Main still needs the Android committed-source migration and feature-line integration; do not treat the old root ZIP workflow as the final source build.

## Android feature stack — merged down the branch chain

| PR | Result | Current lineage |
|---|---|---|
| #20 | Merged as `5810701` | Build293/294 branch |
| #18 | Merged as `9d199e9` | Build292 branch |
| #17 | Merged as `6798784` | Build290 / OpenRouter provider-intelligence branch |
| #14 | Merged as `de653e8` | Build288 owner-approval-inbox branch |
| #12 | Merged as `649be89` | Build286 owner-approval-review branch |
| #10 | Open draft | Build286 head into Build285 base; exact-head run #1510 in progress |

The integrated Build294 feature set includes OpenRouter catalog/provider intelligence, request-level privacy filters, assistant-response-only zoom, encrypted owner-private notes, the explicit-intent local chat-note tool, and the owner approval inbox. Exact-head validation passed on the updated Build292 (#1473), Build290 (#1491), and Build288 (#1503) branches. PR #10's updated Build286 head is still under run #1510; do not merge it until that run succeeds.

## Committed-source migration and Build285 port
- PR #7, `migration/build280-source-tree-ci`, remains draft. Latest head `fa057d6`; run #1506 is in progress. Source verification passed. The preceding runs #1490 and #1501 each exposed one issue in the positive trusted-intent control; both are fixed in the current head.
- PR #22, `integration/build285-features-onto-build280-source-tree`, remains draft and targets PR #7's branch. It ports Build285 features file-by-file rather than merging the divergent Build285 branch wholesale.
- PR #22 includes compact navigation, live OpenRouter model capability metadata, Pollinations device sign-in, server-attested Quest-only key validation, a live non-paid image-model catalog, actual model/request attribution, and image MIME validation.
- PR #22 current exact-head run #1507 is in progress. The positive trusted-intent test fix was ported to the integration branch. Source verification is expected to run before Full/Lite tests, Lint and APK assembly.
- Do not merge PR #7 or #22 to `main` until both exact-head CI and the remaining security review are complete.

## Security and provider policy
- Free Only remains the default. No automatic paid fallback, automatic credit purchase, or paid provider use without explicit owner authorization.
- OpenRouter free-model limits are 20 requests/minute and 50/day on the free tier; failed attempts count. NOUS tracks daily reservations and a local RPM window. It uses exact `:free` model IDs, not the `openrouter/free` alias.
- OpenRouter request-level privacy sends `provider.zdr=true` and `data_collection=deny`. **This does not override account-level Safety Retention settings.** OpenRouter documents that self-serve accounts may still permit Safety Retention endpoints unless the owner configures ZDR-only privacy / disables Safety Retention at account level or through a guardrail. NOUS does not change or verify those settings and must not claim a zero-retention guarantee.
- Pollinations device flow uses `/api/device/code` and `/api/device/token`; `sk_` is the user-authorized secret key. An optional `pk_` is only an app/client identifier, not an API credential. The app verifies `questPollenOnly`, key budget and model permissions before generation; it never uses paid balance or buys credits.
- Credential-bearing HTTP clients disable redirects to prevent token forwarding.

## GUI roadmap
- Build285 compact navigation and Model Manager capability cards are in PR #22.
- Build295 Signal Loom / Work Center design specification is on the docs branch and awaits owner approval before implementation. The proposed design is not yet an approved code target.
- Physical Android acceptance remains outstanding for response-only zoom, owner approval inbox, private notes, compact navigation and Pollinations image generation.

## Release gates
- No production signing, release publication, permissions expansion, or paid-provider authorization has been performed.
- Debug APKs from earlier Build294 validation runs are not a release build.
- Owner phone acceptance and final source-tree/feature integration are still required.
