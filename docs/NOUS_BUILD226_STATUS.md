# NOUS Build226 — OpenRouter Endpoint-Aware Routing

**Target:** NOUS 1.10.180 / versionCode 226  
**Branch:** feature/build226-openrouter-endpoint-routing  
**Base:** CI-verified Build225.

## Test-first checkpoint

- Run #603 / ID 47259705408 completed with the expected red-phase failure.
- Tested source head: df1f675a2e7f03a528512f0b39e1c0ba6aee28ea.
- The Build226 policy scaffold compiled; 272 tests ran, with 3 expected failures in the deliberately incomplete policy stub. The failures showed that the stub did not admit verified free endpoints or build the provider-level routing object. This was not a Kotlin compilation failure.
- The other baseline tests remained green. The fourth policy test passed because the empty stub returned null for an empty allowlist.
- The red run is retained as test-first evidence, not a release candidate.

## Implementation checkpoint

- The complete Build226 source patch was generated from the verified Build225 source archive.
- The patch applies cleanly with zero fuzz against a fresh Build225 source tree.
- The patcher was run twice locally to verify idempotency.
- The Build226 validator passed against the patched source tree.
- The provider-policy helper passed an isolated Kotlin compiler/runtime check.
- Full Android compilation, unit tests, CodeQL, Android Lint and APK provenance remain pending the next GitHub Actions run.

## Implementation scope

1. Key-scoped /models/user catalog with all output modalities and capability metadata.
2. Per-model provider endpoint discovery and a bounded 12-hour cache.
3. Strict zero-price classification: prompt, completion, request and image must be present and zero; every additional price field must also be zero.
4. Separate free endpoint allowlists for ordinary and tool-bearing requests.
5. Router rejection before dispatch when no verified endpoint is available.
6. OpenRouter provider.only, allow_fallbacks=false, zero max_price ceilings and conditional require_parameters.
7. Paid API authorization remains independent of the Free Only preference. If paid authorization is off, endpoint restrictions remain mandatory.
8. Route diagnostics show the verified free endpoint count.

## Acceptance gates

- All existing Build225 tests pass.
- New endpoint catalog, routing-policy and router fail-closed tests pass.
- CodeQL and Android Lint complete.
- APK versionCode/versionName and SHA-256 are verified.
- Phone acceptance remains separate from CI.
