> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55–Build313 #63 passed exact-head PR CI (#1959, #1962, #1979, #2008, #2015, #2013, #2036, #2046). Build310 restart coverage recreates DataStore/registry objects against the same file, not a physical Android OS process kill. Build314 #64 passed exact-head PR CI #2072 (Full/Lite, Lint, APKs, source archive, diagnostics/artifacts); Full SHA-256 c645fce2549f4dd82bf425cb735768820b95676b7cdb6e8c1d0caa7a11fafb76; Lite SHA-256 736b5f10cdb6ffb0c5c86cb3c0beae4c90327db847ef4c09fdb5de2da7be4489. Build315 #65 passed exact-head PR CI #2068; Full SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Build316 #66 clean-mainline dispatch port passed exact-head PR CI #2075; Full SHA-256 fb20ea919cea0c3ace310086ae5f3b1d6cc31ad43def16e2c88d520dea0e1602; Lite SHA-256 95ce66b0de4e513b23b1925f67876536b89b188ec330044f4ed243dd47f4ab59. Build317 #68 v2 is stacked on Build316 and its exact-head PR CI #2106 is running. Earlier Build317 PR #67 (#2103) uses a stale base and will be superseded after #68 validates. Build314 remains 126 ahead / 35 behind main; Build311 89 ahead / 35 behind; no wholesale merge. All PRs remain draft/open; no merge, signing, distribution or device acceptance is authorized.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305. Merged PRs: #46, #47, #49, #50, #52 and #54. Build306 #55 through Build313 #63 have exact-head PR validation passes: #1959, #1962, #1979, #2008, #2015, #2013, #2036 and #2046 respectively. Build310 restart validation is a new DataStore/registry instance against the same file, not a real Android OS process kill. Build314 #64 code-bearing head passed exact-head PR CI #2072: Full/Lite tests, Android Lint, Full/Lite APK assembly, source archive, diagnostics and artifacts passed. Full APK 48 MB SHA-256 c645fce2549f4dd82bf425cb735768820b95676b7cdb6e8c1d0caa7a11fafb76; Lite APK 26 MB SHA-256 736b5f10cdb6ffb0c5c86cb3c0beae4c90327db847ef4c09fdb5de2da7be4489. Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48639283428. Build315 #65's code-bearing head passed exact-head PR CI #2068: Full/Lite tests, Lint, Full/Lite APKs, metadata, source archive and artifacts passed; Full APK 48 MB SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite APK 26 MB SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Build316 #66 is a clean-mainline port of Build306 dispatch enforcement; exact-head PR CI #2075 is running. Build314 is 126 ahead / 35 behind main; Build311 is 89 ahead / 35 behind. Do not wholesale merge stale stacks. PR #56 is documentation-only and remains draft. No merge, signing, distribution or device acceptance is authorized.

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
| Build314 — OpenRouter strict privacy/routing/attribution | [#64](https://github.com/rjmjr69/Nous/pull/64) | 1.10.301 / 314 | #2035 failed missing sort; #2044/#2045/#2049 cancelled; fresh PR #2061 running |

## Build312 and Build313 artifacts
Build312 Full/Lite 637 tests each, zero failures/errors/skips; Lint and APK assembly passed.
- Lite SHA-256: 5ebdc3ad94d6c565d6d795df35319b70beeeaf92d62b714fba9fa067b439d69a (26 MB).
- Full SHA-256: d93c3bee9b146eedf56e991eb99d2210838fb009cdef3562071a04789ddaa272 (48 MB).
- Run: https://github.com/rjmjr69/Nous/actions/runs/48631766503.

Build313 Full/Lite 638 tests each, zero failures/errors/skips; Lint and APK assembly passed.
- Lite SHA-256: 9f3f8f826ec391c19484776beb5448f7485bf8c2daa69bc938656d6eaf4eeed5 (26 MB).
- Full SHA-256: 93473ccbbd31b7b4de478917660ee9962ebc2fda2cb5900f0562df919bed7fea (48 MB).
- Run: https://github.com/rjmjr69/Nous/actions/runs/48633028376.

## Mainline drift audit — critical integration constraint
Comparisons against main show every Build306–314 feature branch is 35 commits behind main and diverged:
- Build306: 22 ahead / 35 behind.
- Build307: 28 ahead / 35 behind.
- Build308: 51 ahead / 35 behind.
- Build309: 71 ahead / 35 behind.
- Build310: 84 ahead / 35 behind.
- Build311: 89 ahead / 35 behind.
- Build312: 103 ahead / 35 behind.
- Build313: 107 ahead / 35 behind.
- Build314: 114 ahead / 35 behind.

The 35 mainline-only commits touch 16 files, including OpenAiCompatibleProvider, OpenRouterProviderRoutingPolicy, OpenRouter response-metadata tests, CredentialSafeHttpClient, ImageGeneratorService, Pollinations device auth, model catalog and key policy. Build314 has selectively ported current OpenRouter routing, privacy request wiring and selected-endpoint attribution. It has not ported all 35 mainline commits. A full integration must rebase/port deliberately, preserve PR #50 security/image work and PR #49 attribution, reconcile version metadata, then rerun exact-head Full/Lite CI.

## Build314 corrections
- Owner-enabled Strict provider privacy reached ChatOptions but was not applied to actual OpenRouter request JSON. Build314 wires ZDR and data_collection denial after routing config assembly.
- The first Build314 test exposed stale provider.order policy and missing Fastest latency sort; current mainline-compatible provider.only, Smart adaptive, Fastest latency, allowlisted fallback and zero-price caps are now ported.
- The same audit found missing PR #49 selected endpoint attribution; Build314 restores X-OpenRouter-Metadata: enabled, selected endpoint provider/model parsing, legacy fallback, streaming merge and request-header tests.
- Fresh exact-head PR CI #2061 is running. Earlier cancelled runs are not passes.

## Branch topology
- Build310 and Build311 are siblings based on Build309.
- Build312, Build313 and Build314 are siblings based on Build311.
- Do not merge siblings independently or rebase blindly. Main is not modified by these branches.

## Immediate next work
1. Inspect #2061 exact-head test, lint and APK results.
2. Continue independent GUI/security/provider branches while validation runs.
3. Prepare a deliberate integration branch plan for the 35-commit mainline drift; preserve #50 and #49 changes.
4. Keep all PRs draft until reviewed; no merge, signing, distribution, automatic retry or replay without explicit authorization.
