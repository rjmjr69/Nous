# Build245 Research — Provider Error Recovery and Reset Timing

**Date:** 2026-12-05  
**Branch:** `feature/build245-provider-error-recovery-contract`  
**Target:** NOUS 1.10.199 / versionCode 245  
**Status:** patch and validator committed; CI pending.

## Scope
Build244 taught NOUS to distinguish account-wide OpenRouter limits from upstream provider shared-pool errors. Build245 hardens the cooldown behavior after an account-level 429.

## Implementation
- Treat OpenRouter `X-RateLimit-Reset` as Unix epoch milliseconds.
- Accept only a future reset timestamp.
- If the value is missing or expired, use a conservative one-minute cooldown.
- Cap any server-provided cooldown at 24 hours to prevent malformed values from creating indefinite lockout.
- Add deterministic unit tests for valid future timestamps, missing/expired reset timestamps and the 24-hour cap.

## Safety invariants
- Account-wide free-tier limits remain account-wide; model rotation does not evade them.
- No paid model fallback is added.
- Unknown/stale free quota remains fail-closed.
- No automatic purchase, billing change or key modification.

## Research source
OpenRouter's vendor rate-limit guide documents `X-RateLimit-Reset` as Unix milliseconds and recommends honoring the reset value: https://openrouter.ai/blog/tutorials/llm-api-rate-limits/

## Evidence limits
This patch tests deterministic local policy; it does not use the owner's API key, make live requests, or claim physical-device validation. Build245 is not verified until CI's Kotlin tests, APK build and CodeQL stages pass.
