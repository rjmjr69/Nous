# NOUS Live Status — December 6, 2026 — Build300

**Repository:** https://github.com/rjmjr69/Nous  
**Latest feature frontier:** Build300 — OpenRouter privacy disclosure refinement  
**Build300:** versionName 1.10.287 / versionCode 300  
**Build300 PR:** [#39](https://github.com/rjmjr69/Nous/pull/39) — `feature/build300-openrouter-privacy-disclosure` → `feature/build299-work-center-activity-polish`  
**Exact head:** `e05e319abed12d742508938c01d3a5891750720a`  
**Checkpoint:** December 6, 2026, approximately 5:55 PM EST.

## Executive status

Build300 is implemented and its draft PR is open. It makes the Signal Loom Work Center's strict-privacy disclosure accurate about request-level ZDR, data-collection denial, account-level Safety Retention choices, external tools and documented exceptions. It is presentation/disclosure-only; no routing policy, cost policy, permission, external write or background behavior changes.

Exact-head Build300 CI is running:
- PR run #47713044919 — in progress.
- Push run #47713039431 — in progress.

Do not claim Build300 passed until both current-head workflows finish and the Full/Lite tests, lint and APK assembly are verified.

## Mainline state

- PR #32 merged the Build295 Signal Loom Work Center component into `main`. Exact-head run #1618 passed 590 Full and 590 Lite tests (101 suites each), Full/Lite Android Lint, debug APK assembly, metadata, source archive and diagnostics. Physical-device acceptance remains open.
- PR #36 merged a trusted-intent matching positive-control test; production authorization behavior was not changed.
- Mainline Gradle metadata still reports Build285 (1.10.251 / code 285). PR #40 is the latest metadata-only alignment candidate, versionName 1.10.282 / code 295, and is draft/open. Exact-head PR CI #47712827374 is in progress.
- PR #40 supersedes PR #38 and PR #35. Do not merge #35 or #38 ahead of #40. PR #40 has two commits and is based on current main at `27e1e53494d8d6f5499caabfbc844f1286445c31`.

## Active PR / build matrix

| PR | Build / branch | Base | Exact-head CI | State / gate |
|---|---|---|---|---|
| #40 | Build295 metadata — `release/build295-version-alignment-v3` | `main` | PR #47712827374 in progress; head `ae33a4721d5797af5d5226118ae414b912cc6e1a` | Draft/open; tests, lint, APK metadata verification |
| #39 | Build300 privacy disclosure — `feature/build300-openrouter-privacy-disclosure` | `feature/build299-work-center-activity-polish` | PR #47713044919 and push #47713039431 in progress; head `e05e319abed12d742508938c01d3a5891750720a` | Draft/open; Full/Lite tests, lint, APK assembly, code review |
| #37 | Build299 Work Center polish — `feature/build299-work-center-activity-polish` | `feature/build298-work-center-navigation` | PR #47713019584 in progress; head `17b87dd9ab8f7649b2fd12bc4c418f001f36745f` | Draft/open; Full/Lite tests, lint, APK assembly |
| #34 | Build298 Work Center navigation — `feature/build298-work-center-navigation` | `feature/build297-pollinations-redirect-hardening` | Push #47712991348 in progress; head `7b46a8626f7b9726293599a6d59f9d830501ea91` | Draft/open; mergeable=true at latest PR query; verify exact-head CI |
| #31 | Build296 selective Work Center + Welcome Workspace integration — `feature/build296-work-center-and-welcome-mainline` | `integration/build294-onto-build285-source-tree` | PR #47711370504 success; push #47711364709 success; head `ca4fa1b29a44edb337b0907fd6b61a841824ef2a` | Draft/open; compare integration strategy and device gate |
| #29 | Build297 Pollinations redirect hardening — `feature/build297-pollinations-redirect-hardening` | `feature/build296-welcome-workspace-dashboard` | Push #1648 success on head `f0294972e401f2a3fe99b4a70c305441df5db199` | Draft/open; actual image generation on device remains |
| #28 | Build296 initial Welcome Workspace — `feature/build296-welcome-workspace-dashboard` | `feature/openrouter-provider-intelligence` | Older/superseded design path | Do not merge as-is: whole-chat zoom conflicts with response-only zoom |
| #38 | Build295 metadata v2 — `release/build295-version-alignment-v2` | `main` | Superseded by #40 | Leave unmerged |
| #35 | Build295 metadata v1 | stale main | Superseded | Leave unmerged |

Latest PR query reports #39, #37, #34, #31 and #40 open/draft and mergeable=true. Mergeability is not validation or authorization to merge.

## Build300 code review

Changed files:
- `.github/workflows/build.yml`: adds Build300 branch to push CI.
- `AetherAI/BUILD300_CHANGELOG.md`: documents scope and gates.
- `AetherAI/app/build.gradle.kts`: version 1.10.287 / code 300.
- `OpenRouterPrivacyRoutingPolicy.kt`: clarifies semantics in KDoc; request behavior unchanged.
- `SignalLoomWorkCenter.kt`: extracts a testable strict/standard privacy disclosure.
- `SignalLoomWorkCenterPolicyTest.kt`: tests strict and standard copy.

Review notes:
- Strict mode now says NOUS requests ZDR and denies data collection; account-level ZDR-only is not verified; Safety Retention may remain available; inference routing is distinct from external tools; OpenRouter documents narrow CSAM/legal-preservation exceptions.
- Standard mode does not imply strict privacy.
- Tests assert all material disclosures.
- Build300 is disclosure-only and has no new Android permissions, provider calls, external writes, background execution or billing behavior.
- PR #39 contains the Build299 feature ancestry (14 commits); validate the full stacked diff, not only the last commit.

## Provider security research

The updated provider research note is `docs/NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md`.

OpenRouter:
- `zdr=true` is request-level and follows account/guardrail Safety Retention choices; it does not independently enforce ZDR-only.
- `data_collection=deny` and ZDR are complementary, not interchangeable.
- Account ZDR-only must exclude Safety Retention for relevant model groups.
- ZDR is about inference routing; plugins/tools/backends have separate data handling.
- Documented CSAM screening and legal-preservation exceptions mean never promise absolute no retention.

Pollinations:
- `pk_` is a publishable app/client identifier, not a generation bearer credential.
- User-authorized `sk_` is the generation credential.
- Keep Quest-only server attestation mandatory; healthy/non-paid catalog metadata alone is not proof of free-balance isolation.
- Budget checks are estimates/preflight signals, not guaranteed final-charge caps.
- Device flow remains supported; PKCE is a future native-app improvement only after registered callback/state validation.

## Work Center and UX invariants

- Chat remains primary. Welcome content appears only in an empty idle chat and disappears once a conversation begins.
- Work Center is host-fed and read-only; counts, activity, timestamps and actual provider/model attribution must come from real app records.
- Missing provider/model attribution stays explicitly unavailable; never infer from requested routing.
- Owner-only approvals, private notes and diagnostics remain hidden in guest/locked states.
- Free Only is default; paid providers never become automatic fallbacks.
- Response-only pinch zoom stays scoped to assistant responses.
- Compact phone widths 320/360/393 dp, large text, TalkBack, split-screen and real provider/image behavior require physical-device acceptance.

## Parallel workstreams

Continue independently:
1. Source-tree integration and PR #7 review/ancestry reconciliation.
2. OpenRouter provider intelligence: catalog freshness, exact IDs, model capability/modality, pricing/free eligibility, streaming/tool calls, quota reset, health, actual route attribution and secret-safe diagnostics.
3. Agent execution/security: bounded tools, durable checkpoints, cancellation, exact-intent matching, one-use approvals, owner/guest isolation and replay resistance.
4. Pollinations image generation: redirect hardening, key scope, Quest-only attestation and real image-byte verification.
5. Backup/restore: encrypted owner state, allowlisted preferences, no secret export, rollback markers, exact artifact checks and Dropbox archive.
6. Penpot/MCP: least-privilege read-only default; owner approval before external writes.
7. GUI: Work Center navigation, readable task activity, responsive phone layout and accessible owner-review flows.

## Owner-only gates

Do not proceed without owner approval for paid API use, account privacy configuration, new Android permissions, external writes, release signing/keystore decisions, physical-device acceptance and release publication. A debug APK is not a release-signed APK.

## Immediate next actions

1. Poll #47713044919/#47713039431, #47713019584, #47712991348 and #47712827374; verify exact-head final conclusions and artifacts.
2. Review the full PR #39 stacked diff for regressions and test assertions.
3. Validate #40 before treating Build295 as mainline version metadata.
4. Compare PR #31 selective integration against #28 → #29 → #34 → #37 → #39; choose the least risky source-tree integration path, preserving Build297 security and response-only zoom.
5. Investigate any remaining #34 merge conflict or changed-base issue only if GitHub again reports unmergeable; current latest query reports mergeable=true.
6. Update README, Start Here, master handoff, project map, both roadmaps, branch inventory, session log, build history, resume order and Dropbox Control Center.
7. Continue independent provider, agent, backup and GUI work; don't wait on one branch if another can progress safely.

## Resume rule

Start here, confirm the live PR heads and exact-head workflow results, then read the Build300 master handoff and the latest provider research. Treat older Build294/Build299 checkpoints as historical, not current state.
