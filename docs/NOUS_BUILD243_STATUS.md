# Build243 — Owner-Controlled Adaptive Presentation and Truthful Activity

**Branch:** `feature/build243-agent-activity-state-contract`  
**Base:** current Build242 branch head `e422915213abf1aed40372c9f256ead69170932e`  
**Target:** NOUS 1.10.197 / versionCode 243  
**Status:** source patch and validator prepared; CI not yet run.

## Scope
- Add explicit owner-selected presentation modes: Balanced, Calm, Focused, Energetic, Creative and Quiet.
- Keep presentation choices separate from mood inference, capabilities, authorization and provider/cost routing.
- Add a local owner switch to pause/resume aggregate adaptive learning.
- Convert quick-action ordering into a preview-only suggestion; it must not silently reorder the UI.
- Correct an existing misleading recommendation that claimed the app had already moved/prioritized actions when it had only generated a suggestion.
- Add a truthful presentation projection for durable AgentJobStatus states. It uses the app-recorded summary, does not invent progress, and flags owner-wait/review states.

## Security and privacy constraints
- No emotion/health inference from voice, face, message sentiment, typing or biometrics.
- Mood/presentation mode changes visual tone and interaction verbosity only.
- Adaptive learning is local aggregate counters only; no new telemetry or cloud dependency.
- Disabling learning stops new aggregate events and suppresses recommendations.
- Personalization cannot grant capabilities, approve actions, change Free Only, or select paid providers.

## Tests
- Owner mode defaults to neutral and persists only after explicit selection.
- Learning-off prevents recording and suggestions.
- Recommendations accurately state that no layout change has yet been applied.
- Activity labels derive from durable app-owned job state and preserve the recorded summary.
- No fabricated task progress; bounded summary length; owner-review states are explicit.

## Gates
- Build242 source archive is the exact baseline.
- Build242 security, OpenRouter and Full/Lite validators remain in the chain.
- Build243 patch idempotency and new unit tests must pass before CI acceptance.
- CI success is not physical-device acceptance.
- No merge, release signing, publishing or GUI source changes are authorized.


## Verification update — December 5, 2026

- Run #843: Build243 patch and validator passed; APK assembly completed, but the test suite failed during Robolectric SDK initialization (345 tests completed, one test-class initialization failure). No APKs were published.
- Run #845: validator assertion placement caused a Python syntax error; corrected in the current branch.
- Run #846: verifies the corrected validator and API-35 Robolectric pin. Pending at time of this status update.
- Do not treat Build243 as a successful build until all tests pass and both APK artifacts are available. Device acceptance remains pending.
