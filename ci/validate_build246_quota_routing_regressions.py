#!/usr/bin/env python3
"""Validate Build246 limit_source-to-router integration regressions."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
g=(root/"app/build.gradle.kts").read_text()
t=(root/"app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt").read_text()
if 'versionCode = 246' not in g or 'versionName = "1.10.200"' not in g:
    raise SystemExit("Build246 version identity mismatch.")
for marker in ("explicitLimitSourceAccountBlockIsHonoredByRouter","explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint","openrouter_free_tier_per_minute","upstream_provider_shared_pool","freeOnlyMode = true"):
    if marker not in t: raise SystemExit(f"Build246 regression coverage missing: {marker}")
print("Build246 account/upstream scope routing regression tests validated.")
