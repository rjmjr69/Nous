# Free AI assistance for NOUS development

**Purpose:** Use eligible free online AI models as an actively utilized, bounded research and independent-review resource for NOUS engineering whenever they materially improve a task, without introducing paid usage, compromising repository security, or making NOUS depend on another provider.

**Scope:** Development-time assistance only. This does not authorize adding a provider to the Android runtime, transmitting private owner data, or changing app provider routing.

## 1. Operating model: one controlled author, several independent reviewers

Use external models as bounded specialists: Android/Kotlin and Compose review; architecture and failure-mode analysis; security and privacy review; test design; official API/dependency research; and documentation consistency.

A primary maintainer remains responsible for repository changes. Model outputs are untrusted advisory material. No external model receives repository write credentials, signing keys, provider secrets, backup keys, merge authority, or permission to approve its own tool actions.

## 2. Candidate free resources (recheck availability, quota and terms before use)

### Kilo AI Gateway — anonymous free-model access
Official documentation: https://kilo.ai/docs; OpenAI-compatible API: https://ai-gateway.kilo.ai/api/v1/chat/completions; model catalog: https://ai-gateway.kilo.ai/api/v1/models.

Kilo provides an OpenAI-compatible gateway with anonymous access to eligible free model variants. Its published authentication guidance documents a limit of 100 requests/hour per IP for unauthenticated access; this is a ceiling, not a target. Confirm the live catalog, model-specific free status, provider terms, rate limits and privacy flags before each use. A successful response with cost=0 and is_byok=false is evidence that the request did not use the user's BYOK credentials or incur a model charge for that request; it does not prove every model or route will always remain free.

**Privacy warning:** free routes can be logged by the gateway/provider and some model entries explicitly permit prompt use for service improvement or training. Do not send confidential code, unreleased security findings, credentials, owner data, private conversations, backups, device identifiers or production diagnostics. Use public repository source, minimal excerpts, synthetic cases and sanitized logs only. Prefer a model whose current catalog privacy flags are compatible with the specific packet. If flags/terms are missing or unclear, do not transmit the packet.


### OpenRouter free model variants
Official catalog: https://openrouter.ai/collections/free-models

OpenRouter documents free variants with a :free suffix and a free model router. Its published free-variant limits are 20 requests/minute and 50 requests/day. The higher 1,000/day allowance requires buying credits and is outside NOUS's free-only rule. Useful for independent code review, test ideas and alternate reasoning when an appropriate free model is available. Providers and terms can change.

### Groq Free Plan
Official limits: https://console.groq.com/docs/rate-limits

The public free-plan table currently lists selected models including GPT-OSS-120B, GPT-OSS-20B and Qwen 3.8 27B at 10 RPM, 100 RPD, 8K TPM and 200K TPD. The account's live limits and available model list are authoritative. Useful for code explanation, test proposals and fast review passes. Limits are organization- and model-specific; use backoff and avoid aggressive retries.

### Google Gemini API Free Tier
Official billing overview: https://ai.google.dev/gemini-api/docs/billing

Eligible projects can use selected models within free-tier limits; eligibility and quotas are project/model specific and may change. Important privacy limitation: unpaid/free-tier content may be used to improve Google products and services. Do not submit confidential source, owner data, credentials, signing information, unreleased security findings or production diagnostics. Use only for sanitized public-document research or synthetic examples unless the terms and data controls are reviewed and the owner explicitly approves the data class. A 403 free-tier eligibility restriction must never trigger paid-tier setup.

### GitHub Copilot Free
Official plan documentation: https://docs.github.com/en/copilot/get-started/plans

Copilot Free offers a limited allowance and feature set. Current documentation lists 2,000 monthly inline completions and automatic model selection. Other features and agent capabilities depend on plan and account eligibility. It may be useful as an owner-operated coding companion, but do not assume it is connected to this agent or available for automated repository work.

