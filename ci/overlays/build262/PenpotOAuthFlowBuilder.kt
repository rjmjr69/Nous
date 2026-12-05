package com.aetherai.app.data

data class PreparedPenpotOAuth(
    val pending: PendingPenpotOAuth,
    val authorizationUrl: String
)

/** Builds the exact Penpot OAuth request only from verified discovery output. */
object PenpotOAuthFlowBuilder {
    const val PENDING_LIFETIME_MILLIS = 10 * 60 * 1000L

    fun prepare(
        discovery: McpOAuthMetadataDiscovery.Discovery,
        nowMillis: Long = System.currentTimeMillis()
    ): PreparedPenpotOAuth {
        val resource = discovery.protectedResource
        val server = discovery.authorizationServer
        require(resource.resource == PenpotOAuthClientMetadata.RESOURCE) {
            "Discovered Penpot resource does not match the configured MCP endpoint."
        }
        require(server.issuer == "https://design.penpot.app/api/mcp/oauth") {
            "Discovered Penpot issuer does not match the configured hosted service."
        }
        require(server.clientIdMetadataDocumentSupported) {
            "Penpot authorization server does not advertise CIMD support."
        }
        require(server.authorizationResponseIssuerParameterSupported) {
            "Penpot authorization server must return the RFC 9207 issuer parameter."
        }
        val resourceScopes = resource.scopesSupported.toSet()
        val serverScopes = server.scopesSupported.toSet()
        val acceptedScopes = if (serverScopes.isEmpty()) resourceScopes else resourceScopes.intersect(serverScopes)
        require("mcp" in acceptedScopes) {
            "Penpot resource and authorization server do not both advertise the MCP scope."
        }
        val request = McpOAuthSecurity.createPkceRequest(
            authorizationEndpoint = server.authorizationEndpoint,
            clientId = PenpotOAuthClientMetadata.CLIENT_ID,
            redirectUri = PenpotOAuthClientMetadata.REDIRECT_URI,
            resource = resource.resource,
            issuer = server.issuer,
            scopes = listOf("mcp")
        )
        require(PenpotOAuthCallbackValidator.isReverseDomainRedirect(request.redirectUri)) {
            "Penpot requires a reverse-domain native callback."
        }
        val pending = PendingPenpotOAuth(
            clientId = PenpotOAuthClientMetadata.CLIENT_ID,
            redirectUri = request.redirectUri,
            issuer = server.issuer,
            resource = resource.resource,
            authorizationEndpoint = server.authorizationEndpoint,
            tokenEndpoint = server.tokenEndpoint,
            codeVerifier = request.codeVerifier,
            state = request.state,
            requireIssuerParameter = true,
            createdAtMillis = nowMillis,
            expiresAtMillis = Math.addExact(nowMillis, PENDING_LIFETIME_MILLIS)
        )
        return PreparedPenpotOAuth(pending, request.authorizationUrl)
    }
}
