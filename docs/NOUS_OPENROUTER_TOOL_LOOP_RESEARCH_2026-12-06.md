# OpenRouter tool-loop research — December 6, 2026

## Scope
Review the current OpenRouter tool-calling guidance against NOUS's existing OpenAI-compatible tool protocol, stream parser, route policy, and client-side tool loop. This is a code-review/research note; no new provider permissions or automatic paid routing are introduced.

## Current official findings

1. **Tool support is model-specific.** OpenRouter's current guidance says to confirm `tools` is present in a model's `supported_parameters`. NOUS already uses the model catalog's supported-parameter metadata before offering tool routes (Build209 and subsequent routing work). Keep this fail-closed behavior.
2. **The application—not the model—executes tools.** OpenRouter returns structured tool-call requests; the client validates and runs app-owned handlers. This aligns with NOUS's trusted registry, intent lock, owner session checks, and exact approval grants.
3. **Tool definitions must be sent on every loop request.** NOUS keeps tool definitions in the active options for follow-up rounds and switches to `tool_choice=none` for the final response after the bounded loop ends.
4. **Streaming arguments arrive in fragments.** OpenRouter advises collecting deltas by tool-call index and waiting until the stream completes before parsing/executing. NOUS's `ToolCallDeltaAccumulator` groups by index, bounds argument size, checks contiguous indexes and validates the complete JSON before execution.
5. **A response may contain multiple tool calls.** OpenRouter says to return one result for each call ID. NOUS validates unique IDs, maintains one tool result per call, and currently sets `parallel_tool_calls=false`; sequential execution is deliberately conservative for stateful or side-effecting tools.
6. **Loops need hard limits and duplicate-call protection.** OpenRouter's current agent-loop tutorial recommends iteration caps and repeated-call stops. NOUS already caps tool rounds/calls, bounds payload sizes, rejects reused IDs, and stops on malformed or unadvertised tools.
7. **Provider routing may change during tool calls.** OpenRouter's Auto Exacto behavior reorders providers for tool requests using throughput, tool-call success, and benchmark signals by default. NOUS pins the exact provider/model after the first tool call and stops if the route changes. This is a deliberate integrity trade-off: no mid-transcript provider switch that might reinterpret hidden reasoning or tool state.
8. **Model fallback and provider reordering are distinct.** OpenRouter's `models` list can fall back across models on errors; Auto Exacto can reorder providers for a model. NOUS currently owns its routing/fallback policy and explicit free-only controls. Do not delegate model fallback to the API unless every candidate is checked against Free Only, paid authorization, route diagnostics, and exact-model reporting.

## Comparison with NOUS

| Area | Current NOUS behavior | Assessment |
|---|---|---|
| Model tool support | Catalog `supported_parameters` gate | Correct; retain fail-closed |
| Tool execution | App-owned trusted runtime | Correct; model never executes |
| Stream assembly | Indexed, bounded delta accumulator | Aligned |
| Multiple calls | Unique IDs and per-call result transcript | Aligned |
| Parallel calls | Explicitly disabled; sequential execution | Safer default for current tool set |
| Loop bounds | Two tool rounds, four calls, bounded results | Bounded |
| Duplicate calls | Reused IDs rejected | Good; consider semantic duplicate detection in a later feature |
| Provider stability | Exact provider/model pinned after first tool request | Safer for reasoning continuity |
| Final response | Tool choice disabled after loop limit | Correctly gives the model a final text-only turn |
| Cost policy | NOUS route policy and Free Only guard | Keep app-owned; do not rely on API fallback lists |

## Engineering recommendations

### Keep unchanged
- Do not loosen tool-capability checks.
- Do not permit a provider/model switch in the middle of a tool transcript.
- Keep parallel tool calls disabled until tool handlers declare explicit concurrency safety.
- Keep the app's own iteration, argument, call-count, and output-size bounds.
- Preserve owner session checks immediately before each tool execution and after each result.
- Keep paid-provider use behind explicit owner authorization.

### Candidate Build271 investigations
1. Add semantic duplicate-call detection for repeated tool name + canonicalized argument pairs across rounds, with a bounded fingerprint set. Do not block legitimate repeated reads unless the same action is clearly a loop.
2. Improve route telemetry so the user can see when Auto Exacto or provider fallback is bypassed by NOUS's exact-route pinning, and why.
3. Add model capability test fixtures from the live catalog schema, including models that omit `tools`, advertise tools but return malformed arguments, or lose tool support on some endpoints.
4. Evaluate OpenRouter's free `scaledown/toolcall:free` model only as an optional constrained tool-selection experiment. It emits exactly one tool call and no answer text; it is not a replacement for NOUS's trusted execution runtime or final-answer model. Never add it as an automatic route without explicit compatibility and cost policy tests.

## Sources
- OpenRouter tool-calling guide, updated September 24, 2026: https://openrouter.ai/blog/tutorials/tool-calling/
- OpenRouter reliable agent-loop guide, updated September 24, 2026: https://openrouter.ai/blog/tutorials/build-tool-calling-agent-loop/
- OpenRouter tool-call schema validation and Auto Exacto discussion: https://openrouter.ai/blog/insights/agent-frameworks-compared-tool-calling-schema-handling/
- OpenRouter model catalog filtered to tool-capable models: https://openrouter.ai/models?order=top-weekly&pricing=free&supported_parameters=tools
- Toolcall free model reference: https://openrouter.ai/scaledown/toolcall-20261201%3Afree
