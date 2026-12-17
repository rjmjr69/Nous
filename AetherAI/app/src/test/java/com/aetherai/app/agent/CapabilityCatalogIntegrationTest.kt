package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityCatalogIntegrationTest {
    private fun registry(): AgentToolRegistry =
        AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ it == "owner" })) { it == "owner" }

    @Test fun unifiedCatalogCombinesLocalToolsWithKeylessAndroidAiMetadata() {
        val registry = registry()
        registry.register(
            AgentToolSpec(
                name = "local.read",
                description = "Read a local item.",
                argumentTypes = mapOf("id" to AgentArgumentType.STRING),
                requiredArguments = setOf("id"),
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("local", "read"),
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )

        val snapshot = UnifiedCapabilityCatalog(
            listOf(
                AgentToolRegistryCapabilitySource(registry),
                com.aetherai.app.agent.ProviderCatalogCapabilitySource()
            ),
            clock = { 123L }
        ).snapshot()

        val nano = snapshot.capabilities.single { it.publisherId == "gemini_nano" }
        assertEquals(123L, snapshot.observedAtMillis)
        assertEquals(CapabilityState.NEEDS_MODULE, nano.state)
        assertEquals(CapabilityExecutionLocation.DEVICE, nano.executionLocation)
        assertEquals(CapabilityDataEgress.LOCAL_ONLY, nano.dataEgress)
        assertEquals(CapabilityTrust.BUILT_IN, nano.trust)
        assertEquals(CapabilityCost.FREE, nano.cost)
        assertTrue(snapshot.capabilities.any { it.id == "local.read" })
    }

    @Test fun catalogReflectsToolAvailabilityRiskCostAndPrerequisites() {
        val registry = registry()
        registry.register(
            AgentToolSpec(
                name = "mail.search",
                description = "Search connected mail.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.NEEDS_CONNECTION,
                capabilityTags = setOf("email", "search"),
                cost = CapabilityCost.FREE_TIER_LIMITED,
                requiredConnections = setOf("google"),
                requiredPermissions = setOf("mail.read")
            )
        )
        val capability = registry.capabilityCatalog().single()
        assertEquals(CapabilityState.NEEDS_CONNECTION, capability.state)
        assertEquals(CapabilityRisk.READ_ONLY, capability.risk)
        assertEquals(CapabilityCost.FREE_TIER_LIMITED, capability.cost)
        assertEquals(setOf("google"), capability.requiredConnections)
        assertEquals(setOf("mail.read"), capability.requiredPermissions)
    }

    @Test fun planValidatorExplainsMissingConnectionThroughCapabilityResolver() {
        val registry = registry()
        registry.register(
            AgentToolSpec(
                "mail.search", "Search connected mail.",
                mapOf("query" to AgentArgumentType.STRING), setOf("query"),
                availability = AgentToolAvailability.NEEDS_CONNECTION,
                capabilityTags = setOf("email", "search"),
                requiredConnections = setOf("google"),
                cost = CapabilityCost.FREE
            )
        )
        val plan = AgentTaskPlan("task-1", "Search email", listOf(
            AgentTaskStep("step-1", "mail.search", "Search inbox", mapOf("query" to "invoice"))
        ))
        val result = AgentTaskPlanValidator(registry).validate(plan)
        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("account connection") })
    }

    @Test fun paidCapabilityIsNotReportedReadyWithoutExplicitAuthorization() {
        val registry = registry()
        registry.register(
            AgentToolSpec(
                "mail.paid", "Paid mail search.",
                mapOf("query" to AgentArgumentType.STRING), setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("email", "search"),
                cost = CapabilityCost.PAID
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        val result = registry.resolveToolCapability(registry.find("mail.paid")!!)
        assertEquals(CapabilityResolutionKind.NEEDS_OWNER_ACTION, result.kind)
        assertTrue(result.explanation.contains("explicit owner authorization"))
    }

    @Test fun unpricedToolDefaultsToUnknownAndRequiresOwnerAuthorization() {
        val registry = registry()
        registry.register(
            AgentToolSpec(
                "mail.unpriced", "Mail route with no verified price.",
                mapOf("query" to AgentArgumentType.STRING), setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("email", "search")
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        assertEquals(CapabilityCost.UNKNOWN, registry.find("mail.unpriced")!!.cost)
        val result = registry.resolveToolCapability(registry.find("mail.unpriced")!!)
        assertEquals(CapabilityResolutionKind.NEEDS_OWNER_ACTION, result.kind)
        assertTrue(result.explanation.contains("unknown cost"))
    }

    @Test fun planValidatorBlocksUnknownCostToolEvenWhenHandlerExists() {
        val registry = registry()
        registry.register(
            AgentToolSpec(
                "mail.unpriced", "Mail route with no verified price.",
                mapOf("query" to AgentArgumentType.STRING), setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("email", "search")
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        val plan = AgentTaskPlan("task-unknown", "Search email", listOf(
            AgentTaskStep("step-unknown", "mail.unpriced", "Search inbox", mapOf("query" to "invoice"))
        ))
        val result = AgentTaskPlanValidator(registry).validate(plan)
        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("unknown cost") })
    }

    @Test fun planValidatorAllowsPaidCapabilityOnlyWithHostAuthorizedOwnerSession() {
        val registry = AgentToolRegistry(
            guestSessionManager = GuestSessionManager(),
            approvalGrantManager = AgentApprovalGrantManager({ it == "owner" }),
            isPaidUseAuthorized = { it == "owner" },
            isOwnerSessionActive = { it == "owner" }
        )
        registry.register(
            AgentToolSpec(
                "mail.paid", "Paid mail search.",
                mapOf("query" to AgentArgumentType.STRING), setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("email", "search"),
                cost = CapabilityCost.PAID
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        val plan = AgentTaskPlan("task-paid", "Search email", listOf(
            AgentTaskStep("step-paid", "mail.paid", "Search inbox", mapOf("query" to "invoice"))
        ))
        val result = AgentTaskPlanValidator(registry, ownerSessionIdProvider = { "owner" }).validate(plan)
        assertTrue(result.valid)
    }

    @Test fun handlerlessAvailableToolIsClassifiedAsNeedsImplementation() {
        val registry = registry()
        registry.register(
            AgentToolSpec(
                "mail.stub", "Unimplemented mail search.",
                mapOf("query" to AgentArgumentType.STRING), setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("email", "search"),
                cost = CapabilityCost.FREE
            )
        )
        val result = registry.resolveToolCapability(registry.find("mail.stub")!!)
        assertEquals(CapabilityResolutionKind.NEEDS_IMPLEMENTATION, result.kind)
        assertEquals("mail.stub", result.selected?.id)
        assertTrue(result.missingTags.isEmpty())
        assertEquals(CapabilityState.NEEDS_IMPLEMENTATION, result.selected?.state)
        assertTrue(result.explanation.contains("execution adapter is not implemented"))
    }
    @Test fun networkBackedBuiltInToolsDeclareOwnerDataEgress() {
        val registry = registry()
        listOf("nous.web_search", "nous.fetch_source_preview").forEach { name ->
            registry.register(
                AgentToolSpec(
                    name = name,
                    description = "Read public web content.",
                    availability = AgentToolAvailability.AVAILABLE,
                    capabilityTags = setOf("research", "read"),
                    estimatedCostMicros = 0L,
                    cost = CapabilityCost.FREE
                ),
                AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
            )
        }
        val descriptors = registry.capabilityCatalog().associateBy { it.id }
        listOf("nous.web_search", "nous.fetch_source_preview").forEach { name ->
            assertEquals(CapabilityExecutionLocation.DEVICE, descriptors.getValue(name).executionLocation)
            assertEquals(CapabilityDataEgress.OWNER_DATA_ALLOWED, descriptors.getValue(name).dataEgress)
        }
    }

    @Test fun exposedNetworkAppFunctionsDeclareOwnerDataEgress() {
        val tools = listOf("nous.web_search", "nous.fetch_source_preview").map { name ->
            AgentToolSpec(
                name = name,
                description = "Read public web content.",
                availability = AgentToolAvailability.AVAILABLE,
                estimatedCostMicros = 0L,
                cost = CapabilityCost.FREE
            )
        }
        val descriptors = AppFunctionCapabilityCatalogSource(
            eligibleTools = { tools },
            isExposureAuthorized = { true }
        ).snapshot().associateBy { it.title }
        tools.forEach { tool ->
            val descriptor = descriptors.getValue(tool.name)
            assertEquals(CapabilityExecutionLocation.DEVICE, descriptor.executionLocation)
            assertEquals(CapabilityDataEgress.OWNER_DATA_ALLOWED, descriptor.dataEgress)
        }
    }
}
