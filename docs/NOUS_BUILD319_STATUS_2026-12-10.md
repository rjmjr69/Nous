# NOUS Build319 status — December 10, 2026

## Candidate

- Branch: `security/build319-owner-provenance-ack-on-build318`
- Base: Build318 code-bearing head `c1209607d2300983ea8e61a3caefe0301086ca76` from draft PR #69.
- Base PR #69: https://github.com/rjmjr69/Nous/pull/69 — exact-head PR CI #2116 passed; PR remains draft/unmerged.
- Version: 1.10.306 / versionCode 319.
- PR: to be opened after exact-head source validation and final diff review.

## Implemented in source

- Preserve all distinct provenance descriptors for identical value hashes, with deterministic sorting included in the authorization-envelope digest.
- AgentProvenanceLedger stores descriptor sets per value hash.
- Task-lifetime overflow latch on more than 128 value hashes or 256 descriptors; clears map, ignores later observations and resolves subsequent values UNKNOWN until explicit cleanup.
- Verified tool handoffs preserve original source provenance and host-generated observation references separately.
- Connected-service, tool-output, model-generated and unknown observations map to correct origins.
- Model summaries inherit most restrictive parent sensitivity and visibility; model-generated origin remains explicit and unknown ancestry remains UNKNOWN.
- Parent-first lineage resolution bounded to depth 32.
- AgentObservationLedger task-lifetime overflow latch at 256 observations; on observation 257 clears the map and blocks capture, summary derivation, lookup and lineage resolution until cleanup.
- Metadata-only provenance summary counts for external, connected service, tool output, model-generated and personal/sensitive sources.
- Explicit acknowledgement for external, connected-service, tool-output, model-generated, personal and sensitive provenance.
- Compose acknowledgement state is keyed by authorization-envelope SHA-256; callback carries the exact digest, not a bare Boolean.
- AgentApprovalInboxController independently compares the acknowledged digest with the current pending request before issuing the existing single-use grant.
- UNKNOWN origin, UNKNOWN sensitivity and SECRET remain absolute blocks. USER_DIRECT + PUBLIC remains frictionless.

## Tests added

- Same value with PUBLIC and SECRET provenance retains both descriptors regardless of insertion order.
- Value-hash overflow and descriptor overflow latch the task UNKNOWN until cleanup.
- Verified multi-step handoff retains source and observation descriptors for identical content.
- Model summary inherits SECRET sensitivity and HIDDEN visibility; connected service/tool/model origins remain distinct.
- Observation overflow at 256/257 blocks later capture, summary derivation and lookup until cleanup.
- Missing/wrong acknowledgement digest does not issue a grant; exact digest does.
- Personal/sensitive sources require acknowledgement; UNKNOWN/SECRET remain blocked; direct public user input remains frictionless.

## Validation

- Exact-head push and PR CI have not yet completed for Build319.
- Full/Lite unit tests, Android Lint and Full/Lite debug APK assembly are pending.
- Build318 PR #69 exact-head PR CI #2116 passed Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifacts.
- Main remains Build305 / 1.10.292 / code305. PR #69 and Build319 remain draft candidates; no merge, signing, distribution or device acceptance.

## Research

- OWASP LLM01:2026 Prompt Injection: https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- OWASP Prompt Injection Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html
- Android DataStore atomic update semantics: https://developer.android.com/reference/androidx/datastore/core/DataStore
- IETF Idempotency-Key Internet-Draft -09: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09
