package com.aetherai.app.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ProviderAccountLinkerStrictParsingTest {
    @Test fun strictDecoderPreservesAllValidLinkedAccountFields() {
        val raw = JSONObject().put(
            "openrouter",
            JSONObject()
                .put("providerId", "openrouter")
                .put("accountLabel", "Primary OpenRouter")
                .put("identityBadge", "google")
                .put("authMethod", "OAuth PKCE")
                .put("linkedAtMillis", 123L)
                .put("accessToken", "access")
                .put("refreshToken", "refresh")
        ).toString()
        val parsed = ProviderAccountLinker.parseLinkedAccountsJsonStrict(raw)
        assertEquals("Primary OpenRouter", parsed.getValue("openrouter").accountLabel)
        assertEquals("access", parsed.getValue("openrouter").accessToken)
        assertEquals("refresh", parsed.getValue("openrouter").refreshToken)
    }

    @Test fun strictDecoderRejectsMalformedRecordsInsteadOfDroppingThem() {
        assertThrows(IllegalArgumentException::class.java) {
            ProviderAccountLinker.parseLinkedAccountsJsonStrict(
                """{"openrouter":"not-an-object"}"""
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ProviderAccountLinker.parseLinkedAccountsJsonStrict(
                """{"openrouter":{"providerId":"github"}}"""
            )
        }
    }
}
