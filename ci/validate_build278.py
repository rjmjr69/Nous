from pathlib import Path
import sys

root = Path(sys.argv[1])

def source(rel):
    path = root / rel
    if not path.is_file():
        raise SystemExit(f"Build278 required source missing: {rel}")
    return path.read_text(encoding="utf-8")

gradle = source("app/build.gradle.kts")
route = source("app/src/main/java/com/aetherai/app/data/QuantumRouteOptimizer.kt")
provider_catalog = source("app/src/main/java/com/aetherai/app/data/ProviderCatalog.kt")
main = source("app/src/main/java/com/aetherai/app/MainActivity.kt")
registry = source("app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt")
approval = source("app/src/main/java/com/aetherai/app/agent/AgentApprovalGrantManager.kt")
policy = source("app/src/main/java/com/aetherai/app/agent/AgentActionAuthorizationEnvelope.kt")
route_tests = source("app/src/test/java/com/aetherai/app/QuantumRouteOptimizerTest.kt")
registry_tests = source("app/src/test/java/com/aetherai/app/agent/AgentToolRegistryTest.kt")

if "versionCode = 278" not in gradle or 'versionName = "1.10.232"' not in gradle:
    raise SystemExit("Build278 version stamp must be 1.10.232 / versionCode 278.")

for token in (
    "private fun isRouteEligible(",
    "provider.requiresApiKey && !telemetry.hasApiKey",
    "OpenRouterModelCatalog.allModels().firstOrNull { it.id == route.model }?.supportsImages == true",
    "ProviderCatalog.supportsImagesForModel(route.providerId, route.model)",
    "selectionMode == RouteSelectionMode.FREE_ONLY || options.freeOnlyMode || !options.allowPaidApi",
    "val recentSuccesses: Int = 0",
    "if (totalCalls == 0)",
    "Locale.ROOT",
    "tokens = route.model.lowercase(Locale.ROOT)",
    "if (primary == null)",
):
    if token not in route:
        raise SystemExit("Build278 route optimizer invariant missing: " + token)
if 'String.format("%.2f"' in route:
    raise SystemExit("Build278 route diagnostics still use the process default locale.")
if "if (telemetry.isLinkedAccount) energy" in route:
    raise SystemExit("A linked identity label must not earn a routing score bonus.")
if "recentSuccesses = providerLiveSuccesses[spec.id] ?: 0" not in main:
    raise SystemExit("Build278 live telemetry still fabricates a successful request.")
if "linkedAccounts.containsKey(spec.id))" in main or "isLinkedAccount = linkedAccounts.containsKey(spec.id)" in main:
    raise SystemExit("A linked identity label must not substitute for provider credentials.")

for token in (
    "import kotlinx.coroutines.CancellationException",
    "risk != AgentActionRisk.READ_ONLY",
    "AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE",
    "spec.cost == CapabilityCost.UNKNOWN",
    "Tool cost is unknown; unpriced tool execution is blocked.",
    "currentRegistration !== registration",
    "dispatchCapability.decision != AgentCapabilityDecision.GRANTED",
    "catch (cancelled: CancellationException)",
    'AgentToolResult(AgentToolResultStatus.FAILED, "Tool execution failed.")',
):
    if token not in registry:
        raise SystemExit("Build278 tool registry invariant missing: " + token)
if "error.message" in registry:
    raise SystemExit("Build278 must not return raw exception messages to the model.")
if "AgentActionRisk.LOCAL_WRITE" not in approval or "AgentActionRisk.LOCAL_WRITE" not in policy:
    raise SystemExit("Build278 local writes are not covered by exact-action approval.")

if "fun supportsImagesForModel(" not in provider_catalog:
    raise SystemExit("Build278 provider catalog lacks conservative model-level image capability.")

for name in (
    "fastestModeExcludesKeylessPrimaryBeforeRanking",
    "imageRequestsExcludeTextOnlyRoutesBeforeRanking",
    "smartFallbackIsDeterministicWhenPrimaryIsIneligible",
    "missingTelemetryDoesNotReceiveSyntheticReliabilityBonus",
    "reasoningTokenMatchingDoesNotTreatPromptAsPro",
    "routeRationaleUsesLocaleIndependentDecimalSeparator",
    "linkedAccountLabelDoesNotSatisfyApiKeyRequirement",
    "providerWideVisionDoesNotAdmitTextOnlyModel",
):
    if name not in route_tests:
        raise SystemExit("Build278 route regression test missing: " + name)

for name in (
    "localWriteRequiresExactOwnerApproval",
    "unknownCostIsBlockedEvenWhenPaidUseWasAuthorized",
    "cancellationIsRethrownAndInternalFailureTextIsSanitized",
    "availabilityRevocationDuringAuthorizationPreventsDispatch",
):
    if name not in registry_tests:
        raise SystemExit("Build278 registry regression test missing: " + name)

if 'implementation("androidx.compose.material3:material3-adaptive' in gradle:
    raise SystemExit("Build278 must not add an adaptive UI dependency.")
print("Build278 source validator passed: credentials, modality, pricing, routing, approval, cancellation, sanitization and dispatch regression invariants.")
