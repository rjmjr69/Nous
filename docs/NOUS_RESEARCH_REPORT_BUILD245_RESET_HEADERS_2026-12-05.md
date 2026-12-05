# Build245 Research Report — OpenRouter Reset Header Resilience

**Date:** 2026-12-05  
**Branch:** `feature/build245-openrouter-reset-header-resilience`  
**Target:** NOUS 1.10.199 / versionCode 245

## Problem
Build239 reads `X-RateLimit-Reset` with `toLongOrNull()` and assumes the result is milliseconds. If the header is missing or malformed, `recordPlatformRateLimit` falls back to a one-minute block. The provider does not consult `Retry-After`.

## Research findings
OpenRouter's rate-limit guide describes `X-RateLimit-Reset` as a Unix timestamp in milliseconds. HTTP's `Retry-After` header may instead contain a delay in seconds or an HTTP-date. The latter should be treated as a fallback, not allowed to override a valid OpenRouter reset timestamp.

## Build245 changes
- Parse the documented millisecond epoch.
- Defensively accept second-based epoch timestamps to tolerate intermediaries/test fixtures.
- Use `Retry-After` seconds when the reset header is absent or invalid.
- Parse RFC 1123 HTTP-date as a second fallback.
- Ignore invalid or past values; existing manager policy applies a bounded fallback block and clamps account blocks to 24 hours.
- Add unit tests for millisecond/second epochs, delay seconds, HTTP-date, malformed and past headers.
- Keep Free Only unchanged; no paid route is introduced.

## Safety
A reset header only influences when account-scoped retry may resume. It never makes an ineligible model eligible, does not bypass daily quota, and does not authorize paid usage. The account-level block remains persisted across process restarts.

## Sources
- OpenRouter rate limits: https://openrouter.ai/blog/tutorials/llm-api-rate-limits/
- HTTP Retry-After semantics (RFC 9110): https://www.rfc-editor.org/rfc/rfc9110.html#name-retry-after
- Existing NOUS code: `ci/patch_build239_quota.py`, `ci/build239/OpenRouterFreeQuotaManager.kt`.

## Verification
Patch/validator source checks are necessary but not sufficient. Build245 is not verified until the complete Gradle unit-test, CodeQL and APK artifact pipeline passes.
