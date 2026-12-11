# NOUS — Universal Android Assistant

NOUS is a native Android assistant combining a ChatGPT-style conversation interface with owner-controlled task execution, provider routing, local device capabilities and modular integrations.

## Current verified checkpoint — December 11, 2026

**Main:** Build305 / version 1.10.292 / versionCode 305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. PR #54 is merged. Build305 exact-head push #1921 and later PR #1938 passed Full/Lite tests, Android Lint and Full/Lite debug APK assembly. No Build306–330 feature PR is merged.

### Active feature candidates

| PR | Build | Workstream | Validation |
|---:|---:|---|---|
| [#69](https://github.com/rjmjr69/Nous/pull/69) | 318 | Agent dispatch, Tasks shortcut and owner outcome review | PR #2116 passed |
| [#70](https://github.com/rjmjr69/Nous/pull/70) | 319 | Owner acknowledgement for external/derived provenance | PR #2171 passed |
| [#72](https://github.com/rjmjr69/Nous/pull/72) | 320 | OpenRouter strict privacy on actual requests | Code-bearing PR #2173 passed |
| [#74](https://github.com/rjmjr69/Nous/pull/74) | 321 | Actual Android process-death no-replay test | Host #67 and Android PR #2361 in progress; no process-death pass |
| [#75](https://github.com/rjmjr69/Nous/pull/75) | 322 | Tasks history compact-phone scrolling | Push #2226 / PR #2227 passed |
| [#76](https://github.com/rjmjr69/Nous/pull/76) | 323 | Adaptive Work Center breakpoints | Push #2234 / PR #2235 passed |
| [#77](https://github.com/rjmjr69/Nous/pull/77) | 324 | Work Center accessibility semantics | PR #2254 passed |
| [#78](https://github.com/rjmjr69/Nous/pull/78) | 325 | OpenRouter cache-aware Fastest routing | Push #2278 / PR #2279 / rerun #2291 passed |
| [#79](https://github.com/rjmjr69/Nous/pull/79) | 326 | Pollinations sk_ credential redaction | PR #2264 passed |
| [#80](https://github.com/rjmjr69/Nous/pull/80) | 327 | Work Center responsive configuration tests | Push #2328 / PR #2329 passed |
| [#81](https://github.com/rjmjr69/Nous/pull/81) | 328 | Encrypted journal corruption fail-closed | Push #2332 / PR #2333 passed |
| [#82](https://github.com/rjmjr69/Nous/pull/82) | 329 | Compact-height owner-attention priority | Push #2355 / PR #2356 passed; docs-only refresh PR #2370 is queued |
| [#83](https://github.com/rjmjr69/Nous/pull/83) | 330 | Penpot manifest pin consistency and OAuth setup clarity | PR #2359 passed; push #2358 remains in progress on earlier code commit |
| [#84](https://github.com/rjmjr69/Nous/pull/84) | 331 | Authenticated backup manifest identity consistency | Push #2375 and PR #2376 both in progress; Build330 base refresh #2378 in progress |

Standalone Build306 PR #55 passed #1958/#1959 but is superseded by the cumulative clean-mainline chain beginning at #69. Do not merge it separately.

### Critical pending proof

Build321 host run #61 was a false positive: the first handler result file was absent, no PID/replay assertion ran, and a tee pipeline masked the child failure. Current Build321 PR #74 head is `1a662420f018fdfd12a51fd0dfbfe47dac34f16d`; host #67 and Android PR #2361 are in progress. A valid pass must prove a different PID after force-stop, persistent DISPATCH_STARTED/owner-review state and exactly one handler side effect.

### Branch topology

- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75 and #76 are siblings from #69; #77 → #80 → #82.
- Provider: #78 and #79 are siblings from #72.
- Journal corruption: #81 is stacked on #74.
- Penpot: #83 is a separate main-based candidate.
- Docs: #56 is documentation-only and based directly on main.
- Older #55–68 are historical feature development and intermediate ports; compare ancestry and unique diffs before cleanup or integration.

### Product and security constraints

- Free-first: local/free/open-source capabilities first; paid providers never activate automatically.
- Owner-controlled access: exact fresh approval for consequential actions; guest mode never sees owner-private data.
- No model self-authorization.
- Unknown external side-effect outcomes stay owner-review-only; no automatic retry or resume.
- Never request or expose Pollinations `sk_` credentials.
- Preserve Full/Lite parity and minimize APK size, storage, battery, bandwidth and API usage.
- No release signing/distribution or feature merge without explicit owner authorization.

## Canonical documents

- [Current status — December 11](docs/NOUS_CURRENT_STATUS_2026-12-11.md)
- [Branch inventory — December 11](docs/NOUS_BRANCH_INVENTORY_2026-12-11.md)
- [Continuation handoff — December 11](docs/NOUS_DECEMBER11_CONTINUATION_HANDOFF_2026-12-11.md)
- [Build321 process-death harness](docs/NOUS_BUILD321_PROCESS_DEATH_HARNESS_2026-12-11.md)
- [Build328–330 status](docs/NOUS_BUILD328_329_330_STATUS_2026-12-11.md)
- [Build331 status](docs/NOUS_BUILD331_STATUS_2026-12-11.md)
- [Project Map](docs/NOUS_PROJECT_MAP.md)
- [Universal Assistant Roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Agent Execution Design](docs/NOUS_AGENT_EXECUTION_DESIGN.md)
- [Penpot OAuth-first setup](docs/NOUS_PENPOT_SETUP_GUIDE.md)

**Delivery state:** Main remains Build305. All later feature candidates remain draft/open. No release signing, distribution or physical-device acceptance is claimed.
