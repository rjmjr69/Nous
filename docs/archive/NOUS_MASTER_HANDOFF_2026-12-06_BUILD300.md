# NOUS Master Handoff — December 6, 2026 — Build300

**Authoritative live status:** [NOUS_STATUS_2026-12-06_BUILD300.md](NOUS_STATUS_2026-12-06_BUILD300.md)  
**Repository:** https://github.com/rjmjr69/Nous  
**Current feature frontier:** Build300 — OpenRouter privacy disclosure refinement  
**Build300 version:** 1.10.287 / versionCode 300  
**PR:** [#39](https://github.com/rjmjr69/Nous/pull/39)  
**Exact head at checkpoint:** `e05e319abed12d742508938c01d3a5891750720a`  
**Checkpoint:** December 6, 2026, approximately 5:55 PM EST.

## Mission

NOUS is a lightweight, free-first, owner-controlled Android universal assistant: familiar chat, modular AI providers, provider/model intelligence, research, persistent encrypted owner knowledge, bounded agent execution, a real task workspace and carefully scoped integrations.

The app owns policy. Models may propose plans and tool calls; they cannot grant themselves authority, approve their own actions, authorize paid services or bypass owner-session checks.

## Non-negotiable rules

1. Free Only is the default. Paid API use requires explicit owner authorization for that use; paid providers must never be selected as automatic fallbacks.
2. Owner approval is exact-action and single-use where applicable. Guest and locked sessions cannot see owner-only approvals, private notes or diagnostics.
3. External writes, broad Android permissions, background execution and release signing require explicit owner approval.
4. Provider/model attribution must come from actual execution metadata. Do not infer the provider from model text or requested route.
5. OpenRouter request-level privacy flags are not proof of account-level ZDR-only. Safety Retention and external-tool retention must be disclosed accurately.
6. Preserve response-only pinch zoom. Never scale the whole chat list or app chrome.
7. Build from committed `AetherAI/` source and direct Gradle workflow. Do not resurrect the stale Build178 ZIP as a build source.
8. Exact-head CI evidence is required. A passing older SHA does not validate a newer branch head.
9. Debug APKs are not release-signed.
10. Work Center activity, status, timestamps and provider labels must derive from real host records.

## Verified mainline state

- PR #32 merged the Build295 Signal Loom Work Center component to `main`. Exact-head run #1618 passed 590 Full and 590 Lite tests (101 suites each), Full/Lite Lint, debug APK assembly, metadata, source archive and diagnostics. Phone acceptance remains outstanding.
- PR #36 merged a trusted-intent matching positive-control test; it is test-only.
- Mainline Gradle metadata still reports Build285 (1.10.251 / code 285). PR #40 is the refreshed metadata-only Build295 alignment (1.10.282 / code 295), draft/open, exact-head PR run #47712827374 in progress. PR #40 supersedes #38 and #35.
- Build300 PR #39 is draft/open, based on Build299. Exact-head PR #47713044919 and push #47713039431 are in progress.
- Build299 PR #37 exact-head PR run #47713019584 is in progress.
- Build298 PR #34 exact-head push run #47712991348 is in progress; latest PR query says mergeable=true.
- Build296 selective integration PR #31 exact-head PR #47711370504 and push #47711364709 succeeded.
- Build297 Pollinations redirect hardening PR #29 passed exact-head push run #1648. Physical-device image generation remains unverified.

Read [live status](NOUS_STATUS_2026-12-06_BUILD300.md) for exact branches, heads and gates.

## Build300 implementation

PR #39: `feature/build300-openrouter-privacy-disclosure` → `feature/build299-work-center-activity-polish`.

Changes:
- Adds strict/standard privacy disclosure helper in Work Center policy.
- Strict disclosure says NOUS requests ZDR and denies data collection; account-level ZDR-only settings are not verified; Safety Retention may remain; ZDR applies to inference routing rather than external tools; documented narrow CSAM/legal-preservation exceptions exist.
- Standard privacy disclosure remains distinct and does not imply strict privacy.
- Adds unit tests for required statements and standard-mode behavior.
- Updates KDoc for OpenRouter request-level policy semantics.
- Adds Build300 changelog and version 1.10.287 / code 300.
- Adds Build300 push workflow trigger.

This is presentation/disclosure-only. The OpenRouter request fields and routing behavior remain unchanged. No new permission, provider call, external write, billing behavior or background execution.

## Integration and branch strategy

### Mainline metadata
- PR #40: refreshed Build295 metadata-only alignment to main, pending exact-head CI #47712827374.
- PR #38 and #35: superseded; do not merge ahead of #40.

### GUI stack
- PR #31: selective Build296 Work Center + Welcome Workspace integration; both PR and push run #47711370504 / #47711364709 passed. Compare as a possible cleaner source-tree integration path.
- PR #29: Build297 Pollinations redirect hardening; run #1648 passed, device test outstanding.
- PR #34: Build298 Work Center navigation; run #47712991348 in progress.
- PR #37: Build299 Work Center activity polish; run #47713019584 in progress.
- PR #39: Build300 privacy disclosure; runs #47713044919 and #47713039431 in progress.
- PR #28 is the older whole-chat-zoom variant; do not merge as-is because it conflicts with response-only zoom.

Do not merge a feature branch merely because it is mergeable or tests pass. Check full diff, base, unique commits, source-tree compatibility, owner/guest isolation and exact-head CI. Do not discard Build297 redirect security.

## Provider privacy and image auth

Research is updated in [NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md).

OpenRouter:
- `zdr=true` follows account/guardrail Safety Retention settings; it does not independently force ZDR-only.
- `data_collection=deny` is complementary and distinct.
- Account-level ZDR-only must exclude Safety Retention for relevant model groups.
- ZDR applies to inference routing, not external tools/plugins/backends.
- Documented CSAM screening and legal-preservation exceptions mean never promise absolute zero retention.

Pollinations:
- `pk_` is a public app/client identifier, not the generation credential.
- User-authorized `sk_` is the generation credential.
- Quest-only server attestation remains mandatory before generation.
- A healthy, non-paid-only catalog model is not sufficient proof that paid balance cannot be used.
- Budget checks are estimates, not guaranteed final-charge ceilings.
- Existing device flow remains supported; consider PKCE only after registered callback/state validation.

## Parallel workstreams

Continue independently:
1. Source-tree migration and PR #7 review/ancestry reconciliation.
2. OpenRouter model catalog, exact IDs, capabilities, pricing/free eligibility, streaming/tool calls, quota handling, health and actual route diagnostics.
3. Agent execution: bounded tools, checkpoints, cancellation, intent provenance, exact approvals, owner-session rechecks and replay protections.
4. Pollinations redirect hardening, key restrictions, Quest-only attestation and actual image bytes.
5. Encrypted backup/restore, allowlists, secret exclusions, rollback and Dropbox artifact archive.
6. Penpot read-only MCP bridge and least-privilege owner-controlled access.
7. GUI: Work Center, chat-first welcome, responsive layouts, accessible owner review, truthful task activity.

## Immediate resume checklist

1. Poll current Build300/299/298/295 runs and inspect jobs/artifacts on exact heads.
2. Review PR #39 full stacked diff; do not assume its last commit is the whole feature.
3. Validate PR #40 before calling Build295 metadata aligned on main.
4. Compare PR #31 with the GUI chain and pick the safest selective source-tree integration path.
5. Update every current entry-point document and Dropbox Control Center after CI changes.
6. Continue provider, agent/security, backup and GUI research independently.
7. Physical-device acceptance remains an owner checkpoint: 320/360/393 dp, large text, TalkBack, navigation, owner/guest isolation, response-only zoom, actual OpenRouter route metadata and real image generation.
8. Paid API use, account privacy settings, new permissions, external writes, signing and publication remain owner-controlled.

## Handoff discipline

Record branch, exact SHA, PR, workflow run ID, event, final conclusion, test totals, APK/source/diagnostic artifact links and remaining device gates. Do not record “passed” until the final run conclusion is success on the current head.
