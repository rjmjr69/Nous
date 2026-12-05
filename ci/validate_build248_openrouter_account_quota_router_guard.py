#!/usr/bin/env python3
"""Validate Build248 account-scoped provider guard and Free Only regression fixtures."""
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
guard = "if (route.providerId in providersWithRejectedCredentials) continue"
if non_stream.count(guard) != 1:
    raise SystemExit("Build248 non-streaming account/provider rejection guard missing or duplicated.")

stream_start = router.index("fun streamExecute")
stream_body = router[stream_start:]
if guard not in stream_body:
    raise SystemExit("Existing streaming provider-rejection guard unexpectedly missing.")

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

print("Build248 non-streaming account guard, streaming parity and verified-free Free Only test fixtures validated.")
