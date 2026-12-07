# Build303 — OpenRouter endpoint health in Model Manager

**Version:** 1.10.290  
**Version code:** 303  
**Base:** Build302 OpenRouter endpoint health intelligence

## GUI changes

- Show provider-reported endpoint health beneath the live OpenRouter model catalog summary in Model Manager.
- Display raw provider status code, 30-minute uptime, p50 latency and p50 throughput when available.
- Show a neutral unavailable/stale message when health telemetry is missing.
- Limit the visible list to four provider endpoints to preserve compact phone layout.

## Safety and truthfulness

- Do not interpret raw status codes as healthy/degraded/offline.
- Do not infer missing metrics or fabricate values.
- Health remains informational; it does not affect route order, provider selection, Free Only, pricing, tool eligibility or fallback.
- Keep existing catalog freshness and verified-free status separate from health.
- No new permissions, provider calls, background work, paid API use or external writes.

## Validation required

- Exact-head Full/Lite tests, Android Lint and debug APK assembly.
- Verify the Model Manager screen at compact phone widths and large text.
- Confirm no health row appears when data is missing or stale.
- Review full Build302→Build303 stacked diff.
