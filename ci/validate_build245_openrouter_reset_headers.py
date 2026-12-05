#!/usr/bin/env python3
"""Validate Build245 reset-header parsing and provider integration."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
gradle=(root/"app/build.gradle.kts").read_text()
manager=(root/"app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt").read_text()
provider=(root/"app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt").read_text()
tests=(root/"app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt").read_text()
if 'versionCode = 245' not in gradle or 'versionName = "1.10.199"' not in gradle:
    raise SystemExit("Build245 version identity mismatch.")
if "fun parsePlatformResetAtMillis(" not in manager:
    raise SystemExit("Build245 reset parser missing.")
if "DateTimeFormatter.RFC_1123_DATE_TIME" not in manager:
    raise SystemExit("Build245 HTTP-date fallback missing.")
if "response.header(\"Retry-After\")" not in provider or "parsePlatformResetAtMillis(" not in provider:
    raise SystemExit("Build245 provider header integration missing.")
for marker in ("resetHeaderAcceptsMillisecondsAndSecondsEpochs","retryAfterSecondsAndHttpDateAreFallbacks","invalidOrPastResetHeadersDoNotCreateFutureBlock"):
    if marker not in tests: raise SystemExit(f"Build245 regression test missing: {marker}")
print("Build245 reset parsing and provider integration validated.")
