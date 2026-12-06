# Build273 — Pollinations Quest-only billing guard

**Target:** NOUS 1.10.227 / versionCode 273  
**Branch:** `feature/build273-pollinations-quest-only-guard`  
**State:** Source patch and dedicated CI validator wired; build verification pending.

## Research finding
Pollinations is a prepaid service, not an inherently free API. Its FLUX.1 Schnell model is listed at $0.002 per image. Pollinations can use Quest balance first and paid balance otherwise. A key-level `questPollenOnly` restriction prevents any fall-through to paid balance.

## Changes
- Adds `PollinationsBillingGuard`, which checks `GET /account/key` before Pollinations chat and image requests whenever Free Only is active or paid use is not explicitly authorized.
- Requires both `valid=true` and `questPollenOnly=true`; missing fields, API failures, or unverified keys fail closed.
- Paid use bypasses the Quest-only check only when Free Only is disabled and Allow Paid API is explicitly enabled.
- Image generation now receives the real Free Only and Allow Paid API settings instead of silently ignoring them.
- Uses the canonical `black-forest-labs/flux.1-schnell` model ID and correct percent-encoding for prompt path spaces.
- Distinguishes insufficient Quest balance from generic image failures and never silently retries through a paid route.
- Provider and setup labels no longer describe Pollinations as inherently free; connection guidance tells the owner to enable Quest Pollen only.

## Regression coverage
- Free Only always requires Quest-only, even if the paid toggle is also enabled.
- Paid use is allowed through the guard only when Free Only is off and Allow Paid API is on.
- Key-info parser requires a valid key and an explicit `questPollenOnly=true`; missing/false values fail closed.

## Owner action
When reconnecting Pollinations, enable **Quest Pollen only** on the consent screen. NOUS verifies the server-side restriction before each request. No API key needs to be pasted into chat.

## Validation
See `BUILD273_TEST_REPORT.md` and the latest GitHub Actions run.
