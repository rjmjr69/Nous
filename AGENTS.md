# NOUS repository agent instructions

This file applies to every human and AI agent, coding agent, reviewer and automation operating in this repository. It is mandatory and must be read before any work.

1. Start from the default branch and read [the Active Agent Handoff](docs/ACTIVE_HANDOFF.md) first. It is the remotely published pointer to the current owner direction, active branch, exact commit and next action.
2. In the ChatGPT NOUS Project, apply [the persistent ChatGPT Project Instructions](docs/CHATGPT_PROJECT_INSTRUCTIONS.md) on every turn; the owner’s short trigger is “Continue NOUS.” Follow [the NOUS Agent Continuity and Delivery Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), [the Cross-Chat Recovery Protocol](docs/CONTINUITY_RECOVERY_PROTOCOL.md), and [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md).
3. Verify the handoff branch and exact SHA against live GitHub before checking out or editing. Then read the branch-local [agent state ledger](docs/agent-state.json), canonical roadmap, project map and security policy.
4. Before GUI work, read [GUI Research and Product Direction](docs/GUI_RESEARCH_AND_DIRECTION.md). Preserve the minimal conversation-first, adaptive, progressive-disclosure direction.
5. Repository source and live GitHub evidence outrank stale prose. Do not discard a discrepancy: record it, resolve it, and update the state ledger.
6. Never duplicate an existing workstream. Resume the existing branch/PR where possible; preserve unique commits and unrelated work.
7. A feature is not delivered until merged into `main`, exact-main CI passes, artifact provenance is verified, and applicable device acceptance is recorded. A branch or green stale workflow is not enough.
8. Do not claim a build/APK is current unless source SHA, workflow run, artifact, package/versionCode and SHA-256 match. Keep Full/Lite identities separate.
9. Do not merge with failed/missing/stale checks or unresolved security findings. Do not bypass branch protections, weaken tests, force-move refs or delete work to manufacture a clean status.
10. Preserve Free Only defaults, owner-only authorization, least privilege, no model self-authorization, no paid services without explicit owner approval, and fail-closed storage/security.
11. Before stopping, update `docs/agent-state.json` and the living handoff with exact commits, tests, blockers and one executable next action. Verify the docs agree.
12. If an owner-only step is required, provide exact phone-friendly instructions and continue independent workstreams rather than stalling.
13. Never store credentials, tokens, private keys or sensitive personal information in repository docs, logs, commits or handoffs.
14. **Never wait idle on in-flight work.** Launch long-running CI/review/artifact operations, switch to independent research, code review, tests, repairs or documentation, then revisit the operation after meaningful progress. Follow Section 11 of the continuity protocol; do not let a status report or one blocked lane end the work session.

**No false progress:** use VERIFIED / IN PROGRESS / BLOCKED / UNVERIFIED / FAILED / MERGED / DEVICE ACCEPTED precisely. If you cannot prove it, mark it UNVERIFIED.

## Production change control (owner direction 2026-12-18)

Follow [docs/PRODUCTION_CHANGE_CONTROL.md](docs/PRODUCTION_CHANGE_CONTROL.md). Preserve Build380 Full (1.10.326/code380) as the owner-confirmed working Q&A baseline; Build378 (1.10.324/code378) remains the integrated mainline baseline. Build387 is blocked by owner-reported question/setup regression despite green CI. Search and resume existing workstreams before creating branches; new branches must start at live main and receive a focused PR in the same session. One outcome per PR. Freeze exact heads during CI; new commits invalidate prior checks. Require current-main reconciliation, all blocking threads resolved/dispositioned and one independent human approval. Merge one PR at a time and verify post-merge main CI. Owner device acceptance is mandatory for user-visible behavior. Never duplicate existing systems, bypass gates, force-push, or leave orphan branches.

15. **Mandatory specialist execution:** follow [the Specialist-Agent Execution Standard](docs/SPECIALIST_AGENT_EXECUTION_STANDARD.md). Delegate bounded, independent research/design/coding/QA tasks to available specialists; review every deliverable and integrate only after exact evidence. A proposed team without started tasks is not progress.
