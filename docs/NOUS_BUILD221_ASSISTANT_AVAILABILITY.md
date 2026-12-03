# Build221 — Assistant availability and durable task resumption

## Owner-approved product direction

NOUS should remain readily available and reliably resume owner-authorized work, without pretending Android permits an ordinary app process to stay alive continuously. The design is event-driven and task-oriented, not an always-running polling loop.

## Existing foundation found in Build219 source

- `androidx.work:work-runtime-ktx` is already included.
- `NousHeartbeatWorker` already supports unique periodic WorkManager scheduling and one-time checks.
- Scheduled heartbeat is opt-in and defaults to disabled.
- The configured interval is clamped to 15–720 minutes, consistent with WorkManager's 15-minute minimum periodic interval.
- The worker exits when scheduled heartbeat is disabled, and it skips before reading private rules or notification previews when the owner session is inactive.
- Scheduled checks create pending approval drafts; they do not directly send notification replies or execute arbitrary actions.
- Owner sessions currently expire after 12 hours. A worker must not treat a historical session marker as fresh approval.

## Proposed implementation phases

### 1. Availability control and transparency

Add a clear Assistant Availability area in Settings with:
- Background availability master switch (off by default until the owner enables it).
- Scheduled check interval and next/last-run status.
- A clear explanation that Android may defer scheduled work.
- A pause-all control and visible status for queued, running, paused, failed and completed tasks.
- Per-capability permission and network-use explanations.

Do not describe the app as continuously running. Show "scheduled", "waiting", "paused by Android", or "active task" accurately.

### 2. Event-driven and scheduled work

- Reuse WorkManager for deferrable work and durable scheduling; do not add a custom timer loop.
- Use unique work names and idempotent workers to avoid duplicate tasks after app/process restarts.
- Keep periodic work at or above 15 minutes. Allow one-time work for explicit user actions.
- Add constraints only when the task actually needs them (for example, network connectivity for a sync); do not wake the radio for local-only checks.
- Do not poll provider APIs or consume paid tokens just to maintain assistant presence.
- Rely on WorkManager's persisted scheduling for reboot resilience rather than adding broad boot receivers.

### 3. Durable task resumption

- Reuse the existing agent task state machine and task executor.
- Persist task intent, progress checkpoints, retry budget, cancellation state and safe result summaries.
- Never persist live owner approval grants or treat a prior approval as reusable after process death.
- On resume, revalidate owner session, guest isolation, provider billing eligibility, capability allowlist, task expiry and fresh approval requirements.
- Interrupted external-write or consequential tasks must stop and request a new exact approval rather than silently continue.

### 4. Truly long-running operations

Only introduce a foreground service or WorkManager foreground execution for a specific task that genuinely must continue and cannot be deferred.
- Start only from a user-visible action or another documented Android exemption.
- Display a persistent, truthful notification with task identity and a stop/cancel action.
- Declare only the exact foreground-service type and permissions required by that task.
- Stop immediately when complete, failed, cancelled or no longer authorized.
- Do not run a permanent "assistant is alive" foreground service.
- Do not start microphone, camera, location or other while-in-use capabilities from background context.

### 5. Quick access

Evaluate a small set of owner-controlled launcher shortcuts (for example, New Chat and Resume Task) so NOUS can be opened quickly without keeping its process resident. Any shortcut must enter the same lock/guest and authorization gates as the app.

## Security and battery requirements

- Default background availability off until explicitly enabled.
- No covert monitoring, continuous network polling, or hidden microphone/location capture.
- No automatic paid-provider calls; Free Only and account-level billing checks remain mandatory.
- No action execution from notification previews or model-generated plans without a fresh, scoped approval.
- Respect Doze, Battery Saver, app standby and Android background execution limits.
- Keep guest sessions isolated from owner data, background task state and notification previews.
- Expose pause and emergency-stop controls.

## Acceptance tests

1. Enable scheduled availability, force-stop/kill the process normally, then verify unique WorkManager scheduling resumes as Android permits.
2. Reboot and verify scheduled work remains registered without a duplicate schedule.
3. Test Doze, Battery Saver and network loss; confirm tasks defer/retry safely and do not spin.
4. Lock the owner session or enter guest mode; confirm workers skip before reading private data.
5. Expire an owner session while work is pending; confirm no action proceeds and a fresh unlock/approval is required.
6. Kill the app during a task; confirm safe checkpoint recovery or explicit failure, never duplicate external actions.
7. Cancel an active task; confirm cancellation reaches the worker and foreground notification (if applicable) stops.
8. Confirm no provider request or paid usage occurs solely to keep NOUS available.
9. Verify every active foreground task has a visible notification and working Stop action.

## Platform references

- [Android background tasks overview](https://developer.android.com/develop/background-work/background-tasks)
- [WorkManager persistent scheduling](https://developer.android.com/develop/background-work/background-tasks/persistent)
- [Periodic WorkRequest timing and 15-minute minimum](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work)
- [Foreground-service background-start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- [Foreground-service types and requirements](https://developer.android.com/develop/background-work/services/fgs/service-types)



## Build221 implementation status — 2026-12-03

**Branch:** `feature/build221-durable-task-checkpoints`  
**Target:** NOUS 1.10.175 / versionCode 221.  
**Status:** first implementation stage prepared; GitHub CI compilation and Android unit-test verification pending.

### Implemented in source patch

- Reuses the existing Tink AES-256-GCM / Android Keystore keyset via purpose-separated local-data encryption APIs in `SecureKeyVault`.
- Adds `AgentTaskCheckpointStore` with encrypted SharedPreferences persistence, a maximum of 20 tasks, a seven-day retention ceiling, a 128 KiB plaintext cap, bounded goal/summary/step metadata, expiry cleanup and deletion.
- Integrates optional `AgentTaskCheckpointRecorder` into `AgentTaskExecutor`; each state transition records the goal, status and IDs of verified steps only.
- On process-death recovery, all nonterminal states including approval-waiting work become `INTERRUPTED_NEEDS_REVIEW`. No task is automatically resumed.
- The checkpoint schema deliberately omits approval grants, owner-session identifiers, credentials, raw tool arguments and tool outputs.
- Adds deterministic tests for encrypted-at-rest representation (using a fake test cipher), restart review, approval invalidation, completed-task retention, expiry, input bounds and the 20-task cap.

### Verification still required

- GitHub Actions compilation, complete unit-test run, CodeQL, Android Lint, APK metadata and artifact upload.
- Device-level verification that Android Keystore/Tink encrypt/decrypt works across process death and app restart.
- Later phases must wire task-list/review UI and WorkManager scheduling; this patch does not yet create background scheduling or automatic resume.
- No foreground service or permanent process is introduced.

### Safety boundary

A checkpoint is a recovery note, not a permission token. Process death always invalidates live approval and requires owner review before any further action. External writes must be independently checked for idempotency before a user-approved retry.
