# Build250 Research Report — Provider Response Health Telemetry

**Date:** 2026-12-05  
**Branch:** `feature/build250-provider-response-health-telemetry`  
**Base:** verified Build245 provider-routing branch  
**Target:** NOUS 1.10.204 / versionCode 250  
**CI:** workflow triggered after Build250 patch/validator integration; final result pending.

## Question

Does NOUS provider-health telemetry count an incomplete or interrupted stream as a successful provider response?

## Source evidence

### Tool-loop completion contract

`OpenRouterChatToolLoopCoordinator.execute` stores a `lastEvent` only when `StreamRouteEvent.isDone == true`. If the stream ends without a terminal event, the coordinator returns an explicit stop reason and no terminal `lastEvent`. Tool calls are only evaluated after a terminal event has been received.

### Telemetry defect

In `MainActivity.kt`, after the coordinator returned, NOUS recorded latency and incremented `providerLiveSuccesses[lastAnsweredProviderId]` unconditionally. Therefore a normal Flow completion after partial events—with no terminal response—could be counted as a provider success. The coordinator correctly stopped tool execution, but the provider-health counters did not distinguish an incomplete response from a completed one.

### Metric semantics

Build250 defines provider-response success narrowly: a known provider must deliver a terminal `isDone = true` event. This is distinct from application/task success. If a provider sends a terminal response but NOUS safely rejects a malformed, unadvertised or otherwise unsafe tool call, the provider still delivered a completed response; that is not a provider transport failure. Conversely, a partial stream with no terminal event is incomplete and should increment the provider error counter rather than success.

## Build250 implementation

- Introduces a small pure `ProviderExecutionOutcomePolicy` classifier.
- Gates `providerLiveSuccesses` on `loopResult.lastEvent?.isDone == true`.
- Increments `providerLiveErrors` only when a known provider emitted at least one event but the coordinator received no terminal response. If no provider event was observed, counters remain unchanged rather than blaming the user-selected/default provider.
- Keeps latency measurement tied to the observed provider only; unknown provider attribution does not update latency or success/error counters.
- Adds unit tests for terminal and incomplete outcomes.
- Leaves Free Only, paid-use authorization, tool execution, owner-session and cancellation policy unchanged.

## Evidence classification

- **Verified source fact:** coordinator only records terminal events as `lastEvent`; incomplete streams return a stop reason.
- **Verified source fact:** MainActivity previously incremented provider success unconditionally after a returned tool-loop result.
- **Inference:** incomplete streams could inflate live provider success counters and distort provider health estimates.
- **Implementation:** Build250 changes provider telemetry classification, not routing eligibility or tool authorization.
- **Not yet verified:** Build250 Full/Lite APK build/tests, CodeQL, lint and artifacts.

## Verification gates

1. `ProviderExecutionOutcomePolicyTest` passes for terminal and incomplete responses.
2. Build250 patch and validator pass.
3. Full and Lite APK/test gates pass.
4. CodeQL, lint, test XML and artifact metadata are inspected.
5. Physical-device acceptance remains separate.

## Repository evidence

- `OpenRouterChatToolLoopCoordinator.kt`: terminal event capture and incomplete-stream stop reason.
- `MainActivity.kt`: provider latency/success/error telemetry after tool-loop execution.
- `ProviderExecutionOutcomePolicy.kt` and `ProviderExecutionOutcomePolicyTest.kt`: Build250 classifier and regression coverage.
- Build249 incomplete-stream regression: https://github.com/rjmjr69/Nous/actions/runs/47469387941

## Limitations

The unit tests validate the classification function and do not exercise live network interruption or a physical Android device. Provider success means a terminal provider response was received; it does not mean a requested external task or tool action succeeded.
