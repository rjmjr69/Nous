# Build325 status — December 10, 2026

- PR #78: https://github.com/rjmjr69/Nous/pull/78
- Branch: `feature/build325-openrouter-cache-aware-fastest`
- Base: Build320 PR #72
- Version: 1.10.312 / code325
- Change: Free Only Fastest uses `preferred_max_latency.p90=3.0` as a soft preference instead of explicit `sort=latency`. No `sort` or `order` is emitted; adaptive routing and warm-cache affinity remain active. Hard `only` allowlist, zero-price caps, allowlisted failover, tool parameter checks and strict privacy remain.
- Validation: push #2260 pending; PR #2261 in progress. No live cache/latency improvement claimed.
- Draft only; no merge, signing or distribution.
