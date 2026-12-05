#!/usr/bin/env python3
"""Validate Build248 Free Only fixtures and parity of existing account rejection guards."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
router = (root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt").read_text()
test = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt").read_text()

if 'versionCode = 248' not in g or 'versionName = "1.10.202"' not in g:
    raise SystemExit("Build248 version identity mismatch.")

start = router.index("suspend fun executeWithMetadata")
end = router.index("fun streamExecute", start)
non_stream = router[start:end]
stream = router[end:]
if "route.providerId in providersWithRejectedCredentials" not in non_stream:
    raise SystemExit("Existing non-streaming provider-rejection guard missing.")
if "route.providerId in providersWithRejectedCredentials" not in stream:
    raise SystemExit("Existing streaming provider-rejection guard missing.")

required = (
    "openRouterAllowedProviders = listOf(\"test-free-endpoint-a\")",
    "openRouterAllowedProviders = listOf(\"test-free-endpoint-b\")",
    "openRouterByokDisabledConfirmed = true",
    "freeOnlyMode = true",
    "allowPaidApi = false",
    "openrouter_free_tier_per_minute",
    "upstream_provider_shared_pool",
)
for marker in required:
    if marker not in test:
        raise SystemExit(f"Build248 regression fixture missing: {marker}")

if test.count("options().copy(freeOnlyMode = true, allowPaidApi = false, openRouterByokDisabledConfirmed = true)") != 2:
    raise SystemExit("Build248 must exercise exactly two explicit Free Only router cases.")

print("Build248 existing streaming/non-streaming rejection guards and verified-free Free Only test fixtures validated.")
