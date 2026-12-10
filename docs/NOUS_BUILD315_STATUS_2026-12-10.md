# NOUS Build315 status — December 10, 2026

## Candidate

- Branch: security/build315-owner-provenance-acknowledgement
- Base: main at Build305 commit 3a0ebf814a9b633072a39132e47e5adbdfaa4eda
- Target: main; clean feature branch, no stale Build311 ancestry imported.
- Version: 1.10.302 / versionCode 315.
- Feature: explicit owner acknowledgement of external and derived provenance before a consequential action receives its existing single-use approval grant.

## Implemented

- Metadata-only provenance summary counts for EXTERNAL_CONTENT, CONNECTED_SERVICE, TOOL_OUTPUT, MODEL_GENERATED and PERSONAL/SENSITIVE inputs.
- Requires a separate owner acknowledgement for external/connected/tool/model/unknown provenance and personal/sensitive data.
- Compose acknowledgement checkbox is bound to the exact authorization-envelope SHA-256; a changed action resets acknowledgement.
- Approval button remains disabled until acknowledgement is supplied when required.
- Acknowledgement bit flows from AgentApprovalReviewCard through AgentTasksScreen, MainActivity, NousAgentToolRuntime and AgentApprovalInboxController.
- Approval controller re-evaluates the policy immediately before grant issuance. Calling the controller directly without acknowledgement fails closed.
- Existing UNKNOWN origin, UNKNOWN sensitivity and SECRET sensitivity blocks remain absolute; acknowledgement cannot override them.
- USER_DIRECT + PUBLIC provenance does not require an extra step.
- No raw source content persisted, no new tools, permissions, providers, background execution, automatic retries or external-write scope.

## Regression tests

- External content acknowledgement required / accepted when explicit.
- Connected service, tool output and model-generated source categories require acknowledgement.
- Personal/sensitive provenance requires acknowledgement.
- SECRET remains blocked after acknowledgement.
- USER_DIRECT + PUBLIC does not require acknowledgement.
- Controller test proves no grant without acknowledgement and exact single-use grant with acknowledgement.

## Research

OWASP LLM01:2026 identifies retrieved content, tool output, persistent memory, intermediate summaries and multimodal content as indirect prompt-injection surfaces. It also warns that labels alone do not enforce a trust boundary; action authorization must remain deterministic and outside the model. Build315 adds a human acknowledgement to the existing owner-controlled approval path; it is defense in depth, not a prompt-injection detector or guarantee.

Sources:
- https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html

## Validation

Exact-head PR CI #2068 passed on head fa4c6d210da2b1c13205d2f30b3c1315f93e4ff9: Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifact uploads passed. Full APK 48 MB SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite APK 26 MB SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48638716682. CI only; physical-device acceptance remains owner-gated. No merge or release signing.

## Integration note

Build315 is a clean mainline-based feature candidate. It does not contain Build306–314 source branches. Existing Build306–314 PRs remain separate and their dependency/divergence must be reconciled deliberately. Build314 is currently 122 commits ahead / 35 behind main, so do not merge it wholesale.
