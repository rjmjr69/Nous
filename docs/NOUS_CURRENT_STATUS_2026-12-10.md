# NOUS current status — December 10, 2026

## Mainline truth
- Main remains Build305 / version 1.10.292 / versionCode 305.
- Merged: PR #46 Build303 integration and Work Center; #47 OpenRouter Free Only Fastest routing; #49 actual OpenRouter serving-provider attribution; #50 credential-safe Pollinations HTTP; #52 Build304 owner-session privacy and verified-step checkpoints; #54 Build305 encrypted DataStore idempotency journal.
- No Build306–314 feature PR has been merged.
- No release signing, distribution or physical-device acceptance is claimed.

## Active feature candidates
| Build | PR | Version / code | Latest validation |
|---|---|---|---|
| Build306 — dispatch idempotency enforcement | [#55](https://github.com/rjmjr69/Nous/pull/55) | 1.10.293 / 306 | Push #1958 and PR #1959 passed |
| Build307 — Tasks Work Center shortcut | [#57](https://github.com/rjmjr69/Nous/pull/57) | 1.10.294 / 307 | Push #1961 and PR #1962 passed |
| Build308 — owner action-outcome review | [#58](https://github.com/rjmjr69/Nous/pull/58) | 1.10.295 / 308 | Push #1978 and PR #1979 passed |
| Build309 — provenance and summary lineage | [#59](https://github.com/rjmjr69/Nous/pull/59) | 1.10.296 / 309 | Push #1993 and PR #1994 passed |
| Build310 — cancellation/restart crash tests | [#60](https://github.com/rjmjr69/Nous/pull/60) | 1.10.297 / 310 | Push #2014 and PR #2015 passed |
| Build311 — provenance overflow latch | [#61](https://github.com/rjmjr69/Nous/pull/61) | 1.10.298 / 311 | PR #2011 passed |
| Build312 — observation-lineage overflow latch | [#62](https://github.com/rjmjr69/Nous/pull/62) | 1.10.299 / 312 | PR #2019 passed: Full/Lite 637 each; Lint/APKs/artifacts passed |
| Build313 — Tasks screen compact-display scrolling | [#63](https://github.com/rjmjr69/Nous/pull/63) | 1.10.300 / 313 | PR #2030 passed: Full/Lite 638 each; Lint/APKs/artifacts passed |
| Build314 — OpenRouter strict privacy request wiring | [#64](https://github.com/rjmjr69/Nous/pull/64) | 1.10.301 / 314 | First #2035 failed a routing-sort test; corrected routing integration; PR #2045 running |
| Documentation synchronization | [#56](https://github.com/rjmjr69/Nous/pull/56) | docs-only | Updated for Builds306–314; draft |

## Build312 and Build313 artifact checks
Build312:
- Lite SHA-256 `5ebdc3ad94d6c565d6d795df35319b70beeeaf92d62b714fba9fa067b439d69a` (26 MB).
- Full SHA-256 `d93c3bee9b146eedf56e991eb99d2210838fb009cdef3562071a04789ddaa272` (48 MB).
- Run https://github.com/rjmjr69/Nous/actions/runs/48631766503.
Build313:
- Lite SHA-256 `9f3f8f826ec391c19484776beb5448f7485bf8c2daa69bc938656d6eaf4eeed5` (26 MB).
- Full SHA-256 `93473ccbbd31b7b4de478917660ee9962ebc2fda2cb5900f0562df919bed7fea` (48 MB).
- Run https://github.com/rjmjr69/Nous/actions/runs/48633028376.

## Build314 integration finding
MainActivity persists and passes strict privacy into ChatOptions, but the request builder omitted the helper call. Build314 wires ZDR and data-collection-denial filters to actual OpenRouter payloads. Its first test also revealed the Build311 base was 35 commits behind and 89 ahead of main and retained an old provider.order/allow_fallbacks=false policy. Build314 now selectively ports main's adaptive-compatible policy: provider.only, no order, allow_fallbacks only inside allowlist, zero-price caps, Smart unset sort and Fastest latency sort. PR #2035 was cancelled after newer source commits; fresh exact-head PR #2045 is running.

## Integration topology
- Build310 and Build311 are siblings based on Build309.
- Build312, Build313 and Build314 are siblings based on Build311.
- The Build311 stack is 35 commits behind / 89 ahead of main; do not merge or rebase blindly. Reconcile feature deltas deliberately and rerun exact-head CI.
- No feature merge, release signing, distribution or physical-device acceptance.

## Next
1. Inspect #2045 and confirm the actual request-payload tests pass.
2. Continue all independent branches and avoid blocking GUI work on provider/security work.
3. Plan a deliberate mainline integration with version reconciliation and full CI.
4. Continue phone acceptance: owner/guest/lock transitions, Tasks scrolling, TalkBack, Work Center, Pollinations Quest-only image generation.
