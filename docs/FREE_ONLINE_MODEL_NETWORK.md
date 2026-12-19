# NOUS Free Online Model Network — Build390

## Purpose and scope

NOUS may optionally use eligible free online language models as an additional reasoning resource. This is a runtime capability, not a requirement for normal operation. Android/platform functions, deterministic local code and optional on-device models remain first. The first anonymous adapter is Kilo AI Gateway; later adapters must be separately assessed and implemented under the same provider contract.

Build390 introduces a Kilo text-only route. It does not give remote models access to the Android device, local files, private memory, tools, permissions or task-execution authority.

## Owner consent and account boundary

- The feature is disabled by default.
- Only an unlocked owner session can enable or revoke the consent switch.
- Guest sessions cannot select or dispatch the Kilo route.
- Consent is versioned. A material privacy/egress change must increment the consent version and require renewed owner consent.
- Revocation is local and immediate for future dispatches. No account, API key, OAuth connection, payment method, credit purchase or billing setup is required.

## Model eligibility and pricing verification

NOUS fetches the public Kilo model catalog over HTTPS. A model is eligible only when the current catalog explicitly marks `isFree=true` and every reported pricing dimension is present, numeric and exactly zero. Missing, unknown, malformed or nonzero pricing rejects the model. The catalog's `kilo-auto/*` dynamic routing entries are excluded; NOUS chooses an explicit model ID so the selected provider/model can be diagnosed and reviewed.

The catalog is cached for at most one hour. Stale or missing catalog data blocks Kilo dispatch. The cache retains the original pricing dimensions and re-runs the same strict parser when restored; older cache records without pricing fail closed. Catalog refresh uses bounded timeouts, no redirects, validated DNS and no proxy. Provider requests use the same endpoint DNS protections.

A free catalog entry is evidence of the provider's published price at refresh time, not a contractual guarantee that the gateway will never change pricing or availability. NOUS does not provide payment credentials or paid fallback. When Kilo is the owner-selected primary provider, that request is isolated to Kilo and never falls over to another provider. When Kilo is merely a fallback for a different selected provider, it is eligible only with owner consent and a fresh verified-free catalog entry.

## Privacy and prompt construction

The first adapter is text-only. It sends only the latest user-authored text message plus a fixed NOUS identity/system notice. It does not send:
- earlier conversation messages or assistant responses;
- saved memory, private system prompts, profile data or device context;
- files, images, audio, attachments or tool definitions/results;
- API keys, OAuth tokens or Authorization headers.

Some upstream providers may log prompts or use them to improve services. The catalog's `mayTrainOnYourPrompts` flag defaults to `true` when missing, which is the conservative display behavior. Settings shows a warning and marks models whose catalog entry says prompts may be used for service improvement. The owner must not send confidential, personal, financial, health, security-sensitive or otherwise private information to this route. A future version must add explicit per-model privacy controls before expanding prompt context or attachments.

## Resource and quota controls

- The client persists a conservative per-installation cap of 8 requests/minute and 80/hour; it blocks if quota history is unreadable, device time is inconsistent, or persistence fails.
- The cap is local protection, not a guarantee against shared upstream IP limits. Kilo may return HTTP 429 when other users share the same public IP or its service limits change.
- Kilo output tokens are capped at the smaller of the model's advertised maximum and 2,048 tokens (with a 1,024-token default when the catalog omits the limit).
- No automatic retry is made for Kilo rate-limit responses. Catalog refresh is owner-initiated; NOUS should avoid repeated background polling.

## Diagnostics

Expose provider Kilo, exact model ID, catalog freshness, local quota state, request ID if returned, and failure category. Never log prompt text, authorization headers, personal data or raw private response bodies. Report cost as “catalog-verified free at refresh” rather than claiming a guaranteed zero-cost service forever.

## Required tests and release gates

- Accept an explicit free catalog entry only with `isFree=true` and all price dimensions exactly zero, including valid IDs without a `:free` suffix (for example `upstage/solar-mini-4-5-free`).
- Reject paid/unknown/missing pricing, malformed values, and dynamic `kilo-auto/*` aliases.
- Revalidate pricing on cache restore; reject legacy/tampered cache records without verified price dimensions.
- Reject stale catalog, missing owner consent, guest mode, unknown model, attachment/image payloads, missing current text and exhausted/unreadable quota.
- Verify request contains only current user text, fixed privacy-safe system notice, no Authorization header, no API key, no history/memory/device context/files/tools.
- Verify token cap, redirects disabled, DNS validation, no proxy, HTTP 429 handling, Kilo-primary route isolation and no paid fallback.
- Run exact-head Full/Lite tests, lint, R8, APK size, process-death/no-replay, docs hygiene, continuity, artifact metadata/signature/SHA-256/provenance checks and owner-device Q&A/setup acceptance.

## Current status

Build390 is an implementation candidate, not a release. Exact-head CI, Full/Lite artifact verification and owner handset acceptance are required. Build380 remains the protected known-good Q&A fallback until a newer candidate passes all release gates and is accepted by the owner.
