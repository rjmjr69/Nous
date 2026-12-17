# Unified Capability Execution Bridge Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Route a freshly revalidated READY built-in capability through NOUS's existing trusted task executor and return verified task outcomes.

**Architecture:** Add a narrow bridge between `UnifiedCapabilityCatalog` and `AgentTaskExecutor`. The bridge permits only an exact current built-in native device tool from `AgentToolRegistry`; all approval, idempotency, cancellation and execution remain in existing authorities.

**Tech Stack:** Kotlin, Android app module, JUnit 4, kotlinx-coroutines-test/runBlocking patterns already used by the agent package.

**Spec:** `docs/superpowers/specs/2026-12-17-unified-capability-execution-bridge-design.md`

## Global Constraints

- Reuse `CapabilityGapAnalyzer`, `AgentToolRegistry`, `AgentTaskPlanValidator`, `AgentTaskExecutor` and `NousAgentToolRuntime`.
- Do not add dependencies or a parallel authorization/execution system.
- Do not execute provider, remote MCP/A2A, AppFunctions or arbitrary connected-service descriptors through the initial built-in adapter.
- Owner-only execution, guest isolation, Free Only, fail-closed behavior and durable idempotency remain mandatory.
- The caller must supply a result verifier; model text is not proof of completion.
- Keep Full/Lite build parity and all existing test contracts.

## Review Focus

- Capability metadata becomes stale between planning and dispatch: refuse before handler invocation.
- The resolver chooses a different matching descriptor than the caller requested: refuse exact-ID mismatch.
- A remote or non-native descriptor appears READY: refuse because no adapter is registered.
- Owner access is revoked between catalog creation and dispatch: refuse through the live registry check.
- The handler returns success but independent verification fails: preserve the task executor's failure/partial semantics.

---

### Task 1: Define execution outcome and bridge contract

**Files:**
- Create: `AetherAI/app/src/main/java/com/aetherai/app/agent/UnifiedCapabilityExecutionBridge.kt`
- Test: `AetherAI/app/src/test/java/com/aetherai/app/agent/UnifiedCapabilityExecutionBridgeTest.kt`

**Interfaces:**
- `CapabilityExecutionOutcome(resolution: CapabilityResolution, execution: AgentTaskExecutionResult? = null, refusalReason: String? = null)`
- `UnifiedCapabilityExecutionBridge(catalogProvider: () -> CapabilityCatalogSnapshot, registry: AgentToolRegistry, taskExecutor: AgentTaskExecutor)`
- `resolve(requirement: CapabilityRequirement): CapabilityResolution`
- `suspend executeSelected(requirement, capabilityId, arguments, ownerSessionId, taskId, stepId, intent, approvalRequester, resultVerifier, trustedIntent?, onEvent): CapabilityExecutionOutcome`

- [ ] Write tests for successful verified built-in execution, stale registry metadata, exact-ID mismatch, unsupported remote descriptor and inactive owner.
- [ ] Run the focused test class and confirm each new test fails for the intended missing bridge behavior.
- [ ] Implement the minimal bridge. Re-resolve from the live snapshot, require exact ID and exact current registry descriptor equality, enforce BUILT_IN_TOOL/NATIVE/DEVICE/BUILT_IN, call `isExecutableForOwner`, validate arguments, and delegate one step to `AgentTaskExecutor`.
- [ ] Run the focused test class and existing agent package tests.
- [ ] Commit the bridge and tests together.

### Task 2: Expose the bridge through the app-owned runtime

**Files:**
- Modify: `AetherAI/app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt`
- Test: `AetherAI/app/src/test/java/com/aetherai/app/agent/UnifiedCapabilityExecutionBridgeTest.kt` and existing runtime-focused tests as appropriate.

**Interfaces:**
- Add a host-owned `suspend executeCapability(...): CapabilityExecutionOutcome` method.
- The runtime supplies `capabilityCatalogSnapshot()`, the current owner session, `approvalInboxController.requestApproval`, and the existing task executor.
- Caller supplies task/step IDs, intent, arguments and independent result verifier.

- [ ] Add tests proving owner lock/guest state cannot bypass the runtime gate and the approval inbox remains the only approval requester.
- [ ] Run the focused tests and observe the expected failure before implementation.
- [ ] Implement the runtime wrapper without creating a second registry or executor.
- [ ] Run the focused tests and the existing NousAgentToolRuntime/agent tests.
- [ ] Commit the runtime integration and tests.

### Task 3: Validate the complete Android variants and update project records

**Files:**
- Modify: `docs/ACTIVE_HANDOFF.md`
- Modify: `docs/agent-state.json`
- Modify: `docs/ROADMAP.md`
- Modify: `AetherAI/BUILD380_CHANGELOG.md`

