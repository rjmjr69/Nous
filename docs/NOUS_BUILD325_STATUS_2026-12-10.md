# NOUS Build325 status — December 10, 2026

## Candidate
- Branch: `feature/build325-openrouter-cache-aware-fastest`
- Base: Build320 PR #72 / `privacy/build320-openrouter-strict-request-policy-v3`
- Base head: `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`
- Version: 1.10.312 / versionCode 325
- PR: to be opened after source and workflow changes are committed.

## Implementation
- Replaces explicit `provider.sort: "latency"` in Free Only Fastest with `preferred_max_latency: {"p90": 3.0}`.
- Leaves `sort` and `order` unset, preserving OpenRouter's adaptive provider routing and warm prompt-cache affinity.
- Preserves hard `only` allowlist, zero-price prompt/completion/request/image caps, allowlisted failover, and `require_parameters` for tool calls.
- Strict privacy remains applied after route configuration, retaining `zdr=true` and `data_collection="deny"`.
- Adds tests for Fastest/Smart behavior, adaptive routing, hard Free Only caps, and invalid/non-finite preference rejection.
- Research: `docs/NOUS_OPENROUTER_CACHE_AWARE_ROUTING_RESEARCH_2026-12-10.md`.

## Validation
- Exact-head Full/Lite tests, Android Lint, debug APK assembly, source archive and PR CI pending.
- No live latency/cache-affinity measurement is claimed.

## Safety
- Soft latency preference only; not a hard timeout, SLA or endpoint exclusion.
- No new session ID, provider, paid route, credential, permission or network endpoint.
- Draft only; no merge, signing or distribution.
