## Build235 run #753 — FULL CI PASSED

- Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed.
- Android compilation and unit tests passed: **59 suites / 288 tests, zero failures, zero errors**.
- CodeQL passed.
- Android Lint passed (advisory findings remain subject to baseline review).
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b` (verified against extracted APK).
- APK, patched source and diagnostics uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build235-debug-APK-run753.zip`
  - `/NOUS/Builds/Source/Build235-patched-source-run753.zip`
  - `/NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip`
- This is a CI-generated debug APK, not release-signed or device-tested.

---

# Build235 Test Report

**Target:** NOUS 1.10.189 / versionCode 235  
**Branch:** feature/build235-capability-aware-task-intake  
**Baseline:** CI-verified Build229

## Tests included
- Build206 CapabilityGapAnalyzer unit tests.
- Capability catalog/registry integration tests.
- Build229 trusted-intent and observation-provenance regression tests.
- Static validator checks catalog, resolver, task-plan diagnostic and paid-use gate.

## CI
Initial run #672 queued at initial report. Do not call verified until patcher, Kotlin compile, full tests, CodeQL, Android Lint and artifact uploads pass.

## Device acceptance
Pending. Debug APK only if generated; no release signing or release publication.


## CI network issue and mitigation
The Build231 run #667 compiled but 13/290 tests failed because Robolectric's `MavenArtifactFetcher` received HTTP 429 from Maven Central while downloading `android-all-instrumented-15-robolectric-12650502-i7.jar`. This is an external test-runtime artifact retrieval failure. The Build235 patch now points Robolectric's supported `robolectric.dependency.repo.url` setting to the public Google Cloud Storage Maven Central mirror and caches the downloaded artifact directory. The mirror is not an officially supported Google product. See https://robolectric.org/configuring/ and https://storage-download.googleapis.com/maven-central/index.html. Run #686 will validate the mitigation.
 

## Run #686 progress
Build227 and Build229 validators passed; Build235 patcher and validator passed; Robolectric runtime cache step completed. Android compile/unit tests are running; no final result claimed yet.


## Cost classification regression
Added `unknownCostIsNotEligibleWithoutAuthorization`. Unknown cost must remain unavailable until explicit owner authorization; missing estimated cost is not proof of a free route. Built-in NOUS-owned research tools explicitly declare FREE.


## Latest authoritative CI attempt — run #711
Run #711 / ID 47273738716 includes the unknown-cost safety changes and added registry regression. Build221–229 patch/validator chain and Build235 patch/validator passed; Android compile/unit tests and security scans remain pending. Earlier run #686 predates the final cost-default changes and is not authoritative.


## Owner-session authorization binding
- Capability resolution now receives the current host-owned owner-session ID from `NousAgentToolRuntime`; the model cannot supply or override it.
- `AgentTaskPlanValidator` evaluates capability readiness for every tool step, not only tools already marked unavailable. This closes the case where a handler exists but the tool has UNKNOWN or PAID cost.
- The registry's `resolveToolCapability` calls the host-owned paid-use authorization callback with the actual owner-session ID, never with a model-selected tool name.
- Regression tests prove an UNKNOWN-cost tool with a registered handler is still blocked without authorization, and a PAID capability becomes ready only when the host callback confirms the current owner session.


## Final owner-session gating regression
Added:
- `planValidatorBlocksUnknownCostToolEvenWhenHandlerExists`
- `planValidatorAllowsPaidCapabilityOnlyWithHostAuthorizedOwnerSession`

The task-plan validator now evaluates the capability resolver for every step and uses only the runtime's host-owned owner-session provider. The model cannot provide a session identity or self-authorize. Latest run #724 includes these changes.


## CI run #751 — latest Build235 attempt

- Run ID 47296238514 / run #751 is active on the latest Build235 branch commit.
- The workflow has entered the cumulative source patch sequence and is applying Build217 notification owner-session hardening. Build229 trusted-intent and Build235 capability-planning patchers/validators still need to complete in this run.
- The previous run #750 was cancelled by the branch concurrency rule when the follow-up workflow-file commit arrived; it is not a product test failure.
- The Build235 validator now explicitly checks that the registry blocks both PAID and UNKNOWN cost before a handler can run unless the host authorization check passes.
- Build235 remains unverified until Android compilation, unit tests, CodeQL, Android Lint and artifact checks all pass.


## Run #751 — source validation complete; Android build running

The cumulative Build227 provenance patcher/validator, Build229 trusted-intent patcher/validator and Build235 capability-aware planning patcher/validator have all passed. Java/Gradle setup, dependency/runtime resolution and Kotlin compatibility repair also passed. Android compilation and unit tests are currently running. CodeQL and Android Lint remain pending. No Build235 full CI pass or APK verification yet.


## Run #751 failure diagnosis and run #753 correction

Run #751 compiled the APK but failed 14 of 288 unit tests. Inspection of the JUnit XML and generated Kotlin source identified the common cause: legacy test-only AgentToolSpec fixtures omitted the new cost field. Build235 correctly defaults an unpriced tool to UNKNOWN and blocks it before handler execution; the fixtures were therefore rejected. This was not a trusted-intent regression and the production default must not be weakened.

The Build235 patcher now explicitly marks the fake tools in AgentTaskCheckpointStoreTest, AgentTaskExecutorTest, AgentTaskPlanValidatorTest and AgentToolRegistryTest as CapabilityCost.FREE. The validator checks every AgentToolSpec in those fixtures has an explicit FREE declaration. The separate capability integration tests still exercise UNKNOWN/PAID default-deny behavior.

- Patcher fix: 709cb0afc0557963faaafe9463a7f4773bd5185e
- Validator fix: c13fa599a8fd2fb1053b14999cf3beb2d25ed77e
- Run #752 was cancelled by concurrency when the validator commit arrived.
- Run #753 (47297757047) is the active verification run. Android compilation/unit tests, CodeQL, Lint and artifact checks are pending.


## Run #753 — Android build and unit tests passed

The corrected Build235 patcher now explicitly labels the legacy fake tools in four agent test classes as FREE, while leaving production UNKNOWN-cost defaults fail-closed. The validator also confirms every AgentToolSpec in those test fixtures has an explicit FREE declaration. The patcher, validator and Android build/unit-test task have all passed in run #753. CodeQL, Android Lint and final artifact uploads are still pending. Test-count details and APK metadata will be added from the diagnostics artifact when the workflow finishes.


Run #753 milestone: Android compilation/unit tests and CodeQL have passed. Android Lint is currently running; APK metadata and final artifact uploads remain pending.
