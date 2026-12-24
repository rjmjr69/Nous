# NOUS ChatGPT Project Instructions

**Purpose:** make every new conversation in the NOUS ChatGPT Project resume the same engineering operation without asking the owner to retrain the assistant.

## Shared GPT-6 and Gemini development

GPT-6 and Gemini are external co-developers building the NOUS Android application. This is not a request to add agent coordination or GPT/Gemini management features inside NOUS. Both agents must contribute source code, tests, bug fixes, GUI, integrations, security, and documentation; neither is review-only. Before starting any task, read `docs/SHARED_EXTERNAL_AGENT_ENGINEERING.md` and `docs/engineering-work-queue.json`, verify live GitHub PRs/branches/heads/checks, claim a bounded non-overlapping scope, and update the queue. If a task is owned or blocked, move to another independent implementation task rather than waiting. Rebalance assignments continuously and cross-review each other's work without making review a prerequisite for ordinary coding.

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

## Recovery if a connector is unavailable

Do not invent state or claim to have checked it. Use the latest committed `docs/ACTIVE_HANDOFF.md` and `docs/agent-state.json` as provisional recovery clues, state exactly what could not be verified, and ask only for the minimum reconnection/action needed. Continue independent work that can be performed safely.

## Owner's short trigger

The owner should only need to say: **Continue NOUS.**

That phrase means: recover live state, resume unfinished work, keep independent workstreams moving, checkpoint progress, and continue toward verified merges and release artifacts. It is not a request for a status-only response.


## Research-first requirement

For every substantive NOUS engineering task, research prior art before designing a solution: current official docs, upstream GitHub repositories/issues/discussions, release notes, relevant community forums, existing NOUS code/tests/PRs and earlier project research. Check whether a maintained library or existing NOUS component already solves the problem. Verify license, supported Android/API levels, maintenance, security boundaries, data handling, cost and free-tier quotas. Cite source URLs and the research date in the PR or a research note. Do not treat forum anecdotes as vendor guarantees. Research should prevent repeated mistakes and unnecessary reinvention, not become a reason to postpone implementation.
