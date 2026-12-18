package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnifiedCapabilityCatalogLocalOnlyTest {
    private fun descriptor(id: String) = CapabilityDescriptor(
        id = id,
        title = id,
        description = "Built-in local Android capability",
        tags = setOf("android", "read_only"),
        state = CapabilityState.READY,
        risk = CapabilityRisk.READ_ONLY,
        cost = CapabilityCost.FREE,
        source = CapabilitySource.BUILT_IN_TOOL,
        publisherId = "nous",
        protocol = CapabilityProtocol.NATIVE,
        executionLocation = CapabilityExecutionLocation.DEVICE,
        dataEgress = CapabilityDataEgress.LOCAL_ONLY,
        trust = CapabilityTrust.BUILT_IN,
        supportedModalities = setOf("text")
    )

    @Test fun snapshotIsStableSortedAndReportsHealthyLocalSource() {
        val source = object : CapabilityCatalogSource {
            override val sourceId = "local_android"
            override fun snapshot() = listOf(descriptor("nous.android.z"), descriptor("nous.android.a"))
        }
        val snapshot = UnifiedCapabilityCatalog(listOf(source), clock = { 123L }).snapshot()
        assertEquals(123L, snapshot.observedAtMillis)
        assertEquals(listOf("nous.android.a", "nous.android.z"), snapshot.capabilities.map { it.id })
        assertEquals(listOf(CapabilitySourceStatus("local_android", true, 2)), snapshot.sourceStatuses)
        assertTrue(snapshot.capabilities.all {
            it.executionLocation == CapabilityExecutionLocation.DEVICE &&
                it.dataEgress == CapabilityDataEgress.LOCAL_ONLY &&
                it.trust == CapabilityTrust.BUILT_IN
        })
    }

    @Test fun sourceFailureIsReportedWithoutInventingCapabilities() {
        val source = object : CapabilityCatalogSource {
            override val sourceId = "local_android"
            override fun snapshot(): Collection<CapabilityDescriptor> = error("private details must not leak")
        }
        val snapshot = UnifiedCapabilityCatalog(listOf(source)).snapshot()
        assertTrue(snapshot.capabilities.isEmpty())
        assertFalse(snapshot.sourceStatuses.single().available)
        assertEquals("IllegalStateException", snapshot.sourceStatuses.single().errorType)
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateCapabilityIdsFailClosedAcrossSources() {
        val first = object : CapabilityCatalogSource {
            override val sourceId = "first_source"
            override fun snapshot() = listOf(descriptor("nous.android.maps"))
        }
        val second = object : CapabilityCatalogSource {
            override val sourceId = "second_source"
            override fun snapshot() = listOf(descriptor("nous.android.maps"))
        }
        UnifiedCapabilityCatalog(listOf(first, second)).snapshot()
    }
}
