# Build335 changelog — clean-mainline adaptive GUI and provider safeguards

- Cleanly port Build322–326 features from stale PR #89 onto the Build334 integration chain.
- Bound recent Tasks history so the outer screen remains scrollable; preserve compact Tasks history and Work Center shortcuts.
- Add compact, medium and expanded Work Center layouts with 600dp/840dp breakpoints, centered 1,440dp max width and adaptive spacing.
- Preserve semantic headings, labeled actions, metric announcements and 48dp touch targets.
- Add accessible owner provenance acknowledgement using a parent-row `toggleable` with a non-interactive child Checkbox; approval remains disabled until the acknowledgement is selected.
- Preserve Boolean acknowledgement forwarding through AgentTasksScreen to the owner runtime.
- Improve OpenRouter Fastest routing with cache-aware soft latency preference while retaining Free Only, strict privacy, zero-price caps and no paid fallback.
- Redact Pollinations `sk_` credentials and sanitize provider-controlled error bodies/headers.
- No new paid provider, permission, agent capability, automatic fallback, release signing or distribution.
