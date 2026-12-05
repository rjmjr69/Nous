#!/usr/bin/env python3
"""Validate Build268 Penpot API usage, strict bounds and read-only behavior."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = (root / "app/build.gradle.kts").read_text()
policy = (root / "app/src/main/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicy.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicyTest.kt").read_text()
checks = {
    "versionName 1.10.222": 'versionName = "1.10.222"' in gradle,
    "versionCode 268": "versionCode = 268" in gradle,
    "official documented shape traversal helper": "penpotUtils.findShapes(() => true, page.root)" in policy,
    "shape inventory cap matches parser": "allShapes.slice(0, 40)" in policy and "MAX_SHAPES = 40" in policy,
    "obsolete Page.findShapes call removed": "page.findShapes()" not in policy,
    "official documented token overview helper": "penpotUtils.tokenOverview()" in policy,
    "unverified library token property removed": "lib.tokens" not in policy,
    "token names/types/sets only": all(x in policy for x in ('name: String(name)', 'type: String(type)', 'setName: String(setName)')) and "resolvedValueString" not in policy,
    "token payload bounded to 30": "if (tokens.length < 30)" in policy and "MAX_TOKENS = 30" in policy,
    "no page switching during read-only inspection": "penpot.openPage" not in policy,
    "no mutation templates": all(x not in policy for x in ("createRectangle(", "delete(", "remove()", "setPluginData(")),
    "token parser validates required names and sets": 'requireBoundedString(token, "setName", 128, required = true)' in policy,
    "regression tests cover documented helpers and token schema": "usesDocumentedPenpotHelpersAndHonorsTheShapeLimit" in tests and "parsesTokenOverviewWithoutInventingTokenIdsOrValues" in tests,
    "shape overflow test covers 41 items": "rejectsMoreThanFortyShapesEvenWhenMcpPayloadIsUnderByteLimit" in tests,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build268 validation failed: " + ", ".join(failed))
print("Build268 Penpot API compatibility validation passed.")
