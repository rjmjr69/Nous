# NOUS repository agent instructions

This file applies to every human and AI agent, coding agent, reviewer and automation operating in this repository. It is mandatory and must be read before any work.

1. Follow [the NOUS Agent Continuity and Delivery Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md) and [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md).
2. Start with the exact **Next action** in [the agent state ledger](docs/agent-state.json) and reconcile it against live GitHub before editing. Read the canonical roadmap, project map and security policy.
3. Before GUI work, read [GUI Research and Product Direction](docs/GUI_RESEARCH_AND_DIRECTION.md). Preserve the minimal conversation-first, adaptive, progressive-disclosure direction.
4. Repository source and live GitHub evidence outrank stale prose. Do not discard a discrepancy: record it, resolve it, and update the state ledger.
5. Never duplicate an existing workstream. Resume the existing branch/PR where possible; preserve unique commits and unrelated work.
6. A feature is not delivered until merged into `main`, exact-main CI passes, artifact provenance is verified, and applicable device acceptance is recorded. A branch or green stale workflow is not enough.
7. Do not claim a build/APK is current unless source SHA, workflow run, artifact, package/versionCode and SHA-256 match. Keep Full/Lite identities separate.
8. Do not merge with failed/missing/stale checks or unresolved security findings. Do not bypass branch protections, weaken tests, force-move refs or delete work to manufacture a clean status.
9. Preserve Free Only defaults, owner-only authorization, least privilege, no model self-authorization, no paid services without explicit owner approval, and fail-closed storage/security.
10. Before stopping, update `docs/agent-state.json` and the living handoff with exact commits, tests, blockers and one executable next action. Verify the docs agree.
11. If an owner-only step is required, provide exact phone-friendly instructions and continue independent workstreams rather than stalling.
12. Never store credentials, tokens, private keys or sensitive personal information in repository docs, logs, commits or handoffs.

13. The machine-readable ledger is CI-validated by ci/check_agent_state.py; run its regression tests before handoff. The NOUS Agent Continuity Gate must pass for governance/docs changes, and the same validator must pass in Android CI. Do not bypass or weaken this gate to make a PR green.
14. Use VERIFIED, IN PROGRESS, BLOCKED, UNVERIFIED, FAILED, MERGED and DEVICE ACCEPTED precisely. If you cannot prove it, mark it UNVERIFIED.
15. For Android system-agent integration, read the AppFunctions research and official Android skill references before implementation. AppFunctions are a discovery/transport surface, not an authorization system. Preserve the internal AgentToolRegistry, owner-session checks, exact-action approval, idempotency and guest/lock invalidation. Keep experimental/preview features optional and disabled by default.
16. At every handoff, include the exact branch/PR/head SHA, latest relevant workflow run IDs and conclusions, exact artifact IDs and checksums if present, verified blockers/diagnoses, owner-only gates and one executable next action. Do not ask the owner to repeat facts already recorded.

17. CodeRabbit is advisory, not a merge gate: keep `.coderabbit.yaml` configured with `reviews.request_changes_workflow: false`. Independently inspect and disposition every material finding; never dismiss a valid security/data-integrity issue merely to unblock a PR. Exact-head CI and repository owner-approved protections determine merge readiness.

18. Release publication is privileged: a workflow_run release must require a successful `push` from this same repository to `main`; never trust `head_branch == main` alone. Manual publication must be main-only and reuse the exact SHA's successful main CI artifacts, including APKs, source archive and SBOM/supply-chain evidence. Verify an existing tag's commit even if its GitHub Release does not yet exist. Never publish a fork/PR artifact or a reduced-validation build with owner signing secrets.
19. HTML active-content removal must match complete tag-name boundaries (not prefixes), use monotonic bounded scans, and include regression tests for tag-name prefix lookalikes and false closing tags.

20. Keep AppFunctions generation and in-process deny state atomic: a new request must install denial before publishing its generation, and only a successful current-generation durable enable may clear denial. Keep disk sync and SharedPreferences commits off the UI dispatcher; add a concurrency regression test for stale enable versus newer disable.
21. Ordinary credential writes must fail closed while an unresolved restore journal can replay. Only the authenticated restore transaction may write during its own active journal; separate credential-read failure state from journal health so a valid empty credential domain is not misclassified as unreadable.
22. CI source contracts must assert the actual component invocation within the intended Compose destination, not merely the function declaration elsewhere. Keep a regression test that removes the invocation while leaving the declaration.
