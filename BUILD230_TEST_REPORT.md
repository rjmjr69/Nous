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

# Build230 Test Report — Least-Privilege Capability Requirements

**Target:** NOUS 1.10.184 / code 230  
**Branch:** feature/build230-permission-necessity  
**Baseline:** Build229 CI-verified

## Added unit tests
- exactGrantedScopesAreAccepted
- missingScopeRequiresOwnerPermission
- wildcardAndBroadScopesFailClosed
- missingRationaleAndDuplicateScopesFailClosed
- requirementCountIsBounded

## Patch validation
- Build229 patch and validator passed before Build230.
- Build230 patcher passed Python syntax compilation.
- Initial #657 patch execution failed because the patcher used undefined `test` instead of `tests` when writing the test file.
- Corrected in commit b4b71fc0afd5526818663e389aee464c4a5a486c.

## CI status
Run #660 / 47271208697 is still in progress. At last inspection, Build230 patch application, APK compilation and the unit-test task passed. CodeQL, Android Lint, artifact generation and run conclusion remain to be checked.

No physical-device acceptance has been performed. No release signature or release publication.


## Final CI result — December 4, 2026

**Run #660 / 47271208697: SUCCESS.** Build230 patch application and static validation passed. Android compilation and the full unit-test task passed: **285 tests, 0 failures, 0 errors, 0 skipped**. CodeQL passed. Android Lint completed with advisory findings under the configured baseline. APK, patched source archive and diagnostics were uploaded.

- APK SHA-256: `b8bfccfd7cdce3b2cd4e8a9e0ab70fe0c62c262c80512d901432ef720fc8b2aa`
- APK artifact: `15811593645`; diagnostics: `15811900160`; patched source: `15811930100`; base source archive: `15810124182`.
- Dropbox: `/NOUS/Builds/APK/Build230-Permission-NOUS-1.10.184-run660.zip`; `/NOUS/Builds/Source-Archives/Build230-Permission-source-run660.zip`; `/NOUS/Builds/Diagnostics/Build230-Permission-diagnostics-run660.zip`.

This is CI verification only. Physical-device acceptance, user-facing grant-store integration, release signing and release publication remain outstanding.
