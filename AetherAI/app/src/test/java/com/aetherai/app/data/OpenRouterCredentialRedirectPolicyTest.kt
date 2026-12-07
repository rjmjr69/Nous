package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Test

class OpenRouterCredentialRedirectPolicyTest {
    @Test
    fun authenticatedModelCatalogClientDoesNotFollowHttpOrHttpsRedirects() {
        assertFalse(OpenRouterModelCatalog.client.followRedirects)
        assertFalse(OpenRouterModelCatalog.client.followSslRedirects)
    }

    @Test
    fun authenticatedProviderEndpointCatalogClientDoesNotFollowHttpOrHttpsRedirects() {
        assertFalse(OpenRouterEndpointCatalog.client.followRedirects)
        assertFalse(OpenRouterEndpointCatalog.client.followSslRedirects)
    }
}
