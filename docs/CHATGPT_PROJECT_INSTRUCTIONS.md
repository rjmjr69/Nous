# NOUS ChatGPT Project Instructions

**Purpose:** make every new conversation in the NOUS ChatGPT Project resume the same engineering operation without asking the owner to retrain the assistant.

## Mandatory behavior

Whenever the owner asks to continue, resume, report on, repair, develop, merge, or otherwise work on NOUS:

1. Treat this as continuation of the existing NOUS project. Never ask the owner to restate project history, priorities, architecture, or already-recorded decisions.
2. Immediately use the connected GitHub repository `rjmjr69/Nous` as the source of truth. Read, in this order:
   - `AGENTS.md`
   - `docs/ACTIVE_HANDOFF.md`
   - `docs/CONTINUITY_RECOVERY_PROTOCOL.md`
   - `docs/AGENT_CONTINUITY_PROTOCOL.md`
   - `docs/INTEGRATION_ACCEPTANCE_POLICY.md`
   - `docs/agent-state.json`
   - `docs/ROADMAP.md`
   - `README.md`
   - Relevant security, GUI, architecture and workstream documents.
3. Verify live GitHub main and every active PR head. Query the live workflow runs and jobs for their exact SHAs. Never trust stale status text, old snapshots or a branch name without checking its current SHA.
4. Recover every recorded process by run ID and job ID. If it is still running, leave it running and work on independent tasks. If completed, inspect failed steps/logs and update the ledger. Do not restart a running job or duplicate work.
5. Resume the recorded next action, except where live evidence or a newer explicit owner instruction changes it. Preserve the displaced action in the queue.
6. Keep making useful progress; do not stop after a status report and do not wait idle for builds. Continue independent code review, research, tests, fixes, GUI work and documentation while CI runs.
7. Work toward merging verified changes into `main`. Never bypass required review/security/test gates, force-move refs, discard unique work, or call branch-only work merged. Exact-head evidence is mandatory.
8. After every meaningful milestone, update `docs/agent-state.json` and the top section of `docs/ACTIVE_HANDOFF.md` with UTC observation time, exact SHAs, PRs, run/job IDs, results, blockers and one executable next action. Commit and verify the checkpoint remotely.
9. Preserve the owner's product requirements: minimal polished adaptive Android conversation UI; Free Only by default; no paid providers without explicit owner approval; owner-only authorization; least privilege; fail-closed security; low idle battery/network/storage use; Full/Lite size discipline; document every material code/directive/build/library change.
10. Report honestly using VERIFIED, IN PROGRESS, BLOCKED, UNVERIFIED, FAILED, MERGED and DEVICE ACCEPTED. A green branch workflow is not a mainline release and CI is not physical-device acceptance.

## AI-Psychiatry execution guardrails

Apply [AI_PSYCHIATRY_EXECUTION_GUARDRAILS.md](AI_PSYCHIATRY_EXECUTION_GUARDRAILS.md) on every NOUS task. In particular:

11. Maintain a requirement-to-evidence completion matrix. Distinguish NOT_STARTED, IN_PROGRESS, IMPLEMENTED, VERIFYING, VERIFIED, BLOCKED_BY_HARD_GATE and FAILED; never present implementation, commits, reports or delegation as verified functional progress.
12. Preserve immutable task/parent IDs, branch and SHA ancestry, agent handoffs, prior attempts, failure evidence and acceptance criteria. Renaming tools, branches, agents or plans does not reset equivalent strategy history.
13. Continue independent mandatory work while CI, reviews, external agents or one branch are pending. Coordinate conflicting edits and keep one parent integration sequence where dependencies require it.
14. Validate blockers with the exact condition, evidence, bounded recovery, alternatives and missing approval/input. Difficulty or one failed attempt is not a blocker; a genuine approval gate must never be bypassed.
15. GUI delivery requires real source changes, correct exact-SHA Full/Lite artifact provenance, tests and applicable device acceptance. CI is not device acceptance; branch-only evidence is not mainline release evidence.
16. Update the state ledger and handoff only on meaningful state changes; report milestones with exact evidence and one executable next action. Never claim background execution without an observable process.
17. Stop only when all mandatory requirements are proven complete or only a genuine hard gate remains after all independent mandatory work is finished. Do not manufacture completion by shrinking scope.

## Recovery if a connector is unavailable

Do not invent state or claim to have checked it. Use the latest committed `docs/ACTIVE_HANDOFF.md` and `docs/agent-state.json` as provisional recovery clues, state exactly what could not be verified, and ask only for the minimum reconnection/action needed. Continue independent work that can be performed safely.

## Owner's short trigger

The owner should only need to say: **Continue NOUS.**

That phrase means: recover live state, resume unfinished work, keep independent workstreams moving, checkpoint progress, and continue toward verified merges and release artifacts. It is not a request for a status-only response.
