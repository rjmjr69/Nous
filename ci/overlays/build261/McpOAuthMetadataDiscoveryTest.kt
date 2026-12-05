package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class McpOAuthMetadataDiscoveryTest {
    private val resource = "https://design.penpot.app/mcp/stream"
    private val issuer = "https://design.penpot.app/api/mcp/oauth"

    private fun prm(
        resourceValue: String = resource,
        servers: String = "\"$issuer\""
    ) = """{"resource":"$resourceValue","authorization_servers":[$servers],"scopes_supported":["design:read","profile"]}"""

    private fun asMetadata(
        issuerValue: String = issuer,
        pkce: String = "\"S256\"",
        authMethods: String = "\"none\"",
        cimd: Boolean = true
    ) = """{
        "issuer":"$issuerValue",
        "authorization_endpoint":"https://design.penpot.app/api/mcp/oauth/authorize",
        "token_endpoint":"https://design.penpot.app/api/mcp/oauth/token",
        "response_types_supported":["code"],
        "code_challenge_methods_supported":[$pkce],
        "token_endpoint_auth_methods_supported":[$authMethods],
        "client_id_metadata_document_supported":$cimd
    }"""

    private class FakeTransport(
        private val responses: MutableMap<String, McpOAuthMetadataDiscovery.HttpResult>
    ) : McpOAuthMetadataDiscovery.MetadataHttpTransport {
        val requested = mutableListOf<String>()
        override fun get(url: String, maxBytes: Int): McpOAuthMetadataDiscovery.HttpResult {
            requested += url
            return responses[url] ?: McpOAuthMetadataDiscovery.HttpResult(404, "application/json", ByteArray(0))
        }
    }

    private fun json(body: String) = McpOAuthMetadataDiscovery.HttpResult(
        200, "application/json; charset=utf-8", body.toByteArray()
    )

    @Test fun discoversResourceAndIssuerBoundAuthorizationMetadata() {
        val challengeUrl = "https://design.penpot.app/api/mcp/oauth/resource"
        val asUrl = McpOAuthSecurity.authorizationServerMetadataCandidates(issuer).first()
        val livePrm = """{"resource":"https://design.penpot.app/mcp/stream","authorization_servers":["https://design.penpot.app/api/mcp/oauth"],"scopes_supported":["mcp"],"bearer_methods_supported":["header"],"resource_name":"Penpot MCP"}"""
        val liveAs = """{"grant_types_supported":["authorization_code"],"token_endpoint_auth_methods_supported":["none","client_secret_basic","client_secret_post"],"authorization_response_iss_parameter_supported":true,"registration_endpoint":"https://design.penpot.app/api/mcp/oauth/register","authorization_endpoint":"https://design.penpot.app/api/mcp/oauth/authorize","scopes_supported":["mcp"],"issuer":"https://design.penpot.app/api/mcp/oauth","code_challenge_methods_supported":["S256"],"client_id_metadata_document_supported":true,"response_types_supported":["code"],"token_endpoint":"https://design.penpot.app/api/mcp/oauth/token"}"""
        val transport = FakeTransport(mutableMapOf(challengeUrl to json(livePrm), asUrl to json(liveAs)))
        val result = McpOAuthMetadataDiscovery(transport).discover(resource, challengeUrl)
        assertEquals(resource, result.protectedResource.resource)
        assertEquals(listOf(issuer), result.protectedResource.authorizationServers)
        assertEquals(issuer, result.authorizationServer.issuer)
        assertTrue(result.authorizationServer.clientIdMetadataDocumentSupported)
        assertTrue(result.authorizationServer.codeChallengeMethodsSupported.contains("S256"))
        assertEquals(listOf("mcp"), result.authorizationServer.scopesSupported)
        assertTrue(result.authorizationServer.authorizationResponseIssuerParameterSupported)
        assertEquals(listOf(challengeUrl, asUrl), transport.requested)
    }

    @Test fun rejectsResourceIdentifierMismatch() {
        val discovery = McpOAuthMetadataDiscovery(FakeTransport(mutableMapOf()))
        try {
            discovery.parseProtectedResourceMetadata(prm("https://evil.example/mcp"), resource)
            fail("Expected resource mismatch rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("resource identifier mismatch"))
        }
    }

    @Test fun rejectsIssuerMismatch() {
        val discovery = McpOAuthMetadataDiscovery(FakeTransport(mutableMapOf()))
        try {
            discovery.parseAuthorizationServerMetadata(asMetadata("https://evil.example"), issuer)
            fail("Expected issuer mismatch rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("issuer mismatch"))
        }
    }

    @Test fun rejectsAuthorizationServerWithoutPkceS256() {
        val discovery = McpOAuthMetadataDiscovery(FakeTransport(mutableMapOf()))
        try {
            discovery.parseAuthorizationServerMetadata(asMetadata(pkce = "\"plain\""), issuer)
            fail("Expected missing PKCE S256 rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("PKCE S256"))
        }
    }

    @Test fun rejectsAuthorizationServerWithoutAuthorizationCodeGrant() {
        val discovery = McpOAuthMetadataDiscovery(FakeTransport(mutableMapOf()))
        val invalid = asMetadata().replace(
            "\"response_types_supported\":[\"code\"],",
            "\"response_types_supported\":[\"code\"],\"grant_types_supported\":[\"client_credentials\"],"
        )
        try {
            discovery.parseAuthorizationServerMetadata(invalid, issuer)
            fail("Expected authorization-code grant rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("authorization-code grant"))
        }
    }

    @Test fun rejectsAuthorizationServerWithoutPublicClientAuthentication() {
        val discovery = McpOAuthMetadataDiscovery(FakeTransport(mutableMapOf()))
        try {
            discovery.parseAuthorizationServerMetadata(asMetadata(authMethods = "\"client_secret_basic\""), issuer)
            fail("Expected public-client authentication rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("public-client"))
        }
    }

    @Test fun rejectsCrossOriginMetadataRedirect() {
        val prmUrl = McpOAuthSecurity.protectedResourceMetadataCandidates(resource).first()
        val transport = FakeTransport(mutableMapOf(
            prmUrl to McpOAuthMetadataDiscovery.HttpResult(
                302, null, ByteArray(0), "https://evil.example/metadata"
            )
        ))
        try {
            McpOAuthMetadataDiscovery(transport).discover(resource)
            fail("Expected cross-origin redirect rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("Cross-origin"))
        }
        assertEquals(listOf(prmUrl), transport.requested)
    }

    @Test fun followsAtMostOneSameOriginRedirect() {
        val prmUrl = McpOAuthSecurity.protectedResourceMetadataCandidates(resource).first()
        val redirected = "https://design.penpot.app/.well-known/penpot-resource.json"
        val asUrl = McpOAuthSecurity.authorizationServerMetadataCandidates(issuer).first()
        val transport = FakeTransport(mutableMapOf(
            prmUrl to McpOAuthMetadataDiscovery.HttpResult(307, null, ByteArray(0), redirected),
            redirected to json(prm()),
            asUrl to json(asMetadata())
        ))
        val result = McpOAuthMetadataDiscovery(transport).discover(resource)
        assertEquals(resource, result.protectedResource.resource)
        assertEquals(listOf(prmUrl, redirected, asUrl), transport.requested)
    }

    @Test fun rejectsOversizedMetadataDocument() {
        val discovery = McpOAuthMetadataDiscovery(FakeTransport(mutableMapOf()))
        val oversized = " ".repeat(McpOAuthMetadataDiscovery.MAX_METADATA_BYTES + 1)
        try {
            discovery.parseProtectedResourceMetadata(oversized, resource)
            fail("Expected oversized document rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("exceeds"))
        }
    }

    @Test fun rejectsNonJsonMetadataContentType() {
        val prmUrl = McpOAuthSecurity.protectedResourceMetadataCandidates(resource).first()
        val transport = FakeTransport(mutableMapOf(
            prmUrl to McpOAuthMetadataDiscovery.HttpResult(200, "text/html", prm().toByteArray())
        ))
        try {
            McpOAuthMetadataDiscovery(transport).discover(resource)
            fail("Expected content type rejection.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("not JSON"))
        }
    }

    @Test fun metadataTransportContractCannotAcceptBearerCredentials() {
        val methods = McpOAuthMetadataDiscovery.MetadataHttpTransport::class.java.methods
        val get = methods.single { it.name == "get" }
        assertEquals(2, get.parameterCount)
        assertEquals(String::class.java, get.parameterTypes[0])
        assertEquals(Int::class.javaPrimitiveType, get.parameterTypes[1])
    }
}
