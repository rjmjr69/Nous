# Build395 — FreeAI provider and device authorization

**Version:** 1.10.341  
**Version code:** 395  
**Base:** Build394 integration candidate.

## FreeAI provider

- Adds FreeAI's OpenAI-compatible Chat Completions endpoint as an independent provider.
- Adds the documented free Auto routes: `auto/chat:free`, `auto/coding:free`, and `auto/reasoning:free`.
- Free Only classification explicitly allowlists only those exact IDs. Unknown and paid model IDs remain ineligible.
- Does not replace Gemini, OpenRouter, Pollinations, or on-device providers.

## Hands-free account connection

- Adds FreeAI's documented device authorization flow.
- NOUS displays the user code, opens the verification URL, polls authorization with pending/slow-down/denial/expiry handling, and verifies a short chat response before saving.
- The browser approval URL must be HTTPS on FreeAI's exact approved host; unexpected hosts are rejected.
- Access credentials are kept out of UI status text and are saved through the existing Android Keystore-backed encrypted provider credential vault.
- Connection can be cancelled before authorization; no credential is saved until the test reply succeeds.
- A verified token is persisted immediately through the secure vault; the existing Pollinations sign-in and account-tagging controls remain unchanged.
- FreeAI is optional. Existing routes remain available when it is disconnected or unavailable.

## Development-agent workflow

- Adds a guarded workflow document for connecting the NOUS GitHub repository to FreeAI's coding agent.
- Outside agent work must use isolated branches and draft PRs; no merge, signing key, secret, release, or Build380 changes.
- Private or sensitive project material must not be sent until the owner has reviewed FreeAI's provider privacy terms and model-level data handling.

## Validation status

- Device authorization state tests and Free-model allowlist tests added.
- Full/Lite Gradle tests, Kotlin compilation, lint, R8, APK assembly, supply-chain checks, and artifact inspection are pending exact-head CI.
- FreeAI account authorization has not yet been completed by the owner; no live API response is claimed.
- Build380 remains untouched. No signing or repository secrets were changed.
