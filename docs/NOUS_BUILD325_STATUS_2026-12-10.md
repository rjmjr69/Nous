# NOUS Build325 status — December 10, 2026

## Candidate
- Branch: `feature/build325-openrouter-cache-aware-fastest`
- Base: Build320 PR #72 / `privacy/build320-openrouter-strict-request-policy-v3`
- Base head: `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`
- Version: 1.10.312 / versionCode 325
- PR: https://github.com/rjmjr69/Nous/pull/78 (draft/open).

## Implementation
- Replaces explicit `provider.sort: "latency"` in Free Only Fastest with `preferred_max_latency: {"p90": 3.0}`.
- Leaves `sort` and `order` unset, preserving OpenRouter's adaptive provider routing and warm prompt-cache affinity.
- Preserves hard `only` allowlist, zero-price prompt/completion/request/image caps, allowlisted failover, and `require_parameters` for tool calls.
- Strict privacy remains applied after route configuration, retaining `zdr=true` and `data_collection="deny"`.
- Adds tests for Fastest/Smart behavior, adaptive routing, hard Free Only caps, and invalid/non-finite preference rejection.
- Research: `docs/NOUS_OPENROUTER_CACHE_AWARE_ROUTING_RESEARCH_2026-12-10.md`.

## Validation
- Initial push #2260 and PR #2261 each ran 665 tests and found one stale request-policy assertion expecting explicit sort=latency. Corrected in commit 65b103e25274802fce162e32a84a915514dbeac8 to assert preferred_max_latency.p90=3.0 and no sort/order. Exact-head push #2278 and PR #2279 both PASSED on that code-bearing commit. A later exact-head PR rerun #2291 also passed. The two commits after the original code-bearing commit only update this status document; no provider source or tests changed. Earlier failed runs are not counted as passes.
- No live latency/cache-affinity measurement is claimed.

## Safety
- Soft latency preference only; not a hard timeout, SLA or endpoint exclusion.
- No new session ID, provider, paid route, credential, permission or network endpoint.
- Draft only; no merge, signing or distribution.
