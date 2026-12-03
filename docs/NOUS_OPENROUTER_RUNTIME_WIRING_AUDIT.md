# NOUS OpenRouter Tool Runtime — Source Audit and Build213 Plan

Date: 2026-12-03

## Executive finding

Build209 implemented the OpenRouter client tool-calling protocol, but NOUS does not yet execute model-requested tools in the chat runtime. The current code can describe functions to OpenRouter and parse returned calls, but the MainActivity chat loop neither supplies tool definitions nor consumes StreamRouteEvent.toolCalls. The existing AgentToolRegistry and AgentTaskExecutor are security foundations, not yet a connected runtime.

This is intentional groundwork, not a working tool executor. The app must not claim that OpenRouter tool calls are operational until the end-to-end loop and device tests exist.

## Verified source findings

### Provider protocol exists
- ProviderToolDefinition describes a client-owned function schema.
- ProviderToolCall carries an untrusted model proposal (call ID, function name and JSON arguments).
- ChatOptions.toolDefinitions can carry function declarations.
- ProviderStreamChunk.toolCalls and StreamRouteEvent.toolCalls propagate structured tool calls.
- OpenAiCompatibleProvider adds tool declarations only for OpenRouter, parses non-streaming responses, accumulates streaming deltas, and only offers tools on routes whose live catalog metadata advertises supportsTools.
- The router skips routes that do not advertise tool support when a request contains tool definitions.

### Chat transcript support is incomplete
- MainActivity currently constructs ChatOptions without tool definitions.
- MainActivity's router.streamExecute(...).collect loop updates message text and metadata but does not inspect or execute event.toolCalls.
- ChatMessage currently stores text, user/assistant role, images and provider metadata; it has no assistant tool-call list, tool-call ID, function name or tool-result role.
- OpenAI-compatible message construction maps messages only to user or assistant. It cannot yet send the required assistant tool_calls message followed by tool result messages.
- Therefore an end-to-end tool-call loop cannot be safely added by merely invoking a handler from the current event collector. The request transcript format and persistence/migration must be implemented too.

### Trusted execution foundation exists but is not wired
- AgentToolRegistry validates declared primitive arguments, rejects unknown fields, checks current owner session, blocks active guest sessions, checks tool availability, and consumes exact one-shot grants for consequential actions.
- AgentTaskExecutor validates plans, applies per-step and total time limits, requests approval for consequential actions, and requires an independent result verifier.
- AgentApprovalGrantManager binds a one-time process-local grant to the exact owner session, task, step, tool, risk and argument hash; grants expire and are not persisted.
- Source search found no runtime instantiation of AgentToolRegistry or AgentTaskExecutor outside their class definitions.
- OwnerAccessController currently persists owner mode and expiry but exposes no stable opaque owner-session ID. The runtime needs an ID so grants cannot be replayed across owner sessions. A fresh UUID should be generated at session start and removed on lock/session clear. The grant manager itself remains process-local.

## Build213 implementation sequence

1. Owner-session binding: add a cryptographically random opaque session identifier to the existing owner session lifecycle. Return it only while the owner session is active; clear it with the owner session. Never use a PIN, PIN hash, API key or user identifier as the session ID.
2. App-owned runtime composition: instantiate one registry, grant manager, plan validator and executor from an app-owned composition root. Inject the actual GuestSessionManager and a live OwnerAccessController session check. Never let model output instantiate or register handlers.
3. Typed tool catalog: derive OpenRouter JSON schemas from registered AgentToolSpec definitions. Root schema must be type object, use explicit properties and required fields, and set additionalProperties false. Only AVAILABLE handlers are advertised.
4. Transcript protocol: extend the chat request transcript to preserve assistant tool-call IDs/names/arguments and tool result messages. Keep old persisted chats backward-compatible with absent optional fields. Do not render raw tool arguments as ordinary user-facing assistant prose.
5. Bounded execution loop: cap tool calls per response, total tool rounds, argument bytes, result bytes, per-tool timeout and total request time. Reject malformed JSON, unknown tool names, duplicate IDs and unsupported call types. Only OpenRouter routes with current supportsTools metadata may receive declarations.
6. Start read-only: first handlers should be bounded public web search and user-invoked source preview. Use existing WebSearchHelper and ResearchSourceIntelligence rather than introducing another network stack. Retrieval/source excerpts are provenance, not fact verification.
7. No write authority from model: external writes, destructive actions, financial actions, messaging, file sharing and Android device actions remain unavailable until an owner-facing exact-action approval UI exists. A tool call cannot create its own approval, expand permissions or change Free Only.
8. Free-first routing: no OpenRouter server-hosted web search, browser, subagents or paid server tools. Client-side tools are app-owned; Free Only and monthly budget policy remain enforced by the router. Paid models/providers require explicit owner authorization.
9. Visibility and cancellation: show a clear progress event for each tool, display source links/results, allow cancellation, and record sanitized diagnostics without secrets or raw credential-bearing arguments.
10. Verification: unit tests for schemas, tool-call transcript encoding, malformed arguments, guest blocking, owner-session expiry, exact approval binding, timeouts, call-count limits, cancellation and read-only source result verification. Then build/install test on device.

## Initial read-only tool scope

- nous.web_search: bounded public web search through existing WebSearchHelper; returns concise excerpts, source titles and URLs.
- nous.fetch_source_preview: bounded text-only URL preview through ResearchSourceIntelligence; preserves redirect/private-network protections, 1 MiB response cap and 1,800-character excerpt.
- No generic arbitrary HTTP request tool.
- No filesystem, email-send, SMS-send, contacts, payment, purchase, delete, install-package or shell execution tool in the initial release.

## Acceptance gate

A Build213 APK is not complete merely because the provider returns a tool call. It must demonstrate a complete request → validated app-owned handler → structured tool result → follow-up model response sequence, with exact owner/guest restrictions and a visible, cancelable user experience. No consequential write tool is enabled until the separate approval UI and tests are complete.
