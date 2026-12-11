# NOUS Adaptive Background Agent — architecture and implementation plan

**Date:** December 11, 2026  
**Workstream:** Build337  
**Branch:** `feature/build337-adaptive-background-agent`  
**Base:** current `main` (Build335 / 1.10.322 baseline)  
**Status:** Architecture and acceptance criteria recorded; implementation and device validation remain pending.

## Product requirement

NOUS must remain available as an assistant when its UI is closed, while using the least practical CPU, memory, battery, and network resources. It must reliably recover eligible work after Android reclaims its process, without pretending that Android permits an ordinary app to keep a process alive indefinitely.

The requirement is **persistent capability and recoverable task state**, not a permanently resident process.

## Android platform research

Official Android guidance reviewed December 11, 2026:

- Background task selection: https://developer.android.com/develop/background-work/background-tasks
- WorkManager / background tasks overview: https://developer.android.com/develop/background-work/background-tasks
- Battery optimization for scheduled work: https://developer.android.com/develop/background-work/background-tasks/optimize-battery
- Doze and App Standby: https://developer.android.com/training/monitoring-device-state/doze-standby
- Foreground-service changes for Android 15/16: https://developer.android.com/develop/background-work/services/fgs/changes
- Wake-lock selection: https://developer.android.com/develop/background-work/background-tasks/awake

Key platform conclusions:

1. Android can reclaim an app process. An ordinary app cannot guarantee an always-resident process without keeping a foreground service running, which requires a user-visible notification and is restricted by Android.
2. WorkManager is the recommended mechanism for deferrable, persistent work. It persists scheduled work across app process death and device reboot, but execution timing is controlled by Android and can be deferred by Doze, standby buckets, quotas, and user/device restrictions.
3. Periodic WorkManager work has a 15-minute minimum interval and is inexact. It is not a real-time heartbeat and should not be used as a frequent polling loop.
4. FCM can share Android's system-managed persistent connection instead of every app maintaining its own socket, but a NOUS cloud backend must remain optional and free-first. Do not add a paid or always-connected dependency.
5. Manual wake locks are not a default solution. WorkManager manages wakefulness for its own execution window. Any exceptional wake lock must be bounded, justified, and released in all completion/error/cancellation paths.
6. Foreground services are reserved for genuinely ongoing, user-visible work that should not be interrupted (for example, an explicitly started continuous session). They must not be used merely to keep NOUS alive.
7. Android 15/16 add foreground-service type/time restrictions and job quota behavior; long-running WorkManager jobs are not a loophole around those restrictions.

## Current repository baseline audit

Inspected current-main files:

- `AetherAI/app/src/main/java/com/aetherai/app/data/NousHeartbeatWorker.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/data/NousDeepControlGuard.kt`
- `AetherAI/app/src/main/AndroidManifest.xml`
- `AetherAI/app/build.gradle.kts`

Existing foundations:

- WorkManager 2.12.0 is already a dependency.
- `NousHeartbeatWorker` already uses a unique periodic WorkManager request, clamps its configured interval to 15–720 minutes, and supports an immediate one-time check.
- Scheduled heartbeat is disabled by default in `DeepControlPolicy`.
- The worker skips when the owner session is inactive and records that it did not read private rules or notification previews.
- When active, the worker only considers enabled schedule rules, queues pending approval drafts, and records audit events. It does not directly execute an external action.
- `TextNotificationListenerService` is already a system-bound notification listener component; it should remain event-driven and must not be replaced by a continuously polling notification loop.
- The emergency disarm path disables scheduled heartbeats and returns deep automation to a locked state.

Gaps to resolve during implementation:

- There is no single documented background lifecycle coordinator that reconciles persisted desired state with WorkManager scheduling after app launch/settings changes.
- Existing heartbeat is a scheduled-rule mechanism, not a general-purpose persistent agent runtime.
- There is no verified device-level resource telemetry or Doze/reboot/process-reclamation acceptance suite attached to this workstream.
- The current periodic worker should be reviewed for constraints, duplicate scheduling, cancellation races, owner-session expiration, and stale pending-action handling before expanding its role.

## Target architecture

### 1. Persistent state, ephemeral process

Persist only compact, durable state: pending task IDs, execution journal, next eligible time, policy snapshot/version, retry metadata, and last result. The app process and agent runtime are disposable. On every wake, reconstruct a small execution context from persisted state, process only eligible work, checkpoint, and exit.

Never rely on an in-memory coroutine, singleton, service, or timer to represent the existence of a task.

### 2. Event-driven wakeups

Prefer, in order:

1. User interaction, explicit task submission, widget/assistant entry points.
2. System callbacks already provided for a capability the owner enabled (for example, notification listener events).
3. WorkManager one-time work for queued, durable tasks and deferred maintenance.
4. WorkManager periodic work only for genuinely periodic owner-configured rules, respecting its 15-minute minimum and inexact timing.
5. Optional FCM only if a free, privacy-reviewed, owner-approved backend is later established.

No tight polling loops, permanent WebSockets, continuous network pings, or frequent alarms for ordinary assistant availability.

### 3. Work classes

