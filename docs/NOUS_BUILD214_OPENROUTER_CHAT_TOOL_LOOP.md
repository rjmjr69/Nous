# Build214 — Bounded OpenRouter Chat Tool-Call Loop Design

Date: 2026-12-03
Prerequisite: Build213 owner-bound runtime must pass CI and its source/API contract must be stable.
Target: NOUS 1.10.168 / versionCode 214.

## Current verified source facts

- `ChatOptions.toolDefinitions` already carries app-owned function schemas.
- `ProviderRoute.supportsTools` is set from OpenRouter model catalog capability metadata.
- `OpenAiCompatibleProvider` can send OpenRouter function tools and parse non-streaming/streaming tool calls.
- `QuotaAwareRouter.streamExecute` currently accepts tool definitions only on OpenRouter routes whose catalog metadata advertises `supportsTools`; other provider routes are skipped while tool definitions are nonempty.
- `StreamRouteEvent.toolCalls` exposes the provider-returned calls.
- `ChatMessage` currently has no protocol-role, assistant tool-call or tool-result fields.
- `OpenAiCompatibleProvider.buildRequest` serializes history as user/assistant text only. It cannot currently replay OpenAI-compatible assistant `tool_calls` and `tool` role result messages.
- MainActivity's current send flow makes one `streamExecute` call, updates a single assistant bubble and ignores `event.toolCalls`.
- Build213 introduces the app-owned runtime, owner session binding, schema builder and fixed read-only tools. It does not yet execute provider calls.

## Implementation contract

### 1. Protocol transcript representation
Extend ChatMessage using backward-compatible defaults:
- protocol role override limited to `assistant` and `tool` (ordinary user/assistant messages retain current behavior).
- assistant tool-call list for an assistant message whose content may be empty.
- tool result call ID and tool name for each result message.
- Never persist raw API keys, approval tokens or owner session IDs in chat messages.

Update OpenAI-compatible history serialization:
- assistant tool-call message: `role=assistant`, content string (possibly empty), tool_calls array containing id/type/function/name/arguments.
- tool result message: `role=tool`, tool_call_id and bounded JSON content.
- Keep user multimodal image handling unchanged.
- Reject malformed or oversized tool transcript records instead of sending malformed provider history.
- Ensure history truncation retains a complete assistant-call + matching tool-result group; never orphan a tool response.

### 2. MainActivity loop
- Tool definitions are attached only when an active owner session exists, there is no active guest session, the user has enabled the feature, the selected model route advertises client-side tool support, and Free Only / paid-route policy remains satisfied.
- Do not infer tool support from provider name or model string. Use the exact route's `supportsTools` metadata.
- When a final `StreamRouteEvent` includes tool calls, append the assistant tool-call transcript record, execute validated calls, append one tool-result record per call, then issue the next model request.
- Maximum 2 tool rounds per user turn and maximum 4 calls total; maximum 16 KiB argument JSON per call and 12 KiB serialized result per call; cap aggregate tool output at 32 KiB.
- Tool IDs must be unique within the turn. Reject duplicate, malformed, unknown, unsupported, over-limit, invalid-JSON or invalid-schema calls.
- Only tool names returned by the app-owned runtime's current `availableToolDefinitions()` are callable.
- Re-check the exact active owner session ID and guest mode immediately before each call. Never trust the session captured when the request began.
- Use the app-owned AgentTaskPlanValidator and AgentTaskExecutor for execution. Each provider call becomes a one-step app-validated task. A read-only result verifier must validate success status, output size and required provenance fields; it must not claim source truth was verified.
- For any future consequential tool, return NEEDS_APPROVAL and require a separate UI presenting the exact action and arguments. No write-capable tools are part of Build214.
- If the owner session expires or guest mode begins during the loop, stop immediately, do not execute further calls, and return a clear blocked result.
- Preserve cancellation: cancelling the chat cancels in-flight tool work and does not silently resume it.
- Show visible status text such as “Searching public sources…” and “Reading source preview…”; never expose private tool internals or credentials.
- On tool failure, append a bounded failure result and let the model explain; do not automatically repeat a failing call.
- Stop on max rounds/calls and ask the model for a user-facing answer using already collected tool results.

### 3. Routing and cost safety
- Use only client-side OpenRouter function calling; no OpenRouter server-hosted web search, browser, computer-use or subagent services.
- Keep Free Only default true. Paid API use remains explicitly owner-authorized and never silently enabled by a tool call.
- If no eligible OpenRouter model supports tools, send a normal no-tools request through the ordinary route selection path. Do not force all other providers to be skipped simply because the tool loop is unavailable.
- Avoid the current router behavior where a nonempty toolDefinitions list suppresses every non-OpenRouter route when no eligible OpenRouter route exists. Add an explicit preflight capability decision or a two-path request strategy.
- Keep actual provider/model/request ID/token/cost metadata on the final assistant bubble; do not overwrite actual route metadata with guessed values from requested model.
- Do not automatically retry tool-call requests on another provider after a partial tool transcript has been emitted unless the transcript is reset to a clean user-only request.

