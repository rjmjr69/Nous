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

## Research and implementation addendum — 2026-12-03

The persistent project-wide research rule is [NOUS_RESEARCH_STANDARDS.md](NOUS_RESEARCH_STANDARDS.md). New chats must read it before research or implementation. Research findings that motivate future mobile-agent security work are in [NOUS_RESEARCH_REPORT_MOBILE_AGENT_SECURITY_2026-12-03.md](NOUS_RESEARCH_REPORT_MOBILE_AGENT_SECURITY_2026-12-03.md).

Research found a gap beyond endpoint routing: mobile agents can be induced to transfer data across apps even while the OS sandbox works as designed. A future independent Build227 track should prototype a host-owned Action Provenance and Authorization Envelope, including exact-action approval binding, field-level data provenance, destination authorization, one-shot dispatch and post-action verification. This remains a proposed design, not part of Build226 runtime.

Tool test note: Firecrawl paper/developer retrieval and Scite literature/citation calls worked. Firecrawl current balance is 1,027 credits vs 1,000 plan credits (billing period Dec 4, 2026–Jan 4, 2027 UTC). Context7 is installed and user-enabled in the plugin registry, but its documentation actions are not exposed to this chat session. Use official documentation and Firecrawl until the actions surface.

December 4 CI recovery: run #628 failed at the patch-application step because the decoded DEFLATE payload was 37,624 bytes while the gzip trailer reported an uncompressed size of 1,715,844,983. The recovery helper correctly rejected the malformed trailer; no source patch was applied and no Build226 APK was produced. Do not bypass the CRC/ISIZE checks. Regenerate the patch from a clean Build225 source baseline and pin the uncompressed patch SHA-256 before applying it. Build226 is not verified.
