#!/usr/bin/env python3
"""Validate Build269 bounded hierarchy parser foundation and strict limits."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = (root / "app/build.gradle.kts").read_text()
source = (root / "app/src/main/java/com/aetherai/app/data/PenpotHierarchyTreePolicy.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/PenpotHierarchyTreePolicyTest.kt").read_text()
checks = {
    "version 1.10.223": 'versionName = "1.10.223"' in gradle,
    "versionCode 269": "versionCode = 269" in gradle,
    "bounded response": "MAX_RESPONSE_CHARS = 48 * 1024" in source,
    "global node and depth caps": "MAX_NODES = 60" in source and "MAX_DEPTH = 4" in source,
    "strict node field allowlist": 'setOf("id", "name", "type", "layout", "component", "children")' in source,
    "duplicate IDs rejected": "ids.add(id)" in source,
    "layout numbers finite and bounded": "isFinite()" in source and "in -10000.0..10000.0" in source,
    "component metadata allowlisted": 'setOf("id", "name")' in source,
    "tests cover nested trees": "parsesBoundedNestedTree" in tests,
    "tests cover duplicate and unknown fields": "rejectsDuplicateIdsAndUnknownFields" in tests,
    "tests cover depth and breadth": "rejectsExcessiveDepthAndBreadth" in tests,
    "tests cover bad numbers and oversized payload": "rejectsInvalidLayoutNumbersAndOversizedResponses" in tests,
    "tests cover exact count and truncation state": "rejectsInconsistentNodeCountAndMissingTruncationFlag" in tests,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build269 validation failed: " + ", ".join(failed))
print("Build269 hierarchy parser foundation validation passed.")
