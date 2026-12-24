# NOUS Continuity and Recovery Protocol

**Purpose:** preserve engineering state across ChatGPT conversation limits, new chats, model changes, interrupted tool sessions and agent handoffs. GitHub is the authoritative source for code and operation state; this protocol and `docs/agent-state.json` are the authoritative recovery index. Dropbox is the artifact/archive layer.

## Operating principles

1. A conversation is not a durable process supervisor. A new chat may not inherit active tool execution, uncommitted workspace files or every earlier message.
2. Never infer that a process stopped because a chat ended. Query GitHub Actions, connected-app task records and the relevant remote service before restarting anything.
3. Never infer that a process is still running from an old handoff. Query the live service and record the current conclusion.
4. Treat branch names as mutable pointers. Every test, review and artifact must be tied to an exact commit SHA.
5. GitHub is canonical for source, commits, PRs, reviews, workflow runs, jobs and test logs. Dropbox stores release artifacts and durable backups. ChatGPT Memory/Projects are convenience context, not the engineering source of truth.
6. Do not start duplicate CI or mutate a branch while an exact-head workflow is still running unless the change is necessary; if a new commit is made, invalidate prior exact-head evidence.
7. Do not mark a PR ready to merge until all required gates apply to its latest exact head and any cross-PR integration conflicts are resolved.
8. Continue independent workstreams while CI is running. Do not block the entire project waiting for one emulator, build or review.

## Required recovery sequence at the start of every NOUS continuation

### 1. Establish repository truth
- Read `AGENTS.md` and `docs/NOUS_MASTER_DIRECTIVE.md` first. The master directive governs Project NOUS only and is mandatory for every recovery participant.
- Read `docs/agent-state.json` and the current top section of `docs/ACTIVE_HANDOFF.md`.
- Fetch `main` branch head from GitHub; update the ledger's observed SHA only after this direct check.
- Read the current roadmap, engineering governance, release/build documentation and the workstream-specific design/security docs relevant to the requested task.
- Check repository permissions, branch protection, open PRs, base/head branches, mergeability and review state.

### 2. Recover operations, do not blindly restart
For each process in `process_registry`:
- Query the workflow run by run ID and inspect the latest attempt's jobs.
- Record exact head SHA, status, conclusion, job IDs, timestamps and artifact availability.
- If queued/in progress, leave it running and continue independent tasks.
- If completed, inspect failed steps and logs; distinguish product assertion failures from infrastructure/emulator startup failures.
- If the run is missing/cancelled/expired, decide whether a retry is necessary and start it only against the current exact branch head.
- Never treat an old successful run as evidence for a newer commit.

### 3. Recover source work
- Fetch each active PR's current metadata and exact head SHA.
- Compare its base against current main; inspect changed files and merge conflicts.
- Check all unresolved review threads and current reviews, not just the PR description.
- Re-open the exact files and tests touched in the prior session. Confirm earlier patches are present before applying them again.
- Resume from the last committed source state. If an earlier environment held uncommitted changes, recover them from that same task/workspace if available; do not fabricate or assume they were committed.

### 4. Validate and integrate
- Require exact-head Full/Lite tests, lint, minification, APK assembly, size budgets, process-death/no-replay, docs hygiene, continuity and fresh code review as applicable.
- For overlapping PRs, define merge order and reconcile unique functionality before merging. Re-run all affected gates after conflict resolution.
- After merge, verify resulting main SHA, launch exact-main CI, download artifacts, verify package/version/size/SHA-256, and archive source, diagnostics and SBOM to Dropbox.
- Physical ARM64 owner-device acceptance remains separate from CI success.

### 5. Publish a handoff checkpoint
At each meaningful milestone and before ending a long session:
- Update `docs/agent-state.json` with main SHA, exact branch heads, PR state, process registry, test evidence, artifact hashes, blockers and next actions.
- Update the current dated section at the top of `docs/ACTIVE_HANDOFF.md`; retain older history below it.
- Record changes to code, directives, build numbers, libraries, security policy and workflow behavior in the appropriate engineering docs.
- Commit the handoff and ledger changes. Keep Dropbox current with release artifacts, not just status notes.

## Process registry schema

Each process entry must include:
- `kind`: GitHub Actions, Codex/Work task, or other durable external process.
- `id`: exact provider run/task identifier.
- `branch`, `head_sha`, and `pr` where applicable.
- `workflow`, `job_ids`, `status`, `conclusion`, `started_at`, `last_checked_at`.
- `artifact_names` or artifact IDs, when available.
- `next_action`: poll, inspect logs, download/verify, retry on new head, or close as complete.

