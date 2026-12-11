package com.aetherai.app.data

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

    @Test fun redactsPollinationsSecretKeyPrefixWithoutRedactingPublicAppKey() {
        val pollinationsSecret = "sk_abcdefghijklmnopqrstuvwxyz1234567890"
        val publicAppKey = "pk_abcdefghijklmnopqrstuvwxyz1234567890"
        val safe = ProviderDiagnosticRedactor.sanitize(
            "provider error echoed $pollinationsSecret; app identifier $publicAppKey"
        )
        assertFalse(safe.contains(pollinationsSecret))
        assertTrue(safe.contains("[REDACTED]"))
        assertTrue(safe.contains(publicAppKey))
    }

    @Test fun preservesUsefulProviderFailureContextAndBoundsLength() {
        val safe = ProviderDiagnosticRedactor.sanitize("HTTP 429 QUOTA_OR_RATE_LIMIT: retry after 60 seconds", 24)
        assertTrue(safe.startsWith("HTTP 429"))
        assertTrue(safe.length <= 24)
    }
}
