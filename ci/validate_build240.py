#!/usr/bin/env python3
"""Validate Build235 capability catalog, resolver, task-plan diagnostics and Build229 intent continuity."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
main = root / "app/src/main/java/com/aetherai/app/agent"
tests = root / "app/src/test/java/com/aetherai/app/agent"
required = {
    "capability": main / "CapabilityManager.kt",
    "registry": main / "AgentToolRegistry.kt",
    "plan": main / "AgentTaskPlan.kt",
    "intent": main / "AgentTrustedIntent.kt",
    "intent_tests": tests / "AgentTrustedIntentTest.kt",
    "capability_tests": tests / "CapabilityGapAnalyzerTest.kt",
    "catalog_tests": tests / "CapabilityCatalogIntegrationTest.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in required.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build235 {label}: {path}")

cap = required["capability"].read_text()
for marker in ("class CapabilityGapAnalyzer", "enum class CapabilityState",
               "enum class CapabilityCost", "enum class CapabilityResolutionKind",
               "paidUseAuthorized: Boolean = false", "BLOCKED_BY_POLICY_OR_LAW"):
    if marker not in cap:
        raise SystemExit(f"Missing capability safety invariant: {marker}")

runtime = (root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt").read_text()
registry = required["registry"].read_text()
if "estimatedCostMicros == null -> CapabilityCost.UNKNOWN" not in (root / "app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt").read_text():
    raise SystemExit("Unpriced capabilities must default to UNKNOWN, never FREE.")
if "spec.cost in setOf(CapabilityCost.PAID, CapabilityCost.UNKNOWN)" not in registry:
    raise SystemExit("Registry execution must block PAID and UNKNOWN tools before handler invocation unless host authorization is valid.")

for filename in ("AgentTaskCheckpointStoreTest.kt", "AgentTaskExecutorTest.kt",
                 "AgentTaskPlanValidatorTest.kt", "AgentToolRegistryTest.kt"):
    test_text = (tests / filename).read_text()
    if test_text.count("AgentToolSpec(") != test_text.count("cost = CapabilityCost.FREE"):
        raise SystemExit(f"{filename}: fake test tools must explicitly declare FREE; production UNKNOWN default must remain fail-closed.")

if runtime.count("cost = CapabilityCost.FREE") < 2:
    raise SystemExit("Both built-in NOUS research tools must explicitly declare FREE cost.")
for marker in ("fun capabilityCatalog():", "fun resolveCapability(", "fun resolveToolCapability(",
               "requiredConnections", "requiredPermissions", "CapabilityState.NEEDS_IMPLEMENTATION",
               "CapabilityState.BLOCKED_BY_POLICY_OR_LAW"):
    if marker not in registry:
        raise SystemExit(f"Missing registry capability integration: {marker}")

plan = required["plan"].read_text()
if "registry.resolveToolCapability(spec, ownerSessionIdProvider())" not in plan or "resolution.explanation" not in plan:
    raise SystemExit("Task-plan validator does not surface the deterministic capability gap with owner-session context.")
if "ownerSessionIdProvider: () -> String" not in plan:
    raise SystemExit("Task-plan validator does not receive the current owner session.")
runtime = (root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt").read_text()
if "ownerSessionIdProvider = ownerSessionId" not in runtime:
    raise SystemExit("Runtime does not bind capability validation to the host owner-session provider.")

cap_tests = required["capability_tests"].read_text()
for marker in ("paidCapabilityIsExcludedUnlessExplicitlyAuthorized", "blockedRouteIsNeverSelectedAsAlternative",
               "missingConnectionIsNotMisclassifiedAsMissingImplementation", "unknownCostIsNotEligibleWithoutAuthorization"):
    if marker not in cap_tests:
        raise SystemExit(f"Missing capability-gap regression: {marker}")

catalog_tests = required["catalog_tests"].read_text()
for marker in ("catalogReflectsToolAvailabilityRiskCostAndPrerequisites",
               "planValidatorExplainsMissingConnectionThroughCapabilityResolver",
               "paidCapabilityIsNotReportedReadyWithoutExplicitAuthorization",
               "handlerlessAvailableToolIsClassifiedAsNeedsImplementation", "unpricedToolDefaultsToUnknownAndRequiresOwnerAuthorization",
               "planValidatorBlocksUnknownCostToolEvenWhenHandlerExists",
               "planValidatorAllowsPaidCapabilityOnlyWithHostAuthorizedOwnerSession"):
    if marker not in catalog_tests:
        raise SystemExit(f"Missing registry integration test: {marker}")

intent = required["intent"].read_text()
if "class AgentTrustedTaskIntent" not in intent:
    raise SystemExit("Build229 trusted-intent protection was not preserved.")
intent_tests = required["intent_tests"].read_text()
if "trustedIntentMatchesOriginalAndRejectsGoalDrift" not in intent_tests:
    raise SystemExit("Build229 intent regression tests were not preserved.")

version = required["gradle"].read_text()
if 'robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2' not in version:
    raise SystemExit("Robolectric CI runtime repository mirror is not configured.")
if "versionCode = 240" not in version or 'versionName = "1.10.194"' not in version:
    raise SystemExit("Build240 version mismatch.")
print("Build235 capability catalog, resolver, task-plan integration and Build229 trusted-intent continuity validated.")

# Build240 exact-scope and transaction-specific invariants.
policy = root / "app/src/main/java/com/aetherai/app/agent/AgentCapabilityPolicy.kt"
policy_tests = root / "app/src/test/java/com/aetherai/app/agent/AgentCapabilityPolicyTest.kt"
store = root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt"
store_tests = root / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspaceStoreTest.kt"
vault = root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
for label, path in (("exact-scope policy", policy), ("exact-scope tests", policy_tests),
                    ("workspace store", store), ("workspace tests", store_tests),
                    ("vault", vault), ("restore UI", activity)):
    if not path.is_file():
        raise SystemExit(f"Missing Build240 {label}: {path}")
for marker in ("MAX_REQUIREMENTS = 16", "forbiddenBroadScopes", "fun evaluate(",
               "NEEDS_OWNER_PERMISSION", "DENY_INVALID_REQUIREMENT"):
    if marker not in policy.read_text():
        raise SystemExit(f"Missing Build240 capability policy invariant: {marker}")
for marker in ("exactGrantedScopesAreAccepted", "missingScopeRequiresOwnerPermission",
               "wildcardAndBroadScopesFailClosed", "missingRationaleAndDuplicateScopesFailClosed",
               "requirementCountIsBounded"):
    if marker not in policy_tests.read_text():
        raise SystemExit(f"Missing Build240 permission regression: {marker}")
registry = (root / "app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt").read_text()
for marker in ("capabilityRequirements: List<AgentCapabilityRequirement>",
               "hasCapabilityGrant: (String, String) -> Boolean",
               "fun isExecutableForOwner(name: String, ownerSessionId: String)",
               "AgentCapabilityPolicy.evaluate(spec.capabilityRequirements)"):
    if marker not in registry:
        raise SystemExit(f"Missing host-owned capability enforcement: {marker}")
for marker in ("fun restoreFromBackup(rawJson: String, replaceExisting: Boolean = false)",
               "fun rollback(): Boolean", "val encryptedCandidate", "val verified = loadResult()"):
    if marker not in store.read_text():
        raise SystemExit(f"Missing transactional restore safeguard: {marker}")
if "restoreRollsBackPreviousWorkspaceWhenPostCommitReadBackFails" not in store_tests.read_text():
    raise SystemExit("Missing post-commit restore rollback regression.")
for marker in ("restoreResearchWorkspaceSelected", "restoreResearchWorkspaceReplaceConfirmed",
               "Research Workspace (projects, tasks and evidence)",
               "replaceExistingResearchWorkspace = restoreResearchWorkspaceReplaceConfirmed"):
    if marker not in activity.read_text():
        raise SystemExit(f"Missing owner-visible workspace restore consent: {marker}")
for marker in ('BACKUP_V4_FORMAT = "nous_system_backup_v4"', "backupV4AssociatedData",
               "cipher.updateAAD(", "BACKUP_V4_ITERATIONS = 600000", "BACKUP_V4_MIN_ITERATIONS = 310000",
               "BACKUP_V4_MAX_ITERATIONS = 600000", "require(cleanPass.length >= 20)"):
    if marker not in vault.read_text():
        raise SystemExit(f"Missing authenticated v4 envelope invariant: {marker}")
backup_tests = root / "app/src/test/java/com/aetherai/app/SystemBackupCredentialRoundTripTest.kt"
for marker in ("newExportsUseV4AndAuthenticateHeaderMetadata", "v4RejectsTamperedAuthenticatedHeader",
               "v4RejectsKdfParametersOutsideBoundsBeforeDerivation", "legacyV2AndV3BackupsRemainReadable"):
    if marker not in backup_tests.read_text():
        raise SystemExit(f"Missing Build240 authenticated backup regression: {marker}")
print("Build240 exact-scope owner authorization, rollback, explicit replacement and authenticated v4 envelope validated.")

rollback_test = root / "app/src/test/java/com/aetherai/app/SystemRestoreTransactionTest.kt"
for label, path in (("rollback test", rollback_test),):
    if not path.is_file():
        raise SystemExit(f"Missing Build240 {label}: {path}")
for marker in ("data class SystemRestoreRollbackSnapshot", "captureSystemRestoreRollbackSnapshot(",
               "rollbackSystemRestore(", "nous_research_workspace", "nous_triggers_v1"):
    if marker not in vault.read_text():
        raise SystemExit(f"Missing multi-category rollback invariant: {marker}")
for marker in ("rollbackStorageSnapshot", "restoreMutationStarted", "all selected categories were rolled back",
               "rollbackUiSnapshot", "rollbackSystemRestore(context, store, rollbackStorageSnapshot)"):
    if marker not in activity.read_text():
        raise SystemExit(f"Missing restore transaction integration: {marker}")
for marker in ("rollbackRestoresExactPreferencesAndRemovesOnlyNewConversations",
               "rollbackSystemRestore(context, store, snapshot)"):
    if marker not in rollback_test.read_text():
        raise SystemExit(f"Missing restore rollback regression: {marker}")
for marker in ("NousTriggerEngine.loadRules(context)", "NousTriggerEngine.loadPendingActions(context)",
               "NousSkillPackEngine.loadConnectorToken(context, connectorId)"):
    if marker not in vault.read_text():
        raise SystemExit(f"Missing post-restore verification: {marker}")

for marker in ("RESTORE_JOURNAL_FILENAME", "RESTORE_JOURNAL_COMMIT_FILENAME",
               "RESTORE_JOURNAL_PURPOSE", "fun markSystemRestoreCommitted(",
               "fun recoverPendingSystemRestore(", "stream.fd.sync()",
               "system_restore_transaction_v1"):
    if marker not in vault.read_text():
        raise SystemExit(f"Missing durable restore-journal invariant: {marker}")
for marker in ("startupRecoveryRollsBackInterruptedRestore",
               "committedRestoreJournalIsCleanedWithoutRollingBackSuccessfulData",
               "committedRestoreKeepsCommitMarkerWhenJournalCleanupFails",
               "rollbackRestoresExactPreferencesAndRemovesOnlyNewConversations"):
    if marker not in rollback_test.read_text():
        raise SystemExit(f"Missing durable restore-journal regression: {marker}")
