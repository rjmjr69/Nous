> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55–Build313 #63 passed exact-head PR CI (#1959, #1962, #1979, #2008, #2015, #2013, #2036, #2046). Build310 restart coverage recreates DataStore/registry objects against the same file, not a physical Android OS process kill. Build314 #64 passed exact-head PR CI #2072; Full/Lite tests, Lint, APKs, source archive and artifacts passed. Build315 #65 passed exact-head PR CI #2068. Build316 #66 clean-mainline dispatch port passed exact-head PR CI #2075. Build317 #68 v2 is stacked on Build316 and exact-head PR CI #2106 is running; earlier #67 is stale-base and will be superseded after #68 validates. Build314 is 126 ahead / 35 behind main; Build311 89 ahead / 35 behind. No wholesale merges; all PRs remain draft/open and no merge, signing, distribution or device acceptance is authorized.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305. Merged PRs #46, #47, #49, #50, #52 and #54. Build306–313 have exact-head PR validation passes. Build314 #64 fresh exact-head PR CI #2072 is running; prior runs cancelled after updates. Build315 #65 code-bearing head passed PR CI #2068 including Full/Lite tests, Lint, debug APK assembly and artifact uploads. Build316 #66 clean-mainline Build306 dispatch port is under PR CI #2075. Build314 is 126 ahead / 35 behind main and Build311 is 89 ahead / 35 behind; no wholesale merges. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is authorized.

# NOUS build milestones — December 10, 2026

Main remains Build305 / 1.10.292 / code 305. Merged PRs: #46, #47, #49, #50, #52 and #54. No Build306–314 candidate is merged.

- Build306 #55: registry dispatch idempotency enforcement; #1958/#1959 passed.
- Build307 #57: Tasks Work Center shortcut; #1961/#1962 passed.
- Build308 #58: owner-only outcome review queue; #1978/#1979 passed.
- Build309 #59: provenance preservation and summary lineage; #1993/#1994 passed.
- Build310 #60: cancellation and DataStore restart tests; #2014/#2015 passed. Restart test uses a new DataStore/registry against the same file, not an instrumented OS process kill.
- Build311 #61: provenance overflow latch; #2011 passed.
- Build312 #62: observation-lineage overflow latch; #2019 passed. Full/Lite 637 each; Lint, APKs and artifacts passed.
- Build313 #63: Tasks screen compact-display scrolling; #2030 passed. Full/Lite 638 each; Lint, APKs and artifacts passed. Initial #2023 harness issue fixed with RobolectricTestRunner/SDK35.
- Build314 #64: strict privacy request wiring, mainline-compatible Smart/Fastest routing and selected endpoint attribution. #2035 failed missing sort; #2044/#2045/#2049 cancelled after updates; #2061 running.

## Critical integration drift
Every Build306–314 feature branch is 35 commits behind main:
- #55 Build306: 22 ahead / 35 behind.
- #57 Build307: 28 ahead / 35 behind.
- #58 Build308: 51 ahead / 35 behind.
- #59 Build309: 71 ahead / 35 behind.
- #60 Build310: 84 ahead / 35 behind.
- #61 Build311: 89 ahead / 35 behind.
- #62 Build312: 103 ahead / 35 behind.
- #63 Build313: 107 ahead / 35 behind.
- #64 Build314: 114 ahead / 35 behind.

Mainline-only commits affect 16 files, including OpenRouter routing/metadata and Pollinations/credential-safe HTTP. Build314 selectively restores current OpenRouter routing, privacy and serving-provider attribution, but is not a full rebase. The integration phase must port/reconcile all relevant mainline changes, preserve PR #50 and #49, update version metadata and rerun CI.

## Sibling topology
Build310/311 are siblings on Build309. Build312/313/314 are siblings on Build311. Do not merge siblings independently. No release signing, distribution or physical-device acceptance.
