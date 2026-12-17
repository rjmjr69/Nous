package com.aetherai.app.agent

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidIntentCapabilityAdapterTest {
    private fun registry() = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager(isOwnerSessionActive = { candidate -> candidate == "owner" }), isOwnerSessionActive = { it == "owner" })

    @Test fun registersOnlyFreeReadOnlyAndroidLaunchCapabilities() {
        val registry = registry()
        AndroidIntentCapabilityAdapter.register(registry, { true }, { true }, { true })
        val tools = registry.listTools().associateBy { it.name }
        assertEquals(setOf("nous.android.maps.open", "nous.android.dialer.open", "nous.android.clock.open"), tools.keys)
        assertTrue(tools.values.all { it.risk == AgentActionRisk.READ_ONLY })
        assertTrue(tools.values.all { it.cost == CapabilityCost.FREE && it.estimatedCostMicros == 0L })
        assertTrue(tools.keys.all { registry.isExecutableForOwner(it, "owner") })
    }

    @Test fun mapsQueryIsTrimmedAndBoundedBeforePlatformLaunch() = runBlocking {
        val registry = registry(); var opened: String? = null
        AndroidIntentCapabilityAdapter.register(registry, { opened = it; true }, { true }, { true })
        val result = registry.execute("nous.android.maps.open", mapOf("query" to "  Gainesville FL  "), "owner")
        assertEquals(AgentToolResultStatus.SUCCEEDED, result.status)
        assertEquals("Gainesville FL", opened)
        assertEquals(true, result.output["intentAccepted"])
        assertEquals("android.intent.action.VIEW", result.output["action"])
    }

    @Test fun mapsRejectsBlankOversizedAndControlCharacterQueries() = runBlocking {
        val registry = registry(); var launches = 0
        AndroidIntentCapabilityAdapter.register(registry, { launches++; true }, { true }, { true })
        val blank = registry.execute("nous.android.maps.open", mapOf("query" to "  "), "owner")
        val oversized = registry.execute("nous.android.maps.open", mapOf("query" to "x".repeat(161)), "owner")
        val control = registry.execute("nous.android.maps.open", mapOf("query" to "park\nmalware"), "owner")
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, blank.status)
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, oversized.status)
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, control.status)
        assertEquals(0, launches)
    }

    @Test fun dialerAcceptsFormattedNumbersButRejectsLettersAndMisplacedPlus() = runBlocking {
        val registry = registry(); val opened = mutableListOf<String>()
        AndroidIntentCapabilityAdapter.register(registry, { true }, { opened += it; true }, { true })
        val valid = registry.execute("nous.android.dialer.open", mapOf("phoneNumber" to " +1 (352) 555-0199 "), "owner")
        val letters = registry.execute("nous.android.dialer.open", mapOf("phoneNumber" to "1-800-FLOWERS"), "owner")
        val misplacedPlus = registry.execute("nous.android.dialer.open", mapOf("phoneNumber" to "352+5550199"), "owner")
        assertEquals(AgentToolResultStatus.SUCCEEDED, valid.status)
        assertEquals("+13525550199", opened.single())
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, letters.status)
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, misplacedPlus.status)
    }

    @Test fun clockLaunchIsVerifiedOnlyForExpectedActionAndAcceptedIntent() = runBlocking {
        val registry = registry(); var launches = 0
        AndroidIntentCapabilityAdapter.register(registry, { true }, { true }, { launches++; true })
        val result = registry.execute("nous.android.clock.open", emptyMap(), "owner")
        assertEquals(AgentToolResultStatus.SUCCEEDED, result.status)
        assertEquals(1, launches)
        assertTrue(AndroidIntentCapabilityPolicy.isVerifiedLaunch("nous.android.clock.open", result))
        assertFalse(AndroidIntentCapabilityPolicy.isVerifiedLaunch("nous.android.maps.open", result.copy(output = result.output + ("action" to "android.intent.action.DIAL"))))
        assertFalse(AndroidIntentCapabilityPolicy.isVerifiedLaunch("nous.android.clock.open", result.copy(output = result.output + ("intentAccepted" to false))))
        assertNull(AndroidIntentCapabilityPolicy.normalizeDialerNumber("call my friend"))
    }

    @Test fun platformLaunchFailureIsReportedAsFailure() = runBlocking {
        val registry = registry()
        AndroidIntentCapabilityAdapter.register(registry, { false }, { false }, { false })
        val result = registry.execute("nous.android.maps.open", mapOf("query" to "library"), "owner")
        assertEquals(AgentToolResultStatus.FAILED, result.status)
        assertFalse(AndroidIntentCapabilityPolicy.isVerifiedLaunch("nous.android.maps.open", result))
    }
}
