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
14. **Follow the accepted interoperability mission.** Read `docs/decisions/0001-interoperable-agent-orchestrator.md` before changing provider routing, agent execution, AppFunctions, MCP, A2A, local AI, installed-app or connected-service integrations. NOUS owns capability discovery, selection, policy, authorization, coordination and verification. Extend existing registries and executors; do not let models or external agents authorize actions.
15. **Never wait idle on in-flight work.** Launch long-running CI/review/artifact operations, switch to independent research, code review, tests, repairs or documentation, then revisit the operation after meaningful progress. Follow Section 11 of the continuity protocol; do not let a status report or one blocked lane end the work session.

**No false progress:** use VERIFIED / IN PROGRESS / BLOCKED / UNVERIFIED / FAILED / MERGED / DEVICE ACCEPTED precisely. If you cannot prove it, mark it UNVERIFIED.


## Interoperable-agent mission requirements

The owner-approved mission is [Decision 0001 — Interoperable Agent Orchestrator](docs/decisions/0001-interoperable-agent-orchestrator.md). For every interoperability change, read [Android Agent Bridge Research](docs/ANDROID_AGENT_BRIDGE_RESEARCH.md), inspect the existing AgentToolRegistry, ProviderCatalog, AppFunctions, MCP and LiteRT-LM implementations, and reuse them before adding a framework or dependency. AppFunctions is currently a supported inbound bridge (Gemini/authorized assistant → NOUS); do not assume this third-party app can invoke other apps' AppFunctions without a runtime-confirmed platform permission. FunctionGemma is a local tool selector, not a chat provider or executor. All local/remote agent proposals must pass through the existing owner authorization and execution authorities. Keep paid services, model downloads, external account connections and assistant-role requests explicitly opt-in.


## Live branch queue

The live queue is maintained in [docs/ACTIVE_HANDOFF.md](docs/ACTIVE_HANDOFF.md) and the structured [docs/agent-state.json](docs/agent-state.json). Do not duplicate a dated list of branch heads, PR states or workflow runs in this file: those facts become stale quickly. Before acting, refresh each referenced PR, branch, exact head SHA, base SHA, reviews, and exact-head workflow runs directly from GitHub. Historical queue records remain in Git history and the dated sections of the handoff.

## Mandatory proof-of-work and recordkeeping — owner requirement

**EVERY agent, reviewer, automation and delegated worker MUST LEAVE PROOF OF WORK AND UPDATE ALL AFFECTED RECORDS. This is a non-negotiable delivery requirement, not an optional reporting preference.**

- Before starting, identify the owned task, branch/PR, exact starting SHA, allowed files, acceptance criteria and records that the work may affect. Do not silently take over another agent's files or workstream.
- For every claimed action, leave durable, independently verifiable evidence in the appropriate GitHub location: commit(s) and exact SHA(s), changed file paths, tests/commands and actual outcomes, exact workflow/run and job IDs tied to the tested SHA, review findings and their disposition, and artifact IDs plus hashes/provenance when artifacts are produced. Link logs, reports or artifacts where available. For research/review-only work, leave the report/comment with sources, inspected SHA, file/line references, findings, and explicit limitations.
- Update **all affected authoritative records in the same workstream**: docs/agent-state.json, the top of docs/ACTIVE_HANDOFF.md, docs/ROADMAP.md when priorities/status/next actions change, and the relevant issue/PR/workstream/security/test/release records. Update README.md or other project documentation only when the change affects their claims. Keep exact SHAs, timestamps (UTC), run/job IDs, statuses, owners, blockers and next actions consistent across records. Preserve superseded snapshots as clearly labeled history; never leave stale data presented as current.
- A delegated agent must report its branch name, exact head SHA, PR/issue link, files changed, commit IDs, tests and results, workflow/run/job IDs, artifacts/hashes, unresolved findings, and the records updated. If it made no changes, it must explicitly say NO CODE/DOC CHANGES, identify what it inspected, and provide the evidence supporting that result. A launch, assignment, acknowledgement or claim of being active is not proof of work.
- Do not claim a test passed unless its run completed successfully on the exact reported SHA. Do not claim a review is complete without a durable review/report and disposition. Do not claim an artifact is current without source-to-run-to-artifact provenance. Distinguish VERIFIED, IN PROGRESS, BLOCKED, UNVERIFIED and FAILED.
- Before declaring a task complete or stopping, verify the commits and record updates are visible remotely, cross-check the affected records for consistency, and state any record that could not be updated plus why. **No proof, no completion claim. No record update, no completed handoff.**

## Dropbox agent evidence and cross-system records — owner requirement

Dropbox is a required evidence and project-record system for NOUS agent work. Agents MUST inspect and reconcile the relevant Dropbox NOUS Project Control Center, master handoff, continuation handoff, roadmap, build history and workstream/review notes before acting when they contain the assigned work or latest agent evidence. Do not assume GitHub contains every agent note. Every agent/reviewer/delegated worker MUST leave a durable Dropbox note in the appropriate record as well as update all affected GitHub records. Include agent identity, task, UTC timestamp, owned branch/starting SHA, inspected/changed files, commits/final SHA, tests and outcomes, exact workflow/run/job IDs, artifact IDs/hashes/provenance, source links/file-line references, findings, limitations, blockers and next action. Explicitly state NO CODE/DOC CHANGES when applicable. Cross-link Dropbox and GitHub records and reconcile discrepancies. GitHub is authoritative for repository code, commits, PR state and CI; Dropbox is the durable agent-notes, research and project-record evidence store. Neither replaces the other. No proof or missing required record update means no completion claim.
