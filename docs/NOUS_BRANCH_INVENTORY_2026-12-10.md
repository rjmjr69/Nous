> **Current NOUS checkpoint — December 10, 2026, 7:05 PM EST:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build319 PR #70 passed exact-head PR CI #2171. Build320 PR #72 code-bearing head `46c679d91c72721f31a9bae97a6daf6532476ec5` passed exact-head PR CI #2173; its two later commits were docs-only and latest PR run #2175 was cancelled. Build321 PR #74 / branch `security/build321-android-process-death-recovery-test`, version 1.10.308 / code321, adds debug-only Android process-death instrumentation against the real SecureKeyVault-encrypted DataStore journal. It force-stops the app process after handler return/before independent verification, restarts a fresh service process, and checks that replay is blocked with one side effect. Exact-head regular CI #2185 and emulator process-death workflow #3 are running; push #2184 and emulator workflow #2 are also running. No Build321 green result or APK claimed. PR #73 was a duplicate Build319 branch closed without merge. No feature merge, signing, distribution or physical-device acceptance.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55–Build313 #63 passed exact-head PR CI (#1959, #1962, #1979, #2008, #2015, #2013, #2036, #2046). Build310 restart coverage recreates DataStore/registry objects against the same file, not a physical Android OS process kill. Build314 #64 passed exact-head PR CI #2072; Full/Lite tests, Lint, APKs, source archive and artifacts passed. Build315 #65 passed exact-head PR CI #2068. Build316 #66 clean-mainline dispatch port passed exact-head PR CI #2075. Build317 #68 v2 is stacked on Build316 and exact-head PR CI #2106 is running; earlier #67 is stale-base and will be superseded after #68 validates. Build314 is 126 ahead / 35 behind main; Build311 89 ahead / 35 behind. No wholesale merges; all PRs remain draft/open and no merge, signing, distribution or device acceptance is authorized.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305. Merged PRs #46, #47, #49, #50, #52 and #54. Build306–313 have exact-head PR validation passes. Build314 #64 fresh exact-head PR CI #2072 is running; prior runs cancelled after updates. Build315 #65 code-bearing head passed PR CI #2068 including Full/Lite tests, Lint, debug APK assembly and artifact uploads. Build316 #66 clean-mainline Build306 dispatch port is under PR CI #2075. Build314 is 126 ahead / 35 behind main and Build311 is 89 ahead / 35 behind; no wholesale merges. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is authorized.

# NOUS branch inventory — December 10, 2026

## Main
- main: Build305 / version 1.10.292 / code 305.
- Merged PRs: #46, #47, #49, #50, #52, #54.

## Active feature candidates
- PR #55 Build306: dispatch idempotency enforcement; push #1958 / PR #1959 passed.
- PR #57 Build307: Tasks Work Center shortcut; push #1961 / PR #1962 passed.
- PR #58 Build308: owner action-outcome review queue; push #1978 / PR #1979 passed.
- PR #59 Build309: provenance and summary lineage; push #1993 / PR #1994 passed.
- PR #60 Build310: cancellation and DataStore restart tests; push #2014 / PR #2015 passed.
- PR #61 Build311: provenance overflow latch; PR #2011 passed.
- PR #62 Build312: observation-lineage overflow latch; PR #2019 running.
- PR #63 Build313: Tasks screen compact-display scrolling; PR #2030 passed Full/Lite 638 each, Lint/APKs/artifacts.
- PR #64 Build314: strict privacy request wiring plus mainline-compatible adaptive OpenRouter routing; PR #2035 cancelled after source updates; PR #2045 running. Build311 base is 35 commits behind and 89 ahead of main.
- PR #64 Build314: strict OpenRouter privacy request wiring; PR #2035 running.
- PR #56 documentation sync: prior #1960 passed; latest docs refresh requires validation.

## Sibling topology
- Build310 and Build311 are siblings based on Build309.
- Build312 and Build313 are siblings based on Build311.
- Do not merge sibling PRs independently. Choose an integration order, rebase/stack the second candidate, reconcile versionCode/versionName, and rerun exact-head push and PR CI.
- No feature merge, release signing, distribution or device acceptance is authorized.
