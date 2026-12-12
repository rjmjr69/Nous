# NOUS repository agent instructions

This file applies to every human and AI agent, coding agent, reviewer and automation operating in this repository. It is mandatory and must be read before any work.

1. Follow [the NOUS Agent Continuity and Delivery Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md) in full.
2. Start with the exact **Next action** in [the agent state ledger](docs/agent-state.json) and reconcile it against live GitHub before editing. Read the canonical roadmap and security policy as well.
3. Repository source and live GitHub evidence outrank stale prose. Do not discard a discrepancy: record it, resolve it, and update the state ledger.
4. Never duplicate an existing workstream. Resume the existing branch/PR where possible; preserve unique commits and unrelated work.
5. A feature is not delivered until merged into `main`, exact-main CI passes, and required device acceptance is recorded. A branch or green stale workflow is not enough.
6. Do not claim a build/APK is current unless source SHA, workflow run, artifact, package/versionCode and SHA-256 match. Keep Full/Lite identities separate.
7. Do not merge with failed/missing/stale checks or unresolved security findings. Do not bypass branch protections, weaken tests, force-move refs or delete work to manufacture a clean status.
8. Keep the UI minimal, conversation-first, adaptive and progressive-disclosure. Prototypes are not shipped GUI.
9. Preserve Free Only defaults, owner-only authorization, least privilege, no model self-authorization, no paid services without explicit owner approval, and fail-closed storage/security.
10. Before stopping, update `docs/agent-state.json` and the latest handoff with exact commits, tests, blockers and one executable next action. Verify the docs agree.
11. If an owner-only step is required, provide exact phone-friendly instructions and continue independent workstreams rather than stalling.
12. Never store credentials, tokens, private keys or sensitive personal information in repository docs, logs, commits or handoffs.

**No false progress:** use VERIFIED / IN PROGRESS / BLOCKED / UNVERIFIED / FAILED / MERGED / DEVICE ACCEPTED precisely. If you cannot prove it, mark it UNVERIFIED.
