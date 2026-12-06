# Build292 — OpenRouter strict privacy routing

## Implementation
- Adds an owner-controlled OpenRouter setting that requests Zero Data Retention endpoints and providers that deny data collection.
- The setting is off by default and applies only to OpenRouter requests when explicitly enabled.
- Privacy constraints are merged into the existing provider object, preserving Smart routing, Fastest latency sorting, Free Only provider allowlists, zero-price caps and no-fallback enforcement.
- If no endpoint satisfies the privacy constraints, OpenRouter should reject the request; NOUS does not silently relax the policy or switch to an unapproved route.
- Clarifies that request-level routing preferences do not override account settings, provider terms or constitute a legal compliance guarantee.

## Research
- OpenRouter provider routing supports per-request `zdr: true` and `data_collection: "deny"`.
- The official routing guide notes that `provider.only` filters candidates while the adaptive router selects among eligible providers; explicit sorting overrides the default router.
- Strict privacy can reduce endpoint availability. Under Free Only, the verified zero-price allowlist and no-fallback policy remain in force.

## Safety
- No paid API use is enabled by this setting.
- Free Only still requires the existing BYOK-disabled owner attestation and zero-priced endpoint verification.
- Paid routes remain blocked unless separately authorized and within the fresh owner-configured budget.
- No provider privacy guarantee is inferred from missing metadata.

## Validation
Run #1380 passed on exact PR head 50aa023de37afdc31b5d9ca0c865d86c234327981b: Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Physical-device and real OpenRouter request acceptance remain outstanding.

- Copy Diagnostics and the Live Context inspector now report whether the OpenRouter strict privacy request is enabled, alongside actual provider/model, route mode, eligible order, Free Only and fallback state.
- Latest diagnostics UI commit is queued for exact-head CI validation.
