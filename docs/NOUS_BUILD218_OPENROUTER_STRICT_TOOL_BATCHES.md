# Build218 — strict OpenRouter tool-batch handling

## Objective

A model-generated tool call is untrusted input, not an instruction to execute. NOUS must reject an entire malformed or over-limit batch before invoking any handler. It must never silently truncate a response to the first four calls, skip malformed entries while executing the remaining calls, clamp invalid streaming indexes, or drop oversized calls without surfacing an error.

## Changes in the Build218 patch

- Non-stream responses must provide a tool_calls array. Every item must be an object of type function, include a valid unique call ID and function name, and contain arguments encoded as a JSON object string.
- Batches larger than four calls are rejected in full.
- Arguments larger than 16 KiB per call, malformed JSON, arrays/scalars instead of objects, invalid names/IDs, missing function objects and duplicate IDs are rejected.
- Streaming deltas require a valid integer index in the supported range. Duplicate indexes within a chunk, missing/non-contiguous indexes, conflicting IDs, malformed function objects, over-limit batches and oversized arguments are rejected.
- When tools were advertised, malformed SSE JSON and a non-array tool_calls field terminate the response safely.
- The provider converts malformed tool-call input into a non-retryable safe error. The coordinator independently validates each arguments payload as a JSON object before any handler can run.
- The Build218 patcher is idempotent and changes the app version to 1.10.172 / versionCode 218.

## Regression coverage

New tests cover over-limit non-stream and streaming batches, malformed message entries, non-object arguments, duplicate IDs, out-of-range and non-contiguous stream indexes, oversized streamed arguments, malformed streamed JSON, and coordinator rejection before handler execution.

## CI status

[Run #581](https://github.com/rjmjr69/Nous/actions/runs/47178903289) passed all Build214–218 source validators and patch-idempotency checks. CodeQL initialization is underway; APK compilation, the full unit suite, Android Lint and artifact upload are pending. No Build218 APK is declared ready until those complete.

## Protocol references

- [OpenRouter tool-calling guide](https://openrouter.ai/blog/tutorials/tool-calling/) explains that tool_calls is an array, arguments are JSON-encoded strings, and streamed calls arrive as indexed deltas that should be assembled and parsed only after the stream ends.
- [Build a reliable tool-calling agent loop](https://openrouter.ai/blog/tutorials/build-tool-calling-agent-loop/) recommends retaining tool definitions in follow-up requests and validating returned calls against the definitions.

