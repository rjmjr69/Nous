# NOUS Build 183 — Routing Corrections & Agent Foundation

- Fastest mode now promotes the lowest measured-latency eligible provider to first position.
- Reasoning mode promotes reasoning-capable model routes to first position.
- Free Only ranks only free routes and blocks paid routes even when a separate paid authorization is enabled.
- Smart mode preserves the user's selected primary provider and ranks fallbacks.
- Live streaming now uses the selected mode's actual route order.
- Provider failures increment live error telemetry; successful latency and success counters remain active.
- Adds an app-owned tool registry with typed argument validation, capability availability states, risk levels, approval gating, and trusted handler dispatch.
- Adds regression tests for route selection, paid-route policy, argument validation, unavailable connections, and approval enforcement.
- Version 1.10.137 (versionCode 183).

Gmail is not claimed as connected or implemented by this foundation build. It remains the first major connector milestone after the tool framework.
