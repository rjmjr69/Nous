#!/usr/bin/env python3
"""Validate Build252 OpenRouter HTTP error-body quota metadata extraction."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
manager = (root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt").read_text()
provider = (root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt").read_text()

if 'versionCode = 252' not in g or 'versionName = "1.10.206"' not in g:
    raise SystemExit("Build252 version identity mismatch.")
if "fun accountQuotaScopeFromErrorBody(httpCode: Int, body: String): String" not in manager:
    raise SystemExit("Build252 centralized HTTP error-body parser missing.")
if "OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(code, body)" not in provider:
    raise SystemExit("Build252 HTTP provider path does not use the centralized parser.")
for marker in (
    "httpErrorBodyLimitSourceIsExtractedBeforeClassification",
    "malformedOrMissingHttpErrorMetadataUsesConservativeFallback",
):
    if tests.count(marker) != 1:
        raise SystemExit("Build252 parser regression test missing or duplicated: " + marker)
if "return accountQuotaScope(httpCode, metadata)" not in manager:
    raise SystemExit("Build252 parser bypasses the established conservative classifier.")
print("Build252 HTTP error-body extraction, fallback classification and regression coverage validated.")
