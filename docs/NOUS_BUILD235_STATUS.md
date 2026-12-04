# Build235 Status — Capability-Aware Task Planning

**Target:** NOUS 1.10.189 / versionCode 235  
**Branch:** `feature/build235-capability-aware-task-intake`  
**Baseline:** Build229 tested source commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`  
**Workflow:** [Run #672](https://github.com/rjmjr69/Nous/actions/runs/47272600000) — queued at initial handoff; verify exact live ID.

## Implementation staged
- Integrates Build206 capability model and registry/task-plan resolver into Build229 trusted-intent source.
- Catalog derives state from actual tool availability and handler registration.
- Adds cost, required connection and required permission metadata.
- Task-plan validation surfaces deterministic capability-gap explanation.
- Paid-use resolution uses host-owned authorization callback; default deny.
- Build229 trusted-intent tests remain required.

## CI status
Initial CI run #672 is queued. Run #668/#669 on the earlier Build234 experiment failed before Kotlin compilation (first malformed Python source anchor, then missing Build206 integration-test asset). Those are patcher/asset issues, not product test failures. Build235 uses a unique version code to avoid conflict with the separate Build234 Capability Explorer branch.

## Device acceptance
Pending. Verify unavailable tool, missing connection, blocked route and paid-provider cases; confirm no handler runs and no paid call occurs without host authorization.
