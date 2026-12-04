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

# Build235 Status — Capability-Aware Task Planning

**Target:** NOUS 1.10.189 / versionCode 235  
**Branch:** `feature/build235-capability-aware-task-intake`  
**Baseline:** Build229 tested source commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`  
**Workflow:** [Run #672](https://github.com/rjmjr69/Nous/actions/runs/47272714550) — queued at initial handoff; verify exact live ID.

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


## CI dependency reliability hardening
- Build231 portability run #667 compiled the APK, but its 290-test suite reported 13 failures caused by Robolectric's external `android-all-instrumented` download receiving HTTP 429 from `repo.maven.apache.org`. The failure stack traces point to `MavenArtifactFetcher`, not Build231 workspace logic.
- Build226 run #666 also compiled but had 2 failing image-provider routing tests; this is a separate branch issue.
- Robolectric documents `robolectric.dependency.repo.url` as the supported runtime artifact repository override: https://robolectric.org/configuring/
- Build235 now switches the runtime artifact URL to the public Google Cloud Storage Maven Central mirror (not an officially supported Google product) and caches `~/.m2/repository/org/robolectric/android-all-instrumented` across CI runs. Source: https://storage-download.googleapis.com/maven-central/index.html
- Corrected workflow run #686 / ID is pending; verify whether the mirror resolves the 429 before treating the mitigation as effective.


## Run #686 progress
- Build227 provenance patch/validator passed.
- Build229 trusted-intent patch/validator passed.
- Build235 capability patch/validator passed.
- Robolectric android-all cache step completed successfully.
- Android APK build and unit tests are now running; CodeQL/Lint/artifact results pending.


## Cost classification hardening
A source review caught that a null `estimatedCostMicros` must not be interpreted as FREE. Build235 now defaults unpriced capabilities to UNKNOWN, explicitly marks the two app-owned public research tools FREE, and adds an UNKNOWN-cost denial test. This preserves the analyzer's rule that unknown-cost capabilities require explicit owner authorization.


## Latest authoritative CI attempt — run #711
- [Run #711](https://github.com/rjmjr69/Nous/actions/runs/47273738716) / ID 47273738716 includes the unknown-cost default, explicit FREE built-ins and new unpriced-tool registry regression.
- Build221–229 patch/validator chain passed; Build235 patcher and validator passed.
- Run is currently in progress through CI environment checks before Android compile/unit tests. Do not use older run #686 as authoritative because it predates the cost-safety refinement.


## Owner-session authorization binding
- Capability resolution now receives the current host-owned owner-session ID from `NousAgentToolRuntime`; the model cannot supply or override it.
- `AgentTaskPlanValidator` evaluates capability readiness for every tool step, not only tools already marked unavailable. This closes the case where a handler exists but the tool has UNKNOWN or PAID cost.
- The registry's `resolveToolCapability` calls the host-owned paid-use authorization callback with the actual owner-session ID, never with a model-selected tool name.
- Regression tests prove an UNKNOWN-cost tool with a registered handler is still blocked without authorization, and a PAID capability becomes ready only when the host callback confirms the current owner session.


## Final owner-session gating revision
- `resolveToolCapability` now accepts the current host-owned owner-session ID and consults `isPaidUseAuthorized(ownerSessionId)`; it no longer passes the tool name to the authorization callback.
- `AgentTaskPlanValidator` evaluates capability readiness for every planned tool step, not just handlerless/unavailable tools.
- Runtime binds the validator to `NousAgentToolRuntime`'s owner-session provider. Models cannot supply the identity.
- Tests cover unknown-cost denial despite a registered handler and explicit paid-use authorization by the host callback.
- Latest authoritative run: [#724](https://github.com/rjmjr69/Nous/actions/runs/47274183717); pending at this update.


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
