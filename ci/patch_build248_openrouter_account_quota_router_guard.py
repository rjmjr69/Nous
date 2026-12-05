#!/usr/bin/env python3
"""Build248: make Free Only quota-router regression fixtures match production eligibility policy."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
test = root / "app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt"
for path in (gradle, test):
    if not path.is_file():
        raise SystemExit(f"Build248 required source missing: {path}")

g = gradle.read_text()
if 'versionCode = 248' in g and 'versionName = "1.10.202"' in g:
    print("Build248 already applied.")
    raise SystemExit(0)
if 'versionCode = 247' not in g or 'versionName = "1.10.201"' not in g:
    raise SystemExit("Build248 requires the Build247 source baseline.")

t = test.read_text()
old_routes = '''    private fun routes() = listOf(
        ProviderRoute("openrouter", "test/model-a:free", isFreeTier = true),
        ProviderRoute("openrouter", "test/model-b:free", isFreeTier = true),
        ProviderRoute("gemini", "gemini-2.5-flash", isFreeTier = true)
    )'''
new_routes = '''    // Synthetic endpoint tags model the host-verified allowlist required by Free Only routing.
    private fun routes() = listOf(
        ProviderRoute("openrouter", "test/model-a:free", isFreeTier = true, openRouterAllowedProviders = listOf("test-free-endpoint-a")),
        ProviderRoute("openrouter", "test/model-b:free", isFreeTier = true, openRouterAllowedProviders = listOf("test-free-endpoint-b")),
        ProviderRoute("gemini", "gemini-2.5-flash", isFreeTier = true)
    )'''
if old_routes in t:
    t = t.replace(old_routes, new_routes, 1)
elif new_routes not in t:
    raise SystemExit("Build248 could not locate the exact router test route fixture.")

old_opts = "options().copy(freeOnlyMode = true, allowPaidApi = false)"
new_opts = "options().copy(freeOnlyMode = true, allowPaidApi = false, openRouterByokDisabledConfirmed = true)"
if t.count(old_opts) == 2:
    t = t.replace(old_opts, new_opts)
elif t.count(new_opts) != 2:
    raise SystemExit("Build248 expected exactly two Free Only test option fixtures.")

for marker in (
    "explicitLimitSourceAccountBlockIsHonoredByRouter",
    "explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint",
    "openRouterByokDisabledConfirmed = true",
    "test-free-endpoint-a",
    "test-free-endpoint-b",
):
    if marker not in t:
        raise SystemExit(f"Build248 test setup missing: {marker}")
test.write_text(t)

g = g.replace("versionCode = 247", "versionCode = 248", 1)
g = g.replace('versionName = "1.10.201"', 'versionName = "1.10.202"', 1)
gradle.write_text(g)
print("Build248 Free Only test fixtures now include verified endpoint tags and BYOK-disabled confirmation.")
