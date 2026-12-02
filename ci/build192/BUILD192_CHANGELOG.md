# Build192 / NOUS 1.10.146 — OpenRouter live pricing
- Reuses existing OpenAI-compatible adapter, OAuth PKCE, encrypted key storage and quota-aware router.
- Adds live OpenRouter /api/v1/models catalog and actual prompt/completion plus modality pricing checks.
- A :free suffix or model ID alone is never proof of free use. Missing, unknown or stale pricing is blocked in Free Only mode.
- Catalog cache expires after 12 hours; no credentials are stored in the catalog.
- Model Manager refreshes the catalog and shows verified-free, paid and unverified counts.
- Up to four additional verified-free OpenRouter models are tried after the selected model.
- Paid models require Free Only disabled and explicit paid authorization; unknown-priced models remain blocked.
- Gemini Flash preference, quota handling, chat context, existing providers and streaming remain.
- No new runtime dependencies. Device-side OAuth and API acceptance remains necessary.
