# NOUS repository agent instructions

This file applies to every human and AI agent, coding agent, reviewer and automation operating in this repository. It is mandatory and must be read before any work.

1. Start from the default branch. This repository is governed by [the NOUS Master Directive](docs/NOUS_MASTER_DIRECTIVE.md); read it before acting, then read [the Active Agent Handoff](docs/ACTIVE_HANDOFF.md). It is the remotely published pointer to the current owner direction, active branch, exact commit and next action.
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
14. **Follow the accepted interoperability mission.** Read `docs/decisions/0001-interoperable-agent-orchestrator.md` before changing provider routing, agent execution, AppFunctions, MCP, A2A, local AI, installed-app or connected-service integrations. NOUS owns capability discovery, selection, policy, authorization, coordination and verification. Extend existing registries and executors; do not let models or external agents authorize actions.
15. **Never wait idle on in-flight work.** Launch long-running CI/review/artifact operations, switch to independent research, code review, tests, repairs or documentation, then revisit the operation after meaningful progress. Follow Section 11 of the continuity protocol; do not let a status report or one blocked lane end the work session.

15. **Milestone visibility without work stoppage.** Report every meaningful milestone to the owner in concise bullets covering Milestone, Meaning, Achievement/evidence and Next. Report material failures promptly. Updates are informational, not approval gates; continue all authorized work without waiting for acknowledgment. Do not flood the owner with trivial operations.

**No false progress:** use VERIFIED / IN PROGRESS / BLOCKED / UNVERIFIED / FAILED / MERGED / DEVICE ACCEPTED precisely. If you cannot prove it, mark it UNVERIFIED.


## Interoperable-agent mission requirements

The owner-approved mission is [Decision 0001 — Interoperable Agent Orchestrator](docs/decisions/0001-interoperable-agent-orchestrator.md). For every interoperability change, read [Android Agent Bridge Research](docs/ANDROID_AGENT_BRIDGE_RESEARCH.md), inspect the existing AgentToolRegistry, ProviderCatalog, AppFunctions, MCP and LiteRT-LM implementations, and reuse them before adding a framework or dependency. AppFunctions is currently a supported inbound bridge (Gemini/authorized assistant → NOUS); do not assume this third-party app can invoke other apps' AppFunctions without a runtime-confirmed platform permission. FunctionGemma is a local tool selector, not a chat provider or executor. All local/remote agent proposals must pass through the existing owner authorization and execution authorities. Keep paid services, model downloads, external account connections and assistant-role requests explicitly opt-in.


## Live branch queue — 2026-12-23 20:38 UTC

The authoritative live queue is in `docs/ACTIVE_HANDOFF.md` and `docs/agent-state.json`. Current work must proceed in parallel rather than idling on CI:

- #280 Build395: `97ae6e25091dfe22677c4f2846c5a32d3276b0dd`; process-death passed (`51425935966`), Android `51425936010` running; review lifecycle, ConversationStore, FreeAI OAuth and model download.
- #283 Jarvis GUI/A2A: `04d790b7d29bb18d498df66af8f3342e10c07b0d`; Android `51427788124` and child process-death `51427788002` running; review A2A no-replay, GUI mode persistence, reduced motion and accessibility. Mirror #307 must stay identical and DO NOT MERGE.
- #306 parser: `3a02d32ff05f2e99a20a00072511931cf114e2c6`; docs/continuity passed, Android `51426440516` running; review parser performance and attachment truncation.
- #210 parent: `09c080aea67ea1e99583a69de0a1eb504e3c67a0`; process-death/docs/continuity/release passed, Android `51424394563` running.

Keep each workstream's exact-head tests, review and ledger separate. Selectively integrate only after gates pass. Do not wholesale merge divergent child histories, bypass approval, modify main prematurely, or replace the owner's working Build380 installation with CI artifacts. Never idle while a workflow runs; switch to another independent branch/task and return when evidence changes.


## Shared external coding-agent coordination

The owner has directed that GPT-6 and Gemini are external co-developers of the NOUS Android application. Both are expected to implement code, tests, fixes, GUI, integrations, security and documentation—not merely review each other's work. Read `docs/SHARED_EXTERNAL_AGENT_ENGINEERING.md` and claim tasks through `docs/engineering-work-queue.json` before editing. Check live branches, PRs and changed-file scopes to avoid collisions. Use one bounded task per branch/PR, and move to another independent task while CI or another agent is blocked.

## Research before reinventing

Before introducing a dependency, framework, provider, protocol, workflow or architecture, inspect current official documentation, upstream repositories/releases, existing NOUS code/tests/PRs, GitHub issues/discussions and relevant community forums. Verify license, maintenance, Android/API compatibility, security, data handling, cost and free-tier quotas. Record source links and the reason reuse is or is not suitable. Treat forum anecdotes as practical evidence, not vendor guarantees. Research must enable implementation, not delay it.
