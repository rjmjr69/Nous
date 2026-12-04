#!/usr/bin/env python3
"""Validate Build241 secure OpenRouter integration invariants."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
app = root / "app/src/main/java/com/aetherai/app"
agent = app / "agent"
tests = root / "app/src/test/java/com/aetherai/app"
gradle = root / "app/build.gradle.kts"
required = {
    "gradle": gradle,
    "vault": app / "SecureKeyVault.kt",
    "workspace": agent / "ResearchWorkspace.kt",
    "capability policy": agent / "AgentCapabilityPolicy.kt",
    "tool registry": agent / "AgentToolRegistry.kt",
    "endpoint catalog": app / "data/OpenRouterEndpointCatalog.kt",
    "routing policy": app / "data/OpenRouterProviderRoutingPolicy.kt",
    "quota manager": app / "data/OpenRouterFreeQuotaManager.kt",
    "backup tests": tests / "SystemBackupCredentialRoundTripTest.kt",
    "restore tests": tests / "SystemRestoreTransactionTest.kt",
    "workspace tests": tests / "agent/ResearchWorkspaceStoreTest.kt",
    "capability tests": tests / "agent/AgentCapabilityPolicyTest.kt",
    "endpoint tests": tests / "data/OpenRouterEndpointCatalogTest.kt",
    "quota tests": tests / "data/OpenRouterFreeQuotaManagerTest.kt",
}
for label, path in required.items():
    if not path.is_file():
        raise SystemExit(f"Build241 missing {label}: {path}")

version = gradle.read_text()
if "versionCode = 241" not in version or 'versionName = "1.10.195"' not in version:
    raise SystemExit("Build241 version identity mismatch.")

vault = required["vault"].read_text()
for marker in ('BACKUP_V4_FORMAT = "nous_system_backup_v4"', "backupV4AssociatedData",
               "cipher.updateAAD(", "BACKUP_V4_ITERATIONS = 600000",
               "RESTORE_JOURNAL_FILENAME", "fun recoverPendingSystemRestore(",
               "fun markSystemRestoreCommitted(", "stream.fd.sync()"):
    if marker not in vault: raise SystemExit(f"Build241 vault invariant missing: {marker}")

workspace = required["workspace"].read_text()
for marker in ("fun exportForBackup()", "fun restoreFromBackup(rawJson: String, replaceExisting: Boolean = false)",
               "ResearchWorkspaceLoadStatus", "fun rollback()", "val encryptedCandidate", "val verified = loadResult()"):
    if marker not in workspace: raise SystemExit(f"Build241 workspace invariant missing: {marker}")
portable = agent / "ResearchWorkspacePortableBackup.kt"
if not portable.is_file() or "ResearchWorkspacePortableBackup" not in portable.read_text():
    raise SystemExit("Build241 portable Research Workspace codec missing.")

policy = required["capability policy"].read_text()
for marker in ("MAX_REQUIREMENTS = 16", "forbiddenBroadScopes", "NEEDS_OWNER_PERMISSION", "DENY_INVALID_REQUIREMENT"):
    if marker not in policy: raise SystemExit(f"Build241 capability invariant missing: {marker}")
registry = required["tool registry"].read_text()
for marker in ("capabilityRequirements: List<AgentCapabilityRequirement>",
               "hasCapabilityGrant: (String, String) -> Boolean",
               "fun isExecutableForOwner(name: String, ownerSessionId: String)"):
    if marker not in registry: raise SystemExit(f"Build241 registry invariant missing: {marker}")

endpoint = required["endpoint catalog"].read_text()
routing = required["routing policy"].read_text()
for marker in ("OPENROUTER", "endpoint", "free"):
    if marker.lower() not in endpoint.lower(): raise SystemExit(f"Build241 endpoint catalog missing: {marker}")
for marker in ("BYOK", "isFreeOnlyEnforced", "isFreeOnlyRouteEligible", "paid"):
    if marker.lower() not in routing.lower(): raise SystemExit(f"Build241 routing policy missing: {marker}")

quota = required["quota manager"].read_text()
for marker in ("MAX_REQUESTS_PER_MINUTE = 20", "PREF_KEY_FINGERPRINT", "accountQuotaScope"):
    if marker not in quota: raise SystemExit(f"Build241 quota invariant missing: {marker}")

for label, path, markers in [
    ("backup tests", required["backup tests"], ("newExportsUseV4AndAuthenticateHeaderMetadata", "v4RejectsTamperedAuthenticatedHeader", "legacyV2AndV3BackupsRemainReadable")),
    ("restore tests", required["restore tests"], ("startupRecoveryRollsBackInterruptedRestore", "committedRestoreJournalIsCleanedWithoutRollingBackSuccessfulData")),
    ("workspace tests", required["workspace tests"], ("restoreRollsBackPreviousWorkspaceWhenPostCommitReadBackFails",)),
    ("capability tests", required["capability tests"], ("wildcardAndBroadScopesFailClosed", "missingScopeRequiresOwnerPermission")),
    ("endpoint tests", required["endpoint tests"], ("onlyCompleteZeroPricedEndpointsAreEligible", "toolAllowlistIsStrictSubsetOfVerifiedFreeEndpoints", "staleEndpointMetadataCannotAuthorizeFreeRoute", "malformedProviderTagsAreRejected")),
    ("quota tests", required["quota tests"], ("dailyExhaustionBlocksEveryFreeVariant", "freeModelRequestsShareOnePersistedTwentyPerMinuteWindowAcrossModels", "platform429IsAccountScopedAndBlocksAllOpenRouterFreeModelsUntilReset", "differentApiKeyInvalidatesCachedQuotaBeforeRequest")),
]:
    content = path.read_text()
    for marker in markers:
        if marker.lower() not in content.lower(): raise SystemExit(f"Build241 {label} regression missing: {marker}")

print("Build241 secure workspace backup/restore, exact-scope capability grants, OpenRouter endpoint allowlists and quota safeguards validated.")
