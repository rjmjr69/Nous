# Build319 mainline port of Build309 — Provenance integrity and summary lineage

**Version:** 1.10.306  
**Version code:** 319  
**Base:** Build308 owner action-outcome review

## Problem found

The in-memory AgentProvenanceLedger previously stored one descriptor per value hash. When the same value arrived from multiple sources, a later descriptor overwrote the earlier one. This could discard a more restrictive sensitivity label or origin depending on observation order. The authorization envelope also deduplicated descriptors by value hash, losing additional source records.

Model summaries retained parent IDs and conservative trust, but did not inherit parent sensitivity or visibility. Summary descriptors were also represented as generic external content rather than explicitly model-generated.

## Implemented

- Provenance ledger now preserves every distinct descriptor for the same value hash.
- Authorization envelopes retain all distinct source descriptors; canonical hashing is order-independent.
- Ledger bounds remain explicit: at most 128 value hashes and 256 descriptors per task. Descriptor overflow clears that task's provenance; unresolved values then resolve as UNKNOWN.
- AgentTaskExecutor captures verified output provenance across USER_DIRECT, APP_PRIVATE, CONNECTED_SERVICE, EXTERNAL_CONTENT, TOOL_OUTPUT, MODEL_GENERATED and UNKNOWN origins.
- Original source descriptors and host observation references are both recorded, preserving source and observation lineage.
- Host observation identifiers are deterministic hashes of step/field identity; raw field names are not copied into provenance references.
- Model summaries inherit the most restrictive parent sensitivity and visibility.
- Model-generated summaries remain MODEL_GENERATED; unknown ancestry remains UNKNOWN.
- Added bounded parent-first transitive lineage resolution (maximum depth 32); missing ancestors fail closed.

## Regression coverage

- Same value from public and secret sources retains both descriptors regardless of insertion order.
- Authorization envelope keeps multiple descriptors for the same value hash.
- Descriptor overflow fails closed to UNKNOWN.
- Summary sensitivity and hidden visibility inherit from the most restrictive parent.
- Transitive lineage resolves parent-first; unknown lineage is rejected.
- Connected-service observations retain their distinct origin.

## Research

- OWASP LLM01:2026 Prompt Injection: retrieved documents, tool output, emails, memory and intermediate summaries can carry indirect prompt injection; provenance labels help but do not replace deterministic tool-boundary controls.
- OWASP Prompt Injection Prevention Cheat Sheet: keep untrusted content structurally separate, validate arguments and permissions outside the model, treat outputs as untrusted, and enforce action-specific approval.
- NIST AI RMF Generative AI Profile: maintain lifecycle governance, traceability, measurement and human oversight.
- No prompt filter, provenance label or model judge is treated as a complete security boundary.

## Validation

- Exact-head Full/Lite tests, Android Lint and debug APK assembly pending.
- No new tool, permission, provider, paid behavior, background execution or external-write scope.
- No release signing or distribution.
