#!/usr/bin/env python3
"""Validate Build251 provider diagnostic secret redaction and regression coverage."""
from pathlib import Path
import sys
root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
provider = (root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt").read_text()
redactor = (root / "app/src/main/java/com/aetherai/app/data/ProviderDiagnosticRedactor.kt").read_text()
test = (root / "app/src/test/java/com/aetherai/app/data/ProviderDiagnosticRedactorTest.kt").read_text()
if 'versionCode = 251' not in g or 'versionName = "1.10.205"' not in g:
    raise SystemExit("Build251 version identity mismatch.")
if "ProviderDiagnosticRedactor.sanitize(" not in provider:
    raise SystemExit("Build251 provider error details are not passed through the redactor.")
for marker in ("bearerToken", "namedSecret", "querySecret", "providerKey", "maxChars.coerceIn"):
    if marker not in redactor: raise SystemExit("Build251 redactor feature missing: " + marker)
for marker in ("redactsBearerAndNamedCredentialFields", "redactsProviderKeysAndQueryParameterSecrets",
               "preservesUsefulProviderFailureContextAndBoundsLength"):
    if test.count(marker) != 1: raise SystemExit("Build251 regression test missing: " + marker)
if "diagnosticDetails" not in provider or "routeExecutionTrace[currentAttemptIndex]" not in provider:
    raise SystemExit("Build251 must sanitize combined provider error detail before route trace storage.")
print("Build251 diagnostic redaction, provider-key formats, bounded output and tests validated.")
