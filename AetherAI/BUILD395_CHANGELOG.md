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

## External development-agent pilot

- Adds `docs/FREEAI_DEVELOPMENT_AGENT.md` with owner-controlled GitHub repository authorization, isolated branch naming, draft-PR-only boundaries, and a safe initial review task.
- FreeAI's external coding-agent GitHub authorization is separate from the in-app device authorization. The repository owner must explicitly connect GitHub to FreeAI; no external repository authorization or live agent task is claimed.
- External model providers may receive submitted prompts and some may train on them. Only minimum, non-sensitive code context may be sent; never upload user records, secrets, signing material, or private conversation history.

## Tests and validation

- Adds device-flow decision tests for pending, slow-down, denial, expiry, successful token, failed token, and trusted verification URL validation.
- FreeAI provider and device authorization must pass Full/Lite unit tests, Kotlin compilation, lint, R8, APK assembly, process-death recovery, docs hygiene, and supply-chain validation at the exact PR head.
- No live FreeAI account has been connected in this development session; no live model response is claimed.
- No physical-device acceptance is claimed. Build380 remains untouched.
- No signing configuration, keystores, passwords, GitHub Actions secrets, or release credentials were changed.
