# Build319 — owner acknowledgement for external and derived provenance

**Version:** 1.10.306  
**Version code:** 319  
**Base:** Build318 clean-mainline candidate / PR #69, code-bearing head c1209607d2300983ea8e61a3caefe0301086ca76

## Purpose

Carry the validated Build315 provenance-acknowledgement safeguard into the cumulative Build318 clean-mainline agent execution stack. Provenance labels explain where data came from; they do not make that data trusted or authorize a consequential action.

## Implemented

- Also ports the validated Build309 provenance-integrity/summary-lineage correction: preserve every distinct origin/sensitivity descriptor for identical value hashes, deterministic envelope hashing, source and host-observation lineage, and parent-first summary lineage with inherited restrictive sensitivity/visibility.
- Adds bounded provenance limits (128 value hashes / 256 descriptors per task). A descriptor overflow latches the task into UNKNOWN until explicit task cleanup; later low-sensitivity observations cannot repopulate the discarded trust history. This strengthens the original Build309 overflow behavior, whose clear-only implementation did not latch the overflow state.

- Metadata-only provenance summary counts for external content, connected services, tool outputs, model-generated sources and personal/sensitive sources.
- Explicit owner acknowledgement required for external content, connected-service data, tool output, model-generated content, unknown origin, personal data or sensitive data.
- Compose checkbox is keyed to the exact immutable authorization-envelope SHA-256 and resets when the action envelope changes.
- Approval remains disabled until acknowledgement is checked when required.
- Acknowledgement is forwarded through AgentTasksScreen → MainActivity → runtime → approval inbox.
- AgentApprovalInboxController independently rechecks acknowledgement immediately before issuing the existing single-use grant; UI state alone is never trusted.
- UNKNOWN origin, UNKNOWN sensitivity and SECRET sensitivity remain blocked; acknowledgement cannot override these blocks.
- USER_DIRECT + PUBLIC remains free of additional acknowledgement friction.
- No raw source content is persisted or added to diagnostics.

## Research

OWASP LLM01:2026 explicitly identifies retrieved content, tool output, memory, intermediate summaries and multimodal input as indirect prompt-injection surfaces. Its mitigations emphasize deterministic policy enforcement at the tool boundary, least privilege, exact-action human approval and treating model output as untrusted. Acknowledgement is defense in depth, not an injection detector or guarantee.

Sources:
- https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html

- Port Build310 crash-boundary tests: cancellation during handler execution, cancellation during independent verification, and DataStore/registry recreation after handler return but before verification; unresolved dispatch remains owner-review-only and replay is rejected.
- Latch both provenance bounds (more than 128 value hashes OR more than 256 descriptors) UNKNOWN until task cleanup.
- Latch observation lineage after the 257th record; clear observations and reject further capture, lookup, summary derivation and lineage resolution until task cleanup.

## Regression coverage

- External, connected-service, tool-output and model-generated provenance require acknowledgement.
- Personal/sensitive provenance requires acknowledgement.
- SECRET remains blocked after acknowledgement.
- UNKNOWN origin/sensitivity remain blocked.
- USER_DIRECT + PUBLIC does not require acknowledgement.
- Inbox test verifies no grant without acknowledgement and a fresh exact-action single-use grant only after explicit acknowledgement.

## Validation

- Source was selectively ported from Build315 PR #65, whose code-bearing head passed exact-head PR CI #2068.
- Build319 is a new cumulative stack based on Build318; it requires its own exact-head Full/Lite tests, Android Lint and Full/Lite APK assembly.
- No Build319 green CI or APK is claimed until its own exact-head workflow passes.
- Physical-device approval-card, owner/guest and envelope-change acceptance remains outstanding.

No new tool, permission, provider, paid-use authorization, background execution, automatic retry, auto-resume or external-write capability is added. Draft only; no merge, signing or distribution.