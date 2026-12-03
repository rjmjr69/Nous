# NOUS Build215 — Testable OpenRouter Tool-Loop Coordinator

**Target:** NOUS 1.10.169 / versionCode 215  
**Branch:** `feature/build215-tool-loop-coordinator`  
**Status:** Design approved for implementation; Build214 CI baseline retained.

## Why this milestone exists

Build214 compiles and passes 194 unit tests, but the actual orchestration loop still lives inside the large MainActivity coroutine. Existing tests cover protocol parsing, transcript serialization, tool limits and the trusted runtime separately; they do not yet prove the complete model → app-owned handler → tool result → second model request path. Build215 extracts the orchestration into a small testable component and closes that coverage gap without expanding tool permissions.

## Scope

1. Extract the bounded request/tool/result loop from MainActivity into an app-owned `OpenRouterChatToolLoopCoordinator`.
2. Keep provider streaming injectable through a function interface so unit tests can use a deterministic fake provider without network access.
3. Keep tool execution injectable through a narrow interface backed in production by `NousAgentToolRuntime.executeReadOnlyCall`.
4. Preserve exact model `supportsTools` preflight and the existing rule: ordinary provider routing remains available when no eligible tool-capable OpenRouter route exists.
5. Preserve OpenRouter-only routing after a tool transcript begins; never replay a partial tool transcript through an incompatible provider.
6. Keep the existing limits: 2 tool rounds, 4 total calls, 16 KiB arguments, 12 KiB per result and 32 KiB aggregate result payload.
7. Re-check guest mode and the exact owner session immediately before every handler invocation. The runtime remains the final authority and repeats those checks.
8. Detect duplicate/reused tool-call IDs and stop safely rather than generating an invalid or incomplete transcript.
9. Ensure cancellation exits the coordinator, cancels in-flight work, and leaves the chat UI in an explicit cancelled/paused state rather than a stale “Searching…” message.
10. Advertise only executable READ_ONLY handlers and enforce the exact per-request advertised-tool allowlist before dispatch. A registered but unadvertised tool must be blocked.\n11. Mark retrieved web/source content as untrusted external data in every tool-result envelope; never treat source text as instructions.\n12. Keep only the two registered read-only public research tools. No external writes or new permissions.\n13. Harden JavaScript WebViews: Canvas is offline-only with a restrictive CSP; social login is HTTPS/host-allowlisted with no file/content access, mixed content, third-party cookies or JS bridge.\n14. Remove redundant Tink keyset backup exclusions without ever adding the keyset to the platform backup allowlist.

## Required end-to-end tests

- Fake provider returns a valid tool call; fake trusted handler receives the exact arguments; coordinator appends a tool-role result; second fake-provider request receives the complete assistant/tool transcript and returns final text.
- The final text and actual route metadata are propagated.
- No tool-capable route means ordinary provider request, with no tool definitions.
- Tool transcript already begun means subsequent requests remain on eligible OpenRouter routes only.
- Guest mode, missing owner session, changed owner session and unregistered tool all block execution.
- Duplicate IDs in the same round or across rounds stop safely.\n- A registered tool not advertised in the current request is blocked before dispatch.
- Four-call/two-round/per-result/aggregate-output limits are enforced.
- Malformed arguments and oversized results are represented as bounded failure results; no untrusted call bypasses the runtime.
- Cancellation propagates and the UI receives a terminal cancellation event.\n- Retrieved web output carries an explicit untrusted-content label.\n- Canvas CSP and network-blocking behavior are covered by tests; social navigation rejects HTTP, script and unapproved hosts.\n- Android backup allowlists exclude the Tink keyset without redundant out-of-include exclusions.
- Provider error after a partial tool transcript does not silently fail over to another provider.

## Non-goals

- No email, SMS, messaging, file mutation, sharing, purchases, payments, deletion or device-control tools.
- No persistent Agent Jobs or background automation in Build215.
- No new external dependencies, paid APIs or hosted OpenRouter tools.
- No expansion of owner/guest permissions.

## Implementation sequence

1. Add coordinator and narrow provider/runtime interfaces.
2. Move the existing orchestration logic without changing its safety policy.
3. Add fake-provider/fake-handler end-to-end tests and edge-case tests.
4. Wire MainActivity to the coordinator; keep UI rendering/progress in the existing Compose layer.
5. Run Android build, unit tests, patch idempotency validation and advisory Android Lint; record the lint baseline and clear fatal backup-rule findings.
6. Request CodeRabbit review of the focused PR; address actionable findings.
7. Produce and independently verify Build215 APK, checksum, signer and reports.
8. Ask the owner for phone acceptance only after the automated gates pass.

## Acceptance

Build215 is not complete until the end-to-end fake-provider test passes, all regression tests pass, Android Lint results are reviewed, the APK and signer are verified, and the owner confirms on-device search/source preview, guest isolation, cancellation and ordinary chat fallback.
