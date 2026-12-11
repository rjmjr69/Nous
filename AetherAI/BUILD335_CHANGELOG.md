# Build335 changelog — adaptive GUI and provider safeguards

- Cleanly ports Builds322–326 onto current main after Build334 merged.
- Bound recent Tasks history so the outer screen remains scrollable; preserve compact Tasks history and Work Center shortcuts.
- Add compact, medium and expanded Work Center layouts with 600dp/840dp breakpoints, centered 1,440dp max width and adaptive spacing.
- Preserve semantic headings, labeled actions, metric announcements and 48dp touch targets.
- Provenance acknowledgement uses a real interactive Checkbox with a dedicated click target; approval remains disabled until the owner acknowledges external/derived data for the exact action.
- Preserve Boolean acknowledgement forwarding through AgentTasksScreen to the owner runtime.
- Improve OpenRouter Fastest routing with cache-aware soft latency preference while retaining Free Only, strict privacy, zero-price caps and no paid fallback.
- Redact Pollinations `sk_` credentials and sanitize provider-controlled error bodies/headers.
- No new paid provider, permission, agent capability, automatic fallback, release signing or distribution.

## Validation tracking

- Current clean-mainline validation is tracked by PR #98 exact-head CI. Do not use historical PR #89/#96 runs as a pass for this Build335 source tree.
