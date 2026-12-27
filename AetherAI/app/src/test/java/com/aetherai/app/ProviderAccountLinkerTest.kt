package com.aetherai.app

import com.aetherai.app.data.IdentityBadge
import com.aetherai.app.data.LinkedProviderAccount
import com.aetherai.app.data.ProviderAccountLinker
import com.aetherai.app.data.ProviderAuthSupportMode
import com.aetherai.app.data.ProviderCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class ProviderAccountLinkerTest {

    @Test
    fun allBuiltInProvidersHaveAuthMetadata() {
        ProviderCatalog.builtIn.forEach { spec ->
            val meta = ProviderAccountLinker.metadataFor(spec.id)
            assertEquals(spec.id, meta.providerId)
            assertTrue(meta.ssoSummary.isNotBlank())
            assertTrue(meta.keySetupSteps.isNotEmpty())
            when (spec.id) {
                "pollinations" -> {
                    assertEquals(ProviderAuthSupportMode.DEVICE_CODE, meta.supportMode)
                    assertTrue(meta.consoleLoginUrl.startsWith("https://"))
                    assertTrue(meta.apiKeysPortalUrl.startsWith("https://"))
                    assertTrue(meta.ssoSummary.contains("Quest-only"))
                }
                "freeai" -> {
                    assertEquals(ProviderAuthSupportMode.DEVICE_CODE, meta.supportMode)
                    assertTrue(meta.consoleLoginUrl.startsWith("https://"))
                    assertTrue(meta.apiKeysPortalUrl.isBlank())
                    assertTrue(meta.ssoSummary.contains("device authorization"))
                }
                "openrouter" -> {
                    assertEquals(ProviderAuthSupportMode.DIRECT_OAUTH_PKCE, meta.supportMode)
                    assertTrue(meta.apiKeysPortalUrl.startsWith("https://"))
                }
                "local_device", "gemini_nano" -> {
                    assertEquals(ProviderAuthSupportMode.KEYLESS_FREE, meta.supportMode)
                    assertTrue(meta.apiKeysPortalUrl.isBlank())
                }
                "custom" -> {
                    assertEquals(ProviderAuthSupportMode.API_KEY_ONLY, meta.supportMode)
                }
                else -> {
                    if (meta.supportMode == ProviderAuthSupportMode.API_KEY_ONLY) {
                        assertTrue(meta.apiKeysPortalUrl.startsWith("https://"))
                    } else {
                        assertEquals(ProviderAuthSupportMode.WEB_SSO_CONSOLE, meta.supportMode)
                        assertTrue(meta.consoleLoginUrl.startsWith("https://"))
                        assertTrue(meta.apiKeysPortalUrl.startsWith("https://"))
                    }
                }
            }
        }
    }

    @Test
    fun pkceChallengeIsDeterministicBase64UrlSha256() {
        val verifier = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
        val challenge = ProviderAccountLinker.computeS256CodeChallenge(verifier)
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", challenge)
        assertFalse(challenge.contains("="))
        assertFalse(challenge.contains("+"))
        assertFalse(challenge.contains("/"))
        assertNotEquals(verifier, challenge)
    }

    @Test
    fun linkedAccountsSerializeAndDeserializeRoundTrip() {
        val original = mapOf(
            "gemini" to LinkedProviderAccount(
                providerId = "gemini",
                accountLabel = "robert@gmail.com",
                identityBadge = IdentityBadge.GOOGLE,
                authMethod = "Console SSO",
                linkedAtMillis = 1764144000000L,
                accessToken = "gemini-access-token-distinct",
                refreshToken = "gemini-refresh-token-distinct"
            ),
            "openrouter" to LinkedProviderAccount(
                providerId = "openrouter",
                accountLabel = "openrouter-oauth",
                identityBadge = IdentityBadge.GITHUB,
                authMethod = "OAuth PKCE",
                linkedAtMillis = 1764144050000L,
                accessToken = "openrouter-access-token-distinct",
                refreshToken = "openrouter-refresh-token-distinct"
            )
        )
        val json = ProviderAccountLinker.serializeLinkedAccountsJson(original)
        val restored = ProviderAccountLinker.parseLinkedAccountsJson(json)
        assertEquals(2, restored.size)
        assertEquals("robert@gmail.com", restored["gemini"]?.accountLabel)
        assertEquals(IdentityBadge.GOOGLE, restored["gemini"]?.identityBadge)
        assertEquals(IdentityBadge.GITHUB, restored["openrouter"]?.identityBadge)
        assertEquals("OAuth PKCE", restored["openrouter"]?.authMethod)
        assertEquals("gemini-access-token-distinct", restored["gemini"]?.accessToken)
        assertEquals("gemini-refresh-token-distinct", restored["gemini"]?.refreshToken)
        assertEquals("openrouter-access-token-distinct", restored["openrouter"]?.accessToken)
        assertEquals("openrouter-refresh-token-distinct", restored["openrouter"]?.refreshToken)
    }

    @Test
    fun oauthStateValidationRequiresExactOpaqueStateMatch() {
        val session = com.aetherai.app.data.PendingOAuthSession(
            providerId = "openrouter",
            codeVerifier = "verifier-123",
            state = "Expected-State-Token",
            redirectUri = ProviderAccountLinker.REDIRECT_URI,
            clientId = "nous-ai-android"
        )
        assertTrue(ProviderAccountLinker.validateOAuthState("Expected-State-Token", session))
        assertFalse(ProviderAccountLinker.validateOAuthState("wrong-state-token", session))
        assertFalse(ProviderAccountLinker.validateOAuthState(" Expected-State-Token", session))
        assertFalse(ProviderAccountLinker.validateOAuthState("Expected-State-Token ", session))
        assertFalse(ProviderAccountLinker.validateOAuthState("expected-state-token", session))
        assertFalse(ProviderAccountLinker.validateOAuthState("Expected-State", session))
        assertFalse(ProviderAccountLinker.validateOAuthState("Expected-State-Token-extra", session))
        assertFalse(ProviderAccountLinker.validateOAuthState(null, session))
        assertFalse(ProviderAccountLinker.validateOAuthState("", session))
        assertFalse(ProviderAccountLinker.validateOAuthState("Expected-State-Token", null))
        assertFalse(ProviderAccountLinker.validateOAuthState("unexpected", session.copy(state = "")))
        assertFalse(ProviderAccountLinker.validateOAuthState("unexpected", session.copy(state = "   ")))
    }
}
