## Build234 run #741 — FULL CI PASSED

- Build206 capability integration patcher passed.
- Build234 Capability Explorer patcher and validator passed.
- Android compilation and all unit tests passed.
- CodeQL passed.
- Android Lint completed successfully (advisory findings remain subject to baseline review).
- Debug APK generated: 46,127,090 bytes.
- APK SHA-256: `01c8aa0a6751769c71882e454f11cfdf55930f3bf3fc6dd5e18ab12dd08df367`.
- APK, patched source and diagnostics are uploaded to Dropbox and verified:
  - `/NOUS/Builds/APK/Build234-debug-APK-run741.zip`
  - `/NOUS/Builds/Source/Build234-patched-source-run741.zip`
  - `/NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip`
- This is a CI-generated debug APK, not release-signed and not yet device-tested.

---

# Build234 Test Report

**Target:** NOUS 1.10.188 / code 234  
**CI run:** #670 / 47272576757 — in progress at last check.

## New pure policy tests
1. Locked owner session receives no capability inventory.
2. Guest session receives no capability inventory.
3. Owner catalog ordering is deterministic and ready items appear first.
4. Blocked and not-feasible capabilities cannot offer a research shortcut.
5. Research shortcut creates a research-only prompt that explicitly forbids install, activation, permission grant, paid use and execution.

## Existing Build206 integration tests retained
- Catalog reflects registered tool availability and actual handler presence.
- Cost, risk, permissions and required connections are represented.
- Task plan validator uses capability resolver for unavailable tools.
- Paid/unknown routes are not treated as ready without explicit owner authorization.

## CI gates
- Python syntax and patcher application.
- Build206 and Build234 source validators.
- Kotlin/Android compilation and complete unit-test task.
- CodeQL, Android Lint, APK version/hash and artifact upload.

## Current result
No final CI result yet. Build234 is not device-tested or release-signed.

## CI run #670 — failed before Build234 patcher
- The integrated Build206 catalog patcher was initially applied before Build227 and changed AgentToolRegistry context. Build227's zero-fuzz patch application correctly failed closed.
- Corrected sequence: original Build206 staging remains before Build207; registry/catalog integration is now a separate patcher after Build229, followed by Build234 UI patching.
- Security refinement: AgentToolSpec defaults to UNKNOWN; PAID/UNKNOWN map to NEEDS_OWNER_DECISION; existing public web research tools explicitly declare FREE_TIER_LIMITED. Test fixtures now declare cost when they rely on a known free-tier state.
- No successful Build234 compile or APK is claimed. Await a new CI run.


## CI run #738 — validator-only failure
- Build206 integration and Build234 UI patchers completed successfully.
- Validator looked for `unknownCostDefaultsToOwnerDecisionAndNeverReady` in the policy test file, while the regression test correctly lives in `CapabilityCatalogIntegrationTest.kt`.
- Updated validator to inspect the catalog integration suite separately (commit `1ed15b760d61fb2e1a2f8c1fa37ca84a76a6556c`).
- Compile, unit tests, CodeQL, Android Lint and APK steps were skipped. Fresh CI required.


## CI run #741
The corrected validator now passes; Build206 integration and Build234 patchers/validator succeeded. Android build/unit tests are running (run ID `47275160963`). Await full CI, CodeQL, Android Lint and artifacts; no pass/APK claim yet.


## Run #741 build milestone
Build206 integration, Build234 patcher/validator, Android compilation and unit tests passed. CodeQL, Android Lint and artifact checks are still pending. Not yet a full CI pass.


## Run #741 quality gates
Android compilation/unit tests passed. CodeQL, Android Lint and artifact uploads remain pending. No full CI pass yet.


## Run #741 security milestone
Android compilation/unit tests and CodeQL have passed. Android Lint and final artifact packaging/upload remain pending. Do not claim full CI until the workflow completes and APK metadata is verified.


## Run #741 quality gates
Android build/unit tests, CodeQL and Android Lint have all passed. Patched source and diagnostics artifacts are being packaged/uploaded; debug APK upload and final workflow conclusion remain pending. Verify the APK artifact before calling the build complete.
