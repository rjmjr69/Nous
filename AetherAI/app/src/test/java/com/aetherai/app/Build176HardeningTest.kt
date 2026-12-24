package com.aetherai.app

import com.aetherai.app.data.DeepControlPolicy
import com.aetherai.app.data.NousDeepControlGuard
import com.aetherai.app.data.NousSecurityHardening
import com.aetherai.app.data.ProviderCatalog
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Build176HardeningTest {
    @Test
    fun customEndpointRequiresHttpsOrLoopback() {
        assertFalse(NousSecurityHardening.validateCustomEndpointUrl("http://remote-server.example.com/v1").first)
        assertTrue(NousSecurityHardening.validateCustomEndpointUrl("https://remote-server.example.com/v1").first)
        assertTrue(NousSecurityHardening.validateCustomEndpointUrl("http://127.0.0.1:11434/v1").first)
        assertFalse(NousSecurityHardening.validateCustomEndpointUrl("http://ollama.local:11434/v1").first)
        assertFalse(NousSecurityHardening.validateCustomEndpointUrl("https://user:pass@example.com/v1").first)
        assertFalse(NousSecurityHardening.validateCustomEndpointUrl("https://example.com/v1#fragment").first)
    }

    @Test
    fun freeOnlyModeBlocksPaidAndUnknownModels() {
        assertFalse(ProviderCatalog.isModelFreeTier("pollinations", "openai"))
        assertFalse(ProviderCatalog.isModelFreeTier("anthropic", "claude-opus-5-5"))
        assertFalse(ProviderCatalog.isModelFreeTier("custom", "unverified-remote-model"))
        assertFalse(ProviderCatalog.isModelFreeTier("custom", "llama3.2"))
        assertFalse(ProviderCatalog.isModelFreeTier("groq", "unknown-model-id"))
        assertFalse(ProviderCatalog.isModelFreeTier("unknown-provider", "openai"))
        assertTrue(ProviderCatalog.isModelFreeTier("local_device", "auto-local"))
        assertFalse(ProviderCatalog.isModelFreeTier("local_device", "gemma-4-e2b-it"))
    }

    @Test
    fun conversationIdsMustBeCanonicalUuidStrings() {
        assertTrue(NousSecurityHardening.isValidConversationId("123e4567-e89b-12d3-a456-426614174000"))
        assertFalse(NousSecurityHardening.isValidConversationId("1-1-1-1-1"))
        assertFalse(NousSecurityHardening.isValidConversationId("../../outside"))
    }

    @Test
    fun auditRedactionMasksEmailPhoneAndProviderSecrets() {
        val redacted = NousSecurityHardening.redactPersonalData(
            "Contact jane@example.com at (617) 555-0199; Bearer abcdefghijklmnop"
        )
        assertFalse(redacted.contains("jane@example.com"))
        assertFalse(redacted.contains("555-0199"))
        assertFalse(redacted.contains("abcdefghijklmnop"))
        assertTrue(redacted.contains("[REDACTED_EMAIL]"))
        assertTrue(redacted.contains("[REDACTED_PHONE]"))
        assertTrue(redacted.contains("[REDACTED_SECRET]"))
    }

    @Test
    fun accessibilityDeniesByDefaultWhenAllowlistEmpty() {
        val policy = DeepControlPolicy(accessibilityUiEnabled = true, allowedPackages = emptyList())
        val (allowed, _) = NousDeepControlGuard.isPackagePermitted(policy, "com.example.targetapp")
        assertFalse(allowed)
        assertTrue(NousDeepControlGuard.isPackagePermitted(policy, "com.aetherai.app").first)
    }
}
