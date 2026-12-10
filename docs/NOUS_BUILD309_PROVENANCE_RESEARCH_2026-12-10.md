# NOUS Build309 provenance research — December 10, 2026

## Executive finding

NOUS already had two complementary in-memory lineage systems:

- AgentObservationLedger records task-scoped observation IDs, source type, visibility, sensitivity, trust, content digest and parent observation IDs. Model summaries already inherited a conservative trust value.
- AgentProvenanceLedger associates verified tool-output value hashes with source/origin/sensitivity descriptors, then resolves provenance when a later step reuses a value.

Review found a trust/sensitivity downgrade path: AgentProvenanceLedger used one descriptor per value hash and replaced it on later observations. AgentActionAuthorizationEnvelopeFactory also deduplicated provenance by value hash. The same value observed from both a public and secret source could therefore lose one of its source labels depending on order.

The observation summary path retained parent IDs but set summary sensitivity and visibility to UNKNOWN instead of aggregating the parents. This was safe in a coarse sense but discarded useful labels and did not expose a transitive lineage resolver.

## Build309 changes

1. Preserve every distinct descriptor for a value hash. Deterministic sorting makes output independent of observation order.
2. Keep hard bounds: 128 distinct value hashes and 256 descriptors per task. If descriptor count overflows, clear that task's provenance; subsequent lookup returns UNKNOWN. Never silently retain a lower-sensitivity label.
3. Keep all descriptors in the authorization envelope and in its canonical hash.
4. Capture verified output provenance for all origin classes, not only EXTERNAL_CONTENT. Record both the original source descriptor and a host-generated observation descriptor.
5. Host observation identifiers are deterministic hashes of step/field identity; raw field names are not copied into provenance references.
6. Map connected-service messages to CONNECTED_SERVICE, tool outputs to TOOL_OUTPUT, model summaries to MODEL_GENERATED, and unknown sources to UNKNOWN.
7. Inherit the most restrictive parent sensitivity (UNKNOWN > SECRET > SENSITIVE > PERSONAL > PUBLIC) and visibility (HIDDEN > UNKNOWN > VISIBLE).
8. Model-generated summaries remain MODEL_GENERATED unless any parent is UNKNOWN, in which case UNKNOWN wins.
9. Add bounded parent-first transitive lineage resolution with maximum depth 32. Missing parents return no lineage.

## Security interpretation

Provenance labels are descriptive metadata, not authorization. The tool registry must continue to validate exact arguments, owner session, guest mode, capability grants and paid-use authorization at execution time. External content, tool output and model summaries remain untrusted; model summaries do not become instructions or gain authority by being summarized.

The UI must not display raw provenance payloads, credentials or source content merely because lineage exists. This build changes the metadata path only; it does not expand tools or permissions.

## Research sources

- OWASP LLM01:2026 Prompt Injection: https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- OWASP LLM Prompt Injection Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html
- NIST AI RMF Generative AI Profile (NIST AI 600-1): https://www.nist.gov/publications/artificial-intelligence-risk-management-framework-generative-artificial-intelligence
- Android developer agent tool guidance: https://developer.android.com/tools/agents

## Research caveats

- Provenance labels and structured prompts can reduce confusion but do not create a model-enforced trust boundary.
- Pattern filters and model-based guardrails can miss adaptive indirect prompt injection and must not replace app-side policy.
- This work does not claim prompt injection is solved or that provenance alone makes an action safe.
