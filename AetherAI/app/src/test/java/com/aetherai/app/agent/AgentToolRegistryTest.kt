package com.aetherai.app.agent

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolRegistryTest {
    @Test
    fun consequentialActionRequiresExactSingleUseOwnerGrant() = runBlocking {
        var executed = false
        var now = 10_000L
        var ownerActive = true
        val approval = AgentApprovalGrantManager({ ownerActive && it == "owner-1" }) { now }
        val registry = AgentToolRegistry(
            GuestSessionManager(), approval,
            envelopeFactory = AgentActionAuthorizationEnvelopeFactory(clock = { now }),
            authorizationPolicy = AgentActionAuthorizationPolicy { now },
            idempotencyJournal = InMemoryAgentActionIdempotencyJournal()
        ) { ownerActive && it == "owner-1" }
        registry.register(
            AgentToolSpec(
                name = "gmail.send", description = "Send an email message.",
                argumentTypes = mapOf("to" to AgentArgumentType.STRING, "body" to AgentArgumentType.STRING),
                requiredArguments = setOf("to", "body"), risk = AgentActionRisk.EXTERNAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE
            ),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Sent.") }
        )
        val args = mapOf("to" to "person@example.com", "body" to "Hello")
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, registry.execute("gmail.send", args, "owner-1").status)
        assertFalse(executed)
        val request = registry.createApprovalRequest("gmail.send", args, "task-1", "step-1", "owner-1", "Manual action")
        assertNotNull(request)
        val grant = approval.issueAfterOwnerConfirmation(request!!, "owner-1")
        val approved = registry.execute("gmail.send", args, "owner-1", "task-1", "step-1", grant)
        assertEquals(AgentToolResultStatus.SUCCEEDED, approved.status)
        assertTrue(executed)
        val replay = registry.execute("gmail.send", args, "owner-1", "task-1", "step-1", grant)
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, replay.status)
    }

    @Test
    fun changedArgumentsOrTaskCannotReuseGrant() = runBlocking {
        var now = 20_000L
        var ownerActive = true
        val approval = AgentApprovalGrantManager({ ownerActive && it == "owner-1" }) { now }
        val registry = AgentToolRegistry(
            GuestSessionManager(), approval,
            envelopeFactory = AgentActionAuthorizationEnvelopeFactory(clock = { now }),
            authorizationPolicy = AgentActionAuthorizationPolicy { now }
        ) { ownerActive && it == "owner-1" }
        registry.register(
            AgentToolSpec("files.share", "Share a file.", mapOf("file" to AgentArgumentType.STRING, "recipient" to AgentArgumentType.STRING), setOf("file", "recipient"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "file", destinationArgument = "recipient", cost = CapabilityCost.FREE),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Shared.") }
        )
        val original = mapOf("file" to "report.pdf", "recipient" to "a@example.com")
        val request = registry.createApprovalRequest("files.share", original, "task-A", "step-A", "owner-1", "Manual action")!!
        val grant = approval.issueAfterOwnerConfirmation(request, "owner-1")
        val changedArgs = registry.execute("files.share", original + ("recipient" to "b@example.com"), "owner-1", "task-A", "step-A", grant)
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, changedArgs.status)
        val freshGrant = approval.issueAfterOwnerConfirmation(request, "owner-1")
        val changedTask = registry.execute("files.share", original, "owner-1", "task-B", "step-A", freshGrant)
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, changedTask.status)
    }

    @Test
    fun ownerSessionMustRemainActiveAtDispatch() = runBlocking {
        var ownerActive = true
        val approval = AgentApprovalGrantManager({ ownerActive && it == "owner-1" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { ownerActive && it == "owner-1" }
        registry.register(
            AgentToolSpec("calendar.create", "Create an event.", mapOf("title" to AgentArgumentType.STRING, "calendarId" to AgentArgumentType.STRING), setOf("title", "calendarId"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "title", destinationArgument = "calendarId", cost = CapabilityCost.FREE),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Created.") }
        )
        val args = mapOf("title" to "Meeting", "calendarId" to "primary")
        val request = registry.createApprovalRequest("calendar.create", args, "task-1", "step-1", "owner-1", "Manual action")!!
        val grant = approval.issueAfterOwnerConfirmation(request, "owner-1")
        ownerActive = false
        assertEquals(AgentToolResultStatus.UNAVAILABLE, registry.execute("calendar.create", args, "owner-1", "task-1", "step-1", grant).status)
    }

    @Test
    fun validatesRequiredAndTypedArgumentsBeforeCallingHandler() = runBlocking {
        var executed = false
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ it == "owner-1" })) { it == "owner-1" }
        registry.register(
            AgentToolSpec("files.search", "Search connected files.", mapOf("query" to AgentArgumentType.STRING, "limit" to AgentArgumentType.NUMBER), setOf("query"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Found.") }
        )
        val result = registry.execute("files.search", mapOf("query" to 42), "owner-1")
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, result.status)
        assertFalse(executed)
    }

    @Test
    fun builtInCapabilityDescriptorsDeclareLocalTrustedExecutionOrigin() {
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            AgentApprovalGrantManager({ it == "owner-1" })
        ) { it == "owner-1" }
        registry.register(
            AgentToolSpec(
                name = "nous.android.maps.open",
                description = "Open a Maps search using an Android intent.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("android", "maps", "navigation", "read_only"),
                cost = CapabilityCost.FREE,
                estimatedCostMicros = 0L
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Opened.") }
        )

        val descriptor = registry.capabilityCatalog().single()
        assertEquals(CapabilitySource.BUILT_IN_TOOL, descriptor.source)
        assertEquals(CapabilityProtocol.NATIVE, descriptor.protocol)
        assertEquals(CapabilityExecutionLocation.DEVICE, descriptor.executionLocation)
        assertEquals(CapabilityDataEgress.LOCAL_ONLY, descriptor.dataEgress)
        assertEquals(CapabilityTrust.BUILT_IN, descriptor.trust)
        assertEquals(setOf("text"), descriptor.supportedModalities)
    }

    @Test
    fun readOnlyToolsCannotDeclareApprovalGatedDestinations() {
        assertThrows(IllegalArgumentException::class.java) {
            AgentToolSpec(
                name = "web.preview", description = "Preview a public source.",
                argumentTypes = mapOf("url" to AgentArgumentType.STRING),
                requiredArguments = setOf("url"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE,
                destinationArgument = "url"
            )
        }
    }

    @Test
    fun blockedToolCannotResolveToReadySiblingWithSharedCapabilityTags() {
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ true })) { true }
        val sharedTags = setOf("web", "search")
        val blocked = AgentToolSpec(
            "web.blocked", "Blocked web lookup.", mapOf("query" to AgentArgumentType.STRING),
            setOf("query"), risk = AgentActionRisk.READ_ONLY,
            availability = AgentToolAvailability.BLOCKED, capabilityTags = sharedTags
        )
        val readySibling = AgentToolSpec(
            "web.ready", "Ready web lookup.", mapOf("query" to AgentArgumentType.STRING),
            setOf("query"), risk = AgentActionRisk.READ_ONLY,
            availability = AgentToolAvailability.AVAILABLE, capabilityTags = sharedTags
        )
        registry.register(blocked)
        registry.register(readySibling, AgentToolHandler {
            AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok")
        })

        val resolution = registry.resolveToolCapability(blocked)
        assertEquals(CapabilityResolutionKind.BLOCKED, resolution.kind)
        assertEquals("web.blocked", resolution.selected?.id)
    }

    @Test
    fun unavailableCapabilityExplainsWhatIsMissing() = runBlocking {
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ it == "owner-1" })) { it == "owner-1" }
        registry.register(AgentToolSpec("gmail.search", "Search Gmail.", mapOf("query" to AgentArgumentType.STRING), setOf("query"), availability = AgentToolAvailability.NEEDS_CONNECTION, cost = CapabilityCost.FREE))
        val result = registry.execute("gmail.search", mapOf("query" to "forms"), "owner-1")
        assertEquals(AgentToolResultStatus.UNAVAILABLE, result.status)
        assertTrue(result.message.contains("account connection"))
    }

    @Test
    fun ownerLockBlocksEvenReadOnlyTools() = runBlocking {
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ false })) { false }
        registry.register(AgentToolSpec("web.lookup", "Look up public information.", mapOf("query" to AgentArgumentType.STRING), setOf("query"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") })
        assertEquals(AgentToolResultStatus.UNAVAILABLE, registry.execute("web.lookup", mapOf("query" to "weather"), "owner-1").status)
    }

    @Test
    fun rejectsOversizedStringsAndNonFiniteNumbers() = runBlocking {
        var executed = false
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ it == "owner-1" })) { it == "owner-1" }
        registry.register(AgentToolSpec("data.inspect", "Inspect bounded data.", mapOf("query" to AgentArgumentType.STRING, "limit" to AgentArgumentType.NUMBER), setOf("query", "limit"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") })
        val oversized = registry.execute("data.inspect", mapOf("query" to "x".repeat(16_385), "limit" to 1), "owner-1")
        val nonFinite = registry.execute("data.inspect", mapOf("query" to "ok", "limit" to Double.NaN), "owner-1")
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, oversized.status)
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, nonFinite.status)
        assertFalse(executed)
    }

    @Test
    fun blankOwnerSessionIsRejected() = runBlocking {
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ true })) { true }
        registry.register(AgentToolSpec("web.lookup", "Look up public information.", mapOf("query" to AgentArgumentType.STRING), setOf("query"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") })
        assertEquals(AgentToolResultStatus.UNAVAILABLE, registry.execute("web.lookup", mapOf("query" to "x"), "").status)
    }

    @Test
    fun guestSessionCannotExecuteRegisteredAgentTools() = runBlocking {
        val manager = GuestSessionManager { 50_000L }
        manager.startSession(true, GuestSessionManager.MIN_DURATION_MILLIS)
        var executed = false
        val registry = AgentToolRegistry(manager, AgentApprovalGrantManager({ true })) { true }
        registry.register(AgentToolSpec("local.read", "Read owner file.", mapOf("path" to AgentArgumentType.STRING), setOf("path"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Read.") })
        assertEquals(AgentToolResultStatus.UNAVAILABLE, registry.execute("local.read", mapOf("path" to "private.txt"), "owner-1").status)
        assertFalse(executed)
    }
    @Test
    fun localWriteRequiresExactSingleUseOwnerApproval() = runBlocking {
        var executed = false
        var now = 30_000L
        val grants = AgentApprovalGrantManager({ it == "owner-1" }) { now }
        val registry = AgentToolRegistry(
            GuestSessionManager(), grants,
            envelopeFactory = AgentActionAuthorizationEnvelopeFactory(clock = { now }),
            authorizationPolicy = AgentActionAuthorizationPolicy { now },
            idempotencyJournal = InMemoryAgentActionIdempotencyJournal()
        ) { it == "owner-1" }
        registry.register(
            AgentToolSpec(
                name = "notes.save", description = "Save a note on this device.",
                argumentTypes = mapOf("path" to AgentArgumentType.STRING, "content" to AgentArgumentType.STRING),
                requiredArguments = setOf("path", "content"), risk = AgentActionRisk.LOCAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE, targetArgument = "path", cost = CapabilityCost.FREE
            ),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Saved.") }
        )
        val args = mapOf("path" to "notes/today.txt", "content" to "Remember this")
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, registry.execute("notes.save", args, "owner-1").status)
        assertFalse(executed)
        val request = registry.createApprovalRequest("notes.save", args, "task-local", "step-1", "owner-1", "Save this note")!!
        val grant = grants.issueAfterOwnerConfirmation(request, "owner-1")
        assertEquals(AgentToolResultStatus.SUCCEEDED, registry.execute("notes.save", args, "owner-1", "task-local", "step-1", grant, "Save this note").status)
        assertTrue(executed)
    }

    @Test
    fun perToolStringAllowlistAndNumericRangeAreEnforced() = runBlocking {
        var executed = false
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ true })) { true }
        registry.register(
            AgentToolSpec(
                name = "settings.update", description = "Update a bounded setting.",
                argumentTypes = mapOf("mode" to AgentArgumentType.STRING, "level" to AgentArgumentType.NUMBER),
                requiredArguments = setOf("mode", "level"), availability = AgentToolAvailability.AVAILABLE,
                cost = CapabilityCost.FREE,
                stringArgumentAllowlist = mapOf("mode" to setOf("quiet", "normal")),
                numericArgumentRanges = mapOf("level" to (0.0..5.0)),
                argumentMaxLengths = mapOf("mode" to 12)
            ),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Updated.") }
        )
        val invalidMode = registry.execute("settings.update", mapOf("mode" to "admin", "level" to 2), "owner-1")
        val invalidRange = registry.execute("settings.update", mapOf("mode" to "quiet", "level" to 9), "owner-1")
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, invalidMode.status)
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, invalidRange.status)
        assertFalse(executed)
    }

    @Test
    fun cancellationPropagatesAndExceptionDetailsAreSanitized() = runBlocking {
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ true })) { true }
        registry.register(
            AgentToolSpec("test.cancel", "Test cancellation.", mapOf("value" to AgentArgumentType.STRING), setOf("value"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE),
            AgentToolHandler { throw kotlinx.coroutines.CancellationException("private cancellation detail") }
        )
        val cancellation = org.junit.Assert.assertThrows(kotlinx.coroutines.CancellationException::class.java) {
            runBlocking { registry.execute("test.cancel", mapOf("value" to "x"), "owner-1") }
        }
        assertFalse(cancellation.message?.contains("private") == true)

        registry.register(
            AgentToolSpec("test.failure", "Test sanitized failure.", mapOf("value" to AgentArgumentType.STRING), setOf("value"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE),
            AgentToolHandler { throw IllegalStateException("secret internal stack detail") }
        )
        val result = registry.execute("test.failure", mapOf("value" to "x"), "owner-1")
        assertEquals(AgentToolResultStatus.FAILED, result.status)
        assertFalse(result.message.contains("secret"))
    }


    @Test
    fun executableCapabilityRequiresLiveOwnerEvenWithoutAdditionalScopes() {
        var ownerActive = false
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            AgentApprovalGrantManager({ ownerActive && it == "owner-1" })
        ) { ownerActive && it == "owner-1" }
        registry.register(
            AgentToolSpec(
                "web.lookup", "Look up public information.",
                mapOf("query" to AgentArgumentType.STRING),
                setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        assertFalse(registry.isExecutableForOwner("web.lookup", "owner-1"))
        assertFalse(registry.isExecutableForOwner("web.lookup", ""))
        ownerActive = true
        assertTrue(registry.isExecutableForOwner("web.lookup", "owner-1"))
    }
}
