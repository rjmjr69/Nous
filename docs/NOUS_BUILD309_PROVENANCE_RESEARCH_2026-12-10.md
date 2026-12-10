# NOUS provenance integrity research — December 10, 2026

## Finding

Review of the existing agent code identified a provenance downgrade path. AgentProvenanceLedger stored one descriptor per value hash; a later observation could overwrite a previous descriptor for the same content. AgentActionAuthorizationEnvelopeFactory also deduplicated by value hash, discarding additional origins and sensitivity labels.

AgentObservationLedger preserved parent IDs and conservative trust, but derived model summaries defaulted to UNKNOWN sensitivity/visibility instead of inheriting the most restrictive parent labels. Summary descriptors were also represented as generic external content rather than explicitly MODEL_GENERATED.

## Build309 implementation

- Preserve all distinct descriptors for a value hash; deterministic sorting makes the result independent of observation order.
- Keep every descriptor in authorization envelopes and canonical hashing.
- Bound per-task ledger to 128 value hashes and 256 descriptors; overflow clears task provenance so later resolution returns UNKNOWN.
- Capture verified tool output provenance across USER_DIRECT, APP_PRIVATE, CONNECTED_SERVICE, EXTERNAL_CONTENT, TOOL_OUTPUT, MODEL_GENERATED and UNKNOWN.
- Store original source descriptor and host-generated observation reference separately.
- Inherit sensitivity by strictest rank: UNKNOWN > SECRET > SENSITIVE > PERSONAL > PUBLIC.
- Inherit visibility: HIDDEN > UNKNOWN > VISIBLE.
- Keep model-generated summaries as MODEL_GENERATED; unknown parent lineage remains UNKNOWN.
- Add parent-first transitive lineage resolution with a maximum depth of 32; missing parents fail closed.

## Security interpretation

Provenance labels are useful metadata, not authorization. They do not create a model-enforced boundary and do not neutralize indirect prompt injection. NOUS must continue to validate tool arguments, owner session, guest state, capabilities, paid-use authorization and action-specific approval in host code at the tool boundary.

## Research sources

- OWASP LLM01:2026 Prompt Injection: https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- OWASP Prompt Injection Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html
- NIST AI RMF Generative AI Profile (NIST AI 600-1): https://www.nist.gov/publications/artificial-intelligence-risk-management-framework-generative-artificial-intelligence
- Android agent tool and validation guidance: https://developer.android.com/tools/agents

## Limitations

- Input screening and provenance labeling can reduce confusion but cannot guarantee prompt-injection prevention.
- Model-based guardrails are additional layers, not substitutes for deterministic authorization.
- This work does not enable new tools, permissions, external writes or background execution.
