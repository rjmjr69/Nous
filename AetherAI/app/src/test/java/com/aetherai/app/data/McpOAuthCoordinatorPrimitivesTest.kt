package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class McpOAuthCoordinatorPrimitivesTest {
    @Test fun parsesQuotedBearerMetadataAndScopes() {
        val result = McpOAuthCoordinatorPrimitives.parseBearerChallenges(
            listOf("Bearer realm=\"penpot, remote\", resource_metadata=\"https://design.penpot.app/.well-known/oauth-protected-resource/mcp/stream\", scope=\"design:read profile\"")
        )
        assertEquals(1, result.size)
        assertEquals("https://design.penpot.app/.well-known/oauth-protected-resource/mcp/stream", result[0].resourceMetadata)
        assertEquals(listOf("design:read", "profile"), result[0].scopes)
    }

    @Test fun separatesBearerAndBasicChallenges() {
        val result = McpOAuthCoordinatorPrimitives.parseBearerChallenges(
            listOf("Basic realm=\"legacy\", Bearer resource_metadata=\"https://auth.example/metadata\", scope=\"read\"")
        )
        assertEquals(1, result.size)
        assertEquals("https://auth.example/metadata", result[0].resourceMetadata)
    }

    @Test fun rejectsDuplicateAndUnsafeMetadataParameters() {
        val duplicate = McpOAuthCoordinatorPrimitives.parseBearerChallenges(
            listOf("Bearer resource_metadata=\"https://safe.example/a\", resource_metadata=\"https://evil.example/b\"")
        )
        assertTrue(duplicate.isEmpty())
        val unsafe = McpOAuthCoordinatorPrimitives.parseBearerChallenges(
            listOf("Bearer resource_metadata=\"http://evil.example/metadata\"")
        )
        assertTrue(unsafe.isEmpty())
    }

    @Test fun enforcesRfc9207IssuerRules() {
        val issuer = "https://auth.example/tenant"
        assertTrue(McpOAuthCoordinatorPrimitives.validateAuthorizationResponseIssuer(issuer, issuer, true))
        assertFalse(McpOAuthCoordinatorPrimitives.validateAuthorizationResponseIssuer(issuer, null, true))
        assertTrue(McpOAuthCoordinatorPrimitives.validateAuthorizationResponseIssuer(issuer, null, false))
        assertFalse(McpOAuthCoordinatorPrimitives.validateAuthorizationResponseIssuer(issuer, "https://evil.example", false))
    }

    @Test fun prefersIssuerBoundRegistrationThenCimd() {
        assertEquals(
            McpOAuthCoordinatorPrimitives.RegistrationMethod.PRE_REGISTERED,
            McpOAuthCoordinatorPrimitives.chooseRegistrationMethod(true, true, "https://auth.example/register")
        )
        assertEquals(
            McpOAuthCoordinatorPrimitives.RegistrationMethod.CLIENT_ID_METADATA_DOCUMENT,
            McpOAuthCoordinatorPrimitives.chooseRegistrationMethod(false, true, "https://auth.example/register")
        )
    }

    @Test fun legacyDcrIsDisabledUnlessExplicitlyEnabled() {
        assertEquals(
            McpOAuthCoordinatorPrimitives.RegistrationMethod.USER_ACTION_REQUIRED,
            McpOAuthCoordinatorPrimitives.chooseRegistrationMethod(false, false, "https://auth.example/register")
        )
        assertEquals(
            McpOAuthCoordinatorPrimitives.RegistrationMethod.DYNAMIC_REGISTRATION,
            McpOAuthCoordinatorPrimitives.chooseRegistrationMethod(
                false, false, "https://auth.example/register", allowLegacyDynamicRegistration = true
            )
        )
        assertEquals(
            McpOAuthCoordinatorPrimitives.RegistrationMethod.USER_ACTION_REQUIRED,
            McpOAuthCoordinatorPrimitives.chooseRegistrationMethod(false, false, "http://auth.example/register", true)
        )
    }

    @Test fun metadataUrlRejectsCredentialsQueriesAndFragments() {
        assertFalse(McpOAuthCoordinatorPrimitives.isSafeMetadataUrl("https://user:pass@auth.example/metadata"))
        assertFalse(McpOAuthCoordinatorPrimitives.isSafeMetadataUrl("https://auth.example/metadata?token=x"))
        assertFalse(McpOAuthCoordinatorPrimitives.isSafeMetadataUrl("https://auth.example/metadata#fragment"))
    }
}
