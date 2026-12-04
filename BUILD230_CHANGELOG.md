## Run #660 — FULL CI PASSED

- Workflow run ID `47271208697` / run #660 completed successfully.
- Build229 baseline and Build230 patcher/validator passed.
- Android compilation and unit tests passed: **59 suites / 285 tests, zero failures, zero errors**.
- CodeQL passed; Android Lint completed successfully.
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `b8bfccfd7cdce3b2cd4e8a9e0ab70fe0c62c262c80512d901432ef720fc8b2aa` (verified against extracted APK).
- Dropbox artifacts verified:
  - `/NOUS/Builds/APK/Build230-Permission-NOUS-1.10.184-run660.zip`
  - `/NOUS/Builds/Source-Archives/Build230-Permission-source-run660.zip`
  - `/NOUS/Builds/Diagnostics/Build230-Permission-diagnostics-run660.zip`
- Debug build only; not release-signed or device-tested. Owner-facing grant storage/UI, Android runtime permission mapping and nested workflow/retry tests remain follow-on work.

---

# Build230 Changelog — Least-Privilege Capability Requirements

**Target:** NOUS 1.10.184 / code 230  
**Branch:** feature/build230-permission-necessity  
**Baseline:** verified Build229

## Added
- Exact-scope capability requirement model with owner-facing rationale and data sensitivity.
- Host-owned capability evaluation and default-deny behavior for tools with declared scopes.
- Wildcard/broad-scope rejection and bounded requirement counts.
- Owner-grant-aware model tool advertisement filtering.
- Unit tests for grants, missing permissions, broad scope rejection, rationale validation, duplicate scopes and bounds.

## Verification
- First run #657 failed in patcher due to a Python variable typo; fixed in commit b4b71fc.
- Run #660 passed: 59 suites / 285 tests, CodeQL, Android Lint and artifact upload.
- Not yet device-tested, release-signed or released.


## Final verification — December 4, 2026

GitHub Actions run #660 passed. The Build230 capability patch and validator passed, Android APK compilation passed, 285 unit tests passed with zero failures/errors/skips, CodeQL passed, Android Lint completed with advisory findings, and artifacts were uploaded. APK SHA-256: `b8bfccfd7cdce3b2cd4e8a9e0ab70fe0c62c262c80512d901432ef720fc8b2aa` (44 MiB). Dropbox archive locations are recorded in `docs/NOUS_BUILD230_STATUS.md`. No device test, release signature or release publication has occurred.
