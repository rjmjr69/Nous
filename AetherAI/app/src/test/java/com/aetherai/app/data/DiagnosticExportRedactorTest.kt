package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticExportRedactorTest {
    @Test
    fun redactsBearerAndNamedCredentialAssignments() {
        val safe = DiagnosticExportRedactor.redact(
            "Authorization: Bearer abcdefghijklmnop API_KEY=sk-12345678901234567890 password=hunter2"
        )
        assertFalse(safe.contains("abcdefghijklmnop"))
        assertFalse(safe.contains("sk-12345678901234567890"))
        assertFalse(safe.contains("hunter2"))
        assertTrue(safe.contains("[REDACTED]"))
    }

    @Test
    fun redactsQuotedCredentialsAndSensitiveUrlParameters() {
        val safe = DiagnosticExportRedactor.redact(
            """password="two words secret" https://example.org/?access_token=private-value"""
        )
        assertFalse(safe.contains("two words secret"))
        assertFalse(safe.contains("private-value"))
    }

    @Test
    fun redactsGenericTokensSecretsPrivateKeysAndSessionIds() {
        val safe = DiagnosticExportRedactor.redact(
            "token=generic-secret secret:another-secret private_key=key-material " +
                "session_id=session-value X-API-Key: provider-secret"
        )
        listOf("generic-secret", "another-secret", "key-material", "session-value", "provider-secret")
            .forEach { assertFalse("Expected credential to be redacted: $it", safe.contains(it)) }
    }

    @Test
    fun redactsBasicAuthorizationCompleteCookieHeadersAndQuotedJsonKeys() {
        val safe = DiagnosticExportRedactor.redact(
            """Authorization: Basic dXNlcjpwYXNzd29yZA==
Cookie: session=first-secret; csrf=second-secret
Set-Cookie: refresh=third-secret; HttpOnly
{"api_key":"fourth-secret","access_token":"fifth-secret","password":"value with \"quoted\" secret"}"""
        )
        listOf(
            "dXNlcjpwYXNzd29yZA==", "first-secret", "second-secret",
            "third-secret", "fourth-secret", "fifth-secret", "quoted", "value with"
        ).forEach { assertFalse("Expected credential to be redacted: $it", safe.contains(it)) }
    }

    @Test
    fun redactsQuotedJsonCookieHeadersWithUnlistedCookieNames() {
        val safe = DiagnosticExportRedactor.redact(
            """{"Cookie":"sid=private-session-value","Set-Cookie":"refresh=private-refresh-value"}"""
        )
        assertFalse(safe.contains("private-session-value"))
        assertFalse(safe.contains("private-refresh-value"))
        assertTrue(safe.contains("\"Cookie\":\"[REDACTED]\""))
        assertTrue(safe.contains("\"Set-Cookie\":\"[REDACTED]\""))
    }

    @Test
    fun redactsQuotedJsonAuthorizationValuesForAnyAuthenticationScheme() {
        val safe = DiagnosticExportRedactor.redact(
            """{"Authorization":"Bearer private-bearer-value","authorization":"Basic private-basic-value","AUTHORIZATION":"Token private-token-value"}"""
        )
        listOf("private-bearer-value", "private-basic-value", "private-token-value")
            .forEach { assertFalse("Expected authorization value to be redacted: $it", safe.contains(it)) }
        assertTrue(safe.contains("\"Authorization\":\"[REDACTED]\""))
    }

    @Test
    fun redactsDeviceDerivedLocationFromDurableSourceTrace() {
        val safe = DiagnosticExportRedactor.redact(
            "Verified Reverse-Geocoded Address: 123 Private Road, Melrose, FL\nlatitude=29.7001 longitude=-82.0456"
        )
        assertFalse(safe.contains("123 Private Road"))
        assertFalse(safe.contains("29.7001"))
        assertFalse(safe.contains("-82.0456"))
        assertTrue(safe.contains("[REDACTED LOCATION]"))
        assertTrue(safe.contains("[REDACTED COORDINATE]"))
    }

    @Test
    fun redactsCommonProviderAndGitTokensAndJwt() {
        val safe = DiagnosticExportRedactor.redact(
            "AIza123456789012345678901234 ghp_123456789012345678901234 " +
                "eyJabcdefgh.eyJabcdefgh.eyJabcdefgh"
        )
        assertFalse(safe.contains("AIza123456789012345678901234"))
        assertFalse(safe.contains("ghp_123456789012345678901234"))
        assertFalse(safe.contains("eyJabcdefgh"))
    }

    @Test
    fun redactsPrivateKeyBlocks() {
        val safe = DiagnosticExportRedactor.redact(
            "-----BEGIN PRIVATE KEY-----\\nsecret-material\\n-----END PRIVATE KEY-----"
        )
        assertFalse(safe.contains("secret-material"))
        assertTrue(safe.contains("[REDACTED PRIVATE KEY]"))
    }

    @Test
    fun callerCanRedactLongConversationWithoutApplyingDiagnosticTruncation() {
        val conversation = "ordinary conversation ".repeat(3_000)
        val safe = DiagnosticExportRedactor.redact(conversation, maxChars = Int.MAX_VALUE)
        assertEquals(conversation, safe)
    }

    @Test
    fun redactsVeryLongQuotedCookieAndPasswordValuesWithoutRegexRecursion() {
        val cookie = "c".repeat(2_000)
        val password = "p".repeat(2_000)
        val safe = DiagnosticExportRedactor.redact(
            """Cookie: "$cookie"; csrf=other-secret
password="$password"
{"Cookie":"$cookie","Set-Cookie":"$password"}"""
        )
        assertFalse(safe.contains(cookie))
        assertFalse(safe.contains(password))
        assertTrue(safe.contains("Cookie: \"[REDACTED]\""))
        assertTrue(safe.contains("\"Cookie\":\"[REDACTED]\""))
        assertTrue(safe.contains("\"Set-Cookie\":\"[REDACTED]\""))
    }

    @Test
    fun redactsVeryLongQuotedAuthorizationValuesWithoutRegexRecursion() {
        val token = "t".repeat(4_096)
        val safe = DiagnosticExportRedactor.redact(
            """Authorization: "Token $token"
{"authorization":"Bearer $token"}"""
        )
        assertFalse(safe.contains(token))
        assertTrue(safe.contains("Authorization: \"[REDACTED]\""))
        assertTrue(safe.contains("\"authorization\":\"[REDACTED]\""))
    }

    @Test
    fun redactsQuotedCredentialValuesContainingEscapedQuotes() {
        val safe = DiagnosticExportRedactor.redact(
            "password=\"first \\\"nested\\\" secret\""
        )

        assertFalse(safe.contains("first"))
        assertFalse(safe.contains("nested"))
        assertFalse(safe.contains("secret"))
        assertTrue(safe.contains("password=\"[REDACTED]\""))
    }

    @Test
    fun enforcesTotalExportLimitAndMarksTruncation() {
        val safe = DiagnosticExportRedactor.redact("x".repeat(200), maxChars = 80)
        assertEquals(80, safe.length)
        assertTrue(safe.endsWith("[Diagnostic export truncated at the safety limit.]"))
    }
}
