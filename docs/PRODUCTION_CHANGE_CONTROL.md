# NOUS Production Change Control

**Effective:** 2026-12-18 UTC. **Authority:** explicit owner direction, root `AGENTS.md`, this policy and live GitHub evidence.

## 1. Baselines that must not be lost

- **Build380 Full / 1.10.326 / versionCode 380** is the owner-confirmed working ordinary-Q&A baseline. The owner reported that questions were answered successfully. Its reported defect is the additional-files/offline-model download page's jumbled bottom action buttons. Fix that existing screen narrowly; do not redesign setup or replace the working chat/router path.
- **Build378 / 1.10.324 / code378** remains the last verified integrated mainline app baseline as of main SHA `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- **Build387 is not accepted for promotion.** The owner reported question/setup regressions. Green CI does not override a physical-device failure.
- Existing provider abstractions, routing, capability catalogs, trusted executor, authorization, persistence, recovery, and GUI systems are presumed reusable. Before adding a replacement, identify the existing implementation and prove a code-level gap with tests.

## 2. Branch and workstream rules

1. Search live branches, open PRs, issues, source and tests before creating work. Resume the existing branch/PR that owns the outcome; never recreate an existing fix or investigation.
2. Create a new branch only when no suitable workstream exists or safe reconciliation is impossible. Start it from the live main SHA, use a purpose-based name (never a build number), and open a focused PR in the same work session.
3. If a stale branch must be replaced, inspect and preserve its unique commits, document the destination branch/commit, and mark the old branch superseded only after the port is validated. Never force-move refs or discard unique work.
4. One PR = one coherent outcome. Do not bundle unrelated GUI, routing, security, permission, storage and build changes. Avoid parallel edits to high-conflict files.
5. Every active branch must have an owner, purpose, PR, exact head/base SHAs, acceptance criteria and one next action. No orphan or idle branches. If blocked, record why, who/what unblocks it, and continue independent work.
6. Review all open PRs every session. Resolve overlap/supersession before merging; branch names, PR order and build labels do not establish chronology.

## 3. Required production sequence

Recover live state → scope one outcome → inspect/reuse current code → implement the smallest change → add regression tests → commit source plus relevant docs → freeze exact head → run applicable exact-head CI → inspect reviews/threads → reconcile against current main → obtain independent approval → merge one coherent PR → verify merge SHA and post-merge main CI → verify artifacts → obtain owner device acceptance for user-visible behavior.

A new commit invalidates prior exact-head checks, reviews and artifacts. Cancelled, skipped, queued, stale or missing checks are not passes. Never merge red or stale evidence. If post-merge main CI fails, stop further feature merges and fix forward or revert before proceeding.

## 4. Review and acceptance

- Require all blocking review threads resolved or explicitly dispositioned with rationale.
- Require at least one independent human approval from someone other than the PR author. Bot comments, automated reviews, resolved threads and author self-review are not approval.
- For app/build-input changes, require Full/Lite tests, lint, R8/minification, APK assembly, size budgets, source/secret checks, SBOM/supply-chain checks and relevant process-death/security tests.
- For docs/directive-only changes, require docs hygiene, continuity validation and link/consistency review; an APK rebuild is not applicable.
- For workflow changes, validate YAML, triggers, permissions, immutable action pins, least privilege and actual job behavior.
- For UI changes, test the active path, responsive widths, overflow, keyboard/window resizing, accessibility and state restoration.
- Owner device acceptance is separate from CI. Record device/OS, exact installed APK SHA, steps and observed result. An owner-reported regression blocks promotion even if all automated checks pass.

## 5. GitHub main protection

Configure a ruleset for `main`: PR required; direct pushes prohibited; at least one independent approving review; stale approvals dismissed after new commits; conversations resolved; required checks for Android CI, process-death/no-replay and continuity (plus docs hygiene for docs/governance changes); force pushes/deletion restricted; no routine admin bypass. Use stable workflow/job check contexts, never run IDs.

**Capability limitation:** the connected GitHub integration available to this agent exposes no branch-protection/ruleset read or mutation action. Settings are **UNVERIFIED / OWNER ACTION REQUIRED** until confirmed in GitHub Settings. Do not claim a workflow or this document configures those settings.

## 6. Canonical records

- `AGENTS.md`: concise mandatory entry point.
- `docs/CHATGPT_PROJECT_INSTRUCTIONS.md`: persistent ChatGPT startup rules.
- This document: production change control.
- `docs/AGENT_CONTINUITY_PROTOCOL.md`: recovery and handoff.
- `docs/INTEGRATION_ACCEPTANCE_POLICY.md`: evidence/acceptance.
- `docs/ACTIVE_HANDOFF.md`: one living human-readable checkpoint.
- `docs/agent-state.json`: machine-readable checkpoint.
- `docs/ROADMAP.md`: product direction, not a duplicate live status dashboard.
- `.github/pull_request_template.md`: scope, continuity, checks, review, acceptance and rollback.

Document every material code, directive, dependency, build, workflow and security change in its canonical owner document. Do not mechanically copy every status into six files or create competing handoffs/dated status files. Keep the living handoff and ledger synchronized when state changes; historical records remain historical.

## 7. Evidence language

Distinguish **IMPLEMENTED ON BRANCH**, **BRANCH CI VERIFIED**, **REVIEWED**, **MERGED**, **MAINLINE VERIFIED**, **ARTIFACT VERIFIED**, **DEVICE ACCEPTED**, **BLOCKED**, **UNVERIFIED**, **FAILED**, and **SUPERSEDED**. Report exact SHAs, run/job IDs, review state, merge SHA, artifact ID/hash and device result. Never call branch-only work integrated or a green CI result device acceptance.


## 8. Mandatory specialist-agent execution

All work MUST use coordinated specialist agents when available and materially useful. The binding [Specialist-Agent Execution Standard](SPECIALIST_AGENT_EXECUTION_STANDARD.md) defines assignment records, lane ownership, parallelism, privacy/security boundaries, review, acceptance and prototype-to-production rules. The lead agent must start actual bounded tasks, track task IDs, inspect deliverables, review exact diffs and continue independent work while long-running operations run. Delegation is not complete until its artifact and review disposition are recorded. Never claim a task was assigned or started unless the connected service confirms it.
