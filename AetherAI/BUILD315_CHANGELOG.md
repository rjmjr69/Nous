# Build315 — Owner acknowledgement for external and derived provenance

**Version:** 1.10.302  
**Version code:** 315  
**Base:** main / Build305 (clean mainline feature branch)

## Problem

The owner approval card displayed source provenance, but an external-content or model-derived source could be present without a separate, explicit acknowledgement that the source is untrusted data rather than an instruction or authorization. The action approval itself remains explicit, but this distinction was not separately acknowledged.

## Implemented

- Adds metadata-only AgentApprovalProvenancePolicy summary counts for external content, connected services, tool outputs, model-generated sources and personal/sensitive sources.
- Requires an explicit owner acknowledgement when provenance includes external content, connected-service data, tool output, model-generated content, unknown origin, personal data or sensitive data.
- Adds a Compose checkbox bound to the exact authorization-envelope digest; changing the action resets acknowledgement.
- Keeps Approve disabled until the required acknowledgement is checked.
- Passes the acknowledgement bit through Tasks UI → MainActivity → runtime → approval inbox → AgentApprovalReviewPolicy.
- Enforces the acknowledgement again inside the app-owned approval controller before the grant manager issues a single-use grant; UI state alone is not trusted.
- Does not permit acknowledgement to override existing blocks for UNKNOWN origin, UNKNOWN sensitivity or SECRET sensitivity.
- Does not add acknowledgement friction for ordinary USER_DIRECT + PUBLIC provenance.
- No raw source content is added to diagnostics or persisted; no new tools, permissions, network calls, retries or external-write capabilities.

## Tests

- External content requires acknowledgement.
- Connected service, tool output and model-generated provenance require acknowledgement.
- Personal/sensitive provenance requires acknowledgement.
- SECRET data remains blocked even when acknowledged.
- USER_DIRECT + PUBLIC provenance does not require acknowledgement.
- Inbox test verifies a direct approval call without acknowledgement yields no grant; a fresh request with explicit acknowledgement can receive the existing exact-action single-use grant.

## Research

OWASP LLM01:2026 identifies retrieved content, tool output, memory, intermediate summaries and multimodal input as indirect prompt-injection surfaces. It also cautions that labeling content alone does not enforce a trust boundary; deterministic authorization must remain outside the model. Build315 adds a separate human acknowledgement to the existing deterministic approval path. It is a defense-in-depth control, not a prompt-injection detector or guarantee.

Sources:
- https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html

## Validation

Exact-head PR CI #2068 passed Full/Lite tests, Android Lint and Full/Lite debug APK assembly. Full APK 48 MB SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite APK 26 MB SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48638716682. CI only; no merge, signing, distribution or device acceptance.
