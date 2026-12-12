# Build369 — process-death CI trigger completeness

**Branch:** `security/build369-process-death-trigger-completeness`  
**Base:** Build368 main, `2aba7f8f903845623b62f8568eb50db2818c6416`  
**Scope:** GitHub Actions path filters and documentation only. No Android application code, permission, dependency or version change.

## Finding

Build368 correctly removed the historical branch allowlist and reduced emulator contention by running the process-death workflow only for changes that can affect durable agent state. Review of the actual workflow filter confirmed that `AetherAI/app/src/main/java/com/aetherai/app/agent/**` already covers the durable idempotency, job and task checkpoint stores. The real omission was `SecureKeyVault.kt` plus the related agent and capability-grant tests; changes to those paths could bypass the emulator-backed validation.

## Change

The push-to-main and pull-request-to-main path filters now include:
- `SecureKeyVault.kt` (keyset and encrypted-storage lifecycle), newly added to the filter.
- Agent package tests and the capability-grant store test, newly added to the filter.
- Existing `agent/**` already covers durable idempotency, job and task checkpoint stores; those patterns were not missing and did not need separate entries.
- Existing agent source, capability-grant store, debug probe, manifest and host-test script paths remain covered.
- `NousApplication.kt`, `NousBackgroundLifecycleCoordinator.kt` and `NousDeepControlGuard.kt` are now included in both push and pull-request filters because app startup and owner-policy scheduling affect the process-death test path.

This preserves Build368's low-noise behavior for dependency-only and GUI-only changes while closing the persistence-trigger blind spot.

## Validation

- PR must pass Android committed-source CI and the emulator process-death workflow on its exact final head.
- Confirm both push and pull-request filters include SecureKeyVault and the related tests, while the existing agent/** glob continues to cover durable job and idempotency sources.
- No new app version or release APK is created by this workflow-only change. The path-triggered Android CI workflow may still assemble and upload Full/Lite debug APK artifacts.
- Physical-device validation remains required for the actual app persistence/security controls; CI trigger coverage alone does not prove device-side correctness.


## Startup ANR finding and correction — December 12, 2026

The latest host process-death run #182 progressed beyond emulator setup, installed the Full debug APK, then timed out starting the debug probe activity. Logcat recorded an ANR for `com.aetherai.app` ("failed to complete startup") while CPU pressure was 93.7%. This is not classified as an emulator-boot-only failure: the test exposed synchronous WorkManager reconciliation in `NousApplication.onCreate`.

Correction:
- Added a single-threaded daemon reconciliation executor in `NousBackgroundLifecycleCoordinator`.
- Added `reconcileAsync`, which resolves the current policy and schedules WorkManager work off the application/UI thread. A single ordered executor ensures rapid policy changes are applied in order.
- `NousApplication.onCreate` now queues reconciliation and returns without waiting for WorkManager initialization or scheduler writes.
- `NousDeepControlGuard.savePolicy` also queues reconciliation so policy changes do not block the UI thread.
- The synchronous `reconcile` API remains available for explicit callers/tests.

The prior run #182 failed at the app foreground-probe startup step; Android CI #2708 passed. The latest source fix moves WorkManager reconciliation off the main thread, and the process-death path filters now include those lifecycle sources. The updated exact-head Android CI and process-death run are required before merge. No success claim is made until the new process-death test completes.
