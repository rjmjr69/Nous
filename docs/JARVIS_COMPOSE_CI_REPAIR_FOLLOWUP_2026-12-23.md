# Jarvis Compose CI repair follow-up — 2026-12-23

## Evidence

- Product PR: #283.
- First repaired-head validation failed: [run 51203063936](https://github.com/rjmjr69/Nous/actions/runs/51203063936).
- Source under test: `7fc93bfd87515b9c8a302aff9301eef8d3487b84`.
- Diagnostics artifact: [17608743494](https://github.com/rjmjr69/Nous/actions/runs/51203063936/artifacts/17608743494).
- Full unit tests: 1,065 executed; two Compose tests failed.
- Docs hygiene, continuity and release-workflow validation passed on that validation head.
- Process-death/no-replay run 51203064013 remained in progress at the time of this checkpoint.
- No APK was produced by the failed Android CI run.

## Exact causes

1. `unknownOutcomeRequiresOwnerAcknowledgementBeforeLocalDismissal`: the generic `isToggleable()` selector targeted a checkbox at y=722, outside the visible viewport. The semantics report showed `ToggleableState=Off` after the click. The first repair added `waitForIdle` but did not scroll to the control or uniquely identify it.
2. `chatDraftIsNotHydratedUntilOwnerUnlocks`: the test reached the paired state, but the new `assertIsDisplayed()` for the agent name ran before scrolling the vertically scrollable screen. The profile existed in semantics but was outside the viewport; this was a test visibility/scroll issue, not evidence of draft leakage.

## Second repair

- The unknown-outcome acknowledgement checkbox now has the accessible content description `Acknowledge unknown remote outcome`.
- The test targets that exact control, scrolls it into view, clicks, waits for Compose, verifies it is checked, and only then verifies local dismissal is enabled.
- The draft test scrolls the discovered agent name, pairing confirmation, review-only note, draft text field and task label into view before asserting display.
- No owner authorization, pairing, send-consent or draft privacy rule was relaxed.
- Product commit: `033257fab26749044450378dc300ab87538a9c94`.
- Changed production file: `AetherAI/app/src/main/java/com/aetherai/app/agent/A2aAgentWorkspaceScreen.kt` (accessible description only).
- Changed test file: `AetherAI/app/src/test/java/com/aetherai/app/agent/A2aAgentWorkspaceScreenTest.kt`.

## Current validation status

- Exact-head Full/Lite Android CI on `033257f`: pending.
- Docs hygiene and continuity on `033257f`: pending.
- Process-death/no-replay on `033257f`: pending.
- The prior validation PR #302 is stale for this new head; its Android CI failed on the previous head. Its process-death run must be allowed to finish and recorded as historical only.
- Create a new DO NOT MERGE main-targeted validation mirror from the current product source and documentation checkpoint after the previous process-death run finishes.
- Preserve Build380. Do not install or promote an artifact without exact-head validation and signer comparison.
