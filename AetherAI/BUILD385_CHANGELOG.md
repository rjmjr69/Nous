# NOUS Build385 — chat failover and first-run setup recovery

- Version: `1.10.331`
- Version code: `385`
- Branch: `feature/build385-chat-routing-setup-20261218`
- Parent candidate: Build384 / `1.10.330`

## Chat routing correction

- Preserve `isQuotaOrAvailabilityIssue` for its original health/quota meaning.
- Add `isAutomaticFallbackEligible`, which also includes `UNSUPPORTED_CAPABILITY`.
- Both buffered and streaming router paths now may continue to the next eligible owner-authorized route when Android-managed Gemini Nano is unsupported on the device.
- Existing controls remain authoritative: automatic fallback must be enabled, the next route must pass the free-only/paid authorization filter, a provider with rejected account credentials is not retried, and streaming never changes providers after emitting partial output.
- Added execution and streaming tests for Gemini Nano unsupported → configured free provider, plus a negative test proving disabled fallback remains disabled.

## First-run setup correction

- Full's local-model setup prompt no longer marks itself seen before the dialog is actually displayed. The seen flag is committed only when the owner dismisses or chooses an action, so an early process death cannot silently consume the offer.
- Lite now has a distinct first-run provider-setup offer when no provider credential/account or valid custom endpoint is configured.
- The Lite dialog explains that LiteRT-LM is not bundled in Lite, Android-managed Gemini Nano is keyless only on supported devices, and a free provider may need owner setup in Settings.
- The prompt does not download a model, open a browser, connect an account, make a request, or enable paid use automatically.
- Added policy tests for Lite first-run prompt eligibility and suppression when a provider is already configured.

## Packaging

- Carries forward Build384's R8/resource-shrunk debuggable Full/Lite APK configuration and the APK-size regression contract.
- The Build385 version contract is `1.10.331` / versionCode `385`.
- Build384 exact-head validation is still running on PR #230; Build385 has not yet been built or device-tested.

## Validation and acceptance

- Build385 Full/Lite unit tests, lint, minified debug APK size audit, APK metadata, artifact upload, process-death/no-replay, docs hygiene and continuity: pending.
- Required route tests must prove that unsupported Gemini Nano can fall back to an already configured free provider without ever selecting a paid route when Free Only is enabled.
- Galaxy S23 owner-device validation must verify first-run setup, Android AICore availability, a normal text question, provider fallback, and the copied execution trace.
- No Build385 APK is claimed available until exact-head CI uploads it and package IDs, version, size, SHA-256 and signing identity are checked.
