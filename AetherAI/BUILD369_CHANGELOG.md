# Build369 — process-death CI trigger completeness

**Branch:** `security/build369-process-death-trigger-completeness`  
**Base:** Build368 main, `2aba7f8f903845623b62f8568eb50db2818c6416`  
**Scope:** GitHub Actions path filters and documentation only. No Android application code, permission, dependency or version change.

## Finding

Build368 correctly removed the historical branch allowlist and reduced emulator contention by running the process-death workflow only for changes that can affect durable agent state. Review of the actual persistence implementation found the narrowed paths did not include `SecureKeyVault.kt`, the durable idempotency store, or the job/task checkpoint stores. Changes to those files could therefore bypass the emulator-backed no-replay check.

## Change

The push-to-main and pull-request-to-main path filters now include:
- `SecureKeyVault.kt` (keyset and encrypted-storage lifecycle)
- `AgentActionIdempotency*.kt` (durable action idempotency journal)
- `AgentJobStore.kt` and `AgentTaskCheckpointStore.kt` (durable job/checkpoint recovery)
- Agent package tests and the capability-grant store test
- Existing agent source, capability-grant store, debug probe, manifest and host-test script paths remain covered.

This preserves Build368's low-noise behavior for dependency-only and GUI-only changes while closing the persistence-trigger blind spot.

## Validation

- PR must pass Android committed-source CI and the emulator process-death workflow on its exact final head.
- Confirm path filters match each listed source and test file.
- No app build/version or APK artifact is produced by this workflow-only change.
- Physical-device validation remains required for the actual app persistence/security controls; CI trigger coverage alone does not prove device-side correctness.
