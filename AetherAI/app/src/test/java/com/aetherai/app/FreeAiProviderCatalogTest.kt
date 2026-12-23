package com.aetherai.app

import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.NousSecurityHardening
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeAiProviderCatalogTest {
    @Test
    fun onlyDocumentedFreeAiAutoModelsAreEligibleInFreeOnlyMode() {
        listOf("auto/chat:free", "auto/coding:free", "auto/reasoning:free").forEach { model ->
            assertEquals(ModelBillingTier.FREE, NousSecurityHardening.classifyModelBillingTier("freeai", model))
            assertTrue(NousSecurityHardening.isAllowedInFreeOnlyMode("freeai", model))
        }
        listOf("auto", "premium/model", "unknown:free").forEach { model ->
            assertEquals(ModelBillingTier.UNKNOWN, NousSecurityHardening.classifyModelBillingTier("freeai", model))
            assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode("freeai", model))
        }
    }
}