### Excluded from the default free stack
- Hugging Face Inference Providers: https://huggingface.co/docs/inference-providers/pricing — current documentation lists no included inference credits for Free users; inference requires purchased credits or a paid plan.
- Cerebras trial: https://inference-docs.cerebras.ai/console/account-billing — its current free trial requires adding a verified payment method. This is not part of the zero-payment default; do not set it up without a separate owner decision.
- Any provider requiring a card, billing account, purchased credits, auto-recharge, subscription or paid fallback is not a default NOUS resource.

## 3. Recommended use by task

| Task | Primary evidence | Optional model assistance |
|---|---|---|
| Android platform/API research | Official Android documentation and release notes | Summarize sources and flag version caveats |
| Kotlin/Compose review | Exact source diff, compiler and tests | Independent bug/race-condition review |
| Security review | Threat model, source inspection and security tests | Separate model asked to identify attack paths; never to certify safety |
| Test design | Existing tests and reproduced behavior | Critique coverage and propose edge cases |
| Dependency/API compatibility | Official changelog and repository metadata | Compare implications |
| Documentation consistency | Repository source and CI gates | Find drift and omissions |

A model's claim that a test passed, a dependency is current, a security issue is fixed, or a provider is free must be verified directly.

## 4. Safe review packet

For each review, prepare a small immutable packet containing:
1. Exact repository commit SHA and PR number.
2. Minimal relevant diff and only necessary files.
3. Sanitized architecture summary and governing requirements.
4. Exact failing/passing test names and redacted logs.
5. A focused question, such as identifying race conditions or proposing regression tests.
6. An instruction to cite file paths/line ranges and distinguish observed facts from hypotheses.

Exclude API keys, OAuth tokens, cookies, Authorization headers, private keys, signing material, keystore contents, owner personal data, private notes/conversations, backups, device identifiers and unnecessary repository dumps.

Model findings are advisory. Verify each against the exact source head and reproduce where possible. Conflicting opinions trigger investigation, not majority voting.

## 5. Development workflow

1. Define one bounded task and pin its source SHA.
2. Prepare the primary implementation in the approved workstream.
3. Run deterministic checks first; do not spend model quota asking an LLM to do what a compiler or test can prove.
4. Send the sanitized diff to one specialist model.
5. Send only disputed or high-risk findings to a second independent model.
6. Verify actionable suggestions in source and tests.
7. Commit accepted changes and update changelog, roadmap, agent state and handoff.
8. Run exact-head CI and inspect artifacts. Model review never substitutes for CI, security gates or owner device acceptance.

## 6. Cost, quota and privacy guardrails

- Use only explicitly free model variants and free-tier endpoints.
- No credit purchases, paid fallback, automatic recharge, paid account upgrade or billing enablement.
- Check model ID, provider, free eligibility and live quota before a request.
- Keep conservative per-provider daily budgets; deduplicate and cache public research.
- Respect Retry-After and rate-limit headers; use bounded exponential backoff.
- Log provider/model, task category, request count, quota outcome and source SHA, but never secrets or sensitive prompt payloads.
- Make external transmission explicit. If terms are unclear or incompatible, do not send the packet.
- Provider outages or quota exhaustion must not block engineering; continue with local analysis and CI.

## 7. Boundary between development and NOUS runtime

Development-time model access does not authorize adding those providers to NOUS. Runtime providers require separate architecture review, explicit owner approval, secure credential storage, Free Only enforcement, privacy review, quota accounting, fail-closed paid routing and Full/Lite impact analysis.

The Android app must not embed development-only provider keys or call a developer's personal model account. No secret may be compiled into an APK.

## 8. Acceptance criteria

This capability is operational only when a truly no-payment source is verified for the intended task and account; terms, privacy, quotas and availability are recorded; a sanitized packet is used; output is independently checked against source and CI; no paid usage or credential exposure occurs; and the source SHA plus validation evidence are recorded in the handoff.

**Governing rule:** Free AI models can increase the number of independent opinions available to NOUS development. They do not replace engineering judgment, source-of-truth documentation, automated tests, security review or owner authority.


## 9. Mandatory operating practice — use the resources, don't merely list them

