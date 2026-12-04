#!/usr/bin/env python3
"""Validate Build237's endpoint-aware OpenRouter Free Only boundary."""
from pathlib import Path
import sys
import re

root = Path(sys.argv[1]).resolve()
paths = {
    "policy": root / "app/src/main/java/com/aetherai/app/data/OpenRouterProviderRoutingPolicy.kt",
    "endpoints": root / "app/src/main/java/com/aetherai/app/data/OpenRouterEndpointCatalog.kt",
    "catalog": root / "app/src/main/java/com/aetherai/app/data/OpenRouterModelCatalog.kt",
    "provider": root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt",
    "types": root / "app/src/main/java/com/aetherai/app/data/AiProvider.kt",
    "activity": root / "app/src/main/java/com/aetherai/app/MainActivity.kt",
    "policy_tests": root / "app/src/test/java/com/aetherai/app/data/OpenRouterProviderRoutingPolicyTest.kt",
    "byok": root / "app/src/main/java/com/aetherai/app/data/OpenRouterByokConfirmation.kt",
    "byok_tests": root / "app/src/test/java/com/aetherai/app/data/OpenRouterByokConfirmationTest.kt",
    "endpoint_tests": root / "app/src/test/java/com/aetherai/app/data/OpenRouterEndpointCatalogTest.kt",
    "router_tests": root / "app/src/test/java/com/aetherai/app/data/QuotaAwareRouterOpenRouterPolicyTest.kt",
    "legacy_router_tests": root / "app/src/test/java/com/aetherai/app/RouterAndExportTest.kt",
    "model_tests": root / "app/src/test/java/com/aetherai/app/data/OpenRouterModelCatalogRoutingTest.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in paths.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build226 {label}: {path}")

policy = paths["policy"].read_text()
for marker in ('fun isFreeOnlyEnforced(options: ChatOptions)', 'fun isFreeOnlyRouteEligible(options: ChatOptions, allowedProviders: List<String>)', '"order", JSONArray(tags)', '"allow_fallbacks", false', '"max_price"', '"prompt", 0.0', '"completion", 0.0', '"request", 0.0', '"image", 0.0'):
    if marker not in policy:
        raise SystemExit(f"Missing endpoint routing policy invariant: {marker}")

endpoints = paths["endpoints"].read_text()
for marker in ("BASE_URL", "MAX_AGE_MILLIS", "fun parse(", "fun freeProviderTagsFor", "fun isVerifiedFree", "supported_parameters"):
    if marker not in endpoints:
        raise SystemExit(f"Missing endpoint catalog feature: {marker}")
catalog = paths["catalog"].read_text()
for marker in ("USER_CATALOG_URL", "output_modalities=all", "fun catalogUrlFor", "fun allModels"):
    if marker not in catalog:
        raise SystemExit(f"Missing authenticated model catalog behavior: {marker}")
if len(re.findall(r"^\s*fun\s+allModels\s*\(", catalog, re.MULTILINE)) != 1:
    raise SystemExit("Expected exactly one allModels catalog method; duplicate overloads are forbidden.")

provider = paths["provider"].read_text()
for marker in ("OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(options)", "OpenRouterProviderRoutingPolicy.isFreeOnlyRouteEligible(options, tags)", "if (!options.openRouterByokDisabledConfirmed)", 'payload.put("provider", providerConfig)', "openRouterToolProviders = route.openRouterToolProviders"):
    if marker not in provider:
        raise SystemExit(f"Missing request/router enforcement: {marker}")
types = paths["types"].read_text()
if "openRouterAllowedProviders: List<String> = emptyList()" not in types or "openRouterToolProviders: List<String> = emptyList()" not in types or "openRouterByokDisabledConfirmed: Boolean = false" not in types:
    raise SystemExit("Route/options do not carry both endpoint allowlists.")

activity = paths["activity"].read_text()
for marker in ("import com.aetherai.app.data.OpenRouterEndpointCatalog", "import com.aetherai.app.data.OpenRouterByokConfirmation", "OpenRouterEndpointCatalog.restore(prefs)", "OpenRouterEndpointCatalog.refresh(modelId, openRouterKey)", "OpenRouterByokConfirmation.isConfirmed(prefs, currentKey)", "openRouterByokDisabledConfirmed = OpenRouterByokConfirmation.isConfirmed", "BYOK safety confirmation", "openRouterAllowedProviders = if (primarySpec.id == \"openrouter\")"):
    if marker not in activity:
        raise SystemExit(f"Missing MainActivity integration: {marker}")

byok = paths["byok"].read_text()
for marker in ("MessageDigest.getInstance(\"SHA-256\")", "fun isConfirmed(", "fun setConfirmed(", "PREF_CONFIRMED_AT", "MAX_AGE_MILLIS = 15L * 60L * 1000L", "age < 0L", "age > MAX_AGE_MILLIS"):
    if marker not in byok:
        raise SystemExit(f"Missing BYOK key-bound confirmation behavior: {marker}")

tests = {
    "policy_tests": ("requestPinsOnlyVerifiedProvidersAndDisablesFallbacks", "paidAuthorizationAndFreeOnlyPreferenceRemainSeparate", "freeOnlyRouteRequiresOwnerConfirmedByokExclusion"),
    "byok_tests": ("confirmationIsBoundToTheExactApiKey", "expiredConfirmationIsRejectedAndCleared", "clockRollbackInvalidatesConfirmation", "confirmationCanBeRevokedAndDoesNotStoreTheRawKey"),
    "endpoint_tests": ("onlyCompleteZeroPricedEndpointsAreEligible", "toolAllowlistIsStrictSubsetOfVerifiedFreeEndpoints", "staleEndpointMetadataCannotAuthorizeFreeRoute"),
    "router_tests": ("freeOnlyRejectsModelLevelFreeRouteWithoutVerifiedEndpointAllowlist", "paidAuthorizationOffStillRequiresEndpointAllowlistWhenFreeOnlySwitchIsOff"),
    "model_tests": ("authenticatedCatalogUsesKeyScopedUserEndpoint", "publicCatalogIsUsedWithoutAnApiKey"),
}
for label, markers in tests.items():
    content = paths[label].read_text()
    for marker in markers:
        if marker not in content:
            raise SystemExit(f"Missing Build226 regression test: {marker}")

legacy_tests = paths["legacy_router_tests"].read_text()
if legacy_tests.count('openRouterAllowedProviders = listOf("free-test")') < 2:
    raise SystemExit("Legacy OpenRouter fallback fixtures must provide verified endpoint allowlists.")
if legacy_tests.count("openRouterByokDisabledConfirmed = true") < 2:
    raise SystemExit("OpenRouter fallback tests must model the explicit owner BYOK confirmation gate.")
byok_test_source = paths["byok_tests"].read_text()
if "@Config(sdk = [35])" not in byok_test_source:
    raise SystemExit("Robolectric BYOK tests must target the highest supported SDK in this project (API 35).")

version = paths["gradle"].read_text()
if "versionCode = 237" not in version or 'versionName = "1.10.191"' not in version:
    raise SystemExit("Build226 version mismatch")
print("Build226 endpoint-aware catalog, strict paid-authorization boundary, tests and version validated.")
