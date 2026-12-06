# NOUS Master Handoff — December 6, 2026 — Build301

**Live status:** [NOUS_STATUS_2026-12-06_BUILD301.md](NOUS_STATUS_2026-12-06_BUILD301.md)  
**Repository:** https://github.com/rjmjr69/Nous  
**Feature frontier:** Build301 — OpenRouter credential redirect hardening  
**Version:** 1.10.288 / code 301  
**PR:** [#41](https://github.com/rjmjr69/Nous/pull/41)  
**Head:** `ab37d27251fac0909c582eaa6cc35709aa4fe341`  
**Base:** Build300 branch head `e05e319abed12d742508938c01d3a5891750720a`  
**Checkpoint:** December 6, 2026, approximately 6:05 PM EST.

## Product mission

NOUS is a lightweight, free-first, owner-controlled Android universal assistant with chat, modular AI providers, model/provider intelligence, research, encrypted owner knowledge, bounded agent execution, a real task workspace and carefully scoped integrations.

The app owns policy. Models can propose plans and tool calls but cannot grant themselves authority, approve actions, authorize paid APIs or bypass owner-session checks.

## Non-negotiable requirements

1. Free Only remains the default. Paid providers never become automatic fallbacks; paid API use requires explicit owner authorization.
2. Exact-action approvals are owner-visible and single-use where applicable. Guest/locked states cannot see owner-only approvals, private notes or diagnostics.
3. External writes, broad permissions, background execution and release signing remain explicit owner gates.
4. Provider/model attribution comes from actual serving metadata, never inferred from requested route or response prose.
5. OpenRouter request-level privacy fields are not proof of account-level ZDR-only. Safety Retention, external-tool handling and documented exceptions must be explained accurately.
6. Response-only pinch zoom remains scoped to assistant responses.
7. Build from committed `AetherAI/` source and direct Gradle workflow. Do not use the stale Build178 root ZIP.
8. Exact-head CI is required. Old passing SHAs do not validate newer commits.
9. Debug APKs are not release-signed.
10. Work Center counts, timestamps, status and route attribution must be grounded in app-owned records.

## Verified milestones

### Build300 PR #39 — passed
Build300 privacy disclosure passed exact-head PR run #47713044919 and push #47713039431. Full 594/594 and Lite 594/594, 100 suites each, zero failures/errors/skips; Full/Lite Lint, APK assembly, metadata, source archive, diagnostics and reports passed. Full SHA-256 `5b5574598731cd9fd49a990804472f2ce72f41ecec6c239f49bb577e050a9e15`; Lite SHA-256 `f23f5e5393b879f3801a8cdecde60a86e7c56f9313eac327df5504687e90d0a8`. Debug only. PR remains draft/open pending review/merge and phone acceptance.

### Build295 metadata PR #40 — passed
PR #40 exact-head PR run #47712827374 / run #1666 passed source verification, Full/Lite tests, Lint, debug APK assembly, metadata and artifacts. It aligns mainline metadata to 1.10.282 / code 295. Draft/open; owner review/merge gate remains. PRs #38/#35 are superseded.

### Build301 PR #41 — in progress
Authenticated OpenRouter model catalog and endpoint catalog clients now disable both HTTP and HTTPS redirect following. Existing timeout values and endpoint URLs are unchanged. Two tests assert both flags on both actual clients. Version 1.10.288 / code 301. Exact-head push #47713572635 and PR #47713578141 in progress. Do not claim pass until completed.

### Build296 selective integration PR #31 — passed
PR run #47711370504 and push #47711364709 passed. It remains a draft integration alternative; compare it with the stacked GUI chain before integration.

## Build301 implementation details

The source audit found two authenticated OpenRouter clients still using OkHttp's default redirect-following:
- `OpenRouterModelCatalog`: user-scoped model catalog request with Bearer key.
- `OpenRouterEndpointCatalog`: per-model provider endpoint request with Bearer key.

The key metadata/quota client and chat-completion provider already disabled redirects. Build301 closes the remaining two gaps:
- `followRedirects(false)`;
- `followSslRedirects(false)`;
- preserve connect/read/call timeouts;
- fail through existing unsuccessful-response handling on 3xx;
- tests inspect actual client settings.

No changes to billing, pricing, routing, provider eligibility, Free Only, fallback, permissions, external writes, background tasks or account scopes.

## Current PR dependency map

- PR #32 merged the Build295 Work Center component into main; run #1618 passed 590 Full and 590 Lite tests, 101 suites each, Lint, APK assembly and artifacts.
- PR #36 merged a trusted-intent matching positive-control test; test-only.
- PR #40 is current Build295 metadata alignment; exact-head CI passed.
- PR #31 is selective Build296 source-tree integration; both CI events passed.
- PR #29 is Build297 Pollinations redirect hardening; run #1648 passed; real device image generation remains.
- PR #34 is Build298 navigation; run #47712991348 in progress.
- PR #37 is Build299 activity polish; run #47713019584 in progress.
- PR #39 is Build300 privacy disclosure; both exact-head CI events passed.
- PR #41 is Build301 OpenRouter credential redirect hardening; both exact-head CI events in progress.

Do not merge a PR solely because GitHub says mergeable=true. Check exact head, full diff, CI, base ancestry and owner/device gates.

## PR #7 source migration disposition

Detailed review disposition: [NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md](NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md).

PR #7 has passed exact-head CI #1531/#1532 but is not mergeable against current main. Compare reports 202 commits ahead / 34 behind, diverged, 325 changed files; latest PR metadata reports mergeable=false. Its current head is Build280-era and contains broad source/history changes. Main already contains the committed source tree and Build285 metadata. Do not merge, force-push or mass-rebase PR #7. A selective reconciliation is required if any unique content remains needed. PR #31 is a newer selective Build296 integration candidate with both CI events passing.

## Provider privacy and Pollinations

Read [provider research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md).

- OpenRouter `zdr=true` follows account/guardrail Safety Retention settings; `data_collection=deny` is separate. Neither proves account-level ZDR-only.
- ZDR is inference routing, not external tools/plugins. CSAM/legal-preservation exceptions exist.
- All OpenRouter clients carrying bearer credentials must disable redirect following.
- Pollinations `pk_` is a public client identifier; `sk_` is the user-authorized generation credential.
- Quest-only attestation remains mandatory. Budget checks are not a guaranteed final charge ceiling.

## Parallel workstreams

Keep moving independently:
1. OpenRouter provider intelligence: model catalog freshness, IDs, modality/tool capability, price/free eligibility, endpoint allowlists, quota reset, actual route attribution and diagnostics.
2. Agent execution/security: bounded schemas, exact intent provenance, approvals, durable checkpoints, cancellation, owner-session rechecks and replay resistance.
3. Pollinations: real image generation, redirects, key scope and Quest-only.
4. GUI: chat-first welcome, Work Center, task status, responsive/accessibility and truthful route reporting.
5. Backup/restore: encryption, allowlists, secret exclusions, rollback, Dropbox exact artifact verification.
6. Penpot/MCP: least-privilege read-only first, owner-approved external writes.
7. Source-tree integration and PR #7 selective ancestry reconciliation.

## Immediate next actions

1. Poll Build301 push/PR runs #47713572635/#47713578141; inspect tests, Lint, APKs, metadata, hashes and artifacts.
2. Poll Build298 #47712991348 and Build299 #47713019584.
3. Review Build301's full stacked diff from Build300 and ensure the workflow branch filters cover push and PR events.
4. Review PR #40 and merge only after owner approval; exact-head CI is green.
5. Compare PR #31 against the GUI chain; preserve Pollinations redirect hardening and response-only zoom.
6. Keep PR #7 unmerged while divergent; do not let it block other work.
7. Continue provider, agent/security, backup, Penpot and GUI work in parallel.

## Owner-only gates

Physical-device acceptance, actual image generation, live provider attribution, account-level ZDR-only configuration, paid APIs, new permissions, external writes, signing-key decisions and release publication require owner intervention.


## Owner approval / private notes / response zoom branch stack

These are older independent branches; do not confuse them with the Build296–301 GUI stack.

| PR | Build / branch | Base | Exact-head push CI | GitHub state / compare |
|---|---|---|---|---|
| #16 | Build291 owner-approved private notes through chat tool loop — `feature/build291-chat-approved-local-note`, head `4f60dedc2f48438818e63bc7cb0a84f90f46c60d` | Build289 branch | #1381 passed | Draft/open; mergeable=true; 23 commits ahead, 0 behind its base |
| #13 | Build289 owner-approved encrypted local note action — `feature/build289-owner-approved-local-note`, head `5fe8e441db6e19b20758e86083784ef9ec736c1f` | Build288 branch | #1364 passed | Draft/open; mergeable=false; 24 ahead / 1 behind |
| #11 | Build287 response-only pinch zoom — `feature/build287-response-only-zoom`, head `14359c58520975159155817e57e1044da5fb5744` | Build286 branch | #1352 passed | Draft/open; mergeable=false; 20 ahead / 14 behind |

All three are stacked on earlier owner-approval branches and their push CI runs passed on the listed heads, but no PR-event run was returned for these exact heads. Keep the response-only zoom requirement; do not replace it with whole-chat scaling. Preserve encrypted private-note storage, exact owner approval, guest isolation and one-use action grants. Reconcile each branch against current main/selected integration base before any merge; do not force-push.


## Build301 PR-event validation milestone — December 6, 2026, approximately 6:15 PM EST

Build301 exact-head pull-request run #47713578141 (run #1688) **passed**:
- Full unit tests: 596/596 across 101 suites; zero failures/errors.
- Lite unit tests: 596/596 across 101 suites; zero failures/errors.
- Full/Lite Android Lint passed.
- Full/Lite debug APK assembly passed.
- APK metadata, source archive, diagnostics, test/lint reports and artifact uploads passed.
- Source verification reports versionName 1.10.288 / versionCode 301 and 138 source files.
- Full debug APK SHA-256: `514b781d0e18cd3515cab4a024e2c238b57558be308328ecd47cb41de9d450aa`.
- Lite debug APK SHA-256: `0db085b72f9855c68f1dfba76fb79ed43c100ef3e8d52de592ac0e6e745af4db`.
- Debug builds only; not release-signed.

Build301 push run #47713572635 was still in progress at this checkpoint. Do not mark the complete Build301 workflow matrix green until that push run also succeeds.


## Build301 complete exact-head CI milestone — December 6, 2026, approximately 6:20 PM EST

Both Build301 workflow events now passed on exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`:
- PR run #47713578141 (run #1688): success.
- Push run #47713572635 (run #1687): success.
- Each run passed source verification, Full/Lite unit tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 596/596 tests across 101 suites; Lite 596/596 across 101 suites; zero failures/errors.
- PR run #1688 Full APK SHA-256 `514b781d0e18cd3515cab4a024e2c238b57558be308328ecd47cb41de9d450aa`; Lite `0db085b72f9855c68f1dfba76fb79ed43c100ef3e8d52de592ac0e6e745af4db`.
- Push run #1687 Full APK SHA-256 `a7e11a651850e92cf9c6fb94445800dfa8c0000a4a3f525338511825b4fb92eb`; Lite `3ae5143066ba5774915269bb4c0e0261b057ea6eabeacd5397db4ec0d57c8507`.
- Both sets are debug APKs, not release-signed. Artifacts are present on GitHub Actions and have not been uploaded to Dropbox in this session.

Official OpenRouter API reference for listing model endpoints explicitly documents Bearer authentication for `GET /api/v1/models/:author/:slug/endpoints`. Therefore the Build301 fix preserves the Authorization header but disables redirect following, rather than removing required authentication. Reference: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints.
