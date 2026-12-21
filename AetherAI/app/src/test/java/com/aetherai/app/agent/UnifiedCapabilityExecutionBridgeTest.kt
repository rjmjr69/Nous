package com.aetherai.app.agent

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnifiedCapabilityExecutionBridgeTest {
    private data class Fixture(
        val registry: AgentToolRegistry,
        val bridge: UnifiedCapabilityExecutionBridge,
        val wasInvoked: () -> Boolean
    )

    private fun fixture(ownerActive: (String) -> Boolean = { true }): Fixture {
        var invoked = false
        val registry = AgentToolRegistry(
            guestSessionManager = GuestSessionManager(),
            approvalGrantManager = AgentApprovalGrantManager(ownerActive),
            isOwnerSessionActive = ownerActive
        )
        registry.register(
            AgentToolSpec(
                name = "demo.search",
                description = "Search the approved local test index.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("research", "read"),
                estimatedCostMicros = 0L,
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler {
                invoked = true
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Search complete.", mapOf("count" to 1))
            }
        )
        val bridge = UnifiedCapabilityExecutionBridge(
            catalogProvider = {
                UnifiedCapabilityCatalog(
                    listOf(AgentToolRegistryCapabilitySource(registry)),
                    clock = { 1_000L }
                ).snapshot()
            },
            registry = registry,
            taskExecutor = AgentTaskExecutor(
                registry = registry,
                validator = AgentTaskPlanValidator(registry, ownerSessionIdProvider = { "owner" })
            )
        )
        return Fixture(registry, bridge) { invoked }
    }

    private fun requirement(source: CapabilitySource = CapabilitySource.BUILT_IN_TOOL) =
        CapabilityRequirement(
            id = "requirement.research",
            goal = "Search the approved local test index.",
            tags = setOf("research", "read"),
            allowedSources = setOf(source),
            maximumRisk = CapabilityRisk.READ_ONLY,
            maximumDataEgress = CapabilityDataEgress.OWNER_DATA_ALLOWED
        )

    private fun approvalRequester() = AgentApprovalRequester { null }
    private fun verifier(accept: Boolean = true) = AgentToolResultVerifier { _, result ->
        accept && result.status == AgentToolResultStatus.SUCCEEDED
    }

    @Test
    fun readyBuiltInCapabilityExecutesThroughTaskExecutorAndIsVerified() = runBlocking {
        val f = fixture()
        val outcome = f.bridge.executeSelected(
            requirement = requirement(),
            capabilityId = "demo.search",
            arguments = mapOf("query" to "NOUS"),
            ownerSessionId = "owner",
            taskId = "task-1",
            stepId = "search-1",
            intent = "Search the approved local test index.",
            approvalRequester = approvalRequester(),
            resultVerifier = verifier()
        )

        assertTrue(f.wasInvoked())
        assertEquals(CapabilityResolutionKind.READY, outcome.resolution.kind)
        assertNotNull(outcome.execution)
        assertEquals(AgentTaskStatus.COMPLETED, outcome.execution?.status)
        assertTrue(outcome.execution?.stepResults?.single()?.verified == true)
        assertNull(outcome.refusalReason)
    }

    @Test
    fun changedRegistryDescriptorIsRefusedBeforeDispatch() = runBlocking {
        val f = fixture()
        val staleSnapshot = UnifiedCapabilityCatalog(
            listOf(AgentToolRegistryCapabilitySource(f.registry)),
            clock = { 1_000L }
        ).snapshot()
        f.registry.updateAvailability("demo.search", AgentToolAvailability.NEEDS_CONNECTION)
        val bridge = UnifiedCapabilityExecutionBridge({ staleSnapshot }, f.registry, f.bridgeExecutorForTest())

        val outcome = bridge.executeSelected(
            requirement(), "demo.search", mapOf("query" to "NOUS"), "owner",
            "task-2", "search-2", "Search the approved local test index.",
            approvalRequester(), verifier()
        )

        assertFalse(f.wasInvoked())
        assertNull(outcome.execution)
        assertTrue(outcome.refusalReason.orEmpty().contains("changed"))
    }

    @Test
    fun resolverSelectionMustMatchTheExactRequestedCapabilityId() = runBlocking {
        val f = fixture()
        val outcome = f.bridge.executeSelected(
            requirement(), "demo.other", mapOf("query" to "NOUS"), "owner",
            "task-3", "search-3", "Search the approved local test index.",
            approvalRequester(), verifier()
        )

        assertFalse(f.wasInvoked())
        assertNull(outcome.execution)
        assertTrue(outcome.refusalReason.orEmpty().contains("exact capability"))
    }

    @Test
    fun remoteReadyDescriptorCannotUseBuiltInToolAdapter() = runBlocking {
        val f = fixture()
        val remote = CapabilityDescriptor(
            id = "remote.search",
            title = "Remote search",
            description = "Remote search adapter.",
            tags = setOf("research", "read"),
            state = CapabilityState.READY,
            cost = CapabilityCost.FREE,
            source = CapabilitySource.CONNECTED_SERVICE,
            protocol = CapabilityProtocol.HTTPS_API,
            endpointOrigin = "https://service.example",
            executionLocation = CapabilityExecutionLocation.REMOTE,
            dataEgress = CapabilityDataEgress.PUBLIC_DATA_ONLY,
            trust = CapabilityTrust.OWNER_APPROVED
        )
        val snapshot = CapabilityCatalogSnapshot(
            observedAtMillis = 1_000L,
            capabilities = listOf(remote),
            sourceStatuses = listOf(CapabilitySourceStatus("remote_catalog", true, 1))
        )
        val bridge = UnifiedCapabilityExecutionBridge({ snapshot }, f.registry, f.bridgeExecutorForTest())
        val outcome = bridge.executeSelected(
            requirement(CapabilitySource.CONNECTED_SERVICE), "remote.search", emptyMap(), "owner",
            "task-4", "search-4", "Search a public source.",
            approvalRequester(), verifier()
        )

        assertFalse(f.wasInvoked())
        assertNull(outcome.execution)
        assertTrue(outcome.refusalReason.orEmpty().contains("No host-owned execution adapter"))
    }

    @Test
    fun inactiveOwnerSessionIsRefusedBeforeDispatch() = runBlocking {
        var active = true
        val f = fixture { active }
        active = false
        val outcome = f.bridge.executeSelected(
            requirement(), "demo.search", mapOf("query" to "NOUS"), "owner",
            "task-5", "search-5", "Search the approved local test index.",
            approvalRequester(), verifier()
        )

        assertFalse(f.wasInvoked())
        assertNull(outcome.execution)
        assertTrue(outcome.refusalReason.orEmpty().contains("active owner session"))
    }

    @Test
    fun unverifiedHandlerResultCannotBecomeCompletedTask() = runBlocking {
        val f = fixture()
        val outcome = f.bridge.executeSelected(
            requirement(), "demo.search", mapOf("query" to "NOUS"), "owner",
            "task-6", "search-6", "Search the approved local test index.",
            approvalRequester(), verifier(accept = false)
        )

        assertTrue(f.wasInvoked())
        assertEquals(AgentTaskStatus.FAILED, outcome.execution?.status)
        assertFalse(outcome.execution?.stepResults?.single()?.verified == true)
    }

    @Test
    fun callerDispatchAuthorizationIsPreservedByTheUnifiedBridge() = runBlocking {
        val f = fixture()
        var authorizationChecks = 0
        val outcome = f.bridge.executeSelected(
            requirement = requirement(),
            capabilityId = "demo.search",
            arguments = mapOf("query" to "NOUS"),
            ownerSessionId = "owner",
            taskId = "task-dispatch-denied",
            stepId = "search-denied",
            intent = "Search the approved local test index.",
            approvalRequester = approvalRequester(),
            resultVerifier = verifier(),
            dispatchAuthorization = {
                authorizationChecks += 1
                false
            }
        )

        assertTrue(authorizationChecks > 0)
        assertFalse(f.wasInvoked())
        assertEquals(AgentTaskStatus.BLOCKED, outcome.execution?.status)
    }

    private fun Fixture.bridgeExecutorForTest(): AgentTaskExecutor =
        AgentTaskExecutor(
            registry = registry,
            validator = AgentTaskPlanValidator(registry, ownerSessionIdProvider = { "owner" })
        )
}