- [ ] Run Full/Lite unit tests, lint, R8, Debug/Release APK assembly, size budgets, SBOM/OSV and process-death/no-replay on the exact final code SHA.
- [ ] Inspect failures and fix the product/test issue; do not weaken existing assertions or report stale evidence.
- [ ] Update the state ledger with exact run IDs, commit SHA, artifact IDs and one next executable action.
- [ ] Verify docs hygiene and continuity on the final documentation SHA.
- [ ] Request an independent code review before merge.
- [ ] Keep PR #210 release validation independent; do not merge either workstream based on stale or cross-branch checks.

## Execution Notes

The current tool session can update GitHub repository objects and trigger CI but does not have a checked-out local Android/Gradle workspace. If local test execution is unavailable, record that limitation and use exact-head GitHub Actions as the executable verification gate; do not claim an observed local RED run. Tests must be authored before the production bridge implementation.


### Task 4: Add the first Android intent interoperability adapter

**Files:**
- Create: AetherAI/app/src/main/java/com/aetherai/app/agent/AndroidIntentCapabilityAdapter.kt
- Modify: AetherAI/app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt
- Test: AetherAI/app/src/test/java/com/aetherai/app/agent/AndroidIntentCapabilityAdapterTest.kt
- Design: docs/superpowers/specs/2026-12-17-android-intent-capability-adapter-design.md

- [x] Add tests first for free/read-only registry descriptors, Maps query validation, dialer normalization, exact action verification and launcher failure.
- [x] Implement Maps, dialer (ACTION_DIAL only) and Clock alarm-list adapters using injected app-owned launch functions.
- [x] Register the adapters in NousAgentToolRuntime and extend read-only task result verification.
- [x] Update handoff, roadmap, agent-state and changelog.
- [ ] Run exact-head Full/Lite unit tests, lint, R8 and process-death after PR #210 is merged and this stacked PR targets main.
- [ ] Verify Maps/dialer/Clock handoffs on the owner's Android device.
- [ ] Only then extend the adapter set to Sharesheet and allowlisted installed-app launch, with separate data-egress and approval tests.

**Execution note:** tests were committed before production code. No local Gradle checkout is available in this session, and PR #221 targets the PR #210 feature branch; the repository build workflow only runs for pull requests targeting main. The new Android tests therefore remain unverified until the stack is retargeted to main.


### Task 5: Add just-in-time Android permission readiness policy

**Files:**
- Create: AetherAI/app/src/main/java/com/aetherai/app/data/AndroidCapabilityReadinessResolver.kt
- Test: AetherAI/app/src/test/java/com/aetherai/app/data/AndroidCapabilityReadinessResolverTest.kt
- Design: docs/superpowers/specs/2026-12-17-android-permission-readiness-design.md

- [x] Specify pure tests for manifest declaration, runtime grant, special settings, system-bound service, user-selected URI and minimum API state.
- [x] Implement immutable AndroidCapabilityAccessSnapshot and pure AndroidCapabilityReadinessResolver.
- [x] Keep Android readiness separate from owner grants and the trusted execution registry.
- [ ] Add a host snapshot provider that reads current package/runtime/special-access state without requesting anything.
- [ ] Connect task-time readiness results to a single contextual permission explanation in the minimal GUI.
- [ ] Add instrumentation tests for notification listener, accessibility, unknown-source package install and selected document URI state.
- [ ] Audit every manifest permission against actual code usage and distribution policy before removing or retaining it.


### Task 6: Supply live Android prerequisite state

**Files:**
- Create: `AetherAI/app/src/main/java/com/aetherai/app/data/AndroidCapabilityAccessSnapshotProvider.kt`
- Test: `AetherAI/app/src/test/java/com/aetherai/app/data/AndroidCapabilityAccessSnapshotProviderTest.kt`
- Modify: `AetherAI/app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt`

- [x] Read declared/granted permissions without prompting.
- [x] Detect enabled notification listener, accessibility service and install-from-this-source special access.
- [x] Detect whether any persisted owner-selected URI grant exists, without treating it as authorization for a specific URI.
- [x] Expose one-capability readiness from the app-owned runtime.
- [ ] Wire readiness to task-time contextual GUI and exact permission request actions.
- [ ] Add instrumentation tests for platform Settings state and persisted URI grant revocation.
- [ ] Audit manifest declarations against shipped feature usage and store-distribution policy.


### Task 7: Validate the stacked PR against main

- [x] Retarget PR #221 to main so repository Android CI and process-death workflows are eligible to run.
- [x] Docs hygiene passed at `28ed38d` (run `50116823221`).
- [ ] Trigger exact-head Full/Lite CI and process-death with the next branch synchronization commit.
- [ ] Repair any Kotlin compile, unit test, lint, R8 or size regression on the exact head.
- [ ] Keep PR #210 release validation and PR #221 feature validation clearly distinguished.