### 4. Tests required
- Protocol serialization: assistant tool_calls + corresponding tool results are emitted in correct order.
- Tool-result grouping is retained when message history is truncated.
- Malformed JSON, duplicate IDs, unknown tool names, oversized arguments/results and invalid schema are rejected.
- Guest mode suppresses definitions and execution.
- Missing/expired owner session suppresses definitions and execution.
- Session changes between model response and tool execution block the call.
- A tool can only be invoked if it has a trusted registered handler and remains available.
- Exactly two tool rounds and four calls are enforced.
- Cancellation stops the loop.
- Model routes without `supportsTools` are never sent tools.
- If no tool-capable model exists, normal provider routing still functions.
- Free Only and paid-provider authorization remain unchanged.
- End-to-end fake-provider test proves tool call -> trusted app handler -> tool result transcript -> second model response.

## Non-goals for Build214
- No email/SMS sending, file modification/sharing, payments, purchases, phone calls, app installation, contacts mutation or other external writes.
- No persistent approvals; approval grants remain process-local, single-use and short-lived.
- No durable agent jobs or always-on monitoring in this build.
- No hosted OpenRouter tools or paid hosted browser.
- No model weights bundled in the APK.

## Acceptance gate
Build214 is not complete until all tests pass, APK and checksum are captured, and an owner phone test confirms that a supported OpenRouter model can perform a read-only search and source preview, show the tool activity, and return cited/attributed output without executing any unapproved action.

## Implementation status — 2026-12-03

Build214 implementation has started on `feature/build214-openrouter-chat-tool-loop`. The patch applies the protocol transcript model, assistant tool-call/tool-result serialization, orphan-leading-result trimming, read-only runtime execution through AgentTaskPlanValidator/AgentTaskExecutor, provenance-aware result verification, exact model capability preflight, and the bounded MainActivity tool loop. The first CI attempt is run #458: https://github.com/rjmjr69/Nous/actions/runs/47015399637. It is not yet verified. Subsequent queued patch commits tighten the provider parser to four calls and enforce unique IDs plus a per-turn aggregate output cap.

## First compile feedback — 2026-12-03

Run #458 reached Kotlin compilation and correctly stopped on missing imports for the newly added `OpenRouterToolTranscript`, `ProviderToolCall`, `OpenRouterToolCalling` and `JSONObject` symbols in MainActivity/runtime. No APK from #458 is valid for installation. The patcher has since been corrected to add these imports, cap provider-parsed tool calls at four, deduplicate tool-call IDs per turn, apply a single aggregate output budget across rounds, and keep any transcript containing tool messages on OpenRouter-compatible routes only. The latest queued validation is run #462: https://github.com/rjmjr69/Nous/actions/runs/47015760111.


## CI, tests, APK and signing verified — 2026-12-03

- **Status:** SUCCESS, GitHub Actions [run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238).
- **Source commit:** `34b4a467557d01cfbbf7899687f0d537fc0ab2a6`.
- **Version:** NOUS 1.10.168 / versionCode 214.
- **Tests:** 48 suites / 194 tests; zero failures, errors or skips. JUnit XML was independently counted from the diagnostics artifact.
- **APK:** 45,996,106 bytes; SHA-256 `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- **Artifacts:** APK `15685443730`; patched source `15686094455`; diagnostics `15685289122`.
- **Signer:** APK v2 certificate SHA-256 `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`; SHA-1 `CF28333AF482908E5161C6B93B19D9A9079B2BC8`. Both match Build205–213.
- **Compile correction:** run #462 exposed double-escaped newline sequences in two Python patcher import-insertion strings. The patcher was fixed in commit `34b4a467557d01cfbbf7899687f0d537fc0ab2a6`; run #463 passed.

### Remaining device acceptance

Build214 is CI-verified, but the owner must still install it on a physical Android device and verify:
1. A model whose current OpenRouter catalog metadata advertises client-side tool support can perform a public web search and safe source preview.
2. NOUS displays visible search/preview progress and the final provider/model attribution.
3. A guest session cannot advertise or execute owner tools.
4. Cancelling a request stops the tool loop.
5. A model without tool support still uses ordinary provider routing.
6. Free-only and paid-provider authorization settings remain unchanged.

No consequential write-capable tools are included in Build214. The debug APK is not a production-signed release.
