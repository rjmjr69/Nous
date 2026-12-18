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
              {"id":"solar/model:free","name":"Solar Free","isFree":true,"mayTrainOnYourPrompts":true,"pricing":{"prompt":"0","completion":"0","request":"0","image":"0"}},
              {"id":"paid/model:free","isFree":true,"pricing":{"prompt":"0","completion":"0","web_search":"0.01"}},
              {"id":"unverified/model:free","isFree":true,"pricing":{"prompt":"0","completion":"unknown"}},
              {"id":"free-looking/model","isFree":true,"pricing":{"prompt":"0","completion":"0"}},
              {"id":"paid/model","isFree":false,"pricing":{"prompt":"0.000001","completion":"0.000002"}}
            ]}
        """.trimIndent()
        val models = KiloFreeModelCatalog.parseCatalog(json)
        assertEquals(listOf("solar/model:free"), models.map { it.id })
        assertTrue(models.single().mayTrainOnYourPrompts)
    }

    @Test fun staleOrUnknownModelsAreNeverClassifiedAsFree() {
        val now = System.currentTimeMillis()
        KiloFreeModelCatalog.replaceForTest(listOf(KiloFreeModelInfo("solar/model:free","Solar",32000,2048,true)), now)
        assertEquals(ModelBillingTier.FREE, KiloFreeModelCatalog.tierFor("solar/model:free", now + 1))
        assertEquals(ModelBillingTier.UNKNOWN, KiloFreeModelCatalog.tierFor("other/model:free", now + 1))
        assertEquals(ModelBillingTier.UNKNOWN, KiloFreeModelCatalog.tierFor("solar/model:free", now + KiloFreeModelCatalog.MAX_AGE_MILLIS + 1))
    }

    @Test fun dynamicKiloAutoFreeRouterIsExcluded() {
        val models = KiloFreeModelCatalog.parseCatalog(
            """{"data":[{"id":"kilo-auto/free","name":"Auto Free","isFree":true,"pricing":{"prompt":"0","completion":"0"}}]}"""
        )
        assertTrue(models.isEmpty())
    }
}
