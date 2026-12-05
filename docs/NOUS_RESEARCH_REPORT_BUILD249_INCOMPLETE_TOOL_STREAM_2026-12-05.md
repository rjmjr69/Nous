# Build249 Research Report — Incomplete Tool-Loop Stream Safety

**Date:** 2026-12-05  
**Branch:** `feature/build249-tool-loop-incomplete-stream-guard`  
**Base:** verified Build245 provider-routing branch  
**Target:** NOUS 1.10.203 / versionCode 249  
**CI:** Run #857 — queued at report creation

## Question

Can a provider stream that emits a partial tool-call event and then ends without a terminal completion event cause NOUS to execute the unfinalized tool call or treat the tool round as complete?

## Source inspection

The app-owned `OpenRouterChatToolLoopCoordinator.execute` collects stream events and stores a completed event only when `event.isDone` is true. If the flow ends without such an event, it returns a stop reason stating that the provider stream ended before a final response was received. Tool-call execution occurs only after a terminal event has been received and validated.

This is a critical boundary: partial streaming data is provisional. Tool calls are model-proposed instructions, not executable authority. The coordinator must not execute them merely because they appeared in a nonterminal chunk.

Existing coordinator tests already cover provider cancellation propagation, guest-mode transitions, owner-session changes, malformed calls, duplicate IDs, exact model pinning, redacted/incomplete reasoning and bounded call budgets. Build249 adds a focused regression for the missing terminal-event case.

## Build249 implementation

- Adds a partial stream event with a tool call and `isDone = false`.
- Ends the provider flow without emitting a terminal event.
- Confirms the UI event callback observed the partial event.
- Confirms the app-owned tool executor was never invoked.
- Confirms `toolCallsExecuted == 0`.
- Confirms the coordinator returns an explicit incomplete-response stop reason.
- No production GUI or provider behavior is changed.

## Evidence classification

- **Verified source behavior:** coordinator requires a terminal event before examining calls for execution.
- **Coverage gap:** existing tests cover cancellation and many tool-call integrity boundaries, but did not explicitly prove a nonterminal tool-call chunk followed by normal stream completion cannot execute.
- **Implementation:** test-only regression coverage; no production code change is intended unless CI exposes a counterexample.
- **Not yet verified:** Build249 full/lite tests, APKs, CodeQL, lint and artifact metadata.

## Required verification

- New test passes.
- Existing cancellation test continues to prove `CancellationException` propagates.
- Full/Lite APK and test gates pass.
- CodeQL and lint results are inspected.
- Device acceptance remains separate.

## Sources and repository evidence

- `OpenRouterChatToolLoopCoordinator.kt`: terminal-event gate and execution sequence.
- `OpenRouterChatToolLoopCoordinatorTest.kt`: existing cancellation, model pinning and tool-call validation tests.
- Kotlin Flow documentation: https://kotlinlang.org/docs/flow.html
- Kotlin cancellation documentation: https://kotlinlang.org/docs/cancellation-and-timeouts.html
- MCP protocol authorization/security context: https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization

## Limitations

This is a deterministic JVM unit test with a fake stream and fake handler. It does not measure live provider transport behavior, Android process death or physical-device UI timing. No paid model/provider is invoked.
