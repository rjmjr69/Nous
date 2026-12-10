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
| Build313 — Tasks screen compact-display scrolling | [#63](https://github.com/rjmjr69/Nous/pull/63) | 1.10.300 / 313 | Initial #2023 test harness failure corrected; PR #2030 running |
| Build314 — OpenRouter strict privacy request wiring | [#64](https://github.com/rjmjr69/Nous/pull/64) | 1.10.301 / 314 | PR #2035 running |
| Documentation synchronization | [#56](https://github.com/rjmjr69/Nous/pull/56) | docs-only | Refreshed for Builds306–314; draft |

## Build312 validation detail
- Full 637/637, Lite 637/637, zero failures/errors/skips.
- Android Lint and Full/Lite debug APK assembly passed.
- Source archive, diagnostics and APK artifacts uploaded.
- Lite SHA-256: `5ebdc3ad94d6c565d6d795df35319b70beeeaf92d62b714fba9fa067b439d69a` (26 MB).
- Full SHA-256: `d93c3bee9b146eedf56e991eb99d2210838fb009cdef3562071a04789ddaa272` (48 MB).
- Run: https://github.com/rjmjr69/Nous/actions/runs/48631766503

## Build313 correction
Initial PR CI #2023 completed 638 tests with two Compose tests failing because the test class ran under plain JUnit and Android Build.FINGERPRINT was null. Test XML confirmed the Compose test environment was not initialized. Corrected with RobolectricTestRunner and @Config(sdk=[35]); follow-up PR CI #2030 is running.

## Build314 finding
MainActivity persisted and passed the owner-enabled strict privacy option to ChatOptions, but OpenAiCompatibleProvider omitted the call applying it to the actual request payload. Build314 merges ZDR and data-collection-denial filters after provider routing config is built, preserving Free Only allowlists, zero-price caps and Fastest sort. PR CI #2035 is running.

## Integration topology
- Build310 and Build311 are siblings based on Build309.
- Build312, Build313 and Build314 are siblings based on Build311.
- Do not merge sibling PRs independently. Choose an integration order, rebase/stack the next candidate, reconcile version metadata and rerun exact-head CI.
- Main is not modified by these feature branches.

## Immediate next work
1. Inspect #2030 and #2035 exact-head jobs and test logs.
2. Correct failures on their own branches without stalling the other workstreams.
3. Reconcile Build310/311 and Build312/313/314 deliberately; preserve all tests and source changes.
4. Continue OpenRouter privacy/routing and provider-attribution research.
5. Continue GUI refinement and plan physical-phone owner/guest/lock, TalkBack, scrolling and Pollinations image acceptance.
6. Keep all PRs draft until reviewed; no merge, signing, distribution, automatic retry or replay without explicit authorization.
