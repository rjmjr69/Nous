# Build234 Status — Capability-Aware Task Planning

**Target:** NOUS 1.10.188 / versionCode 234  
**Branch:** `feature/build234-capability-aware-task-intake`  
**Baseline:** CI-verified Build229 source commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`  
**Workflow:** [Run #668](https://github.com/rjmjr69/Nous/actions/runs/47272388008) — queued at initial handoff.

## Implementation staged
- Build206 capability catalog and deterministic gap resolver copied into the Build229 trusted-intent source line.
- Host registry derives capability state from actual availability and handler registration.
- Cost, required connections and required permissions are explicit metadata.
- Task-plan validation reports the resolved capability gap and explanation.
- Paid tool resolution consults the existing host-owned paid-use authorization callback; default remains deny.
- Build229 trusted-intent files/tests are preserved.

## Targeted regression coverage
- Existing Build206 analyzer tests: ready vs unavailable, missing connection, paid authorization, blocked routes and paid-proposal approval.
- Registry integration tests: availability/risk/cost/prerequisites, connection explanation, paid-use denial and handlerless tool classification.
- Build229 intent regression tests remain present.

## CI status
Do not claim verified until run #668 completes. Required: patch validator, Kotlin/Android compile, full tests, CodeQL, Android Lint, APK and diagnostics artifact uploads.

## Physical acceptance
Still required after CI: test task plans that reference unavailable tools, missing connections, blocked routes and paid providers; verify no tool runs and no paid call occurs without host authorization.
