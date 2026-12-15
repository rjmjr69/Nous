package com.aetherai.app

import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.NousSecurityHardening
import com.aetherai.app.data.OpenRouterModelCatalog
import com.aetherai.app.data.ProviderCatalog
import com.aetherai.app.data.OpenRouterModelInfo
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NousSecurityHardeningTest {

    @Test
    fun validatesCustomEndpoints() {
        assertTrue(NousSecurityHardening.validateCustomEndpointUrl("https://api.example.com/v1").first)
        assertTrue(NousSecurityHardening.validateCustomEndpointUrl("http://127.0.0.1:11434/v1").first)
        assertFalse(NousSecurityHardening.validateCustomEndpointUrl("http://remote-host.example.com/v1").first)
        assertFalse(NousSecurityHardening.validateCustomEndpointUrl("not-a-url").first)
    }

    @Test
    fun classifiesFreePaidAndUnknownModels() {
        assertEquals(ModelBillingTier.UNKNOWN, NousSecurityHardening.classifyModelBillingTier("gemini", "gemini-3.5-flash"))
        assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode("gemini", "gemini-3.5-flash"))
        listOf("mistral", "groq", "cerebras", "pollinations").forEach { provider ->
            assertEquals(ModelBillingTier.UNKNOWN, NousSecurityHardening.classifyModelBillingTier(provider, "default-model"))
            assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode(provider, "default-model"))
        }
        assertEquals(ModelBillingTier.FREE, NousSecurityHardening.classifyModelBillingTier("local_device", "auto-local"))
        assertEquals(ModelBillingTier.PAID, NousSecurityHardening.classifyModelBillingTier("deepseek", "deepseek-flash"))
        assertEquals(ModelBillingTier.UNKNOWN, NousSecurityHardening.classifyModelBillingTier("custom", "unverified-endpoint-model"))
        assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode("custom", "unverified-endpoint-model"))
        OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("provider/model:free","Free",ModelBillingTier.FREE,"0","0",false)))
        assertEquals(ModelBillingTier.FREE,NousSecurityHardening.classifyModelBillingTier("openrouter","provider/model:free"))
        assertEquals(ModelBillingTier.UNKNOWN,NousSecurityHardening.classifyModelBillingTier("openrouter","unlisted/model:free"))
        OpenRouterModelCatalog.replace(emptyList())
    }

    @Test
    fun preventsConversationPathTraversalAndRedactsPii() {
        val dir = File(System.getProperty("java.io.tmpdir"), "nous_test_convs")
        dir.mkdirs()
        assertNull(NousSecurityHardening.resolveSafeConversationFile(dir, "../secret"))
        assertNull(NousSecurityHardening.resolveSafeConversationFile(dir, "not-a-uuid"))
        assertNotNull(NousSecurityHardening.resolveSafeConversationFile(dir, "550e8400-e29b-41d4-a716-446655440000"))

        val redacted = NousSecurityHardening.redactPersonalData("Call 352-555-0199 or email test@example.com")
        assertFalse(redacted.contains("352-555-0199"))
        assertFalse(redacted.contains("test@example.com"))
    }

    @Test
    fun geminiFreeTierRequiresOwnerVerificationAndCurrentFreeModelAllowlist() {
        assertFalse(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.8-flash"))
        assertFalse(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash-lite"))
        assertTrue(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.8-flash", geminiFreeTierVerified = true))
        assertTrue(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.6-flash", geminiFreeTierVerified = true))
        assertTrue(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash-lite", geminiFreeTierVerified = true))
        assertFalse(ProviderCatalog.isModelFreeTier("gemini", "gemini-2.5-flash", geminiFreeTierVerified = true))
        assertFalse(ProviderCatalog.isModelFreeTier("gemini", "unknown-model", geminiFreeTierVerified = true))
    }

    @Test
    fun migratesRetiredGeminiModelSelectionsToCurrentModels() {
        assertEquals("gemini-3.5-flash-lite", ProviderCatalog.normalizeModelId("gemini", "gemini-2.5-flash"))
        assertEquals("gemini-3.5-flash-lite", ProviderCatalog.normalizeModelId("gemini", "gemini-2.5-flash-lite"))
        assertEquals("gemini-3.5-flash-lite", ProviderCatalog.normalizeModelId("gemini", "gemini-3.1-flash-lite"))
        assertEquals("gemini-3.6-flash", ProviderCatalog.normalizeModelId("gemini", "gemini-3.5-flash"))
        assertEquals("gemini-3.6-flash", ProviderCatalog.normalizeModelId("gemini", "gemini-3-flash-preview"))
        assertEquals("gemini-3.8-flash", ProviderCatalog.normalizeModelId("gemini", "gemini-3.7-flash"))
        assertEquals("llama-3.3-70b-versatile", ProviderCatalog.normalizeModelId("groq", "llama-3.3-70b-versatile"))
    }

    @Test
    fun freeOnlyGeminiBlockExplainsOwnerVerificationWithoutAllowingPaidRoutes() {
        val router = com.aetherai.app.data.QuotaAwareRouter(emptyMap(), mapOf("gemini" to "test-key"))
        val unverified = com.aetherai.app.data.ProviderRoute(
            providerId = "gemini",
            model = "gemini-3.8-flash",
            isFreeTier = false
        )
        val blocked = runCatching {
            router.filterEligibleRoutes(
                listOf(unverified),
                com.aetherai.app.data.ChatOptions(freeOnlyMode = true, allowPaidApi = false)
            )
        }.exceptionOrNull()
        assertTrue(blocked is IllegalStateException)
        assertTrue(blocked?.message.orEmpty().contains("Gemini Free Tier Confirmed"))
        assertTrue(blocked?.message.orEmpty().contains("Paid routes remain blocked"))

        val verified = unverified.copy(isFreeTier = true)
        assertEquals(
            listOf(verified),
            router.filterEligibleRoutes(
                listOf(verified),
                com.aetherai.app.data.ChatOptions(freeOnlyMode = true, allowPaidApi = false)
            )
        )
    }

    @Test
    fun geminiFreeTierAttestationIsOwnerOnlyAndNeverInheritedByGuests() {
        assertTrue(ProviderCatalog.isGeminiFreeTierVerifiedForSession(true, ownerUnlocked = true, guestMode = false))
        assertFalse(ProviderCatalog.isGeminiFreeTierVerifiedForSession(true, ownerUnlocked = true, guestMode = true))
        assertFalse(ProviderCatalog.isGeminiFreeTierVerifiedForSession(true, ownerUnlocked = false, guestMode = false))
        assertFalse(ProviderCatalog.isGeminiFreeTierVerifiedForSession(false, ownerUnlocked = true, guestMode = false))
    }

    @Test
    fun restoredProviderModelSettingsMergeAndNormalizeBeforePersistence() {
        val current = mapOf(
            "openrouter" to "openrouter/free-model",
            "groq" to "llama-3.3-70b-versatile",
            "gemini" to "gemini-3.5-flash"
        )
        val restored = mapOf<String, Any?>(
            "provider_models_json" to """{"gemini":"gemini-2.5-flash","pollinations":"openai"}""",
            "gemini_model" to "gemini-3.5-flash"
        )

        val normalized = ProviderCatalog.normalizeRestoredProviderModelSettings(current, restored)
        assertEquals("gemini-3.5-flash-lite", normalized.providerModels["gemini"])
        assertEquals("openrouter/free-model", normalized.providerModels["openrouter"])
        assertEquals("llama-3.3-70b-versatile", normalized.providerModels["groq"])
        assertEquals("openai", normalized.providerModels["pollinations"])
        assertEquals("gemini-3.5-flash-lite", normalized.settings["gemini_model"])
        val persistedModels = org.json.JSONObject(normalized.settings["provider_models_json"] as String)
        assertEquals("gemini-3.5-flash-lite", persistedModels.getString("gemini"))
        assertEquals("openrouter/free-model", persistedModels.getString("openrouter"))
    }

    @Test
    fun legacyGeminiModelRestoreIsMergedAndMalformedModelMapFailsClosed() {
        val normalized = ProviderCatalog.normalizeRestoredProviderModelSettings(
            currentModels = mapOf("openrouter" to "openrouter/free-model"),
            restoredSettings = mapOf("gemini_model" to "gemini-3.5-flash")
        )
        assertEquals("gemini-3.6-flash", normalized.providerModels["gemini"])
        assertEquals("openrouter/free-model", normalized.providerModels["openrouter"])
        assertEquals("gemini-3.6-flash", normalized.settings["gemini_model"])

        val legacyOnly = ProviderCatalog.normalizeRestoredProviderModelSettings(
            currentModels = mapOf("gemini" to "gemini-3.8-flash"),
            restoredSettings = mapOf("gemini_model" to "gemini-2.5-flash")
        )
        assertEquals("gemini-3.5-flash-lite", legacyOnly.providerModels["gemini"])
        assertEquals("gemini-3.5-flash-lite", legacyOnly.settings["gemini_model"])

        val malformed = runCatching {
            ProviderCatalog.normalizeRestoredProviderModelSettings(
                emptyMap(),
                mapOf("provider_models_json" to "{not-json")
            )
        }.exceptionOrNull()
        assertTrue(malformed is IllegalArgumentException)
    }
}
