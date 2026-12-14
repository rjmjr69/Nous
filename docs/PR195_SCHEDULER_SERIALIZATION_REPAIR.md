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
