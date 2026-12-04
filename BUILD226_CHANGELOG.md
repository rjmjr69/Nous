# Build226 Changelog — Endpoint-Aware OpenRouter Routing

**NOUS 1.10.180 / versionCode 226**

- Replaced the malformed compressed-patch build path with a direct, deterministic source patcher based on verified Build225.
- Added per-model OpenRouter provider endpoint discovery and a bounded 12-hour cache.
- Added strict zero-price verification across prompt, completion, request, image and every other published price field.
- Added separate free endpoint and tool-capable endpoint allowlists.
- Added request-level provider pinning, disabled implicit endpoint fallback and zero max-price ceilings.
- Added independent enforcement for Free Only and paid API authorization.
- Added router-level rejection before provider dispatch when verified free endpoint metadata is unavailable.
- Added regression tests for endpoint pricing, stale data, tool capability, request config and authorization separation.

**Verification:** Run #652 is pending. Do not treat this changelog as evidence of a passed build until CI completes.
