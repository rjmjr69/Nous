#!/usr/bin/env python3
"""Validate Build247 router test placement and version identity."""
from pathlib import Path
import sys
root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
t = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt").read_text()
if 'versionCode = 247' not in g or 'versionName = "1.10.201"' not in g:
    raise SystemExit("Build247 version identity mismatch.")
required = (
    "explicitLimitSourceAccountBlockIsHonoredByRouter",
    "explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint",
    "openrouter_free_tier_per_minute",
    "upstream_provider_shared_pool",
    "freeOnlyMode = true",
)
for marker in required:
    if marker not in t:
        raise SystemExit(f"Build247 regression coverage missing: {marker}")
if t.count("explicitLimitSourceAccountBlockIsHonoredByRouter") != 1 or t.count("explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint") != 1:
    raise SystemExit("Build247 duplicate test insertion detected.")
if t.rfind("private fun seedFreeModels()") > t.find("explicitLimitSourceAccountBlockIsHonoredByRouter"):
    raise SystemExit("Build247 tests appear before/outside fixture helper class.")
if not t.rstrip().endswith("}"):
    raise SystemExit("Build247 test class closing brace missing.")
print("Build247 test placement, limit-source cases and Free Only markers validated.")
