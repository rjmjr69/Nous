# Build395 — FreeAI provider and development-agent pilot

**Version:** 1.10.341  
**Version code:** 395  
**Base:** Build394 integration candidate.

## In-app FreeAI provider

- Adds FreeAI as an optional OpenAI-compatible Chat Completions provider at `https://www.freeai.com/api/v1/chat/completions`.
- Adds the documented free Auto model routes: `auto/chat:free`, `auto/coding:free`, and `auto/reasoning:free`.
- Free Only policy recognizes only those exact IDs as free. Unrecognized or newly discovered IDs remain blocked until independently verified.
- Adds FreeAI's documented device authorization: empty POST to the device endpoint, browser approval with matching user code, private polling with pending/slow-down/denial/expiry handling, short chat-completion verification, and persistence through NOUS's Android Keystore-backed encrypted credential vault.
- Validates the returned verification URL as HTTPS and restricts it to `freeai.com` or `www.freeai.com`. Device and access tokens are never displayed in UI status text.
- Adds a Settings action to connect/reconnect FreeAI; the ordinary API-key text field is hidden for this provider.
- The generic OpenAI-compatible provider implementation supplies chat and streaming. FreeAI function/tool calling is intentionally not exposed in NOUS yet; it requires a separate schema, transcript, and authorization integration test.
- Does not replace Gemini, OpenRouter, Pollinations, local models, or existing routing preferences.

## External model assistance policy

- FreeAI may be used only for manually supplied, sanitized advisory packets. No GitHub connection, repository credentials, repository clone, branch creation, PR creation, or write-enabled external agent is permitted.
- The in-app FreeAI device authorization is only a model-provider connection and does not grant repository access.
- NOCA was evaluated and explicitly rejected as an integration/runtime. General action-safety principles are documented in `docs/NOUS_ACTION_SAFETY_PRINCIPLES.md` for incremental implementation inside the existing Android-native NOUS architecture.
- External providers may receive prompts and outputs and may retain or use them under their own terms. Never send secrets, signing material, private user data, or confidential source without a separate owner-approved data-sharing decision.

## Tests and validation

- Adds device-flow decision tests for pending, slow-down, denial, expiry, successful token, failed token, and trusted verification URL validation.
- FreeAI provider and device authorization must pass Full/Lite unit tests, Kotlin compilation, lint, R8, APK assembly, process-death recovery, docs hygiene, and supply-chain validation at the exact PR head.
- No live FreeAI account has been connected in this development session; no live model response is claimed.
- No physical-device acceptance is claimed. Build380 remains untouched.
- No signing configuration, keystores, passwords, GitHub Actions secrets, or release credentials were changed.
