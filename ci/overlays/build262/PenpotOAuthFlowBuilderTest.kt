package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class PenpotOAuthFlowBuilderTest {
    private fun discovery(
        resource: String = PenpotOAuthClientMetadata.RESOURCE,
        issuer: String = "https://design.penpot.app/api/mcp/oauth",
        resourceScopes: List<String> = listOf("mcp"),
        serverScopes: List<String> = listOf("mcp"),
        issSupported: Boolean = true,
        authorizationEndpoint: String = "https://design.penpot.app/api/mcp/oauth/authorize",
        tokenEndpoint: String = "https://design.penpot.app/api/mcp/oauth/token"
    ) = McpOAuthMetadataDiscovery.Discovery(
        protectedResource = McpOAuthMetadataDiscovery.ProtectedResourceMetadata(
            resource, listOf(issuer), resourceScopes
        ),
        authorizationServer = McpOAuthMetadataDiscovery.AuthorizationServerMetadata(
            issuer = issuer,
            authorizationEndpoint = authorizationEndpoint,
            tokenEndpoint = tokenEndpoint,
            registrationEndpoint = "https://design.penpot.app/api/mcp/oauth/register",
            clientIdMetadataDocumentSupported = true,
            codeChallengeMethodsSupported = listOf("S256"),
            scopesSupported = serverScopes,
            authorizationResponseIssuerParameterSupported = issSupported
        )
    )

    @Test fun buildsOwnerBoundPenpotPkceRequest() {
        val prepared = PenpotOAuthFlowBuilder.prepare(discovery(), 1000L)
        assertTrue(prepared.authorizationUrl.startsWith("https://design.penpot.app/api/mcp/oauth/authorize?"))
        assertTrue(prepared.authorizationUrl.contains("response_type=code"))
        assertTrue(prepared.authorizationUrl.contains("code_challenge_method=S256"))
        assertTrue(prepared.authorizationUrl.contains("scope=mcp"))
        assertTrue(prepared.authorizationUrl.contains("resource=https%3A%2F%2Fdesign.penpot.app%2Fmcp%2Fstream"))
        assertEquals(PenpotOAuthClientMetadata.CLIENT_ID, prepared.pending.clientId)
        assertEquals(PenpotOAuthClientMetadata.REDIRECT_URI, prepared.pending.redirectUri)
        assertTrue(prepared.pending.requireIssuerParameter)
        assertEquals(43, prepared.pending.codeVerifier.length)
        assertEquals(43, prepared.pending.state.length)
    }

    @Test fun rejectsResourceIssuerOrScopeMismatch() {
        assertTrue(runCatching {
            PenpotOAuthFlowBuilder.prepare(discovery(resource = "https://evil.example/mcp"))
        }.isFailure)
        assertTrue(runCatching {
            PenpotOAuthFlowBuilder.prepare(discovery(issuer = "https://evil.example/oauth"))
        }.isFailure)
        assertTrue(runCatching {
            PenpotOAuthFlowBuilder.prepare(discovery(resourceScopes = listOf("profile"), serverScopes = listOf("mcp")))
        }.isFailure)
        assertTrue(runCatching {
            PenpotOAuthFlowBuilder.prepare(discovery(issSupported = false))
        }.isFailure)
        assertTrue(runCatching {
            PenpotOAuthFlowBuilder.prepare(
                discovery(tokenEndpoint = "https://evil.example/oauth/token")
            )
        }.isFailure)
    }
}
