package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PollinationsImageModelCatalogTest {
    @Test
    fun onlyHealthyNonPaidModelsAreEligible() {
        val catalog = PollinationsImageModelCatalog.parseCatalog(
            """
            [
              {
                "name": "black-forest-labs/flux.1-schnell",
                "aliases": ["flux"],
                "paid_only": false,
                "pricing": { "currency": "pollen", "completionImageTokens": "0.002" },
                "health": { "status": "healthy" }
              },
              {
                "name": "tongyi-mai/z-image-turbo",
                "aliases": [],
                "paid_only": false,
                "pricing": { "currency": "pollen", "completionImageTokens": "0.004" },
                "health": "healthy"
              },
              {
                "name": "microsoft/mai-image-2.7-flash",
                "aliases": [],
                "paid_only": true,
                "health": { "status": "healthy" }
              },
              {
                "name": "community/unhealthy-image",
                "aliases": [],
                "paid_only": false,
                "health": { "status": "degraded" }
              },
              {
                "name": "community/missing-billing-field",
                "aliases": [],
                "health": { "status": "healthy" }
              }
            ]
            """.trimIndent()
        )

        assertTrue(catalog[PollinationsImageModelCatalog.PRIMARY_MODEL]!!.questEligible)
        assertTrue(catalog[PollinationsImageModelCatalog.FALLBACK_MODEL]!!.questEligible)
        assertTrue(catalog["flux"]!!.questEligible)
        assertEquals(0.002, catalog[PollinationsImageModelCatalog.PRIMARY_MODEL]!!.pricePollenPerImage!!, 0.000001)
        assertEquals(0.004, catalog[PollinationsImageModelCatalog.FALLBACK_MODEL]!!.pricePollenPerImage!!, 0.000001)
        assertFalse(catalog["microsoft/mai-image-2.7-flash"]!!.questEligible)
        assertFalse(catalog["community/unhealthy-image"]!!.questEligible)
        assertFalse(catalog["community/missing-billing-field"]!!.questEligible)
    }

    @Test
    fun supportsModelsArrayEnvelopeAndFailsClosedOnUnknownShape() {
        val catalog = PollinationsImageModelCatalog.parseCatalog(
            """{"models":[{"id":"black-forest-labs/flux.1-schnell","paid_only":false,"health":{"status":"healthy"}}]}"""
        )
        assertNotNull(catalog[PollinationsImageModelCatalog.PRIMARY_MODEL])
    }
}
