# NOUS Build319 status — December 10, 2026

## Candidate

- Branch: `security/build319-owner-provenance-acknowledgement`
- Base: Build318 / PR #69 code-bearing head `c1209607d2300983ea8e61a3caefe0301086ca76`
- Version: 1.10.306 / versionCode 319
- Intended PR: draft, stacked on PR #69
- Main remains Build305 / 1.10.292 / code305.

## Implemented

- Selectively ported Build315 owner provenance acknowledgement onto the cumulative Build318 source.
- Metadata-only provenance counts for external content, connected services, tool output, model-generated content and personal/sensitive sources.
- Explicit acknowledgement required for external/connected/tool/model/unknown-origin and personal/sensitive provenance.
- Compose acknowledgement state is keyed to the exact authorization-envelope SHA-256 and resets when the immutable action changes.
- Approve stays disabled until required acknowledgement is checked.
- Acknowledgement flows from AgentTasksScreen to MainActivity, runtime and AgentApprovalInboxController.
- Controller rechecks the boolean at the grant boundary before issuing the existing exact-action single-use grant.
- UNKNOWN origin, UNKNOWN sensitivity and SECRET sensitivity remain absolute blocks. The owner-facing personal/sensitive count now includes SECRET sources too.
- USER_DIRECT + PUBLIC does not require extra acknowledgement.
- No raw source content is persisted or included in diagnostics.

## Source and tests

- Ported Build310 cancellation and DataStore-reopen tests: cancellation during handler, cancellation during independent verification, and a recreated DataStore/registry after handler return but before verification. Each case must leave DISPATCH_STARTED/OUTCOME_UNKNOWN unresolved and reject a fresh replay.
- Both provenance bounds are latched: more than 128 distinct value hashes OR more than 256 descriptors clears and marks the task UNKNOWN until explicit cleanup.
- Observation lineage is now also latched after 256 observations. The 257th clears the map and marks the task overflowed; later capture, lookup, summary derivation, parent lookup and lineage resolution fail closed until cleanup.

- Also selectively ported Build309's multi-source provenance integrity and summary lineage: identical values retain every source descriptor; envelope hashing includes all descriptors; model summaries inherit the most restrictive parent sensitivity and visibility; transitive lineage is parent-first and bounded to depth 32.
- Hardened descriptor overflow beyond the original Build309 implementation: overflow now latches the task as UNKNOWN until explicit task cleanup. A later low-sensitivity source cannot repopulate a ledger after prior descriptors were discarded.
- Added regression coverage for overflow followed by later observations, public/secret identical content, end-to-end tool handoff provenance, restrictive summary inheritance and missing lineage.

- Ported AgentApprovalInboxController, AgentApprovalReviewCard, AgentApprovalReviewPolicy, AgentApprovalInboxControllerTest and AgentApprovalReviewPolicyTest from Build315 PR #65.
- Integrated the two-argument acknowledgement callback through AgentTasksScreen, MainActivity and NousAgentToolRuntime without overwriting Build316–318 changes.
- Build metadata incremented to 1.10.306 / code319.
- CI workflow now includes the Build319 push branch and the Build318 target branch for stacked PR validation.

## Research

OWASP LLM01:2026 identifies indirect prompt injection through retrieved content, tool output, persistent memory, intermediate summaries and multimodal input. It recommends architectural controls: deterministic authorization outside the model, least privilege, exact-action human approval and treating downstream model output as untrusted. Acknowledgement is a human-review layer, not a detector or guarantee.

- https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html

## Validation status

- Build315 source predecessor passed exact-head PR CI #2068.
- Build318 cumulative base passed exact-head PR CI #2116.
- Build319 exact-head Full/Lite tests, Android Lint, Full/Lite APK assembly, metadata, source archive and diagnostics are pending.
- Physical-device tests for checkbox behavior, envelope changes, owner lock/guest transitions and grant denial are pending.
- No Build319 APK, green result, merge or release is claimed yet.

## Next steps

1. Review the Build319 diff for callback and policy integration correctness.
2. Run exact-head CI; fix any failures and rerun after every source correction.
3. Add focused Compose/Robolectric coverage for acknowledgement reset when the authorization envelope changes, if supported by the current test harness.
4. Verify unknown/secret provenance cannot be acknowledged through any direct controller call.
5. Verify owner lock and guest activation clear pending approval requests and revoke grants.
6. Reconcile Build319 into the cumulative Build318 candidate only after both feature and combined validation.
7. Keep PRs draft; no merge, signing, distribution or device acceptance without the relevant owner gate.
