# NOUS repository agent instructions

This file applies to every human and AI agent, coding agent, reviewer and automation operating in this repository. It is mandatory and must be read before any work.

1. Start from the default branch and read [the Active Agent Handoff](docs/ACTIVE_HANDOFF.md) first. It is the remotely published pointer to the current owner direction, active branch, exact commit and next action.
2. Read and follow [the official Android JARVIS Mission Directive](docs/NOUS_ANDROID_JARVIS_MISSION_DIRECTIVE.md). It is the governing product direction: Android-first, free-first, local/resource-aware, owner-controlled. It supersedes earlier broad JARVIS wording.
3. For development-time model/research assistance, follow [Free AI Development Assistance](docs/FREE_AI_DEVELOPMENT_ASSISTANCE.md). Actively use eligible free models and external research for substantial tasks where independent review materially improves coverage; use two model families for high-risk work when safely available. Record model/provider, privacy limits, source SHAs and verified/rejected findings. If not used, record why. Outputs remain advisory; no external model receives secrets, repository write credentials, merge authority or permission to alter runtime provider policy.
4. In the ChatGPT NOUS Project, apply [the persistent ChatGPT Project Instructions](docs/CHATGPT_PROJECT_INSTRUCTIONS.md) on every turn; the owner's short trigger is “Continue NOUS.” Follow [the NOUS Agent Continuity and Delivery Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), [the Cross-Chat Recovery Protocol](docs/CONTINUITY_RECOVERY_PROTOCOL.md), and [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md).
5. Verify the handoff branch and exact SHA against live GitHub before checking out or editing. Then read the branch-local [agent state ledger](docs/agent-state.json), canonical roadmap, project map and security policy.
6. Before GUI work, read [GUI Research and Product Direction](docs/GUI_RESEARCH_AND_DIRECTION.md). Preserve the minimal conversation-first, adaptive, progressive-disclosure direction.
7. Repository source and live GitHub evidence outrank stale prose. Do not discard a discrepancy: record it, resolve it, and update the state ledger.
8. Never duplicate an existing workstream. Resume the existing branch/PR where possible; preserve unique commits and unrelated work.
9. A feature is not delivered until merged into `main`, exact-main CI passes, artifact provenance is verified, and applicable device acceptance is recorded. A branch or green stale workflow is not enough.
10. Do not claim a build/APK is current unless source SHA, workflow run, artifact, package/versionCode and SHA-256 match. Keep Full/Lite identities separate.
11. Do not merge with failed/missing/stale checks or unresolved security findings. Do not bypass branch protections, weaken tests, force-move refs or delete work to manufacture a clean status.
12. Preserve Free Only defaults, owner-only authorization, least privilege, no model self-authorization, no paid services without explicit owner approval, and fail-closed storage/security.
13. Before stopping, update `docs/agent-state.json` and the living handoff with exact commits, tests, blockers and one executable next action. Verify the docs agree.
14. If an owner-only step is required, provide exact phone-friendly instructions and continue independent workstreams rather than stalling.
15. Never store credentials, tokens, private keys or sensitive personal information in repository docs, logs, commits or handoffs.
16. **Never wait idle on in-flight work.** Launch long-running CI/review/artifact operations, switch to independent research, code review, tests, repairs or documentation, then revisit the operation after meaningful progress. Follow Section 11 of the continuity protocol; do not let a status report or one blocked lane end the work session.

**No false progress:** use VERIFIED / IN PROGRESS / BLOCKED / UNVERIFIED / FAILED / MERGED / DEVICE ACCEPTED precisely. If you cannot prove it, mark it UNVERIFIED.
