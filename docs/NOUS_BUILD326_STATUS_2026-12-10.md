# NOUS Build326 status — December 10, 2026

## Candidate
- Branch: `security/build326-pollinations-secret-redaction`
- Base: Build320 PR #72 / `privacy/build320-openrouter-strict-request-policy-v3`
- Base head: `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`
- Version: 1.10.313 / versionCode 326
- PR: to be opened after source and workflow changes are committed.

## Implemented
- ProviderDiagnosticRedactor now redacts both `sk-` and Pollinations `sk_` credential prefixes; public `pk_` app identifiers remain visible.
- Pollinations image HTTP error bodies are sanitized before error-code parsing and display.
- Request-ID and actual-model response headers are sanitized and length-bounded.
- Tests cover Pollinations secret leakage through free-text errors, error JSON, request-ID headers and model headers.

## Validation
- Exact-head PR CI #2264 PASSED on code head `8c40cc5384a1008267bdea6bb0f560ab8c065919`: Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, committed-source archive, metadata, diagnostics and report uploads succeeded in 8m 45s.
- Real image generation, Quest-only key status and cost validation remain physical-device acceptance items.

## Safety
No credential rotation or sharing, new provider, paid fallback, permission or network endpoint. No new image-generation capability; diagnostics only.
