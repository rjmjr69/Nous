# Build390 — Free Online Model Network

**Version:** 1.10.336  
**Version code:** 390  
**Status:** Draft implementation candidate; exact-head validation pending.

## Added

- Kilo AI Gateway anonymous free-model catalog discovery.
- Explicit owner consent, disabled by default and restricted to an unlocked owner session.
- Text-only Kilo requests that send only the latest user-authored message and a fixed NOUS notice.
- Persistent per-installation request throttling and no paid fallback.
- Selecting Kilo isolates the request to Kilo; it cannot automatically fail over to a different provider. Kilo can be a fallback only when another provider is selected, owner consent is enabled and the live Kilo catalog verifies the model.
- Provider/model identity and privacy-risk labels in the provider settings.

## Hardening

- Accepts model IDs only when the live catalog explicitly marks `isFree=true` and every reported price dimension is numeric zero.
- Excludes dynamic `kilo-auto/*` routing aliases.
- Persists pricing evidence and revalidates it when restoring the cached catalog; legacy cache entries without pricing fail closed.
- Validates DNS and disables proxies for catalog retrieval.
- Caps Kilo response output at 2,048 tokens or the lower model-advertised maximum.
- Keeps attachments, conversation history, private memory, device context, tools and credentials out of Kilo requests.

## Tests

- Live catalog filtering for verified free pricing and dynamic route exclusion.
- Cached catalog pricing revalidation, including legacy/malformed/nonzero price rejection.
- Latest-message-only payload and absence of API-key authorization.
- Consent, stale/unknown model and quota fail-closed behavior.
- Bounded Kilo completion output.

## Privacy and cost

Kilo is a third-party gateway. Some upstream models may log prompts or use them to improve their services. The owner must not send confidential, personal, financial, health or security-sensitive information. No API key, account, payment method, credits, billing or paid fallback is introduced. Free status is a point-in-time catalog verification, not a permanent guarantee.

## Release gates

Full/Lite exact-head tests, lint, R8, APK size, process-death/no-replay, docs hygiene, continuity, artifact provenance, metadata, signing identity, SHA-256 and owner-device acceptance remain required. Build380 stays the protected known-good Q&A fallback.
