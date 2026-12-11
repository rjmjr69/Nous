# OpenRouter cache-aware routing research — December 10, 2026

OpenRouter's current provider-selection documentation says explicit `provider.sort` or `provider.order` bypasses adaptive routing. The default router considers effective price, latency/TTFT, throughput, reliability, rate limits and tool-call quality. It keeps follow-up requests on the original provider while its prompt cache is warm. `provider.only` narrows the eligible set while preserving adaptive selection among multiple remaining providers.

`preferred_max_latency` is a soft preference: endpoints meeting the threshold are preferred; slower endpoints are deprioritized, not excluded. Build325 uses `preferred_max_latency.p90=3.0` for Fastest and leaves Smart unset. The value is not a hard timeout or SLA.

Build325 preserves Free Only's hard `only` allowlist, zero-price caps for prompt/completion/request/image, allowlisted fallback, tool `require_parameters`, and strict privacy flags. No persistent session ID is added. Actual cache hits and latency outcomes require live response metadata; no improvement is claimed from local tests.

Official sources:
- https://openrouter.ai/docs/guides/routing/provider-selection
- https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- https://openrouter.ai/blog/tutorials/prompt-caching-sticky-routing/
- https://openrouter.ai/blog/insights/reliability-failover/
