# Build319 — Provenance integrity and owner acknowledgement

**Version:** 1.10.306  
**Version code:** 319  
**Base:** Build318 clean-mainline candidate

## Why this build exists

Build318 contains the owner action-outcome review and dispatch enforcement. Review of the underlying provenance pipeline found that identical values could lose one of their source descriptors, allowing a less restrictive source label to overwrite a more restrictive one. Bounded provenance and observation maps also needed task-lifetime overflow behavior so later observations could not silently restore trust after ancestry had been discarded.

## Implemented

- Preserve every distinct provenance descriptor for identical value hashes; deterministic ordering makes the authorization-envelope digest independent of insertion order.
- Latch provenance overflow at more than 128 value hashes or 256 descriptors per task. Clear the map, resolve all later values as UNKNOWN, and ignore later observations until explicit task cleanup.
- Carry original source descriptors and host-generated observation references separately through verified multi-step tool handoffs.
- Map connected-service, tool-output and model-summary observations to their correct provenance origins.
- Model summaries inherit the most restrictive parent sensitivity and visibility; unknown ancestry remains UNKNOWN.
- Resolve parent-first observation lineage with a maximum depth of 32.
- Latch observation-lineage overflow after 256 observations; reject capture, summary derivation, lookup and lineage resolution until task cleanup.
- Add metadata-only approval provenance counts and require an explicit acknowledgement for external, connected-service, tool-output, model-generated, personal and sensitive sources.
- Bind acknowledgement to the exact authorization-envelope SHA-256; the checkbox resets when the immutable action digest changes.
- Recheck the digest at the app-owned approval controller immediately before issuing the existing single-use grant.
- Keep UNKNOWN origin, UNKNOWN sensitivity and SECRET sensitivity as absolute blocks. Acknowledgement cannot override them. USER_DIRECT + PUBLIC remains frictionless.

## Regression coverage

- Same value from public and secret sources retains both descriptors regardless of observation order.
- Provenance value-hash and descriptor overflow remain UNKNOWN until task cleanup.
- Multi-step handoff preserves original source and observation provenance.
- Model summaries inherit most restrictive sensitivity and hidden visibility.
- Observation lineage overflow remains latched until cleanup.
- Exact-envelope acknowledgement succeeds only with the current digest.
- Wrong digest, missing acknowledgement, UNKNOWN and SECRET do not receive a grant.
- USER_DIRECT + PUBLIC requires no extra acknowledgement.

## Security boundary

No raw source content is persisted for this feature. No new tools, permissions, providers, paid behavior, background execution, retry, auto-resume or external-write scope. Acknowledgement is defense in depth, not a prompt-injection detector or guarantee. Deterministic registry authorization and exact single-use grants remain mandatory. Physical-device acceptance and release signing remain separate gates.

## Research

- OWASP LLM01:2026 Prompt Injection: https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- OWASP Prompt Injection Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html
- Android DataStore atomic update semantics: https://developer.android.com/reference/androidx/datastore/core/DataStore
- IETF Idempotency-Key Internet-Draft -09: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09
