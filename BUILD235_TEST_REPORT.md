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
