# Free AI resource usage log

This is the durable record of external free-model use for NOUS development. Log only non-sensitive metadata and concise findings; never copy prompt payloads, secrets or private data here.

## 2026-12-18 — Free-resource policy review

- **Workstream:** documentation/governance; proposed mandatory free-model evaluation and use policy.
- **Pinned source SHA:** `9c9dc557ed423e9e86230dd7df9758996a3587b5` (PR #230 / `feature/gui-redesign-20261217`, source snapshot used to prepare the documentation branch).
- **Model/provider:** `upstage/solar-mini-4-5-free` / Upstage Solar Mini 4.5 through Kilo AI Gateway anonymous chat-completions endpoint.
- **Access:** HTTP 200; no API key, Kilo account, BYOK, paid credits or billing setup. Response usage reported `cost=0`, `is_byok=false`; prompt 500 tokens, completion 900 tokens. Gateway also exposed estimated upstream cost details of $0.00041; no user charge was reported. Do not conflate provider-side cost with user billing.
- **Data class:** public repository policy draft and public project-process requirements only. No private source, credentials, owner data, signing material, diagnostics or private conversation content sent.
- **Useful result:** model identified policy ambiguity requiring clear separation of free-to-user status from privacy/training/retention; clearer scope and skip criteria; distinction between anonymous and account-based free tiers; a definition of model/provider independence; and a fallback review procedure when a second free model is unavailable. These are advisory suggestions, not accepted facts.
- **Independent verification/disposition:** maintainer checked current Kilo primary docs. Authentication and Models & Providers pages describe anonymous free access and a 100-request/hour/IP limit; the model catalog/provider directory must be checked per model because free status does not imply privacy. The policy draft incorporates these distinctions. No application code changed.
- **Limitations:** the Solar response reached its 900-token output limit and was truncated; only visible findings were considered. A separate Recursive Flint request timed out and a Nemotron request returned an empty answer; neither counts as a usable review. No claim of a completed second-model review is made.
- **User cost:** $0 reported by gateway; `is_byok=false`. No payment method, credit purchase or paid fallback used.
- **Next verification:** run docs-hygiene and continuity checks on the final documentation PR head; recheck the live Kilo model/provider catalog before future requests.

## Logging template

For each substantive external-model use, add:
- Date and workstream.
- Exact source SHA and PR/branch.
- Model ID, serving provider and gateway/endpoint.
- Access path (anonymous/existing free account); never record tokens or keys.
- User charge, gateway cost, upstream estimate if exposed, `is_byok`, token/request counts if available.
- Data class transmitted and privacy/training/retention posture checked.
- Concise findings; distinguish usable response from timeout/empty/truncated output.
- Independent verification and accepted/rejected/unresolved disposition.
- Any reason a required model pass was skipped.

## 2026-12-18 — Live model catalog and anonymous eligibility audit

- **Workstream:** privacy and access verification for the free AI resource policy.
- **Pinned source SHA:** `9c9dc557ed423e9e86230dd7df9758996a3587b5` (same public PR #230 source snapshot; no app code was transmitted).
- **Catalog request:** public `GET https://ai-gateway.kilo.ai/api/v1/models` returned HTTP 200 and 474 model entries.
- **Previously exercised models:** `upstage/solar-mini-4-5-free`, `recursive/flint-v1.1:free` and `nvidia/nemotron-3.5-lightning:free` each currently reported zero prompt/completion pricing and `mayTrainOnYourPrompts=true`. This reinforces the public/sanitized-only rule; do not send private or confidential information to these routes.
- **Access-control negative test:** `scaledown/toolcall` appeared with zero prompt/completion pricing and `mayTrainOnYourPrompts=false`, but an anonymous chat-completions request returned HTTP 401 `PAID_MODEL_AUTH_REQUIRED`. No account, credential or BYOK was configured; no inference response or user charge resulted. This model is not counted as anonymously available.
- **Verified policy consequence:** a catalog price of zero is not enough to establish anonymous access; a no-training flag does not mean the model is accessible without sign-in. Every candidate must pass live catalog, provider/privacy and actual anonymous request checks.
- **User cost:** $0; no account, key, BYOK, credits or billing setup used.
- **Disposition:** incorporated into the policy and handoff. No application code changed.

- **Additional anonymous-access test:** `recursive/flint-v1.1` also returned HTTP 401 `PAID_MODEL_AUTH_REQUIRED` despite zero prompt/completion pricing and `mayTrainOnYourPrompts=false`. No account, key or BYOK was supplied. This second negative test confirms that no-training metadata alone does not make a model usable through anonymous access; it is not counted as a usable model request.
