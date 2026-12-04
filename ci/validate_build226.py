#!/usr/bin/env python3
"""Validate Build226 endpoint-policy test scaffold and version."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
source = root / "app/src/main/java/com/aetherai/app/data/OpenRouterProviderRoutingPolicy.kt"
tests = root / "app/src/test/java/com/aetherai/app/OpenRouterProviderRoutingPolicyTest.kt"
gradle = root / "app/build.gradle.kts"
for path in (source, tests, gradle):
    if not path.is_file():
        raise SystemExit(f"Missing Build226 output: {path}")
if "object OpenRouterProviderRoutingPolicy" not in source.read_text():
    raise SystemExit("Missing Build226 host-side routing policy.")
for marker in ("onlyCompleteZeroPricedEndpointsAreEligible","requiredToolSupportIsCheckedPerEndpoint","freeOnlyConfigPinsProvidersDisablesFallbackAndSetsZeroCeilings","emptyOrInvalidAllowlistFailsClosed"):
    if marker not in tests.read_text():
        raise SystemExit(f"Missing Build226 regression test: {marker}")
version = gradle.read_text()
if "versionCode = 226" not in version or 'versionName = "1.10.180"' not in version:
    raise SystemExit("Build226 version mismatch")
print("Build226 test-first scaffold and version validated.")
