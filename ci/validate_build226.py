#!/usr/bin/env python3
"""Validate Build226's endpoint-aware OpenRouter Free Only boundary."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
paths = {
    "policy": root / "app/src/main/java/com/aetherai/app/data/OpenRouterProviderRoutingPolicy.kt",
    "endpoints": root / "app/src/main/java/com/aetherai/app/data/OpenRouterEndpointCatalog.kt",
    "catalog": root / "app/src/main/java/com/aetherai/app/data/OpenRouterModelCatalog.kt",
    "provider": root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt",
    "types": root / "app/src/main/java/com/aetherai/app/data/AiProvider.kt",
    "activity": root / "app/src/main/java/com/aetherai/app/MainActivity.kt",
    "policy_tests": root / "app/src/test/java/com/aetherai/app/OpenRouterProviderRoutingPolicyTest.kt",
    "endpoint_tests": root / "app/src/test/java/com/aetherai/app/OpenRouterEndpointCatalogTest.kt",
    "router_tests": root / "app/src/test/java/com/aetherai/app/data/QuotaAwareRouterOpenRouterPolicyTest.kt",
    "model_tests": root / "app/src/test/java/com/aetherai/app/OpenRouterModelCatalogTest.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in paths.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build226 {label}: {path}")

policy = paths["policy"].read_text()
for marker in ('setOf("prompt", "completion", "request", "image")', '"allow_fallbacks", false',
               '"require_parameters", requireParameters', '"max_price"', '"prompt", 0.0',
               '"completion", 0.0', '"request", 0.0', '"image", 0.0'):
    if marker not in policy:
        raise SystemExit(f"Missing Free Only invariant: {marker}")
if "): List<String> = emptyList()" in policy or "fun freeOnlyProviderConfig(allowedTags: List<String>): JSONObject? = null" in policy:
    raise SystemExit("Build226 policy stub remains.")

endpoints = paths["endpoints"].read_text()
for marker in ("/endpoints", "provider_name", "supported_parameters", "MAX_AGE_MILLIS", "freeProviderTagsFor"):
    if marker not in endpoints:
        raise SystemExit(f"Missing endpoint catalog feature: {marker}")
catalog = paths["catalog"].read_text()
for marker in ("/api/v1/models/user", "output_modalities=all", "context_length", "supported_parameters"):
    if marker not in catalog:
        raise SystemExit(f"Missing key-scoped model catalog metadata: {marker}")

provider = paths["provider"].read_text()
for marker in ("options.freeOnlyMode || !options.allowPaidApi", "route.openRouterAllowedProviders.isNotEmpty()",
               "route.openRouterToolProviders", 'payload.put("provider", providerConfig)', "Paid fallback remains blocked"):
    if marker not in provider:
        raise SystemExit(f"Missing request/router enforcement: {marker}")
types = paths["types"].read_text()
if "openRouterAllowedProviders: List<String> = emptyList()" not in types or "openRouterToolProviders: List<String> = emptyList()" not in types:
    raise SystemExit("Route/options do not carry both endpoint allowlists.")

activity = paths["activity"].read_text()
for marker in ("OpenRouterEndpointCatalog.restore(prefs)", "OpenRouterEndpointCatalog.refresh(modelId, openRouterKey)",
               "verified free endpoints", "enforceOpenRouterFreeOnly = freeOnlyMode || guestMode || !allowPaidApi"):
    if marker not in activity:
        raise SystemExit(f"Missing MainActivity integration: {marker}")

tests = {
    "policy_tests": ("onlyCompleteZeroPricedEndpointsAreEligible", "nonToolRequestsDoNotRequireParameterConstraint"),
    "endpoint_tests": ("onlyFreshEndpointMetadataCanAuthorizeFreeProviderTags",),
    "router_tests": ("freeOnlyRejectsModelLevelFreeRouteWithoutVerifiedEndpointAllowlist",
                     "paidToggleOffStillRequiresVerifiedEndpointAllowlistWhenFreeOnlySwitchIsOff"),
    "model_tests": ("authenticatedCatalogUsesKeyScopedUserEndpoint",),
}
for label, markers in tests.items():
    content = paths[label].read_text()
    for marker in markers:
        if marker not in content:
            raise SystemExit(f"Missing Build226 regression test: {marker}")

version = paths["gradle"].read_text()
if "versionCode = 226" not in version or 'versionName = "1.10.180"' not in version:
    raise SystemExit("Build226 version mismatch")
print("Build226 endpoint-aware catalog, strict paid-authorization boundary, tests and version validated.")
