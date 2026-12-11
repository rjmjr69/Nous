# Build326 — Pollinations credential-safe diagnostics

Version: 1.10.313 / versionCode 326

## Security correction
- Extend provider credential redaction to Pollinations' `sk_` secret-key prefix, in addition to existing `sk-` and Google key formats.
- Sanitize provider-controlled HTTP error bodies before they are displayed or persisted in image-generation diagnostics.
- Sanitize request-ID and actual-model response headers before including them in user-visible error details.
- Preserve useful error codes, HTTP status, safe request IDs and model names.

## Tests
- Redactor regression: Pollinations `sk_` secret is removed while public `pk_` app identifier remains visible.
- Image-generation error regression: secret echoed in provider body, request-ID header or model header does not leak.
- Existing error-code context remains readable.

## Scope
No key rotation, credential change, new network call, permission, provider, paid behavior or generation behavior. The change is limited to diagnostics redaction.

## Validation
Exact-head PR CI #2264 passed Full/Lite tests, Android Lint, debug APK assembly and source archive. Real Quest-only image generation remains a separate device acceptance gate. No release claimed.
