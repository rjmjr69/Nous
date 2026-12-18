package com.aetherai.app.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KiloFreeModelCatalogTest {
    @After fun tearDown() { KiloFreeModelCatalog.clearForTest() }

    @Test fun onlyExplicitFreeVariantsWithEveryPriceDimensionAtZeroAreEligible() {
        val json = """
            {"data":[
              {"id":"upstage/solar-mini-4-5-free","name":"Solar Free","isFree":true,"mayTrainOnYourPrompts":true,"pricing":{"prompt":"0","completion":"0","request":"0","image":"0"}},
              {"id":"paid/model:free","isFree":true,"pricing":{"prompt":"0","completion":"0","web_search":"0.01"}},
              {"id":"unverified/model:free","isFree":true,"pricing":{"prompt":"0","completion":"unknown"}},
              {"id":"kilo-auto/free","name":"Auto Free","isFree":true,"pricing":{"prompt":"0","completion":"0"}},
              {"id":"paid/model","isFree":false,"pricing":{"prompt":"0.000001","completion":"0.000002"}}
            ]}
        """.trimIndent()
        val models = KiloFreeModelCatalog.parseCatalog(json)
        assertEquals(listOf("upstage/solar-mini-4-5-free"), models.map { it.id })
        assertTrue(models.single().mayTrainOnYourPrompts)
    }

    @Test fun staleOrUnknownModelsAreNeverClassifiedAsFree() {
        val now = System.currentTimeMillis()
        KiloFreeModelCatalog.replaceForTest(listOf(KiloFreeModelInfo("solar/model:free","Solar",32000,2048,true)), now)
        assertEquals(ModelBillingTier.FREE, KiloFreeModelCatalog.tierFor("solar/model:free", now + 1))
        assertEquals(ModelBillingTier.UNKNOWN, KiloFreeModelCatalog.tierFor("other/model:free", now + 1))
        assertEquals(ModelBillingTier.UNKNOWN, KiloFreeModelCatalog.tierFor("solar/model:free", now + KiloFreeModelCatalog.MAX_AGE_MILLIS + 1))
    }

    @Test fun restoredCatalogRevalidatesEveryPricingDimension() {
        val valid = """[{\"id\":\"upstage/solar-mini-4-5-free\",\"name\":\"Solar\",\"isFree\":true,\"contextLength\":32000,\"maxCompletionTokens\":2048,\"mayTrainOnYourPrompts\":true,\"pricing\":{\"prompt\":\"0\",\"completion\":\"0\",\"request\":\"0\"}}]"""
        assertEquals(listOf("upstage/solar-mini-4-5-free"), KiloFreeModelCatalog.parseCachedCatalog(valid).map { it.id })
        val legacyWithoutPricing = """[{\"id\":\"solar/model:free\",\"name\":\"Solar\",\"isFree\":true}]"""
        assertTrue(KiloFreeModelCatalog.parseCachedCatalog(legacyWithoutPricing).isEmpty())
        val nowPaid = """[{\"id\":\"solar/model:free\",\"name\":\"Solar\",\"isFree\":true,\"pricing\":{\"prompt\":\"0\",\"completion\":\"0.00001\"}}]"""
        assertTrue(KiloFreeModelCatalog.parseCachedCatalog(nowPaid).isEmpty())
        val unknownPrice = """[{\"id\":\"solar/model:free\",\"name\":\"Solar\",\"isFree\":true,\"pricing\":{\"prompt\":\"0\",\"completion\":\"unknown\"}}]"""
        assertTrue(KiloFreeModelCatalog.parseCachedCatalog(unknownPrice).isEmpty())
    }

    @Test fun dynamicKiloAutoFreeRouterIsExcluded() {
        val models = KiloFreeModelCatalog.parseCatalog(
            """{"data":[{"id":"kilo-auto/free","name":"Auto Free","isFree":true,"pricing":{"prompt":"0","completion":"0"}},{"id":"kilo-auto/efficient","name":"Auto Efficient","isFree":true,"pricing":{"prompt":"0","completion":"0"}}]}"""
        )
        assertTrue(models.isEmpty())
    }
}
