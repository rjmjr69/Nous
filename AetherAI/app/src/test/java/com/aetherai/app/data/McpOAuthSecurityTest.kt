package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class McpOAuthSecurityTest {
    @Test fun protectedResourceDiscoveryUsesPathThenRoot() {
        assertEquals(
            listOf(
                "https://design.penpot.app/.well-known/oauth-protected-resource/mcp/stream",
                "https://design.penpot.app/.well-known/oauth-protected-resource"
            ),
            McpOAuthSecurity.protectedResourceMetadataCandidates("https://design.penpot.app/mcp/stream")
        )
    }

    @Test fun authorizationMetadataSupportsPathIssuerOrdering() {
        assertEquals(
            listOf(
                "https://auth.example/.well-known/oauth-authorization-server/tenant",
                "https://auth.example/.well-known/openid-configuration/tenant",
                "https://auth.example/tenant/.well-known/openid-configuration"
            ),
            McpOAuthSecurity.authorizationServerMetadataCandidates("https://auth.example/tenant")
        )
    }

    @Test fun rejectsInsecureOrCredentialBearingMetadataTargets() {
        assertTrue(runCatching {
            McpOAuthSecurity.protectedResourceMetadataCandidates("http://design.penpot.app/mcp/stream")
        }.isFailure)
        assertTrue(runCatching {
            McpOAuthSecurity.protectedResourceMetadataCandidates("https://user:pass@design.penpot.app/mcp")
        }.isFailure)
        assertTrue(runCatching {
            McpOAuthSecurity.protectedResourceMetadataCandidates("https://design.penpot.app/mcp?token=secret")
        }.isFailure)
    }

    @Test fun metadataIssuerMustMatchExactly() {
        assertTrue(McpOAuthSecurity.validateMetadataIssuer(
            "https://auth.example/tenant", "https://auth.example/tenant"
        ))
        assertFalse(McpOAuthSecurity.validateMetadataIssuer(
            "https://attacker.example", "https://auth.example"
        ))
        assertFalse(McpOAuthSecurity.validateMetadataIssuer(
            "https://auth.example/tenant", "https://auth.example/other"
        ))
    }

    @Test fun pkceRequestUsesS256AndResourceBinding() {
        val request = McpOAuthSecurity.createPkceRequest(
            authorizationEndpoint = "https://auth.example/authorize",
            clientId = "nous-client",
            redirectUri = "com.aetherai.app:/oauth/callback",
            resource = "https://design.penpot.app/mcp/stream",
            issuer = "https://auth.example",
            scopes = listOf("design:read")
        )
        assertTrue(request.authorizationUrl.contains("code_challenge_method=S256"))
        assertTrue(request.authorizationUrl.contains("response_type=code"))
        assertTrue(request.authorizationUrl.contains("resource=https%3A%2F%2Fdesign.penpot.app%2Fmcp%2Fstream"))
        assertEquals(43, request.codeVerifier.length)
        assertEquals(43, request.state.length)
    }

    @Test fun callbackAcceptsExactRedirectAndMatchingState() {
        val result = McpOAuthSecurity.validateCallback(
            "com.aetherai.app:/oauth/callback?code=one-time-code&state=expected",
            "com.aetherai.app:/oauth/callback",
            "expected"
        )
        assertEquals(McpOAuthSecurity.CallbackResult.Success("one-time-code"), result)
    }

    @Test fun callbackRejectsStateMismatchRedirectMismatchAndDuplicateParameters() {
        assertTrue(McpOAuthSecurity.validateCallback(
            "com.aetherai.app:/oauth/callback?code=x&state=wrong",
            "com.aetherai.app:/oauth/callback", "expected"
        ) is McpOAuthSecurity.CallbackResult.Failure)
        assertTrue(McpOAuthSecurity.validateCallback(
            "com.aetherai.app:/other?code=x&state=expected",
            "com.aetherai.app:/oauth/callback", "expected"
        ) is McpOAuthSecurity.CallbackResult.Failure)
        assertTrue(McpOAuthSecurity.validateCallback(
            "com.aetherai.app:/oauth/callback?code=x&state=expected&state=expected",
            "com.aetherai.app:/oauth/callback", "expected"
        ) is McpOAuthSecurity.CallbackResult.Failure)
    }

    @Test fun pkceRejectsUnsafeRedirectAndAuthorizationEndpointQuery() {
        assertTrue(runCatching {
            McpOAuthSecurity.createPkceRequest(
                "https://auth.example/authorize?redirect=https://attacker.example",
                "nous-client",
                "http://attacker.example/callback",
                "https://design.penpot.app/mcp/stream",
                "https://auth.example"
            )
        }.isFailure)
        assertTrue(runCatching {
            McpOAuthSecurity.createPkceRequest(
                "https://auth.example/authorize",
                "nous-client",
                "javascript:alert(1)",
                "https://design.penpot.app/mcp/stream",
                "https://auth.example"
            )
        }.isFailure)
    }

    @Test fun pendingAuthorizationIsConsumedExactlyOnce() {
        val request = McpOAuthSecurity.createPkceRequest(
            "https://auth.example/authorize",
            "nous-client",
            "com.aetherai.app:/oauth/callback",
            "https://design.penpot.app/mcp/stream",
            "https://auth.example"
        )
        val store = McpOAuthSecurity.PendingAuthorizationStore()
        store.begin(request)
        val callback = "com.aetherai.app:/oauth/callback?code=once&state=" + request.state
        val first = store.consume(callback)
        assertTrue(first is McpOAuthSecurity.PendingFlowResult.Accepted)
        val accepted = (first as McpOAuthSecurity.PendingFlowResult.Accepted).authorization
        assertEquals(request.codeVerifier, accepted.codeVerifier)
        assertEquals(request.resource, accepted.resource)
        assertTrue(store.consume(callback) is McpOAuthSecurity.PendingFlowResult.Rejected)
    }

    @Test fun staleCallbackDoesNotConsumeCurrentPendingAuthorization() {
        val request = McpOAuthSecurity.createPkceRequest(
            "https://auth.example/authorize",
            "nous-client",
            "com.aetherai.app:/oauth/callback",
            "https://design.penpot.app/mcp/stream",
            "https://auth.example"
        )
        val store = McpOAuthSecurity.PendingAuthorizationStore()
        store.begin(request)

        val stale = store.consume(
            "com.aetherai.app:/oauth/callback?code=stale&state=wrong-state"
        )
        assertTrue(stale is McpOAuthSecurity.PendingFlowResult.Rejected)

        val valid = store.consume(
            "com.aetherai.app:/oauth/callback?code=current&state=" + request.state
        )
        assertTrue(valid is McpOAuthSecurity.PendingFlowResult.Accepted)
        assertEquals(
            "current",
            (valid as McpOAuthSecurity.PendingFlowResult.Accepted).authorization.code
        )
    }

    @Test fun callbackReportsAuthorizationDenialWithoutTreatingItAsSuccess() {
        assertEquals(
            McpOAuthSecurity.CallbackResult.Failure("access_denied"),
            McpOAuthSecurity.validateCallback(
                "com.aetherai.app:/oauth/callback?error=access_denied&state=expected",
                "com.aetherai.app:/oauth/callback", "expected"
            )
        )
    }
}
