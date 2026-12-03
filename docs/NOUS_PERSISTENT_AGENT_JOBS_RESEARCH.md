# NOUS Persistent Agent Jobs — Existing Code Audit and Build209 Design

**Research date:** 2026-12-02  
**Status:** Architecture research; no Build209 code committed.

## Existing code found

- `androidx.work:work-runtime-ktx:2.12.0` is already in the app. Reuse it; do not add a duplicate scheduler.
- `NousHeartbeatWorker` already supports periodic and immediate WorkManager work. Scheduled heartbeat is owner opt-in, disabled by default, with interval 15–720 minutes. It reads enabled schedule rules and recent notification context, then queues draft actions for review. It does not autonomously invoke the model or execute AgentTaskExecutor plans.
- `NousTriggerEngine` persists rules and pending actions in SharedPreferences/JSON; pending actions are capped at 25 and mainly cover notification replies or connector drafts. They are not a durable general-purpose agent-job ledger.
- `AgentTaskStateMachine` stores state/events only in memory. `AgentTaskExecutor` validates plans, dispatches through the trusted registry, requires app-owned approval for consequential actions and independently verifies results. Its task budget is 5 minutes and default step timeout is 30 seconds.
- `AgentApprovalGrantManager` issues process-local, single-use grants with a maximum 2-minute lifetime. Grants must never be persisted. After restart, consequential steps must be revalidated and request fresh owner confirmation.
- Room is not currently included. Prefer existing bounded JSON storage initially; introduce Room only if concurrent transactions, indexed queries or growth justify it.

## Build209 design

1. A bounded durable AgentJobStore records job ID, goal, plan version/reference, current status, current step, attempts, timestamps, idempotency key, checkpoint and compact event history. Do not persist credentials, grants or private full-text payloads unnecessarily.
2. Schedule unique WorkManager work per job. Run short, checkpointable units; persist state after each step. Do not try to keep a single Worker alive indefinitely.
3. On restart, revalidate pending work against the current capability registry and owner session. Expired approval grants are discarded; consequential actions require a fresh exact-action approval. Non-idempotent operations require reconciliation before retry.
4. Build an Activity Center with job status, last action, current/next step, result, verification, pending approval, pause/cancel/resume and delete controls.
5. Keep heartbeat opt-in and disabled by default. Existing heartbeat can create a reviewable draft; it must not become a hidden autonomous execution path.
6. Use WorkManager unique work, constraints and bounded exponential backoff. Observe WorkInfo for UI status; keep task-domain state in the app's own job store.

## Android platform references

- [Persistent background work](https://developer.android.com/develop/background-work/background-tasks/persistent): WorkManager persists scheduled work across app restarts and device reboots; supports constraints, unique work, chaining and retries.
- [Define work requests](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work): WorkRequest input, constraints, retry/backoff and tags.
- [Manage work](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work): unique work prevents duplicate scheduling and provides conflict policies.
- [WorkManager API reference](https://developer.android.com/reference/androidx/work/WorkManager): workers have a finite execution window; design short checkpointed steps, not an unlimited background process.

## Safety and product constraints

NOUS remains free-first and local-first. The user chooses each monitor and can pause/disable it. No model or subagent can grant itself permissions. Sending, sharing, deletion, purchases and other consequential changes require fresh, specific owner approval. Task content from websites, emails and documents is untrusted. Every completed job must show independent verification and distinguish completed, partial, failed and blocked outcomes.

## 2026-12-03 — Runtime wiring update

Build213 now adds the missing owner-session binding and app-owned NousAgentToolRuntime composition root. The runtime instantiates AgentToolRegistry, AgentApprovalGrantManager, AgentTaskPlanValidator and AgentTaskExecutor and registers only bounded read-only public search and safe source-preview handlers. Owner session IDs are opaque UUIDs, rotate on new sessions and clear on lock. Tool schemas are generated from trusted AgentToolSpec and only executable handlers can be advertised. Active guest sessions and missing owner sessions suppress tool definitions.

The chat loop still does not send tool definitions or consume provider-returned tool calls. Build214 remains responsible for transcript roles, bounded tool-call/result loop, UI progress/cancellation and end-to-end verification. Existing WorkManager/heartbeat findings remain unchanged; durable jobs must be added after chat tool execution is reliable, with approval grants process-local and renewed after restart.
