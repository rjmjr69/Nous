package com.aetherai.app

import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.NousSecurityHardening
import com.aetherai.app.data.OpenRouterModelCatalog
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
        assertEquals(ModelBillingTier.FREE, NousSecurityHardening.classifyModelBillingTier("local_device", "gemma-3-1b-it"))
        assertEquals(ModelBillingTier.FREE, NousSecurityHardening.classifyModelBillingTier("local_device", "legacy-imported-model-id"))
        assertEquals(ModelBillingTier.FREE, NousSecurityHardening.classifyModelBillingTier("openrouter", "openrouter/free"))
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
}
