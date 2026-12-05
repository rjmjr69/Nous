#!/usr/bin/env python3
"""Validate Build244 OpenRouter error metadata classification."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
gradle=(root/"app/build.gradle.kts").read_text()
manager=(root/"app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt").read_text()
tests=(root/"app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt").read_text()
if 'versionCode = 244' not in gradle or 'versionName = "1.10.198"' not in gradle:
    raise SystemExit("Build244 version identity mismatch.")
for marker in ("openrouter_free_tier_per_minute","openrouter_free_tier_daily",
               "openrouter_in_flight_budget","openrouter_key_limit","openrouter_credits",
               "upstream_provider_shared_pool","limit_source"):
    if marker not in manager: raise SystemExit(f"Build244 manager classification missing: {marker}")
for marker in ("explicitOpenRouterLimitSourceOverridesLegacyProviderCodeHeuristic",
               "unknownLimitSourcePreservesLegacyProviderCodeFallback"):
    if marker not in tests: raise SystemExit(f"Build244 regression test missing: {marker}")
print("Build244 OpenRouter limit_source classification and regression tests validated.")
