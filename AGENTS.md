# NOUS repository agent instructions

This file applies to every human and AI agent, coding agent, reviewer and automation operating in this repository. It is mandatory and must be read before any work.

1. Start from the default branch and read [the Active Agent Handoff](docs/ACTIVE_HANDOFF.md) first. It is the remotely published pointer to the current owner direction, active branch, exact commit and next action.
2. In the ChatGPT NOUS Project, apply [the persistent ChatGPT Project Instructions](docs/CHATGPT_PROJECT_INSTRUCTIONS.md) on every turn; the owner’s short trigger is “Continue NOUS.” Follow [the NOUS Agent Continuity and Delivery Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), [the Cross-Chat Recovery Protocol](docs/CONTINUITY_RECOVERY_PROTOCOL.md), and [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md).
3. Verify the handoff branch and exact SHA against live GitHub before checking out or editing. Then read the branch-local [agent state ledger](docs/agent-state.json), canonical roadmap, project map and security policy.
4. Before GUI work, read [GUI Research and Product Direction](docs/GUI_RESEARCH_AND_DIRECTION.md). Preserve the minimal conversation-first, adaptive, progressive-disclosure direction.
5. Repository source and live GitHub evidence outrank stale prose. Do not discard a discrepancy: record it, resolve it, and update the state ledger.
6. Never duplicate an existing workstream. Resume the existing branch/PR where possible; preserve unique commits and unrelated work.
7. GPT-6 and Gemini are external co-developers of the NOUS Android project, not proposed runtime features inside NOUS. Both must implement, test, commit, and document substantive work; neither is review-only. Before claiming work, read and reconcile [the shared external-agent engineering policy](docs/SHARED_EXTERNAL_AGENT_ENGINEERING.md) and [the canonical engineering work queue](docs/engineering-work-queue.json). Verify live GitHub state, claim a bounded non-conflicting scope, and update the queue as work progresses. If blocked or waiting on CI, move to another eligible independent implementation task.
8. A feature is not delivered until merged into `main`, exact-main CI passes, artifact provenance is verified, and applicable device acceptance is recorded. A branch or green stale workflow is not enough.
9. Do not claim a build/APK is current unless source SHA, workflow run, artifact, package/versionCode and SHA-256 match. Keep Full/Lite identities separate.
10. Do not merge with failed/missing/stale checks or unresolved security findings. Do not bypass branch protections, weaken tests, force-move refs or delete work to manufacture a clean status.
11. Preserve Free Only defaults, owner-only authorization, least privilege, no model self-authorization, no paid services without explicit owner approval, and fail-closed storage/security.
12. Before stopping, update `docs/agent-state.json` and the living handoff with exact commits, tests, blockers and one executable next action. Verify the docs agree.
13. If an owner-only step is required, provide exact phone-friendly instructions and continue independent workstreams rather than stalling.
14. Never store credentials, tokens, private keys or sensitive personal information in repository docs, logs, commits or handoffs.
15. **Never wait idle on in-flight work.** Launch long-running CI/review/artifact operations, switch to independent research, code review, tests, repairs or documentation, then revisit the operation after meaningful progress. Follow Section 11 of the continuity protocol; do not let a status report or one blocked lane end the work session.

**No false progress:** use VERIFIED / IN PROGRESS / BLOCKED / UNVERIFIED / FAILED / MERGED / DEVICE ACCEPTED precisely. If you cannot prove it, mark it UNVERIFIED.

16. **Research before reinventing:** inspect current official documentation, upstream repositories/release notes, existing NOUS source/tests/PRs, relevant GitHub issues/discussions and community forums before adding a dependency or designing a new mechanism. Verify license, maintenance, compatibility, security, quotas and free-tier limits; record source links and why reuse is or is not suitable. Forums are evidence of operator experience, not authoritative specifications.