## Governing directive and milestone communication

Every recovery participant must load `docs/NOUS_MASTER_DIRECTIVE.md` as the NOUS-only governing project directive. It may be used as a structural reference for other projects, but NOUS-specific rules do not transfer automatically. Keep the directive synchronized with `AGENTS.md` and `docs/CHATGPT_PROJECT_INSTRUCTIONS.md`.

During recovery and resumed work, follow the complete A–F milestone notification requirements in `docs/NOUS_MASTER_DIRECTIVE.md`, Section 18. Reporting must never pause authorized work or wait for owner acknowledgment; continue independent workstreams while reporting. Report material failures promptly. Also apply Section 20's behavioral reliability and anti-gaming controls: use finite acceptance criteria, count semantically equivalent retries consistently, balance investigation against decision-sufficient evidence, avoid unbounded delegation, and stop a task when its mandatory criteria are verified.

## ChatGPT Project startup

The repository also maintains `docs/CHATGPT_PROJECT_INSTRUCTIONS.md`. The owner should paste that short instruction set once into the ChatGPT NOUS Project's Instructions field. This is the free, conversation-independent startup layer: it tells each new conversation in that Project to recover GitHub state before acting. It does not itself configure ChatGPT account settings, start a lost local process, or recover uncommitted workspace changes. Keep the repository copy authoritative and update it whenever project operating rules change.

## New-chat recovery prompt

Paste this in a new NOUS conversation:

> Continue NOUS from the repository, not from assumptions. First read docs/CONTINUITY_RECOVERY_PROTOCOL.md, docs/agent-state.json, and the current dated section of docs/ACTIVE_HANDOFF.md. Fetch live main and all active PR heads. Recover every process in process_registry by checking GitHub Actions run/job status and logs; do not restart running work or trust stale checks. Then inspect current code/docs and continue the listed next actions. Keep GUI development and every independent branch moving while builds/tests run. Finish fixes, merge only after exact-head gates pass, build and verify Full/Lite APKs, archive artifacts in Dropbox, and update the ledger/handoff after every milestone. Do not stop after reporting; continue work.

## Limits and honest status

- This protocol cannot resurrect a lost local process or recover uncommitted files that were never committed or otherwise persisted.
- GitHub Actions runs normally remain independently queryable after the originating chat ends; their run/job records and logs are the first recovery source.
- ChatGPT Memory and project context can help identify the project, but do not replace exact repository and provider checks.
- A process status is always a timestamped observation, not a promise that it remains in that state.


## Automated recovery snapshot (scheduled)

The repository now includes a read-only scheduled monitor:
- Workflow: `.github/workflows/agent-recovery-snapshot.yml`.
- Collector: `ci/snapshot_agent_processes.py`.
- Regression tests: `ci/test_snapshot_agent_processes.py`.
- Triggers: every push to main, every 15 minutes via `schedule`, plus manual `workflow_dispatch`. Two push-triggered snapshots have succeeded; the scheduled trigger is configured but has not yet produced an observed run, so use the latest push artifact or live GitHub API until a scheduled run is confirmed.
- Output artifact: `nous-agent-recovery-snapshot-<run_number>`, containing `agent-recovery-snapshot.json`, retained for 30 days.
- Captures: observed main SHA, every open PR's exact base/head, latest workflow runs per head, run attempts, job IDs/status/conclusions and links for active jobs.
- Permissions are read-only (`actions: read`, `contents: read`, `pull-requests: read`). The monitor does not push commits, alter PRs, cancel workflows or restart jobs, avoiding recursive CI and unintended source mutation.

At recovery, find the latest successful `NOUS Agent Recovery Snapshot` workflow run, list its artifacts, and download the newest `nous-agent-recovery-snapshot-*` artifact. Treat it as a point-in-time observation and re-query every referenced run/job before acting. The live GitHub API remains authoritative if the artifact is stale.

This automated snapshot does not capture uncommitted local changes, a lost interactive tool session, or ChatGPT conversation state. Commit work frequently and update `docs/agent-state.json` and `docs/ACTIVE_HANDOFF.md` at meaningful milestones.

## Process registry record requirements — 2026-12-16

The machine ledger validator enforces the following for every process_registry entry:

