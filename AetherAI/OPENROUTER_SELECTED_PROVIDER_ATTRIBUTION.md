# OpenRouter selected-provider attribution

## Change
NOUS now sends `X-OpenRouter-Metadata: enabled` on OpenRouter chat-completion requests. The opt-in response metadata can identify the actual selected provider endpoint.

The parser:
- Reads `openrouter_metadata.endpoints.available`.
- Selects only the endpoint explicitly marked `selected=true`.
- Prefers the selected endpoint provider over the legacy top-level provider field.
- Uses the response model as the primary actual model and selected endpoint model only if the top-level model is absent.
- Preserves request ID, token usage and reported cost.
- Leaves absent provider/model fields unknown rather than guessing.
- Bounds endpoint metadata scanning to 64 entries.
- Merges provider metadata arriving in separate SSE chunks, including terminal usage-only chunks.

## Why
The current OpenRouter Chat Completions reference documents `X-OpenRouter-Metadata: enabled` as the opt-in for response `openrouter_metadata`. Its example includes `endpoints.available[].provider` and `selected`, as well as the requested model and routing strategy.

## Safety
This is observability only. It does not change model selection, provider allowlists, Free Only, paid authorization, fallback behavior, tool execution, privacy routing, permissions or external writes.

## Tests
Added regression coverage for selected endpoint precedence, selected-model fallback, legacy provider compatibility, unknown metadata and streaming merge.
