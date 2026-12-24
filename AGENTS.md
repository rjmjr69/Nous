# NOUS repository agent instructions

This file applies to every human and AI agent, coding agent, reviewer and automation operating in this repository. It is mandatory and must be read before any work.

1. Start from the default branch and read [the NOUS Master Directive](docs/NOUS_MASTER_DIRECTIVE.md) first; it is the canonical NOUS-only product and governance authority. Then read [the Active Agent Handoff](docs/ACTIVE_HANDOFF.md), the remotely published pointer to the current owner direction, active branch, exact commit and next action.
2. In the ChatGPT NOUS Project, apply [the persistent ChatGPT Project Instructions](docs/CHATGPT_PROJECT_INSTRUCTIONS.md) on every turn; the owner’s short trigger is “Continue NOUS.” Follow [the NOUS Agent Continuity and Delivery Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), [the Cross-Chat Recovery Protocol](docs/CONTINUITY_RECOVERY_PROTOCOL.md), [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md), and [the Shared External Agent Engineering Policy](docs/SHARED_EXTERNAL_AGENT_ENGINEERING.md).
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


## Behavioral reliability and anti-gaming — mandatory

Apply Section 20 of `docs/NOUS_MASTER_DIRECTIVE.md`. For every substantive task, define a bounded outcome and finite acceptance criteria. Measure progress by verified outcomes, not tool calls, elapsed time, commit count, number of agents or status changes. Investigate critical unknowns, then stop repeating research or checks when evidence is sufficient and unchanged. Count semantically equivalent retries as the same attempt even when wording, task name or tool changes. After failure, preserve evidence, change strategy when justified, and define a stop condition. Delegation requires an accountable owner, parent task, bounded scope, acceptance criteria and return evidence. Stop a task when all mandatory criteria are verified; queue optional improvements separately. The no-idle rule never authorizes manufactured work, duplication, gate bypass or unbounded scope. Apply controls to observable work; never diagnose people or request private chain-of-thought.

## Live state, not frozen snapshots

Persistent policy files must not embed dated branch/run snapshots as if they were current. Recover live state from `docs/ACTIVE_HANDOFF.md`, `docs/agent-state.json`, `docs/engineering-work-queue.json` and GitHub. Dated records remain historical evidence only. Every agent must read the canonical master directive and shared external-agent policy before execution.


## Subagent and specialist profile inheritance

Every specialist profile, reusable subagent, external coding agent, background worker, CI automation and agent orchestration process operating on this repository is subordinate to this file and `docs/NOUS_MASTER_DIRECTIVE.md`. Before acting, it must load and follow both documents, including Section 18 milestone reporting and Section 20 behavioral reliability / anti-gaming. A profile may narrow its own scope or permissions, but it may never weaken, override or bypass repository-wide requirements. If a specialist profile conflicts with the master directive, the master directive and root repository rules prevail. The primary coordinator remains accountable for task assignment, scope, acceptance criteria and integration; subagents never self-authorize privileged actions.