- Every record has a non-empty kind, stable run/task id, recoverable status and next_action.
- Every GitHub Actions record has a non-empty job_id or non-empty job_ids list, plus its branch and exact head SHA.
- Every record has started_at and last_checked_at as timezone-aware ISO-8601 UTC timestamps. started_at is the actual run/job start time, not the time the ledger was edited.
- A queued workflow that has not yet received a job ID is not an active process record. Keep it in the relevant workstream checks with status pending and its workflow run ID; add it to process_registry only after a job is assigned.
- A cancelled run that never received a job ID must not be represented as a GitHub Actions process_registry record. Preserve its history in the workstream notes instead of inventing a job ID or start time.



## Mission continuity across agent handoffs

The governing product mission is now [Decision 0001 — Interoperable Agent Orchestrator](decisions/0001-interoperable-agent-orchestrator.md). A new agent must resume this mission, not revert to a single-provider assistant design. Read `docs/ANDROID_AGENT_BRIDGE_RESEARCH.md` and reconcile PR #210 (unified capability catalog), PR #211 (FunctionGemma POC), PR #208 (mission/research docs), and the exact current state ledger. AppFunctions directionality, Android permission limits, A2A SDK evaluation, local model licensing and device compatibility are explicit constraints. Never treat an external model/agent as a permission authority or assume that discovering an app means it can be programmatically invoked.


## Owner-approved parallel product roadmap — 2026-12-17

The owner approved continued development across independent workstreams. A blocked build, review, branch or device test must not stop unrelated engineering. Recover and advance the Build380 release lane, capability execution bridge, Android interoperability, FunctionGemma evaluation, MCP/A2A research, local intelligence, background reliability and GUI polish independently.

**Active new workstream:** `feature/unified-capability-execution-bridge-20261217`, based on the exact PR #210 validation checkpoint `4d4937f321f6f28086b5ff888f9475e3174c48a8`. Read the design at `docs/superpowers/specs/2026-12-17-unified-capability-execution-bridge-design.md` and plan at `docs/superpowers/plans/2026-12-17-unified-capability-execution-bridge.md`.

**First implementation boundary:** re-resolve the exact selected capability from a fresh snapshot; execute only a current exact-match READY built-in/native/device registry tool through the existing `AgentTaskExecutor`; delegate approval/idempotency/cancellation to existing authorities; require independent result verification. Provider, MCP, A2A, AppFunctions and other connected-service descriptors remain non-executable through this first adapter.

**Build380 exact-head update:** PR #210 continuity head `4d4937f321f6f28086b5ff888f9475e3174c48a8` has Android CI run `50108339412` SUCCESS (Full/Lite, lint, R8, APK assembly, size, SBOM/OSV), process-death run `50108339315` SUCCESS, docs hygiene `50108339471` SUCCESS and continuity `50108339357` SUCCESS. Artifact IDs: APK archive `17143677746`, diagnostics `17141877853`, source archive `17144485387`, supply-chain evidence `17143887384`. Existing previously delivered APKs predate the download-guide fix; retrieve and verify these fresh artifacts before distribution. Physical-device close/reopen/cancel testing and independent review remain open.


## Android intent interoperability increment — 2026-12-17

Forensic review found that DeviceCapabilities already wraps documented Android intents for dialer, Maps, Clock, SMS composer/direct SMS, settings and installed-app launching, while NousAgentToolRuntime registered only three tools (private notes, public web search and bounded source preview). The gap is registry integration, not a new Android intent framework.

The first interoperability slice registers three host-owned tools through AndroidIntentCapabilityAdapter:
- nous.android.maps.open — plain-text place/address query, trimmed, 1–160 characters, rejects control characters, never accepts an arbitrary URL.
- nous.android.dialer.open — strict phone-number validation, opens ACTION_DIAL only, never places a call, and does not put the number in result output.
- nous.android.clock.open — opens the alarm list only; does not create, modify or delete alarms.

All three are free, read-only, owner-session gated by AgentToolRegistry, and use existing DeviceCapabilities wrappers. Chat verification checks that Android accepted the exact expected action. That proves the intent handoff, not that a user completed navigation or a call.

Test-first specification was committed at 61ea4027f503fb2fd2304bce87d2b943ef71fd30. Production adapter and runtime wiring were committed at e0a119fdf58e6eb2981b1e4b0d16fa74c0740263. No local Gradle checkout is available in this session. PR #221 is stacked on PR #210, and the Android CI workflow only targets main, so the new adapter tests remain UNVERIFIED until PR #210 is integrated and this stack is retargeted to main.

Explicitly excluded from this increment: direct calls, SMS read/send, contacts, settings writes, arbitrary package launch, document mutation, permission grants and background automation. Each needs a separate scoped risk, permission, approval and verification design.
