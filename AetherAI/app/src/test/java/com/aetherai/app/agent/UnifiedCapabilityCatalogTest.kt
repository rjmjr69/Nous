package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnifiedCapabilityCatalogTest {
    private fun descriptor(
        id: String,
        source: CapabilitySource = CapabilitySource.LOCAL_AGENT,
        location: CapabilityExecutionLocation = CapabilityExecutionLocation.DEVICE,
        egress: CapabilityDataEgress = CapabilityDataEgress.LOCAL_ONLY,
        trust: CapabilityTrust = CapabilityTrust.BUILT_IN,
        cost: CapabilityCost = CapabilityCost.FREE,
        risk: CapabilityRisk = CapabilityRisk.READ_ONLY,
        state: CapabilityState = CapabilityState.READY,
        modalities: Set<String> = setOf("text"),
        latency: Long? = 100L
    ) = CapabilityDescriptor(
        id = id,
        title = id,
        description = "Test capability $id.",
        tags = setOf("research", "read"),
        state = state,
        risk = risk,
        cost = cost,
        source = source,
        protocol = if (source == CapabilitySource.A2A_AGENT) CapabilityProtocol.A2A else CapabilityProtocol.NATIVE,
        protocolVersion = if (source == CapabilitySource.A2A_AGENT) "1.0.0" else null,
        endpointOrigin = if (location == CapabilityExecutionLocation.REMOTE) "https://agent.example" else null,
        endpointFingerprint = if (location == CapabilityExecutionLocation.REMOTE) "sha256:0123456789abcdef" else null,
        executionLocation = location,
        dataEgress = egress,
        trust = trust,
        supportedModalities = modalities,
        estimatedLatencyMillis = latency,
        idempotent = true
    )

    @Test
    fun sourcesMergeInStableOrderAndReportAvailability() {
        val catalog = UnifiedCapabilityCatalog(
            sources = listOf(
                object : CapabilityCatalogSource {
                    override val sourceId = "z_remote"
                    override fun snapshot() = listOf(
                        descriptor("agent.remote", CapabilitySource.A2A_AGENT,
                            CapabilityExecutionLocation.REMOTE, CapabilityDataEgress.PUBLIC_DATA_ONLY,
                            CapabilityTrust.OWNER_APPROVED)
                    )
                },
                object : CapabilityCatalogSource {
                    override val sourceId = "a_local"
                    override fun snapshot() = listOf(descriptor("local.search"))
                },
                object : CapabilityCatalogSource {
                    override val sourceId = "m_unavailable"
                    override fun snapshot(): Collection<CapabilityDescriptor> =
                        error("This message must not be retained in the catalog.")
                }
            ),
            clock = { 1234L }
        )

        val snapshot = catalog.snapshot()

        assertEquals(1234L, snapshot.observedAtMillis)
        assertEquals(listOf("agent.remote", "local.search"), snapshot.capabilities.map { it.id })
        assertEquals(listOf("a_local", "m_unavailable", "z_remote"), snapshot.sourceStatuses.map { it.sourceId })
        assertFalse(snapshot.sourceStatuses.first { it.sourceId == "m_unavailable" }.available)
        assertEquals("IllegalStateException", snapshot.sourceStatuses.first { it.sourceId == "m_unavailable" }.errorType)
        assertEquals(1, snapshot.sourceStatuses.first { it.sourceId == "a_local" }.capabilityCount)
    }

    @Test
    fun duplicateCapabilityIdsAcrossSourcesFailClosed() {
        val duplicate = descriptor("tool.search")
        val catalog = UnifiedCapabilityCatalog(listOf(
            object : CapabilityCatalogSource {
                override val sourceId = "source_one"
                override fun snapshot() = listOf(duplicate)
            },
            object : CapabilityCatalogSource {
                override val sourceId = "source_two"
                override fun snapshot() = listOf(duplicate.copy(title = "Shadow capability"))
            }
        ))

        val error = runCatching { catalog.snapshot() }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertTrue(error?.message.orEmpty().contains("same IDs"))
    }

    @Test
    fun localExecutionRequirementNeverSelectsRemoteAgent() {
        val remote = descriptor(
            "agent.remote", CapabilitySource.A2A_AGENT,
            CapabilityExecutionLocation.REMOTE, CapabilityDataEgress.PUBLIC_DATA_ONLY,
            CapabilityTrust.OWNER_APPROVED
        )
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.local", "Keep research local", setOf("research"), requireLocalExecution = true),
            listOf(remote)
        )

        assertEquals(CapabilityResolutionKind.NOT_FEASIBLE, result.kind)
        assertNull(result.selected)
        assertTrue(result.explanation.contains("requires local execution"))
    }

    @Test
    fun remoteCapabilityRequiresOwnerApproval() {
        val remote = descriptor(
            "agent.review", CapabilitySource.A2A_AGENT,
            CapabilityExecutionLocation.REMOTE, CapabilityDataEgress.PUBLIC_DATA_ONLY,
            CapabilityTrust.REVIEW_REQUIRED
        )
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.remote", "Research remotely", setOf("research")),
            listOf(remote)
        )

        assertEquals(CapabilityResolutionKind.NEEDS_OWNER_ACTION, result.kind)
        assertEquals("agent.review", result.selected?.id)
        assertTrue(result.explanation.contains("not been approved"))
    }

    @Test
    fun unknownRemoteDataEgressRequiresReviewBeforeSelection() {
        val remote = descriptor(
            "agent.unknown", CapabilitySource.A2A_AGENT,
            CapabilityExecutionLocation.REMOTE, CapabilityDataEgress.UNKNOWN,
            CapabilityTrust.OWNER_APPROVED
        )
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement(
                "req.private", "Use a privacy-classified route", setOf("research"),
                maximumDataEgress = CapabilityDataEgress.PUBLIC_DATA_ONLY
            ),
            listOf(remote)
        )

        assertEquals(CapabilityResolutionKind.NEEDS_OWNER_ACTION, result.kind)
        assertEquals("agent.unknown", result.selected?.id)
        assertTrue(result.explanation.contains("data handling is unknown"))
    }

    @Test
    fun blockedPublisherNeverBecomesEligible() {
        val blocked = descriptor(
            "agent.blocked", CapabilitySource.A2A_AGENT,
            CapabilityExecutionLocation.REMOTE, CapabilityDataEgress.PUBLIC_DATA_ONLY,
            CapabilityTrust.BLOCKED
        )
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.blocked", "Research", setOf("research")),
            listOf(blocked)
        )

        assertEquals(CapabilityResolutionKind.BLOCKED, result.kind)
        assertEquals("agent.blocked", result.selected?.id)
    }

    @Test
    fun localFreeCapabilityWinsEquivalentRemoteRoute() {
        val remote = descriptor(
            "agent.remote", CapabilitySource.A2A_AGENT,
            CapabilityExecutionLocation.REMOTE, CapabilityDataEgress.PUBLIC_DATA_ONLY,
            CapabilityTrust.OWNER_APPROVED
        )
        val local = descriptor("local.search")
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.best", "Research", setOf("research")),
            listOf(remote, local)
        )

        assertEquals(CapabilityResolutionKind.READY, result.kind)
        assertEquals("local.search", result.selected?.id)
    }

    @Test
    fun resolverRejectsCapabilityThatExceedsRiskLimit() {
        val local = descriptor("local.risk", risk = CapabilityRisk.LOCAL_WRITE)
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.risk", "Read safely", setOf("research"),
                maximumRisk = CapabilityRisk.READ_ONLY),
            listOf(local)
        )
        assertEquals(CapabilityResolutionKind.NEEDS_IMPLEMENTATION, result.kind)
        assertNull(result.selected)
    }

    @Test
    fun resolverRejectsCapabilityMissingRequiredModality() {
        val local = descriptor("local.modality", modalities = setOf("text"))
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.modality", "Process audio", setOf("research"),
                requiredModalities = setOf("audio")),
            listOf(local)
        )
        assertEquals(CapabilityResolutionKind.NEEDS_IMPLEMENTATION, result.kind)
        assertNull(result.selected)
    }

    @Test
    fun resolverRejectsCapabilityThatExceedsLatencyLimit() {
        val local = descriptor("local.latency", latency = 900L)
        val result = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.latency", "Respond quickly", setOf("research"),
                maximumLatencyMillis = 500L),
            listOf(local)
        )
        assertEquals(CapabilityResolutionKind.NEEDS_IMPLEMENTATION, result.kind)
        assertNull(result.selected)
    }
    @Test
    fun providerCatalogDoesNotTreatProviderPresenceAsAvailabilityOrConsent() {
        val providers = ProviderCatalogCapabilitySource().snapshot()
        val gemini = providers.first { it.publisherId == "gemini" }
        val local = providers.first { it.publisherId == "local_device" }

        assertEquals(CapabilityState.NEEDS_CONNECTION, gemini.state)
        assertEquals(CapabilityTrust.REVIEW_REQUIRED, gemini.trust)
        assertEquals(CapabilityDataEgress.UNKNOWN, gemini.dataEgress)
        assertEquals(CapabilityExecutionLocation.REMOTE, gemini.executionLocation)
        assertEquals("https://generativelanguage.googleapis.com", gemini.endpointOrigin)
        assertEquals(CapabilityCost.UNKNOWN, gemini.cost)

        val nano = providers.single { it.publisherId == "gemini_nano" }
        assertEquals(CapabilityCost.FREE, nano.cost)
        val exactModelReady = ProviderCatalogCapabilitySource(
            stateForModel = { provider, model ->
                if (provider.id == "gemini_nano" && model.id == "gemini-nano-system") {
                    CapabilityState.READY
                } else {
                    CapabilityState.NEEDS_MODULE
                }
            }
        ).snapshot().single { it.publisherId == "gemini_nano" }
        assertEquals(CapabilityState.READY, exactModelReady.state)

        assertEquals(CapabilityState.NEEDS_MODULE, local.state)
        assertEquals(CapabilityTrust.BUILT_IN, local.trust)
        assertEquals(CapabilityDataEgress.LOCAL_ONLY, local.dataEgress)
        assertEquals(CapabilityExecutionLocation.DEVICE, local.executionLocation)
        assertEquals(CapabilityCost.FREE, local.cost)
    }

    @Test
    fun providerCatalogAcceptsExplicitOwnerStateWithoutReadingCredentials() {
        val providers = ProviderCatalogCapabilitySource(
            stateForModel = { provider, _ ->
                if (provider.id == "gemini") CapabilityState.READY else CapabilityState.NEEDS_CONNECTION
            },
            trustForProvider = { if (it.id == "gemini") CapabilityTrust.OWNER_APPROVED else CapabilityTrust.REVIEW_REQUIRED },
            dataEgressForProvider = {
                if (it.id == "gemini") CapabilityDataEgress.OWNER_DATA_ALLOWED else CapabilityDataEgress.UNKNOWN
            }
        ).snapshot()
        val gemini = providers.first { it.publisherId == "gemini" }

        assertEquals(CapabilityState.READY, gemini.state)
        assertEquals(CapabilityTrust.OWNER_APPROVED, gemini.trust)
        assertEquals(CapabilityDataEgress.OWNER_DATA_ALLOWED, gemini.dataEgress)
        assertTrue(gemini.supportedModalities.contains("image"))
        assertTrue(gemini.supportedModalities.contains("web_search"))
    }

    @Test
    fun providerCatalogPreservesPaidAndFreeTierModelCosts() {
        val providers = ProviderCatalogCapabilitySource().snapshot()
        val paidOpenAi = providers.first { it.publisherId == "openai" }
        val freeOpenRouter = providers.first { it.publisherId == "openrouter" }

        assertEquals(CapabilityCost.PAID, paidOpenAi.cost)
        assertEquals(CapabilityCost.FREE_TIER_LIMITED, freeOpenRouter.cost)
    }

    @Test
    fun unconfiguredCustomEndpointIsNotAdvertisedAsCallable() {
        val providers = ProviderCatalogCapabilitySource().snapshot()
        assertTrue(providers.none { it.publisherId == "custom" })
    }

    @Test
    fun unifiedCatalogProjectsExistingToolRegistryAndProviderCatalogTogether() {
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            AgentApprovalGrantManager({ it == "owner" }),
            isOwnerSessionActive = { it == "owner" }
        )
        registry.register(
            AgentToolSpec(
                name = "web.search",
                description = "Search public web sources.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                capabilityTags = setOf("web_search", "research"),
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        val catalog = UnifiedCapabilityCatalog(
            listOf(
                AgentToolRegistryCapabilitySource(registry),
                ProviderCatalogCapabilitySource()
            ),
            clock = { 9000L }
        ).snapshot()

        assertEquals(9000L, catalog.observedAtMillis)
        assertTrue(catalog.capabilities.any { it.id == "web.search" })
        assertTrue(catalog.capabilities.any { it.source == CapabilitySource.MODEL_PROVIDER })
        assertTrue(catalog.sourceStatuses.all { it.available })
    }

    @Test
    fun remoteA2ACapabilityMustDeclareVersionAndEndpointFingerprint() {
        val error = runCatching {
            CapabilityDescriptor(
                id = "agent.unpinned",
                title = "Unpinned remote agent",
                description = "Remote A2A endpoint without a reviewed identity.",
                tags = setOf("research"),
                state = CapabilityState.READY,
                source = CapabilitySource.A2A_AGENT,
                protocol = CapabilityProtocol.A2A,
                protocolVersion = "1.0.0",
                endpointOrigin = "https://agent.example",
                executionLocation = CapabilityExecutionLocation.REMOTE,
                dataEgress = CapabilityDataEgress.PUBLIC_DATA_ONLY,
                trust = CapabilityTrust.OWNER_APPROVED
            )
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertTrue(error?.message.orEmpty().contains("endpoint fingerprint"))
    }


    @Test
    fun remoteA2ACapabilityMustDeclareProtocolVersionEvenWhenPinned() {
        val error = runCatching {
            CapabilityDescriptor(
                id = "agent.unversioned",
                title = "Unversioned remote agent",
                description = "Remote A2A endpoint with a fingerprint but no version.",
                tags = setOf("research"),
                state = CapabilityState.READY,
                source = CapabilitySource.A2A_AGENT,
                protocol = CapabilityProtocol.A2A,
                endpointOrigin = "https://agent.example",
                endpointFingerprint = "sha256:0123456789abcdef",
                executionLocation = CapabilityExecutionLocation.REMOTE,
                dataEgress = CapabilityDataEgress.PUBLIC_DATA_ONLY,
                trust = CapabilityTrust.OWNER_APPROVED
            )
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertTrue(error?.message.orEmpty().contains("protocol version"))
    }
    @Test
    fun remoteCapabilitiesRejectNonHttpsEndpoints() {
        val error = runCatching {
            CapabilityDescriptor(
                id = "agent.insecure",
                title = "Insecure remote agent",
                description = "Remote HTTP endpoint.",
                tags = setOf("research"),
                state = CapabilityState.READY,
                source = CapabilitySource.A2A_AGENT,
                protocol = CapabilityProtocol.A2A,
                protocolVersion = "1.0.0",
                endpointOrigin = "http://agent.example",
                endpointFingerprint = "sha256:0123456789abcdef",
                executionLocation = CapabilityExecutionLocation.REMOTE,
                dataEgress = CapabilityDataEgress.PUBLIC_DATA_ONLY,
                trust = CapabilityTrust.OWNER_APPROVED
            )
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertTrue(error?.message.orEmpty().contains("HTTPS"))
    }


    @Test
    fun remoteCapabilitiesRejectMalformedHttpsOrigins() {
        val invalidOrigins = listOf(
            "https://",
            "https://example.com/private/path",
            "https://user:pass@example.com",
            "https://example.com?token=secret",
            "https://example.com#fragment",
            "https://example.com:0",
            "https://example.com:65536"
        )
        invalidOrigins.forEachIndexed { index, origin ->
            val error = runCatching {
                CapabilityDescriptor(
                    id = "agent.bad$index",
                    title = "Malformed endpoint",
                    description = "Not a valid HTTPS origin.",
                    tags = setOf("research"),
                    state = CapabilityState.READY,
                    source = CapabilitySource.CONNECTED_SERVICE,
                    protocol = CapabilityProtocol.HTTPS_API,
                    endpointOrigin = origin,
                    executionLocation = CapabilityExecutionLocation.REMOTE,
                    dataEgress = CapabilityDataEgress.OWNER_DATA_ALLOWED,
                    trust = CapabilityTrust.OWNER_APPROVED
                )
            }.exceptionOrNull()
            assertTrue("Expected invalid origin to be rejected: $origin", error is IllegalArgumentException)
        }
    }

    private fun appFunctionTool(
        name: String,
        risk: AgentActionRisk = AgentActionRisk.READ_ONLY,
        availability: AgentToolAvailability = AgentToolAvailability.AVAILABLE,
        cost: CapabilityCost = CapabilityCost.FREE,
        estimatedCostMicros: Long? = 0L,
        connections: Set<String> = emptySet(),
        permissions: Set<String> = emptySet(),
        requirements: List<AgentCapabilityRequirement> = emptyList()
    ) = AgentToolSpec(
        name = name,
        description = "AppFunction $name.",
        argumentTypes = if (risk == AgentActionRisk.READ_ONLY) emptyMap() else mapOf("target" to AgentArgumentType.STRING),
        requiredArguments = if (risk == AgentActionRisk.READ_ONLY) emptySet() else setOf("target"),
        targetArgument = if (risk == AgentActionRisk.READ_ONLY) null else "target",
        risk = risk,
        availability = availability,
        capabilityTags = setOf("research", "read"),
        capabilityRequirements = requirements,
        estimatedCostMicros = estimatedCostMicros,
        cost = cost,
        requiredConnections = connections,
        requiredPermissions = permissions
    )

    @Test
    fun appFunctionsCatalogOnlyExposesExplicitlyAuthorizedReadOnlyFreeTools() {
        val source = AppFunctionCapabilityCatalogSource(
            eligibleTools = {
                listOf(
                    appFunctionTool("nous.web_search"),
                    appFunctionTool("nous.fetch_source_preview"),
                    appFunctionTool("nous.delete_file", risk = AgentActionRisk.DESTRUCTIVE),
                    appFunctionTool("nous.paid_search", cost = CapabilityCost.PAID, estimatedCostMicros = 10L),
                    appFunctionTool("nous.needs_permission", permissions = setOf("contacts")),
                    appFunctionTool("nous.needs_connection", connections = setOf("cloud")),
                    appFunctionTool("nous.not_ready", availability = AgentToolAvailability.NEEDS_IMPLEMENTATION)
                )
            },
            isExposureAuthorized = { true },
            explicitlyAllowlistedNames = setOf(
                "nous.web_search",
                "nous.fetch_source_preview",
                "nous.delete_file",
                "nous.paid_search",
                "nous.needs_permission",
                "nous.needs_connection",
                "nous.not_ready"
            )
        )

        val tools = source.snapshot()

        assertEquals(setOf("appfunction.nous.web_search", "appfunction.nous.fetch_source_preview"), tools.map { it.id }.toSet())
        assertTrue(tools.all { it.source == CapabilitySource.APP_FUNCTION })
        assertTrue(tools.all { it.protocol == CapabilityProtocol.APP_FUNCTIONS })
        assertTrue(tools.all { it.executionLocation == CapabilityExecutionLocation.DEVICE })
        assertTrue(tools.all { it.trust == CapabilityTrust.BUILT_IN })
        assertTrue(tools.all { it.risk == CapabilityRisk.READ_ONLY })
        assertTrue(tools.all { it.cost == CapabilityCost.FREE })
    }

    @Test
    fun appFunctionsCatalogReturnsNothingWithoutCurrentExposureAuthorization() {
        val source = AppFunctionCapabilityCatalogSource(
            eligibleTools = { listOf(appFunctionTool("nous.web_search")) },
            isExposureAuthorized = { false }
        )

        assertTrue(source.snapshot().isEmpty())
    }

    @Test
    fun appFunctionsCatalogDoesNotExposeUnallowlistedToolEvenIfCallerProvidesIt() {
        val source = AppFunctionCapabilityCatalogSource(
            eligibleTools = { listOf(appFunctionTool("nous.unlisted_read")) },
            isExposureAuthorized = { true }
        )

        assertTrue(source.snapshot().isEmpty())
    }

    private fun mcpEntry(
        serverId: String,
        endpoint: String,
        toolName: String,
        ownerApproved: Boolean = true,
        connectionReady: Boolean = true,
        cost: CapabilityCost = CapabilityCost.FREE
    ) = McpCapabilityCatalogEntry(
        definition = com.aetherai.app.data.McpToolDefinitionSnapshot(
            serverId = serverId,
            endpointUrl = endpoint,
            toolName = toolName,
            description = "Remote server supplied description is untrusted.",
            inputSchemaJson = """{"type":"object","properties":{}}"""
        ),
        protocolVersion = "2025-11-25",
        connectionReady = connectionReady,
        ownerApproved = ownerApproved,
        cost = cost
    )

    @Test
    fun mcpCatalogExposesOnlyTheHostAuthoredContext7CompoundWorkflow() {
        val source = McpCapabilityCatalogSource {
            listOf(
                mcpEntry("builtin_context7_mcp", "https://mcp.context7.com/mcp", "resolve-library-id"),
                mcpEntry("builtin_context7_mcp", "https://mcp.context7.com/mcp", "query-docs")
            )
        }

        val tools = source.snapshot()

        assertEquals(1, tools.size)
        val docs = tools.single()
        assertEquals("Context7 documentation search", docs.title)
        assertEquals(CapabilityState.READY, docs.state)
        assertEquals(CapabilityRisk.READ_ONLY, docs.risk)
        assertEquals(CapabilityTrust.OWNER_APPROVED, docs.trust)
        assertEquals(CapabilityDataEgress.PUBLIC_DATA_ONLY, docs.dataEgress)
        assertEquals(CapabilityProtocol.MCP, docs.protocol)
        assertEquals("2025-11-25", docs.protocolVersion)
        assertEquals("https://mcp.context7.com", docs.endpointOrigin)
        assertTrue(docs.endpointFingerprint?.startsWith("sha256:") == true)
    }

    @Test
    fun mcpCatalogRequiresBothContext7ToolsBeforeAdvertisingDocsSearch() {
        val source = McpCapabilityCatalogSource {
            listOf(mcpEntry("builtin_context7_mcp", "https://mcp.context7.com/mcp", "query-docs"))
        }

        val descriptor = source.snapshot().single()

        assertEquals(CapabilityState.NEEDS_IMPLEMENTATION, descriptor.state)
        assertEquals(CapabilityRisk.DESTRUCTIVE, descriptor.risk)
        assertEquals(CapabilityDataEgress.UNKNOWN, descriptor.dataEgress)
    }

    @Test
    fun mcpCatalogProjectsOnlyHostAuthoredPenpotReadOnlyOperations() {
        val source = McpCapabilityCatalogSource {
            listOf(
                mcpEntry("builtin_penpot_mcp", "https://design.penpot.app/mcp/stream", "high_level_overview"),
                mcpEntry("builtin_penpot_mcp", "https://design.penpot.app/mcp/stream", "nous_penpot_file_overview"),
                mcpEntry("builtin_penpot_mcp", "https://design.penpot.app/mcp/stream", "execute_code")
            )
        }

        val tools = source.snapshot()

        assertEquals(2, tools.size)
        assertTrue(tools.all { it.state == CapabilityState.READY })
        assertTrue(tools.all { it.risk == CapabilityRisk.READ_ONLY })
        assertTrue(tools.all { it.dataEgress == CapabilityDataEgress.OWNER_DATA_ALLOWED })
        assertTrue(tools.none { it.title.contains("execute_code") })
    }

    @Test
    fun unrecognizedMcpToolRemainsUnimplementedEvenAfterDefinitionApproval() {
        val source = McpCapabilityCatalogSource {
            listOf(mcpEntry("thirdparty_docs", "https://mcp.example.com/mcp", "delete_all"))
        }
        val descriptor = source.snapshot().single()
        val resolution = CapabilityGapAnalyzer().analyze(
            CapabilityRequirement("req.mcp", "Use an MCP tool", setOf("mcp", "unclassified")),
            listOf(descriptor)
        )

        assertEquals(CapabilityState.NEEDS_IMPLEMENTATION, descriptor.state)
        assertEquals(CapabilityRisk.DESTRUCTIVE, descriptor.risk)
        assertEquals(CapabilityDataEgress.UNKNOWN, descriptor.dataEgress)
        assertEquals(CapabilityResolutionKind.NEEDS_IMPLEMENTATION, resolution.kind)
    }

    @Test
    fun snapshotDetachesAndFreezesMutableSourceCollections() {
        val mutableTags = linkedSetOf("research", "read")
        val sourceList = mutableListOf(
            descriptor("local.mutable").copy(tags = mutableTags)
        )
        val snapshot = UnifiedCapabilityCatalog(listOf(
            object : CapabilityCatalogSource {
                override val sourceId = "mutable_source"
                override fun snapshot(): Collection<CapabilityDescriptor> = sourceList
            }
        )).snapshot()

        mutableTags += "poisoned_after_snapshot"
        sourceList.clear()

        val captured = snapshot.capabilities.single()
        assertFalse(captured.tags.contains("poisoned_after_snapshot"))
        assertEquals("local.mutable", captured.id)
        val mutation = runCatching {
            (captured.tags as MutableSet<String>).add("external_mutation")
        }.exceptionOrNull()
        assertTrue(mutation is UnsupportedOperationException)
        val listMutation = runCatching {
            (snapshot.capabilities as MutableList<CapabilityDescriptor>).clear()
        }.exceptionOrNull()
        assertTrue(listMutation is UnsupportedOperationException)
    }

    @Test
    fun providerCatalogReadiesOnlyConfiguredLocalModelIds() {
        val providers = ProviderCatalogCapabilitySource(
            configuredModelIds = mapOf("local_device" to setOf("gemma-3-1b-it", "custom-litert-model-7"))
        ).snapshot().filter { it.publisherId == "local_device" }

        assertEquals(CapabilityState.READY, providers.single { it.title.contains("Gemma 3 1B") }.state)
        assertEquals(CapabilityState.READY, providers.single { it.title.contains("custom-litert-model-7") }.state)
        assertEquals(CapabilityState.NEEDS_MODULE, providers.single { it.title.contains("Gemma 4 E2B") }.state)
        assertEquals(CapabilityState.NEEDS_MODULE, providers.single { it.title.contains("Qwen 3 0.6B") }.state)
    }

}
