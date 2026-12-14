# PR #195 scheduler serialization repair — 2026-12-14

## Problem

PR #195 introduced asynchronous, generation-aware background scheduler reconciliation. Main later received PR #198's shared serialization fix for the race where startup could read an old policy snapshot, an owner change could persist a newer policy, and the delayed startup reconciliation could then enqueue the stale policy last.

A plain rebase or choosing either file wholesale would lose one side of the behavior.

## Repair

- Added a single shared policy synchronization lock to `NousBackgroundLifecycleCoordinator`.
- Owner policy persistence in `NousDeepControlGuard.persistPolicyForReconciliation` now takes the same lock before its preference lock.
- Startup reconciliation reads the durable policy inside that same lock and schedules it before releasing the critical section.
- Asynchronous reconciliation is serialized through one daemon executor; a queued request with a stale generation reloads the latest durable policy instead of applying its captured snapshot.
- Generation completion is recorded only after the WorkManager scheduling operation succeeds and while the shared policy lock still protects against a concurrent newer policy commit.
- Exceptions before completion are logged and return a failed callback result; the durable pending marker remains available for startup retry.
- UI/startup callers continue to use `reconcileAsync`; synchronous `reconcile` remains for controlled test/host callers.

## Regression test

`NousBackgroundLifecycleCoordinatorRaceTest` pauses startup after it reads the disabled policy, starts a concurrent owner save that enables the heartbeat, verifies the save cannot pass the shared lock, then releases startup and asserts:
1. the startup snapshot schedules first;
2. the latest enabled policy schedules asynchronously afterward;
3. the completion callback reports success; and
4. the durable policy remains enabled.

The test uses a save-started latch before asserting the writer is blocked, then waits for the async callback so the single-thread executor cannot leak work into a later test. The process-death harness also bounds emulator unlock input to 30 seconds.

## Validation

This is branch-only code. It must be reconciled with current main, then receive fresh exact-head Full/Lite, lint, size, process-death/no-replay, docs hygiene, continuity and review checks. Do not treat older PR #195 failures or PR #198's mainline pass as validation of this combined source.


## Restore integration repair — 2026-12-14

The restore flow was audited against the durable scheduler/trigger snapshot caches now present on this branch.

- The encrypted restore path now treats the durable `COMMITTED` marker as final. A later summary or UI exception must not call rollback against a committed restore.
- Legacy and encrypted restore paths now check rollback-journal cleanup. If cleanup fails, the committed data remains committed and the owner is told to restart NOUS so startup can retry secure cleanup.
- `rollbackSystemRestore` now refuses to restore the old snapshot when a `COMMITTED` terminal marker exists; it also refuses to proceed if the terminal marker is unreadable or invalid. A `ROLLED_BACK` marker only triggers journal cleanup, never a second rollback.
- Scheduler handoff failure during post-commit UI publication no longer aborts publication of chats, credentials, memory and other restored panels. The restore is already committed; scheduler retry/status is reported separately.
- Added regression coverage proving a committed restore cannot be rolled back and that trigger/pending-action and Deep Control policy snapshots reload after external preference-file replacement.
- PR #197's restore branch still contains useful transaction-finalization work; this PR now carries the critical commit-finality and cache-reload protections. Reconcile remaining restore UI details and keep exact-head tests/review mandatory.

**Current branch head after these changes:** to be recorded in the active handoff/agent-state ledger after exact-head CI starts. No test pass is claimed yet.


## Exact-head CI compile and emulator-harness repairs — 2026-12-14

A later exact-head CI run exposed Kotlin compilation defects in the occurrence-ledger integration and a missing package import:

- `buildSet<String>` now declares the element type explicitly for the parsed tombstone ledger.
- The ledger remains insertion-ordered. Serialization converts the `Set` to a list before applying `takeLast`; enqueue truncation similarly retains the newest bounded IDs in a `LinkedHashSet`.
- `MainActivity` imports the existing `dispatchPhonePermissionRequests` helper from `com.aetherai.app.data`; no duplicate helper or behavior fork was introduced.
- The process-death CI workflow and runner script were aligned with current mainline emulator handling: no ADB-server reset, explicit online/boot-complete checks, a bounded unlock attempt, Full debug build after readiness, PackageManager preflight and bounded installation retries. The PR's expanded eight-stage scheduler process-death probe remains intact in `scripts/test-agent-process-death.sh`.

The fixes are committed on the branch, but a new exact-head CI run is still required. The previous process-death failure stopped at the Full debug build due to the same Kotlin compile errors; the earlier emulator-offline/ANR failures on other heads remain a separate infrastructure signal and are not evidence that the app's replay protections failed.
