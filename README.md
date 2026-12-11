# NOUS — Universal Android Assistant

NOUS is a native Android assistant combining a ChatGPT-style conversation interface with owner-controlled task execution, provider routing, local device capabilities, and a modular integration layer.

## Current verified checkpoint — December 10, 2026

**Main:** Build305 / version 1.10.292 / versionCode 305. Merged PRs: #46, #47, #49, #50, #52 and #54. No Build306–326 candidate is merged.

### Active candidates

| PR | Build | Workstream | Validation |
|---:|---:|---|---|
| [#69](https://github.com/rjmjr69/Nous/pull/69) | 318 | Clean-mainline agent dispatch, Tasks shortcut and owner outcome review | PR CI #2116 passed |
| [#70](https://github.com/rjmjr69/Nous/pull/70) | 319 | Owner acknowledgement for external/derived provenance | PR CI #2171 passed |
| [#72](https://github.com/rjmjr69/Nous/pull/72) | 320 | OpenRouter strict privacy request wiring | Code-bearing PR CI #2173 passed |
| [#74](https://github.com/rjmjr69/Nous/pull/74) | 321 | Actual Android process-death replay test | Android CI #2220 passed; host emulator fix in c940ff; host push #38 in progress |
| [#75](https://github.com/rjmjr69/Nous/pull/75) | 322 | Compact-phone Tasks history scrolling | Push #2226 / PR #2227 passed on code head |
| [#76](https://github.com/rjmjr69/Nous/pull/76) | 323 | Adaptive Work Center breakpoints | Push #2234 / PR #2235 passed on code head |
| [#77](https://github.com/rjmjr69/Nous/pull/77) | 324 | Work Center accessibility semantics | PR CI #2254 passed Full/Lite, Lint and APK assembly |
| [#78](https://github.com/rjmjr69/Nous/pull/78) | 325 | Cache-aware OpenRouter Fastest routing | Push #2260 pending; PR #2261 in progress |
| [#79](https://github.com/rjmjr69/Nous/pull/79) | 326 | Pollinations sk_ credential redaction | PR #2264 in progress |

Build321's host emulator workflow #30 failed before app execution because the Android Emulator 37 TCG opt-in was missing from the action process. The correction in commit c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4 moves the opt-in to the emulator action's step environment and asserts it before launch. No process-death replay-prevention pass is claimed yet.

Build325 replaces explicit OpenRouter sort=latency with a soft preferred_max_latency p90 preference, preserving adaptive routing and warm-cache affinity while retaining the Free Only hard allowlist and zero-price caps.

Build326 closes a diagnostics gap for Pollinations sk_ secret tokens; it sanitizes provider-controlled error bodies and response headers. No secret key was requested or exposed.

## Non-negotiable product and security constraints

- Free-first: free/open-source/local capabilities first; paid providers never activate automatically.
- Owner-controlled access: exact owner approval for consequential actions; guest mode never sees owner-private data.
- No model self-authorization. Unknown external side-effect outcomes stay owner-review-only.
- No automatic retry or resume of uncertain external writes.
- No release signing or distribution without explicit owner approval and keystore handling.
- Keep APK size, storage, battery, network and API usage lean; preserve Full/Lite parity.
- Keep all feature PRs draft/open; do not merge into main without explicit authorization.

## Canonical project documents

- [Current status](docs/NOUS_CURRENT_STATUS_2026-12-10.md)
- [Branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-10.md)
- [Continuation handoff](docs/NOUS_DECEMBER10_CONTINUATION_HANDOFF_2026-12-10.md)
- [Build milestones](docs/NOUS_BUILD_MILESTONES_2026-12-10.md)
- [Project Map](docs/NOUS_PROJECT_MAP.md)
- [Universal Assistant Roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Agent Execution Design](docs/NOUS_AGENT_EXECUTION_DESIGN.md)
- [OpenRouter cache-aware routing research](docs/NOUS_OPENROUTER_CACHE_AWARE_ROUTING_RESEARCH_2026-12-10.md)
- [Pollinations credential-redaction research](docs/NOUS_POLLINATIONS_CREDENTIAL_REDACTION_RESEARCH_2026-12-10.md)
- [Penpot OAuth-first setup guide](docs/NOUS_PENPOT_SETUP_GUIDE.md)
- [Penpot integration status](docs/NOUS_PENPOT_STATUS_2026-12-10.md)

## Integration topology

- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75 and #76 are siblings based on #69; #77 is stacked on #76.
- Routing and Pollinations: #78 and #79 are siblings based on #72.
- Earlier #55–68 branches contain feature development and intermediate ports represented in the later cumulative candidates. Compare ancestry and unique diffs before any integration.

**Delivery status:** All active feature PRs are draft/open. Main remains Build305. No feature merge, release signing, distribution or physical-device acceptance is authorized.
