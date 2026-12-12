package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NousAppFunctionInputPolicyTest {
    @Test fun acceptsBoundedPlainResearchQueries() {
        assertEquals("best free offline maps", NousAppFunctionInputPolicy.normalizeQuery("  best free offline maps  "))
        assertNull(NousAppFunctionInputPolicy.normalizeQuery("  "))
        assertNull(NousAppFunctionInputPolicy.normalizeQuery("ab"))
        assertNull(NousAppFunctionInputPolicy.normalizeQuery("x".repeat(501)))
        assertNull(NousAppFunctionInputPolicy.normalizeQuery("news\u0000today"))
    }

    @Test fun acceptsOnlyCredentialFreeHttpsUrlsOnDefaultPort() {
        assertEquals("https://example.com/research", NousAppFunctionInputPolicy.normalizePublicHttpsUrl("https://example.com/research"))
        assertNull(NousAppFunctionInputPolicy.normalizePublicHttpsUrl("http://example.com"))
        assertNull(NousAppFunctionInputPolicy.normalizePublicHttpsUrl("file:///data/user/0/private"))
        assertNull(NousAppFunctionInputPolicy.normalizePublicHttpsUrl("https://user:pass@example.com/"))
        assertNull(NousAppFunctionInputPolicy.normalizePublicHttpsUrl("https://example.com:8443/"))
        assertNull(NousAppFunctionInputPolicy.normalizePublicHttpsUrl("https://example.com/with space"))
        assertNull(NousAppFunctionInputPolicy.normalizePublicHttpsUrl("https://" + "a".repeat(2_050) + ".com"))
    }
}
