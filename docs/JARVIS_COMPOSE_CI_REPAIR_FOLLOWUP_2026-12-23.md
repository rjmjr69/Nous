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

1. `unknownOutcomeRequiresOwnerAcknowledgementBeforeLocalDismissal`: the checkbox and enabled-state assertions passed, but the test clicked a remove button whose callback runs inside `scope.launch`, then asserted the callback result immediately. The `dismissedId` was still null. The test now waits for `dismissedId` to become non-null and scrolls the button into view before clicking.
2. `chatDraftIsNotHydratedUntilOwnerUnlocks`: discovery and pairing succeeded, and the agent identity was present. The test searched for a truncated disclosure string. The UI renders the complete sentence: `Your current chat draft has been copied here for review only. Nothing is sent until you approve the task below.` The test now asserts that exact full disclosure and scrolls the paired/draft content into view.

## Second repair

- The unknown-outcome acknowledgement checkbox now has the accessible content description `Acknowledge unknown remote outcome`.
- The test targets that exact control, scrolls it into view, clicks, waits for Compose, verifies it is checked, then scrolls to and clicks the local remove button. It waits for the asynchronous dismissal callback before asserting the removed ID.
- The draft test scrolls the discovered agent name, pairing confirmation, full review-only disclosure, draft text field and task label into view before asserting display.
- No owner authorization, pairing, send-consent or draft privacy rule was relaxed.
- First follow-up commit: `033257fab26749044450378dc300ab87538a9c94`.
- Second follow-up test commit: `f47c2569e611c8877926a4e4118658ad936b15ae`.
- Changed production file: `AetherAI/app/src/main/java/com/aetherai/app/agent/A2aAgentWorkspaceScreen.kt` (accessible description only).
- Changed test file: `AetherAI/app/src/test/java/com/aetherai/app/agent/A2aAgentWorkspaceScreenTest.kt`.

## Current validation status

- Exact-head Full/Lite Android CI on `033257f`: pending.
- Docs hygiene and continuity on `033257f`: pending.
- Process-death/no-replay on `033257f`: pending.
- The prior validation PR #302 is stale for this new head. The second validation PR #303's Android CI failed on its prior head; its process-death run is still running and must be recorded as historical only.
- Create a new DO NOT MERGE main-targeted validation mirror from the current product source and documentation checkpoint after the previous process-death run finishes.
- Preserve Build380. Do not install or promote an artifact without exact-head validation and signer comparison.
