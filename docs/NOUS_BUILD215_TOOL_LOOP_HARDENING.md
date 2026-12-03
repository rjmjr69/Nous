# NOUS Build215 — Testable OpenRouter Tool-Loop Coordinator

**Target:** NOUS 1.10.169 / versionCode 215  
**Branch:** `feature/build215-tool-loop-coordinator`  
**Status:** CI run #568 completed successfully: APK compilation, full unit suite, CodeQL and advisory Android Lint passed. Build216 run #569 includes these Build215 fixes plus Free Only/DNS hardening.

## Live validation note — 2026-12-03

- CodeRabbit's PR #5 review identified loss of OpenRouter `reasoning_details`, omission of tool schemas after the call budget, and an aggregate tool-output budget edge case. Build215 carries transcript preservation, `tool_choice=none` with schemas retained, and reserved failure-envelope budgeting into the coordinator with regression tests.
- The independent review confirmed that CodeRabbit did not inspect the Kotlin source inside the CI-extracted ZIP; the Build215 CI now initializes CodeQL after source extraction and patching and runs Android Lint after a successful build.
- Build215 run #531 exposed that the second MainActivity patch pass reintroduced the unqualified Canvas helper after the first pass had corrected it. Both passes now normalize the call to the fully qualified data-package name. That run also encountered Maven Central HTTP 429 throttling; CI now tries the public Google Cloud Storage Maven Central mirror first and retains Maven Central as fallback. Run #538 then compiled the APK but exposed a second patcher defect: two regression-test blocks were appended outside their Kotlin classes because of literal newline escapes. The patcher now inserts before the class terminator, and the validator checks Kotlin brace balance and rejects literal newline lines. Run #568 completed successfully: Build214/215 source validation, APK compilation, unit tests, CodeQL and advisory Android Lint passed.
- Do not install artifacts from failed runs. Build215 is not verified until the complete CI workflow and APK metadata are inspected.

## Why this milestone exists

Build214 compiles and passes 194 unit tests, but the actual orchestration loop still lives inside the large MainActivity coroutine. Existing tests cover protocol parsing, transcript serialization, tool limits and the trusted runtime separately; they do not yet prove the complete model → app-owned handler → tool result → second model request path. Build215 extracts the orchestration into a small testable component and closes that coverage gap without expanding tool permissions.

## Scope

1. Extract the bounded request/tool/result loop from MainActivity into an app-owned `OpenRouterChatToolLoopCoordinator`.
2. Keep provider streaming injectable through a function interface so unit tests can use a deterministic fake provider without network access.
3. Keep tool execution injectable through a narrow interface backed in production by `NousAgentToolRuntime.executeReadOnlyCall`.
4. Preserve exact model `supportsTools` preflight and the existing rule: ordinary provider routing remains available when no eligible tool-capable OpenRouter route exists.
5. Preserve OpenRouter-only routing after a tool transcript begins; never replay a partial tool transcript through an incompatible provider.
6. Keep the existing limits: 2 tool rounds, 4 total calls, 16 KiB arguments, 12 KiB per result and 32 KiB aggregate result payload. When the budget is exhausted, retain the tool schema and set OpenRouter `tool_choice=none` for final synthesis.\n7. Preserve OpenRouter `reasoning` and the complete ordered `reasoning_details` payload, including encrypted/signature fields, across tool-call continuations. If details are redacted, incomplete or over the safe size cap, stop before executing tools.\n8. Pin the tool transcript to the exact OpenRouter model that issued the tool call; do not continue a signed reasoning transcript through a different model or provider.
9. Re-check guest mode and the exact owner session immediately before every handler invocation. The runtime remains the final authority and repeats those checks.
10. Detect duplicate/reused tool-call IDs and stop safely rather than generating an invalid or incomplete transcript.
11. Ensure cancellation exits the coordinator, cancels in-flight work, and leaves the chat UI in an explicit cancelled/paused state rather than a stale “Searching…” message.
12. Advertise only executable READ_ONLY handlers and enforce the exact per-request advertised-tool allowlist before dispatch. A registered but unadvertised tool must be blocked.\n13. Mark retrieved web/source content as untrusted external data in every tool-result envelope; never treat source text as instructions.\n14. Keep only the two registered read-only public research tools. No external writes or new permissions.\n15. Harden JavaScript WebViews: Canvas is offline-only with a restrictive CSP; social login is HTTPS/host-allowlisted with no file/content access, mixed content, third-party cookies or JS bridge.\n16. Remove redundant Tink keyset backup exclusions without ever adding the keyset to the platform backup allowlist.

## Required end-to-end tests

- Fake provider returns a valid tool call; fake trusted handler receives the exact arguments; coordinator appends a tool-role result; second fake-provider request receives the complete assistant/tool transcript and returns final text.
- The final text and actual route metadata are propagated.\n- The assistant tool-call message preserves the exact reasoning text/details, including encrypted data and signatures.\n- The transcript remains pinned to the exact responding model; auto-routing without an exact resolved model is blocked.\n- After the tool budget, the tool definitions remain present with `tool_choice=none` so final synthesis does not lose the expected tool schema.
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
