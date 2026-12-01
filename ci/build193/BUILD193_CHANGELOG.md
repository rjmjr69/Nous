# NOUS Build193 — OpenRouter execution transparency

- Capture OpenRouter's response-reported actual model, serving provider, generation/request ID, token usage, and reported cost.
- Preserve requested model (openrouter/free) separately from the actual model slug selected by OpenRouter.
- Merge metadata arriving in different SSE chunks, including the terminal usage-only chunk; support non-streaming JSON responses too.
- Carry metadata through the router into the assistant message, conversation persistence, on-screen routing details, and Copy Diagnostics.
- Keep missing fields explicitly unknown; do not infer a model/provider/cost when OpenRouter does not report it.
- Existing providers use a default metadata-free adapter and remain compatible.
- Add regression tests for standard JSON response parsing and split SSE metadata.
- Version 1.10.147 (versionCode 193).
