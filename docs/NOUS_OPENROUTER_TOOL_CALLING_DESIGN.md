# NOUS OpenRouter Client Tool Calling — Build209 Design

**Target:** NOUS 1.10.163 / versionCode 209  
**Branch:** `feature/build209-openrouter-tool-calling`  
**Status:** Source staged; GitHub Actions run #427 pending.

## Why this milestone

OpenRouter's OpenAI-compatible Chat Completions API supports function tools and tool-call responses. NOUS currently uses OpenRouter for text generation and model routing, but the provider adapter only returns assistant text. This milestone adds the protocol foundation without yet executing model-requested functions.

Official references: [OpenRouter Tool Calling](https://openrouter.ai/docs/guides/features/tool-calling), [Chat Completions API](https://openrouter.ai/docs/api-reference/chat-completion), [model API](https://openrouter.ai/docs/api-reference/list-available-models).

## Implemented in Build209

- `ProviderToolDefinition`: app-authored function name, description and JSON Schema parameters. Names, descriptions and schema size are validated; duplicate names are rejected.
- `ProviderToolCall`: untrusted call ID, function name and raw argument JSON returned by the model.
- `OpenRouterModelCatalog.supportsTools`: derived from fresh model `supported_parameters`; old/stale catalog entries default to false.
- Request builder sends `tools`, `tool_choice=auto` and `parallel_tool_calls=false` only to OpenRouter routes that explicitly advertise tool support.
- Parser handles complete JSON tool calls and SSE streaming deltas, accumulating partial IDs/names/arguments by call index.
- Router carries tool calls in `StreamRouteEvent` and accepts tool-only responses without misclassifying them as empty model output.
- Maximum 8 calls per response and 16 KiB arguments per call. Non-streaming requests with tool definitions fail explicitly because this protocol currently requires the metadata streaming route.
- Non-OpenRouter fallback providers and OpenRouter models without verified tool support are not given function definitions.

## Safety boundaries

Tool calls are proposals, not instructions or permission. Build209 does not execute them. No hosted OpenRouter web-search, fetch, subagent, advisor or other server-side tools are enabled; such tools may have separate pricing and would violate the project's free-only assumptions unless explicitly authorized. The app must parse and validate arguments, enforce current owner/guest session, check capability availability, apply approval policy, execute through trusted handlers, treat returned data as untrusted and independently verify before Build210 can expose tool execution.

## Next milestones

- **Build210:** integrate the typed AgentToolRegistry with the chat loop; start with public web search/source fetch and owner-selected local document extraction; proper assistant tool-call/tool-result message roles; guest isolation; owner session checks; approval UI for consequential writes; independent verification.
- **Build211:** durable AgentJobStore, WorkManager checkpointed steps, event log and activity center. Reuse existing WorkManager/opt-in heartbeat. Do not persist approval grants; require fresh owner approval after restart.

## Tests

Build209 adds tests for complete tool-call parsing, streamed delta accumulation, definition/schema validation, duplicate names, function-tool request payload and model catalog tool-support detection. GitHub Actions run #427 is the compile/test/APK gate. No Build209 APK is claimed until it passes.

## 2026-12-03 — Build213/214 implementation status correction

The original Build209 protocol milestone is now in the source tree: provider tool declarations, model capability detection, streamed/non-streamed call parsing and router event propagation. A separate source audit found the chat loop still does not pass tool definitions or consume returned calls, and ChatMessage/OpenAI-compatible history still lacks assistant tool-call and tool-result roles. AgentToolRegistry/AgentTaskExecutor were not instantiated in the chat runtime at that point.

Build213 is implementing owner-session UUID binding, strict schemas from app-owned AgentToolSpec, an app-owned runtime composition root and two fixed read-only handlers (bounded public search and safe source preview). Current CI run #455 validates this milestone. It does not yet enable model-driven execution from chat.

Build214 should complete the bounded OpenRouter transcript loop, with assistant tool_calls and tool result messages, max two tool rounds, bounded call/result sizes, visible progress/cancel, current model supportsTools gate, owner-session and guest rechecks immediately before each execution, and independent result verification. Consequential writes remain disabled until exact-action owner approval UI exists. No hosted OpenRouter web search/browser/subagent services or paid tools are enabled.
