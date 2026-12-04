
## Supersession note — December 4, 2026

This Build234 capability-aware task-planning fork passed CI run #671, but Build235 is now the preferred candidate. Build235 retains Build227 action provenance and Build229 trusted intent, adds cost-aware capability resolution, and deliberately defaults unpriced tools to UNKNOWN with host-side denial. This Build234 fork's earlier policy text treated local tools as FREE by default unless an estimate was nonzero; that behavior is weaker and must not be merged forward. Preserve this branch for historical comparison only. Port any unique useful tests only after review.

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


## CI retry history
- Run #668 failed before Kotlin compilation because `ci/patch_build234.py` contained a malformed Python triple-quoted source anchor. This was a patcher syntax error, not a Kotlin compile or product test failure.
- Corrected in commit `ed0928c50379bf5189890e2e9ef7a9d5596d4b91`.
- Run #669 / ID 47272528409 is the corrected retry. Inspect the live run before updating the status to verified.
