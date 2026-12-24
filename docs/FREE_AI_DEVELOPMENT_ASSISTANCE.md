# Free AI assistance for NOUS development

**Purpose:** Use eligible free online AI models as optional research and review assistants for NOUS engineering without introducing paid usage, compromising repository security, or making NOUS depend on another provider.

**Scope:** Development-time assistance only. This does not authorize adding a provider to the Android runtime, transmitting private owner data, or changing app provider routing.

## 1. Operating model: one controlled author, several independent reviewers

Use external models as bounded specialists: Android/Kotlin and Compose review; architecture and failure-mode analysis; security and privacy review; test design; official API/dependency research; and documentation consistency.

A primary maintainer remains responsible for repository changes. Model outputs are untrusted advisory material. No external model receives repository write credentials, signing keys, provider secrets, backup keys, merge authority, or permission to approve its own tool actions.

## 2. Candidate free resources (recheck availability, quota and terms before use)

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


## 7. Freebuff Cloud — browser-based external coding agent (researched 2026-12-20)

Official product: https://freebuff.com/app  
Official coding agent: https://freebuff.com/code  
GitHub connection guide: https://freebuff.com/docs/github  
Cloud/GitHub guide: https://docs.freebuff.page/git-and-deploy/  
Privacy policy: https://freebuff.com/privacy-policy  
Public source repository: https://github.com/CodebuffAI/freebuff

### Capability and cost
- Freebuff's official December 2026 launch material advertises an ad-funded free coding agent with no subscription, credit card, API key or monthly usage cap.
- Officially advertised free coding models include DeepSeek V4.1 Flash (1M context), Solar Pro 4, Solar Mini 4.5, and experimental models. Its product materials describe nine specialist subagents, browser automation, parallel agent workspaces, cloud VMs, and a browser cloud IDE.
- Freebuff Cloud can work on an existing GitHub repository without installing software locally. Its GitHub docs describe agent-driven commits and pull-request creation.

### Access boundary — not yet connected
- A live, unauthenticated inspection of https://freebuff.com/app confirmed that a cloud coding session requires account authentication. The page exposes Sign in and Connect GitHub controls; the model/reasoning control is visible but does not expose a usable model list before sign-in.
- The official GitHub guide says the Freebuff GitHub app needs repository read/write access to push and pull. The repository owner must authenticate and explicitly authorize that app. This agent has no Freebuff account session or direct Freebuff connector, so it cannot sign in or grant repository permissions itself.
- No Freebuff coding task has been submitted and no Freebuff agent execution or output is claimed. The browser workspace can be used without installing anything, but requires owner sign-in and GitHub authorization before repository work can begin.
- If connected, use only a narrowly scoped repository permission where the GitHub authorization UI allows it. Require task-specific branches/PRs; never grant main-branch merge authority or signing secrets. Treat all agent output as untrusted and run NOUS CI independently.

### Privacy and data handling
- Freebuff's official launch material says messages, agent traces and app usage may be analyzed for personalized advertising; some models/features may collect data for AI training and Freebuff may share or sell that training data.
- The Privacy Policy page last updated 2026-11-25 states an effective date of 2026-12-26 (future relative to this 2026-12-20 checkpoint). It describes prompt/project data processing, personalized advertising profiles, some model/feature training uses, and limited Codebase Evaluation for GitHub repositories connected to Freebuff Cloud. The policy says Codebase Evaluation partners are restricted from broader sharing or model training, but this is not a blanket no-training guarantee for every model/feature.
- NOUS is a public repository, but still exclude credentials, signing keys, tokens, owner personal data, private diagnostics, private conversations and secrets. Do not connect any secret-bearing workflow or upload signing material.
- Freebuff is a candidate external development service only. It is not an Android runtime provider and must not be added to the NOUS app.

### Recommendation
Freebuff Cloud is the best newly identified no-install candidate for parallel coding/review once the owner authorizes its GitHub app. Until that authorization is completed, use the already-connected GitHub/CodeRabbit tools and Firecrawl research directly; do not claim Freebuff has performed work.

## 8. Firecrawl research capacity — 2026-12-20
- Authenticated current usage check: 42 credits remaining out of 1,000 plan credits.
- Reported billing period: 2026-12-04 through 2027-01-04.
- Use targeted instant searches and focused scrapes for official Android/Gradle/LiteRT documentation, dependency security research, and independent verification. Recheck the balance before larger crawls or agent jobs.
