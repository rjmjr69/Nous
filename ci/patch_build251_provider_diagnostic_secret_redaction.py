#!/usr/bin/env python3
"""Build251: redact credential-shaped data before persisting/rendering provider diagnostics."""
from pathlib import Path
import sys
root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
provider = root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
for path in (gradle, provider):
    if not path.is_file(): raise SystemExit(f"Build251 required source missing: {path}")
g = gradle.read_text()
if 'versionCode = 251' in g and 'versionName = "1.10.205"' in g:
    print("Build251 already applied."); raise SystemExit(0)
if 'versionCode = 250' not in g or 'versionName = "1.10.204"' not in g:
    raise SystemExit("Build251 requires Build250 baseline (1.10.204 / 250).")
redactor = root / "app/src/main/java/com/aetherai/app/data/ProviderDiagnosticRedactor.kt"
redactor.write_text(r'''package com.aetherai.app.data

/**
 * Redacts common credential formats from provider-controlled error text before it is
 * persisted in chat diagnostics or shown to the owner. Secrets should never be in errors.
 */
object ProviderDiagnosticRedactor {
    private val bearerToken = Regex("""(?i)\bBearer\s+[A-Za-z0-9._~+/=-]+""")
    private val namedSecret = Regex(
        """(?i)\b(api[_-]?key|access[_-]?token|refresh[_-]?token|authorization)["']?\s*[:=]\s*["']?[^,\s"'&}]+"""
    )
    private val querySecret = Regex(
        """(?i)([?&](?:key|token|api_key|access_token|refresh_token)=)[^&#\s]+"""
    )
    private val providerKey = Regex("""\b(?:sk-[A-Za-z0-9_-]{12,}|AIza[0-9A-Za-z_-]{20,})\b""")

    fun sanitize(input: String, maxChars: Int = 420): String {
        val normalized = input.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ')
        val bearerSafe = bearerToken.replace(normalized, "Bearer [REDACTED]")
        val namedSafe = namedSecret.replace(bearerSafe) { match ->
            match.groupValues[1] + "=[REDACTED]"
        }
        val querySafe = querySecret.replace(namedSafe) { match ->
            match.groupValues[1] + "[REDACTED]"
        }
        val keySafe = providerKey.replace(querySafe, "[REDACTED]")
        return keySafe.take(maxChars.coerceIn(0, 2_000))
    }
}
''')
valdir = root / "app/src/test/java/com/aetherai/app/data"
valdir.mkdir(parents=True, exist_ok=True)
(valdir / "ProviderDiagnosticRedactorTest.kt").write_text(r'''package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderDiagnosticRedactorTest {
    @Test fun redactsBearerAndNamedCredentialFields() {
        val secrets = listOf("bearer-secret-token-123456", "api-secret-value-987654",
            "access-token-value-123456", "refresh-secret-value-654321")
        val raw = "HTTP 401 Authorization: Bearer " + secrets[0] +
            " api_key=" + secrets[1] + " access_token=\"" + secrets[2] +
            "\" refresh_token=" + secrets[3]
        val safe = ProviderDiagnosticRedactor.sanitize(raw)
        secrets.forEach { assertFalse("Leaked secret: " + it, safe.contains(it)) }
        assertTrue(safe.contains("HTTP 401"))
        assertTrue(safe.contains("[REDACTED]"))
    }

    @Test fun redactsProviderKeysAndQueryParameterSecrets() {
        val openAiKey = "sk-or-v1-1234567890abcdef1234567890abcdef"
        val googleKey = "AIza1234567890abcdefghijklmnopqrstuv"
        val raw = "request failed with " + openAiKey + " and " + googleKey +
            " at https://example.invalid/path?api_key=query-secret-123&token=other-secret-456"
        val safe = ProviderDiagnosticRedactor.sanitize(raw)
        listOf(openAiKey, googleKey, "query-secret-123", "other-secret-456").forEach {
            assertFalse("Leaked secret: " + it, safe.contains(it))
        }
        assertTrue(safe.contains("https://example.invalid/path"))
    }

    @Test fun preservesUsefulProviderFailureContextAndBoundsLength() {
        val safe = ProviderDiagnosticRedactor.sanitize("HTTP 429 QUOTA_OR_RATE_LIMIT: retry after 60 seconds", 24)
        assertTrue(safe.startsWith("HTTP 429"))
        assertTrue(safe.length <= 24)
    }
}
''')
s = provider.read_text()
old = r'''                val detail=(ex.message.orEmpty()+if(ex.diagnosticDetails.isNotBlank())" | ''' + chr(36) + r'''{ex.diagnosticDetails}" else "")
                    .replace('\n',' ').replace('\r',' ').take(420)'''
new = r'''                val detail = ProviderDiagnosticRedactor.sanitize(
                    ex.message.orEmpty() + if (ex.diagnosticDetails.isNotBlank()) " | " + ex.diagnosticDetails else "",
                    maxChars = 420
                )'''
if old in s:
    s = s.replace(old, new, 1)
elif new not in s:
    raise SystemExit("Build251 could not find exact Build187 diagnostic assembly.")
provider.write_text(s)
g = g.replace("versionCode = 250", "versionCode = 251", 1)
g = g.replace('versionName = "1.10.204"', 'versionName = "1.10.205"', 1)
gradle.write_text(g)
print("Build251 provider-controlled diagnostic details are sanitized before route trace persistence; version 1.10.205 / 251.")
