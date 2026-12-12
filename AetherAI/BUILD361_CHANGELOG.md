# Build361 — owner-session gate before background job decryption

**Branch:** `security/build361-agent-job-owner-read-gate`  
**Base:** current main

## Finding
`AgentJobWakeWorker` previously decrypted the saved owner job record before checking whether the owner session was active. It did not execute tools while locked, but it still read private task content in the background.

## Change
- Check the owner session before constructing/reading the encrypted AgentJobStore.
- When inactive/guest/locked, return a successful no-op with diagnostic output and leave the job queued; the foreground owner inbox reconciles it on reopen.
- Recheck the owner session after the record read and before state transition.
- Keep the worker review-only: it cannot execute a model or tool.
- Add a pure policy regression test for the private-read gate.

## Acceptance
Full/Lite tests, lint, R8, APK size and tests for owner-session expiry, guest state, process death and foreground reconciliation. No background private job payload may be decrypted while owner session is inactive.