This section is an operating requirement for every future NOUS engineering session and supersedes wording elsewhere that calls model assistance merely optional when a task materially benefits from it.

1. **Decide deliberately at task start.** For substantial architecture, implementation, bug investigation, security, Android compatibility, test design or technical research, assess whether an independent model or external research source can materially improve coverage. If yes, use at least one currently eligible free model or explain in the handoff why none is safe/available/relevant. Do not burn quota on trivial edits or work a compiler/test can prove directly.
2. **Use independent reviewers proportionately.** For security-sensitive, data-handling, permission, provider-routing, persistence, or high-impact architectural changes, use two distinct free model families when safely available. Ask focused, non-leading questions. A second model is an adversarial cross-check, not a vote. For routine bounded tasks, one model review is sufficient where useful.
3. **Use Kilo anonymous free access when available.** Check the live model catalog and privacy flags first. Prefer explicit free model IDs and avoid auto-routing if its provider/data handling is opaque. The Kilo route is a development tool only; never add it to the Android runtime merely because it was useful here.
4. **Use other eligible resources as complementary sources.** OpenRouter free variants, Groq Free, eligible Gemini API Free Tier, and owner-operated Copilot Free may be used when their current limits and terms fit. Official Android, Kotlin, Gradle, GitHub and provider documentation remains the source of truth for factual/platform claims. Firecrawl/browser research may retrieve official docs and public source material; it does not waive privacy restrictions.
5. **Record every substantive use.** In the active handoff/state ledger, record date, task category, model ID/provider, whether the route reported zero cost/no BYOK, privacy caveat, request outcome, exact source SHA(s), and which findings were independently verified, rejected or left unresolved. Never log raw sensitive prompts, credentials, tokens or private payloads.
6. **Verify before acting.** Re-open the exact source at the pinned commit, reproduce the issue, inspect relevant tests, run deterministic checks and exact-head CI. A model suggestion is not a defect until confirmed; a model's assurance is not proof of correctness or security. Keep false positives and useful findings distinguishable in review notes.
7. **No unsafe delegation.** Models cannot write to the repository, receive GitHub credentials, approve PRs, merge, change owner settings, authorize Android permissions, choose paid services or make product decisions. The primary maintainer owns every change and action.
8. **No-cost means no payment, not no privacy cost.** Never add a card, purchase credits, enable billing, use auto-recharge or invoke a paid fallback. If free quota is exhausted, continue local analysis, official-source research and CI; do not upgrade or silently switch to a paid endpoint.
9. **Make the choice visible.** Each material milestone should say which model/resource was used, what it reviewed, and whether its advice changed the implementation. If no model was used despite likely benefit, record the reason.

## 10. First recorded use of the expanded workflow — 2026-12-18

During NOUS development, anonymous Kilo free-model inference was successfully exercised for bounded advisory reviews using these model IDs (availability is not guaranteed and must be rechecked):
- upstage/solar-mini-4-5-free — substantive review of Build388 composer behavior and credential-redaction code/tests.
- recursive/flint-v1.1:free — independent composer review and a Build381 R8/debug-shrinking review attempt; some output was truncated or unusable and was not treated as evidence.
- nvidia/nemotron-3.5-lightning-free — a second composer review attempt; output was truncated/reasoning-only and yielded no accepted finding.

The gateway responses for successful calls reported cost=0 and is_byok=false. Public NOUS source excerpts only were submitted; no secrets, private owner data, signing material or credentials were sent. The gateway/provider may log or use free prompts to improve services, so this workflow remains restricted to public/sanitized material. Solar's composer feedback included claims contradicted by the source (for example, the response-in-progress Stop state already exists); those were rejected after source inspection. Its redactor concerns were checked against the current regex/tests and a local Kotlin/JVM probe, which confirmed the tested Authorization, Cookie/Set-Cookie and quoted JSON credential cases were redacted. No production change was made solely because a model suggested one.

This is a factual record of use, not a certification of model quality or an assertion that any of these IDs remain free. Exact source SHAs must be recorded with each future review packet; re-fetch a historical commit before using this record as a code-review audit trail.
