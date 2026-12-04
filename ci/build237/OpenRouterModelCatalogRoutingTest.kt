package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class OpenRouterModelCatalogRoutingTest {
    @Test fun authenticatedCatalogUsesKeyScopedUserEndpointAndAllModalities() {
        assertEquals(
            "https://openrouter.ai/api/v1/models/user?output_modalities=all",
            OpenRouterModelCatalog.catalogUrlFor("owner-key")
        )
    }

    @Test fun publicCatalogIsUsedWithoutAnApiKey() {
        assertEquals(
            "https://openrouter.ai/api/v1/models?output_modalities=all",
            OpenRouterModelCatalog.catalogUrlFor("")
        )
    }
}
