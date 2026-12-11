> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55–Build313 #63 passed exact-head PR CI (#1959, #1962, #1979, #2008, #2015, #2013, #2036, #2046). Build310 restart coverage recreates DataStore/registry objects against the same file, not a physical Android OS process kill. Build314 #64 passed exact-head PR CI #2072 (Full/Lite, Lint, APKs, source archive, diagnostics/artifacts); Full SHA-256 c645fce2549f4dd82bf425cb735768820b95676b7cdb6e8c1d0caa7a11fafb76; Lite SHA-256 736b5f10cdb6ffb0c5c86cb3c0beae4c90327db847ef4c09fdb5de2da7be4489. Build315 #65 passed exact-head PR CI #2068; Full SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Build316 #66 clean-mainline dispatch port passed exact-head PR CI #2075; Full SHA-256 fb20ea919cea0c3ace310086ae5f3b1d6cc31ad43def16e2c88d520dea0e1602; Lite SHA-256 95ce66b0de4e513b23b1925f67876536b89b188ec330044f4ed243dd47f4ab59. Build317 #68 v2 is stacked on Build316 and its exact-head PR CI #2106 is running. Earlier Build317 PR #67 (#2103) uses a stale base and will be superseded after #68 validates. Build314 remains 126 ahead / 35 behind main; Build311 89 ahead / 35 behind; no wholesale merge. All PRs remain draft/open; no merge, signing, distribution or device acceptance is authorized.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305. Merged PRs: #46, #47, #49, #50, #52 and #54. Build306 #55 through Build313 #63 have exact-head PR validation passes: #1959, #1962, #1979, #2008, #2015, #2013, #2036 and #2046 respectively. Build310 restart validation is a new DataStore/registry instance against the same file, not a real Android OS process kill. Build314 #64 code-bearing head passed exact-head PR CI #2072: Full/Lite tests, Android Lint, Full/Lite APK assembly, source archive, diagnostics and artifacts passed. Full APK 48 MB SHA-256 c645fce2549f4dd82bf425cb735768820b95676b7cdb6e8c1d0caa7a11fafb76; Lite APK 26 MB SHA-256 736b5f10cdb6ffb0c5c86cb3c0beae4c90327db847ef4c09fdb5de2da7be4489. Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48639283428. Build315 #65's code-bearing head passed exact-head PR CI #2068: Full/Lite tests, Lint, Full/Lite APKs, metadata, source archive and artifacts passed; Full APK 48 MB SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite APK 26 MB SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Build316 #66 is a clean-mainline port of Build306 dispatch enforcement; exact-head PR CI #2075 is running. Build314 is 126 ahead / 35 behind main; Build311 is 89 ahead / 35 behind. Do not wholesale merge stale stacks. PR #56 is documentation-only and remains draft. No merge, signing, distribution or device acceptance is authorized.

# NOUS continuation handoff — December 10, 2026

## Read first
1. This handoff.
2. `NOUS_CURRENT_STATUS_2026-12-10.md`.
3. `NOUS_PROJECT_MAP.md`.
4. `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`.
5. `NOUS_AGENT_EXECUTION_DESIGN.md`.
6. Build310–Build313 status reports and branch inventory.

## Current truth
Main remains Build305 / 1.10.292 / code 305. PRs #46, #47, #49, #50, #52 and #54 are merged. No Build306–313 feature PR is merged.

## Validated
- Build309 #59: exact-head push #1993 and PR #1994 passed.
- Build310 #60: exact-head push #2014 and PR #2015 passed. Tests cover cancellation during handler, cancellation during independent verification and reopening the same DataStore file with a new registry. This is not an instrumented Android process-kill test.
- Build311 #61: exact-head PR #2011 passed; task-lifetime provenance overflow latch.

## Active
- Build312 PR #62 passed exact-head PR CI #2019: Full/Lite 637/637, zero failures/errors/skips; Lint and both debug APKs passed. Lite SHA-256 5ebdc3ad94d6c565d6d795df35319b70beeeaf92d62b714fba9fa067b439d69a; Full SHA-256 d93c3bee9b146eedf56e991eb99d2210838fb009cdef3562071a04789ddaa272.
- Build313 PR #63: #2023 exposed a Compose test harness issue (Build.FINGERPRINT null under plain JUnit); fixed with RobolectricTestRunner + SDK35; follow-up #2030 passed: Full/Lite 638/638, Lint and both APKs passed.
- Build314 PR #64: strict privacy preference was passed to ChatOptions but not applied to actual OpenRouter request; now wired, preserving Free Only/price/sort constraints; initial #2035 failed on missing Fastest latency sort; corrected by porting current mainline adaptive routing policy and wiring privacy; fresh PR #2045 running.
- Build312 #62: AgentObservationLedger overflow latch at observation 257; PR CI #2019 running.
- Build313 #63: Tasks screen mobile scrolling and bounded nested LazyColumn lists; PR CI #2023 running.
- Build306–309 remain open draft candidates already validated; physical-device acceptance is outstanding.

## Integration warning
Build310 and Build311 are sibling branches on Build309. Build312 and Build313 are sibling branches on Build311. Preserve both branches by deliberate rebasing/stacking and version reconciliation. Do not merge siblings independently.

## Next work
1. Inspect #2019/#2023 exact-head jobs and test logs.
2. Fix failures on their own branches; continue the other branch independently.
3. Review owner/guest visibility and provenance policy in the combined stack.
4. Continue OpenRouter privacy/provider routing review and GUI refinement.
5. Plan physical phone acceptance: owner lock/guest transitions, Tasks scrolling, Work Center, TalkBack, keyboard, orientation, Pollinations Quest-only image generation.
6. Keep PRs draft. No merge, signing, distribution, automatic retry or replay without explicit authorization.


## Latest continuation — Build321 process-death validation

Canonical Build319 is PR #70 (passed exact-head PR CI #2171). Build320 is PR #72; its code-bearing head passed exact-head PR CI #2173 and the two later commits were docs-only; latest PR run #2175 was cancelled. Build321 is PR #74, branch `security/build321-android-process-death-recovery-test`, based on Build320 head `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`, version 1.10.308 / code321. It adds a debug-only isolated crash-probe service and AndroidX instrumentation that force-stops the actual app package after handler return/before independent verification, restarts a fresh process, reopens the encrypted DataStore journal and verifies replay is blocked with one side effect. Exact-head regular PR CI #2185 and emulator workflow #3 are running; push #2184 and emulator workflow #2 are running. Do not claim green until both workflow types pass. The test is an OS force-stop test, not full low-memory/OEM behavior. Physical-device acceptance remains separate. PR #73 is closed as duplicate; no code merged. Main remains Build305; no merge, signing or distribution.


## Build321 host-controlled harness correction

The initial Android instrumentation approach was replaced because instrumentation runs in the target app process and force-stopping the package could kill the runner. The final design is host-controlled: the emulator workflow starts a debug-only DUMP-protected `:agent_crash_probe` service via adb shell, reads result files with run-as, force-stops the package externally, verifies process exit, starts a fresh service process and checks the same encrypted DataStore journal blocks replay. Latest exact-head regular PR CI #2210 and emulator PR workflow #27 are in progress; push #2209 and emulator workflow #26 are also in progress. Earlier instrumentation runs were cancelled. The debug-only service is absent from release APKs. Main remains Build305; no merge, signing, distribution or device acceptance.