- **Immediate user work:** enqueue durable one-time work; run while the user expects it; ask authorization for protected actions.
- **Deferrable maintenance:** unique WorkManager jobs with constraints (network, charging, battery-not-low, idle) appropriate to the task; batch compatible work to reduce wakeups.
- **Scheduled owner rules:** existing opt-in heartbeat path, disabled by default; inexact schedule; skip when owner session/policy disallows it.
- **Continuous session:** only when the user explicitly starts a feature that truly needs uninterrupted execution. Use a correctly typed foreground service, visible ongoing notification, explicit stop control, and a documented timeout/recovery path. Do not run this for idle standby.

### 4. Resource policy

- Idle mode performs no CPU polling, no model inference, no periodic network check, and holds no wake lock.
- Do not load large local models, embedding indexes, browser sessions, MCP clients, or provider clients until a task actually needs them.
- Reuse lightweight shared infrastructure during one work window, then close sockets, response bodies, cursors, file handles, and temporary buffers.
- Bound worker concurrency and task duration; use backoff with jitter for retryable failures; avoid retrying authorization, policy, or permanent failures.
- Add network/battery/charging constraints for work that can wait. Never mark work expedited merely to bypass platform scheduling.
- Use streaming and bounded payloads; respect Free Only routing, provider quota limits, and the existing no-automatic-paid-fallback rule.
- Avoid manual wake locks. If a narrowly justified critical operation needs one, acquire only for that operation, set a timeout, and release in `finally`/cancellation handling.
- Do not request battery-optimization exemption by default or silently change OEM battery settings. Explain device-specific restrictions only when diagnostics show they matter.

### 5. Security and owner control

- Background execution does not expand permissions or authority.
- Every task is revalidated at execution time against owner identity/session, explicit capability grants, time-limited arming, allowlists, blocked packages, provenance, and approval requirements.
- Owner approval and provenance acknowledgement must survive process death as durable state and must never be inferred from a previous task or session.
- A guest, expired owner session, lock state, or emergency disarm must stop protected work and avoid reading private context unless that exact read is independently permitted.
- Unknown execution outcome remains fail-closed; do not replay consequential actions after process death without a proven idempotency/reconciliation path.
- Emergency disarm cancels eligible background work as well as disabling future scheduling.

### 6. User-facing operating modes

- **Balanced (default):** event-driven, system-scheduled maintenance, no continuous foreground service.
- **Battery Saver:** disable optional periodic checks, defer non-urgent work, use network only when necessary, and keep the local assistant available when opened.
- **Active Session:** explicit user-started continuous capability with visible notification and clear stop control; automatically stop when its purpose ends or the platform limit is reached.
- **Paused:** cancel optional schedules and background work; retain durable task history.

Do not label the app “always running” when Android has deferred it. Show truthful status such as Ready, Scheduled, Waiting for Android, Active session, Paused, or Needs owner attention.

## Implementation sequence

1. **Build337-A — background lifecycle coordinator:** inspect all current scheduling call sites; create one idempotent reconciliation entry point; ensure schedule updates/cancellations track persisted policy; keep periodic heartbeat opt-in.
2. **Build337-B — durable task wake pipeline:** route eligible pending task IDs through unique one-time WorkManager requests; revalidate security and idempotency at execution; no direct side effects from receivers.
3. **Build337-C — adaptive constraints and budgets:** select constraints by task class; coalesce compatible maintenance; bound concurrency/time/memory/network; record stop reasons and resource diagnostics.
4. **Build337-D — optional continuous-session service:** only if an existing product feature has a legitimate continuous use case; use proper foreground-service type/permissions and a visible notification. No generic keep-alive service.
5. **Build337-E — owner-facing controls and diagnostics:** operating mode, next scheduled window, last run/stop reason, pending tasks, battery/network policy, and emergency stop.
6. **Build337-F — device validation:** process kill/restart, reboot, Doze, App Standby buckets, Battery Saver, low battery, offline/online transitions, OEM background restrictions, owner-session expiry, guest/lock state, emergency disarm, duplicate delivery, and task replay.

## Acceptance criteria

- Closing the UI does not erase durable eligible work.
- Android process reclamation does not require a permanently running app process.
- No idle polling loop, always-on socket, continuous inference, or unbounded wake lock exists.
- Scheduled heartbeat remains disabled unless the owner enables it; no interval below WorkManager's 15-minute periodic minimum.
- Compatible deferred work is coalesced and uses task-appropriate constraints.
- Process death and duplicate delivery do not duplicate consequential side effects.
- Every background execution revalidates owner policy and approvals.
- Emergency disarm prevents new protected work and cancels work that can safely be cancelled.
- Continuous operation, if any, is explicit, user-visible, stoppable, correctly typed, and tested against Android version restrictions.
- Full and Lite variants both pass tests, lint, APK assembly, and the same background policy tests.
- Device testing reports actual battery/network behavior; no battery-life claim is made from unit tests alone.

## Explicit non-goals

- Keeping a permanent process alive at all costs.
- Using a foreground service solely to evade Android process management.
- Polling every few seconds/minutes to simulate real-time availability.
- Holding a permanent network socket or wake lock.
- Automatically requesting restricted permissions, battery exemptions, or paid cloud services.
- Resuming consequential actions when their last outcome is unknown.

## Delivery status

This document records the architecture and research baseline only. It does not claim that the coordinator, worker pipeline, foreground session service, settings UI, or device-level acceptance tests have been implemented. Code work will be split into independently reviewable commits and exact-head CI will be required before merge.
