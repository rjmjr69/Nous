#!/usr/bin/env python3
"""Validate Build242 secure OpenRouter integration invariants."""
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
        raise SystemExit(f"Build242 missing {label}: {path}")

version = gradle.read_text()
if "versionCode = 242" not in version or 'versionName = "1.10.196"' not in version:
    raise SystemExit("Build242 version identity mismatch.")

vault = required["vault"].read_text()
for marker in ('BACKUP_V4_FORMAT = "nous_system_backup_v4"', "backupV4AssociatedData",
               "cipher.updateAAD(", "BACKUP_V4_ITERATIONS = 600000",
               "RESTORE_JOURNAL_FILENAME", "fun recoverPendingSystemRestore(",
               "fun markSystemRestoreCommitted(", "stream.fd.sync()"):
    if marker not in vault: raise SystemExit(f"Build242 vault invariant missing: {marker}")

workspace = required["workspace"].read_text()
for marker in ("fun exportForBackup()", "fun restoreFromBackup(rawJson: String, replaceExisting: Boolean = false)",
               "ResearchWorkspaceLoadStatus", "fun rollback()", "val encryptedCandidate", "val verified = loadResult()"):
    if marker not in workspace: raise SystemExit(f"Build242 workspace invariant missing: {marker}")

policy = required["capability policy"].read_text()
for marker in ("MAX_REQUIREMENTS = 16", "forbiddenBroadScopes", "NEEDS_OWNER_PERMISSION", "DENY_INVALID_REQUIREMENT"):
    if marker not in policy: raise SystemExit(f"Build242 capability invariant missing: {marker}")
registry = required["tool registry"].read_text()
for marker in ("capabilityRequirements: List<AgentCapabilityRequirement>",
               "hasCapabilityGrant: (String, String) -> Boolean",
               "fun isExecutableForOwner(name: String, ownerSessionId: String)"):
    if marker not in registry: raise SystemExit(f"Build242 registry invariant missing: {marker}")

endpoint = required["endpoint catalog"].read_text()
routing = required["routing policy"].read_text()
for marker in ("OPENROUTER", "endpoint", "free"):
    if marker.lower() not in endpoint.lower(): raise SystemExit(f"Build242 endpoint catalog missing: {marker}")
for marker in ("BYOK", "isFreeOnlyEnforced", "isFreeOnlyRouteEligible", "paid"):
    if marker.lower() not in routing.lower(): raise SystemExit(f"Build242 routing policy missing: {marker}")

quota = required["quota manager"].read_text()
for marker in ("MAX_REQUESTS_PER_MINUTE = 20", "PREF_KEY_FINGERPRINT", "accountQuotaScope"):
    if marker not in quota: raise SystemExit(f"Build242 quota invariant missing: {marker}")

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
        if marker.lower() not in content.lower(): raise SystemExit(f"Build242 {label} regression missing: {marker}")

print("Build242 inherited Build241 security and OpenRouter invariants validated.")


# Build242 optional local-runtime distribution invariants.
app_root = root / "app"
local_provider = (app_root / "src/main/java/com/aetherai/app/data/LocalDeviceProvider.kt").read_text()
local_test_path = app_root / "src/test/java/com/aetherai/app/LocalDeviceProviderTest.kt"
full = app_root / "src/full/java/com/aetherai/app/data/LocalEngineHolder.kt"
lite = app_root / "src/lite/java/com/aetherai/app/data/LocalEngineHolder.kt"
manifest = (app_root / "src/main/AndroidManifest.xml").read_text()
main_strings = (app_root / "src/main/res/values/strings.xml").read_text()
lite_strings = (app_root / "src/lite/res/values/strings.xml").read_text()
local_gradle = gradle.read_text()

for marker in ('flavorDimensions += "localRuntime"', 'create("full")', 'create("lite")',
               'applicationIdSuffix = ".lite"', 'versionNameSuffix = "-lite"',
               'add("fullImplementation", "com.google.ai.edge.litertlm:litertlm-android:0.19.1")'):
    if marker not in local_gradle:
        raise SystemExit(f"Build242 Gradle flavor invariant missing: {marker}")
if 'implementation("com.google.ai.edge.litertlm:litertlm-android:0.19.1")' in local_gradle:
    raise SystemExit("Build242 LiteRT-LM must not remain on shared implementation.")
if "com.google.ai.edge.litertlm" in local_provider:
    raise SystemExit("Build242 shared LocalDeviceProvider leaks LiteRT-LM compile-time imports.")
for marker in ("interface LocalInferenceSession", "LocalEngineHolder.isAvailable",
               "List<LocalAcceleratorMode>", "session.streamReply(promptText, options.systemPrompt)"):
    if marker not in local_provider:
        raise SystemExit(f"Build242 shared provider abstraction missing: {marker}")
if "* trying the requested hardware accelerator" in local_provider:
    raise SystemExit("Build242 provider extraction left an orphaned comment.")
if not full.is_file() or not lite.is_file():
    raise SystemExit("Build242 Full and Lite LocalEngineHolder implementations are required.")
full_text = full.read_text()
lite_text = lite.read_text()
for marker in ("com.google.ai.edge.litertlm", "val isAvailable: Boolean = true",
               "EngineConfig", "Backend.NPU", "Backend.GPU", "Backend.CPU"):
    if marker not in full_text:
        raise SystemExit(f"Build242 Full runtime missing: {marker}")
for marker in ("val isAvailable: Boolean = false", "NOUS Lite", "full NOUS APK",
               "MODEL_OR_SERVICE_UNAVAILABLE"):
    if marker not in lite_text:
        raise SystemExit(f"Build242 Lite fail-closed adapter missing: {marker}")
if "com.google.ai.edge.litertlm" in lite_text:
    raise SystemExit("Build242 Lite flavor references LiteRT-LM classes.")

if not local_test_path.is_file():
    raise SystemExit("Build242 LocalDeviceProviderTest missing.")
local_test = local_test_path.read_text()
for marker in ("localRuntimeAvailabilityMatchesFlavorImplementation",
               "LocalEngineHolder.isAvailable", "LocalDeviceProvider(",
               "provider.displayName.contains", "listOf(LocalAcceleratorMode.NPU"):
    if marker not in local_test:
        raise SystemExit(f"Build242 local runtime regression missing: {marker}")
if 'android:label="@string/app_name"' not in manifest:
    raise SystemExit("Build242 manifest app label is not flavor-overridable.")
if 'name="app_name">NOUS<' not in main_strings or 'name="app_name">NOUS Lite<' not in lite_strings:
    raise SystemExit("Build242 Full and Lite app labels are not configured.")

print("Build242 Full/Lite runtime separation, inherited Build241 security and OpenRouter safeguards validated.")
