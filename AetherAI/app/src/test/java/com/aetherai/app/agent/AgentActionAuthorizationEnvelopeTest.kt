package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentActionAuthorizationEnvelopeTest {
    private fun spec() = AgentToolSpec(
        name = "mail.send",
        description = "Send an email.",
        argumentTypes = mapOf("to" to AgentArgumentType.STRING, "body" to AgentArgumentType.STRING),
        requiredArguments = setOf("to", "body"),
        risk = AgentActionRisk.EXTERNAL_WRITE,
        availability = AgentToolAvailability.AVAILABLE,
        targetArgument = "to",
        destinationArgument = "to"
    )

    @Test fun envelopeBindsIntentArgumentsTargetDestinationAndProvenance() {
        val factory = AgentActionAuthorizationEnvelopeFactory(clock = { 10_000L })
        val args = mapOf("to" to "alice@example.com", "body" to "Quarterly report")
        val provenance = listOf(AgentDataProvenance("research-1", AgentDataOrigin.EXTERNAL_CONTENT,
            AgentDataSensitivity.PUBLIC, AgentProvenanceLedger.hashValue("Quarterly report")))
        val first = factory.create("task-1", "step-1", "Send the report to Alice", spec(), args, provenance, false)!!
        val same = factory.create("task-1", "step-1", "Send the report to Alice", spec(), args.toMap(), provenance, false)!!
        val changedIntent = factory.create("task-1", "step-1", "Send the report to Bob", spec(), args, provenance, false)!!
        val changedDestination = factory.create("task-1", "step-1", "Send the report to Alice", spec(), args + ("to" to "bob@example.com"), provenance, false)!!
        val changedProvenance = factory.create("task-1", "step-1", "Send the report to Alice", spec(), args,
            provenance.map { it.copy(sensitivity = AgentDataSensitivity.SENSITIVE) }, false)!!
        assertEquals("alice@example.com", first.target)
        assertEquals("alice@example.com", first.destination)
        assertEquals("research-1", first.provenance.single().sourceId)
        assertEquals(AgentDataOrigin.EXTERNAL_CONTENT, first.provenance.single().origin)
        assertEquals(first.envelopeSha256, same.envelopeSha256)
        assertNotEquals(first.envelopeSha256, changedIntent.envelopeSha256)
        assertNotEquals(first.envelopeSha256, changedDestination.envelopeSha256)
        assertNotEquals(first.envelopeSha256, changedProvenance.envelopeSha256)
    }

    @Test fun declaredTargetAndDestinationMustBePresentStrings() {
        val factory = AgentActionAuthorizationEnvelopeFactory(clock = { 10_000L })
        val arguments = mapOf("to" to 123, "body" to "hello")
        assertNull(factory.create("task", "step", "Send", spec(), arguments, emptyList(), false))

        val readOnly = AgentToolSpec(
            name = "web.search", description = "Search public sources.",
            risk = AgentActionRisk.READ_ONLY, availability = AgentToolAvailability.AVAILABLE
        )
        val readOnlyEnvelope = factory.create("task", "step", "Search", readOnly, emptyMap(), emptyList(), false)
        assertEquals("web.search", readOnlyEnvelope?.target)
    }

    @Test fun externalWriteRequiresApprovalAndCannotRunWithoutOwnerOrDuringGuestSession() {
        val factory = AgentActionAuthorizationEnvelopeFactory(clock = { 10_000L })
        val envelope = factory.create("task-1", "step-1", "Send this email", spec(),
            mapOf("to" to "alice@example.com", "body" to "hello"), emptyList(), false)!!
        val policy = AgentActionAuthorizationPolicy { 10_000L }
        assertEquals(AgentActionAuthorizationDecision.REQUIRE_OWNER_APPROVAL,
            policy.evaluate(envelope, ownerSessionActive = true, guestSessionActive = false, paidUseAuthorized = false))
        assertEquals(AgentActionAuthorizationDecision.DENY,
            policy.evaluate(envelope, ownerSessionActive = false, guestSessionActive = false, paidUseAuthorized = false))
        assertEquals(AgentActionAuthorizationDecision.DENY,
            policy.evaluate(envelope, ownerSessionActive = true, guestSessionActive = true, paidUseAuthorized = false))
    }

    @Test fun unknownProvenanceToExternalDestinationIsApprovalGated() {
        val factory = AgentActionAuthorizationEnvelopeFactory(clock = { 10_000L })
        val ledger = AgentProvenanceLedger()
        val args = mapOf("to" to "alice@example.com", "body" to "model-created text")
        val provenance = ledger.resolveArguments("task-1", args)
        assertTrue(provenance.any { it.origin == AgentDataOrigin.UNKNOWN })
        val envelope = factory.create("task-1", "step-1", "Send this email", spec(), args, provenance, false)!!
        val policy = AgentActionAuthorizationPolicy { 10_000L }
        assertEquals(AgentActionAuthorizationDecision.REQUIRE_OWNER_APPROVAL,
            policy.evaluate(envelope, true, false, false))
    }

    @Test fun paidFinancialActionFailsClosedWithoutExplicitAuthorization() {
        val financial = AgentToolSpec(
            name = "payment.send", description = "Send a payment.",
            argumentTypes = mapOf("payee" to AgentArgumentType.STRING), requiredArguments = setOf("payee"),
            risk = AgentActionRisk.FINANCIAL, availability = AgentToolAvailability.AVAILABLE,
            targetArgument = "payee", destinationArgument = "payee", estimatedCostMicros = 12_500_000L
        )
        val factory = AgentActionAuthorizationEnvelopeFactory(clock = { 10_000L })
        val envelope = factory.create("task-1", "step-1", "Pay invoice", financial,
            mapOf("payee" to "vendor-1"), emptyList(), paidUseAuthorized = false)!!
        val policy = AgentActionAuthorizationPolicy { 10_000L }
        assertEquals(AgentActionAuthorizationDecision.DENY,
            policy.evaluate(envelope, true, false, paidUseAuthorized = false))
        val explicitlyAuthorized = factory.create("task-1", "step-1", "Pay invoice", financial,
            mapOf("payee" to "vendor-1"), emptyList(), paidUseAuthorized = true)!!
        assertEquals(AgentActionAuthorizationDecision.REQUIRE_OWNER_APPROVAL,
            policy.evaluate(explicitlyAuthorized, true, false, paidUseAuthorized = true))
    }

    @Test fun provenanceIsRecordedOnlyForVerifiedTaskOutputsAndClearedAtTaskEnd() {
        val ledger = AgentProvenanceLedger()
        val output = mapOf("excerpt" to "secret text")
        val descriptor = AgentDataProvenanceDescriptor("source-1", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.SENSITIVE)
        ledger.recordVerifiedOutputs("task-1", output, mapOf("excerpt" to descriptor))
        assertTrue(ledger.resolveArguments("task-1", mapOf("body" to "secret text")).any {
            it.origin == AgentDataOrigin.EXTERNAL_CONTENT && it.sensitivity == AgentDataSensitivity.SENSITIVE
        })
        ledger.clear("task-1")
        assertTrue(ledger.resolveArguments("task-1", mapOf("body" to "secret text")).any { it.origin == AgentDataOrigin.UNKNOWN })
    }

    @Test fun identicalValuesRetainEverySourceAndSensitivityRegardlessOfOrder() {
        val value = "shared customer content"
        val publicSource = AgentDataProvenanceDescriptor(
            "public-web-source", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC
        )
        val secretSource = AgentDataProvenanceDescriptor(
            "private-record-source", AgentDataOrigin.APP_PRIVATE, AgentDataSensitivity.SECRET
        )
        fun ledger(reverse: Boolean): List<AgentDataProvenance> {
            val provenanceLedger = AgentProvenanceLedger()
            val entries = listOf(publicSource, secretSource).let { if (reverse) it.reversed() else it }
            entries.forEachIndexed { index, descriptor ->
                val field = "value$index"
                provenanceLedger.recordVerifiedOutputs(
                    "task-1", mapOf(field to value), mapOf(field to descriptor)
                )
            }
            return provenanceLedger.resolveArguments("task-1", mapOf("body" to value))
        }
        val forward = ledger(false)
        val reverse = ledger(true)
        assertEquals(forward, reverse)
        assertEquals(setOf("public-web-source", "private-record-source"), forward.map { it.sourceId }.toSet())
        assertTrue(forward.any { it.sensitivity == AgentDataSensitivity.SECRET })
        val envelope = AgentActionAuthorizationEnvelopeFactory(clock = { 10_000L }).create(
            "task-1", "step-1", "Send content", spec(),
            mapOf("to" to "alice@example.com", "body" to value), forward, false
        )!!
        assertEquals(2, envelope.provenance.size)
        assertTrue(envelope.provenance.any { it.sensitivity == AgentDataSensitivity.SECRET })
    }

    @Test fun provenanceDescriptorOverflowLatchesTaskUnknownUntilClear() {
        val ledger = AgentProvenanceLedger()
        val value = "bounded shared value"
        repeat(257) { index ->
            ledger.recordVerifiedOutputs(
                "task-overflow",
                mapOf("body" to value),
                mapOf("body" to AgentDataProvenanceDescriptor(
                    "source-$index", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC
                ))
            )
        }
        val later = "later value"
        ledger.recordVerifiedOutputs(
            "task-overflow",
            mapOf("body" to later),
            mapOf("body" to AgentDataProvenanceDescriptor(
                "later-public", AgentDataOrigin.USER_DIRECT, AgentDataSensitivity.PUBLIC
            ))
        )
        val resolved = ledger.resolveArguments("task-overflow", mapOf("body" to later))
        assertEquals(AgentDataOrigin.UNKNOWN, resolved.single().origin)
        assertEquals(AgentDataSensitivity.UNKNOWN, resolved.single().sensitivity)
        ledger.clear("task-overflow")
        ledger.recordVerifiedOutputs(
            "task-overflow",
            mapOf("body" to later),
            mapOf("body" to AgentDataProvenanceDescriptor(
                "fresh-task-source", AgentDataOrigin.USER_DIRECT, AgentDataSensitivity.PUBLIC
            ))
        )
        assertEquals(
            AgentDataOrigin.USER_DIRECT,
            ledger.resolveArguments("task-overflow", mapOf("body" to later)).single().origin
        )
    }

    @Test fun valueHashOverflowAlsoLatchesTaskUntilClear() {
        val ledger = AgentProvenanceLedger()
        repeat(129) { index ->
            val value = "unique-$index"
            ledger.recordVerifiedOutputs(
                "task-hash-overflow",
                mapOf("body" to value),
                mapOf("body" to AgentDataProvenanceDescriptor(
                    "source-$index", AgentDataOrigin.USER_DIRECT, AgentDataSensitivity.PUBLIC
                ))
            )
        }
        val later = "later-value"
        ledger.recordVerifiedOutputs(
            "task-hash-overflow",
            mapOf("body" to later),
            mapOf("body" to AgentDataProvenanceDescriptor(
                "later", AgentDataOrigin.USER_DIRECT, AgentDataSensitivity.PUBLIC
            ))
        )
        assertEquals(
            AgentDataOrigin.UNKNOWN,
            ledger.resolveArguments("task-hash-overflow", mapOf("body" to later)).single().origin
        )
    }

}