# NOUS Build325 continuation handoff — December 10, 2026

Build325 is a routing-policy experiment based on Build320 PR #72.

## Read first
1. `docs/NOUS_BUILD325_STATUS_2026-12-10.md`
2. `docs/NOUS_OPENROUTER_CACHE_AWARE_ROUTING_RESEARCH_2026-12-10.md`
3. `docs/NOUS_PROJECT_MAP.md`
4. `docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`

## Implemented
- Fastest uses a soft 3-second p90 preferred maximum latency rather than explicit `sort: latency`.
- Smart leaves the preference unset.
- Free Only provider allowlist, zero-price caps, tool parameter checks, and strict privacy request flags remain intact.
- Tests cover adaptive routing preservation and invalid preference rejection.

## Next
1. Run Full/Lite tests, Lint and APK assembly; fix failures.
2. Verify the exact serialized request contains `only`, zero `max_price`, and `preferred_max_latency.p90`, but no `sort` or `order`.
3. Verify strict privacy flags survive config assembly.
4. Inspect live OpenRouter responses for actual provider and cache usage; do not invent telemetry.
5. Keep the PR draft and based on #72; no merge or release.
