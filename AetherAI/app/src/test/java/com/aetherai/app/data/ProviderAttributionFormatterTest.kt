package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ProviderAttributionFormatterTest {
    @Test fun missingActualProviderIsNotInferredFromConfiguredRoute() {
        assertEquals("Not reported", ProviderAttributionFormatter.actualServingProvider(null))
        assertEquals("Not reported", ProviderAttributionFormatter.actualServingProvider(""))
        assertEquals("Not reported", ProviderAttributionFormatter.actualServingProvider("   "))
    }

    @Test fun reportedActualProviderIsTrimmedAndPreserved() {
        assertEquals("Upstream-A", ProviderAttributionFormatter.actualServingProvider("  Upstream-A  "))
    }
}
