package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class PenpotOAuthCallbackValidatorTest {
    private val now = 1_800_000_000_000L
    private val pending = PendingPenpotOAuth(
        clientId = PenpotOAuthClientMetadata.CLIENT_ID,
        redirectUri = PenpotOAuthClientMetadata.REDIRECT_URI,
        issuer = "https://design.penpot.app/api/mcp/oauth",
        resource = PenpotOAuthClientMetadata.RESOURCE,
        authorizationEndpoint = "https://design.penpot.app/api/mcp/oauth/authorize",
        tokenEndpoint = "https://design.penpot.app/api/mcp/oauth/token",
        codeVerifier = "A".repeat(43),
        state = "S".repeat(43),
        requireIssuerParameter = true,
        createdAtMillis = now - 1000,
        expiresAtMillis = now + 600_000
    )

    @Test fun redirectUriMatchesTheInstalledFullOrLiteVariant() {
        assertEquals("${com.aetherai.app.BuildConfig.APPLICATION_ID}://oauth/callback", PenpotOAuthClientMetadata.REDIRECT_URI)
    }

    @Test fun recognizesInstalledFullLiteAndDebugTestCallbackSchemes() {
        listOf(
            "com.aetherai.app",
            "com.aetherai.app.test",
            "com.aetherai.app.lite",
            "com.aetherai.app.lite.test"
        ).forEach { applicationId ->
            assertTrue(PenpotOAuthClientMetadata.isCallbackUri(applicationId, "oauth", "/callback", applicationId))
            assertFalse(PenpotOAuthClientMetadata.isCallbackUri("com.aetherai.app", "oauth", "/callback", applicationId)
                .takeIf { applicationId != "com.aetherai.app" } ?: false)
        }
    }

    @Test fun acceptsExactReverseDomainCallbackWithStateAndIssuer() {
        val callback = pending.redirectUri + "?code=one-time&state=${pending.state}&iss=${pending.issuer}"
        val result = PenpotOAuthCallbackValidator.validate(callback, pending, now)
        assertTrue(result is PenpotOAuthCallbackResult.Accepted)
        assertEquals(
            "one-time",
            (result as PenpotOAuthCallbackResult.Accepted).authorization.authorizationCode
        )
    }

    @Test fun rejectsMissingIssuerWhenAdvertisedAsRequired() {
        val callback = pending.redirectUri + "?code=x&state=${pending.state}"
        assertTrue(
            PenpotOAuthCallbackValidator.validate(callback, pending, now) is
                PenpotOAuthCallbackResult.Rejected
        )
    }

    @Test fun rejectsIssuerMismatch() {
        val callback = pending.redirectUri + "?code=x&state=${pending.state}&iss=https%3A%2F%2Fevil.example"
        assertTrue(
            PenpotOAuthCallbackValidator.validate(callback, pending, now) is
                PenpotOAuthCallbackResult.Rejected
        )
    }

    @Test fun rejectsStateMismatchAndDuplicateParameters() {
        val mismatch = pending.redirectUri + "?code=x&state=wrong&iss=${pending.issuer}"
        val duplicate = pending.redirectUri + "?code=x&state=${pending.state}&state=${pending.state}&iss=${pending.issuer}"
        assertTrue(PenpotOAuthCallbackValidator.validate(mismatch, pending, now) is PenpotOAuthCallbackResult.Rejected)
        assertTrue(PenpotOAuthCallbackValidator.validate(duplicate, pending, now) is PenpotOAuthCallbackResult.Rejected)
    }

    @Test fun rejectsWrongRedirectAndExpiredAuthorization() {
        val wrongRedirect = "aetherai://oauth/callback?code=x&state=${pending.state}&iss=${pending.issuer}"
        val expired = pending.copy(expiresAtMillis = now - 1)
        assertTrue(PenpotOAuthCallbackValidator.validate(wrongRedirect, pending, now) is PenpotOAuthCallbackResult.Rejected)
        assertTrue(
            PenpotOAuthCallbackValidator.validate(
                pending.redirectUri + "?code=x&state=${pending.state}&iss=${pending.issuer}",
                expired,
                now
            ) is PenpotOAuthCallbackResult.Rejected
        )
    }

    @Test fun requiresReverseDomainNativeScheme() {
        assertTrue(PenpotOAuthCallbackValidator.isReverseDomainRedirect(PenpotOAuthClientMetadata.REDIRECT_URI))
        assertFalse(PenpotOAuthCallbackValidator.isReverseDomainRedirect("aetherai://oauth/callback"))
        assertFalse(PenpotOAuthCallbackValidator.isReverseDomainRedirect("https://example.com/oauth/callback"))
    }
}

class PenpotOAuthTokenResponseParserTest {
    @Test fun parsesPublicBearerTokenWithMcpScope() {
        val token = PenpotOAuthTokenResponseParser.parse(
            """{"access_token":"abc.def-123","token_type":"Bearer","scope":"mcp"}""",
            1_000L
        )
        assertEquals("abc.def-123", token.accessToken)
        assertEquals("mcp", token.scope)
        assertNull(token.expiresAtMillis)
    }

    @Test fun parsesBoundedTokenLifetime() {
        val token = PenpotOAuthTokenResponseParser.parse(
            """{"access_token":"abc123","token_type":"bearer","scope":"mcp","expires_in":3600}""",
            1_000L
        )
        assertEquals(3_601_000L, token.expiresAtMillis)
    }

    @Test fun rejectsWrongTokenTypeAndMissingMcpScope() {
        assertTrue(runCatching {
            PenpotOAuthTokenResponseParser.parse("""{"access_token":"abc","token_type":"MAC","scope":"mcp"}""")
        }.isFailure)
        assertTrue(runCatching {
            PenpotOAuthTokenResponseParser.parse("""{"access_token":"abc","token_type":"Bearer","scope":"profile"}""")
        }.isFailure)
    }

    @Test fun rejectsInvalidTokenAndLifetime() {
        assertTrue(runCatching {
            PenpotOAuthTokenResponseParser.parse("""{"access_token":"bad token","token_type":"Bearer","scope":"mcp"}""")
        }.isFailure)
        assertTrue(runCatching {
            PenpotOAuthTokenResponseParser.parse("""{"access_token":"abc","token_type":"Bearer","scope":"mcp","expires_in":999999999}""")
        }.isFailure)
    }
}
