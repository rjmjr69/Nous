package com.aetherai.app.agent

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AgentTaskExecutorTest {
    private class RevokingJournal(
        private val delegate: AgentActionIdempotencyJournal,
        private val onDispatchStarted: () -> Unit
    ) : AgentActionIdempotencyJournal by delegate {
        override suspend fun transition(
            idempotencyKey: String,
            expectedState: AgentActionDispatchState,
            nextState: AgentActionDispatchState,
            updatedAtMillis: Long
        ): Boolean {
            val changed = delegate.transition(idempotencyKey, expectedState, nextState, updatedAtMillis)
            if (changed && nextState == AgentActionDispatchState.DISPATCH_STARTED) onDispatchStarted()
            return changed
        }
    }

    private fun setup(): Triple<AgentToolRegistry, AgentApprovalGrantManager, AgentTaskPlanValidator> {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval, idempotencyJournal = InMemoryAgentActionIdempotencyJournal()) { it == "owner" }
        registry.register(AgentToolSpec("local.read", "Read an item.", mapOf("id" to AgentArgumentType.STRING), setOf("id"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read ${it["id"]}") })
        registry.register(AgentToolSpec("gmail.send", "Send a message.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        return Triple(registry, approval, AgentTaskPlanValidator(registry))
    }

    @Test fun executesOrderedStepsAndVerifiesEveryResult() = runBlocking {
        val (registry, _, validator) = setup()
        val executor = AgentTaskExecutor(registry, validator)
        val plan = AgentTaskPlan("task-1", "Read two items", listOf(
            AgentTaskStep("one", "local.read", "Read first", mapOf("id" to "1")),
            AgentTaskStep("two", "local.read", "Read second", mapOf("id" to "2"), listOf("one"))
        ))
        val events = mutableListOf<AgentExecutionEvent>()
        val result = executor.execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED }) { events += it }
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        assertEquals(2, result.stepResults.size)
        assertEquals(2, result.stepResults.count { it.verified })
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_COMPLETED })
    }

    @Test fun revokedDispatchAuthorizationBlocksBeforeHandlerInvocation() = runBlocking {
        var handlerCalls = 0
        val approvals = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            approvals,
            idempotencyJournal = InMemoryAgentActionIdempotencyJournal()
        ) { it == "owner" }
        registry.register(
            AgentToolSpec(
                "public.read", "Read public data.",
                mapOf("query" to AgentArgumentType.STRING),
                setOf("query"),
                availability = AgentToolAvailability.AVAILABLE,
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler {
                handlerCalls += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read")
            }
        )
        val plan = AgentTaskPlan(
            "task-revoked",
            "Read public data",
            listOf(AgentTaskStep("read", "public.read", "Read", mapOf("query" to "status")))
        )
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
            plan,
            "owner",
            AgentApprovalRequester { null },
            AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED },
            dispatchAuthorization = { false }
        )
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertEquals(0, handlerCalls)
        assertTrue(result.failureReason.orEmpty().contains("caller authorization changed before dispatch"))
    }

    @Test fun revokedCallerAuthorizationBlocksAtFinalRegistryDispatchBoundary() = runBlocking {
        val (registry, _, validator) = setup()
        var handlerCalls = 0
        registry.register(
            AgentToolSpec(
                "local.guarded", "Read only when the caller remains authorized.",
                mapOf("id" to AgentArgumentType.STRING), setOf("id"),
                availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE,
                estimatedCostMicros = 0L
            ),
            AgentToolHandler {
                handlerCalls += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read")
            }
        )
        val plan = AgentTaskPlan(
            "task-revoked-caller", "Read guarded item",
            listOf(AgentTaskStep("read", "local.guarded", "Read item", mapOf("id" to "42")))
        )
        val result = AgentTaskExecutor(registry, validator).execute(
            plan, "owner", AgentApprovalRequester { null },
            AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED },
            dispatchAuthorization = { false }
        )
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertEquals(0, handlerCalls)
        assertTrue(result.failureReason.orEmpty().contains("caller authorization"))
    }

    @Test fun exactApprovalGrantIsRequestedAndConsumedForExternalAction() = runBlocking {
        val (registry, approval, validator) = setup()
        val executor = AgentTaskExecutor(registry, validator)
        val plan = AgentTaskPlan("task-2", "Send a message", listOf(AgentTaskStep("send", "gmail.send", "Send message", mapOf("to" to "a@example.com"))))
        val result = executor.execute(plan, "owner", AgentApprovalRequester { request -> approval.issueAfterOwnerConfirmation(request, "owner") }, AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        assertTrue(result.events.any { it.type == AgentExecutionEventType.APPROVAL_REQUIRED })
    }

    @Test fun consequentialDispatchIsJournaledBeforeHandlerAndConfirmedAfterVerification() = runBlocking {
        var now = 10_000L
        var handlerCalls = 0
        val journal = InMemoryAgentActionIdempotencyJournal()
        val approvals = AgentApprovalGrantManager({ it == "owner" }) { now }
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            approvals,
            envelopeFactory = AgentActionAuthorizationEnvelopeFactory(clock = { now }),
            authorizationPolicy = AgentActionAuthorizationPolicy { now },
            idempotencyJournal = journal,
            idempotencyClock = { now }
        ) { it == "owner" }
        registry.register(
            AgentToolSpec(
                "mail.send", "Send one message.",
                mapOf("to" to AgentArgumentType.STRING),
                setOf("to"),
                AgentActionRisk.EXTERNAL_WRITE,
                AgentToolAvailability.AVAILABLE,
                targetArgument = "to",
                destinationArgument = "to",
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler {
                handlerCalls += 1
                assertEquals(AgentActionDispatchState.DISPATCH_STARTED, journal.findLatestForStep("task-journal", "send")?.state)
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent")
            }
        )
        val plan = AgentTaskPlan("task-journal", "Send one message", listOf(
            AgentTaskStep("send", "mail.send", "Send", mapOf("to" to "owner@example.com"))
        ))
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
            plan,
            "owner",
            AgentApprovalRequester { request -> approvals.issueAfterOwnerConfirmation(request, "owner") },
            AgentToolResultVerifier { _, toolResult ->
                assertEquals(AgentActionDispatchState.DISPATCH_STARTED, journal.findLatestForStep("task-journal", "send")?.state)
                toolResult.status == AgentToolResultStatus.SUCCEEDED
            }
        )
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        assertEquals(1, handlerCalls)
        assertEquals(
            AgentActionDispatchState.CONFIRMED_SUCCEEDED,
            journal.findLatestForStep("task-journal", "send")?.state
        )
    }

    @Test fun verifiedToolHandoffRetainsOriginalAndObservationProvenanceForIdenticalValues() = runBlocking {
        val shared = "the same customer content"
        val approvals = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            approvals,
            idempotencyJournal = InMemoryAgentActionIdempotencyJournal()
        ) { it == "owner" }
        fun sourceSpec(name: String) = AgentToolSpec(
            name, "Read a source item.", mapOf("query" to AgentArgumentType.STRING),
            setOf("query"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE
        )
        registry.register(
            sourceSpec("source.public"),
            AgentToolHandler {
                AgentToolResult(
                    AgentToolResultStatus.SUCCEEDED, "public source read", mapOf("body" to shared),
                    mapOf("body" to AgentDataProvenanceDescriptor(
                        "public-source", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC
                    ))
                )
            }
        )
        registry.register(
            sourceSpec("source.private"),
            AgentToolHandler {
                AgentToolResult(
                    AgentToolResultStatus.SUCCEEDED, "private source read", mapOf("body" to shared),
                    mapOf("body" to AgentDataProvenanceDescriptor(
                        "private-source", AgentDataOrigin.APP_PRIVATE, AgentDataSensitivity.SECRET
                    ))
                )
            }
        )
        registry.register(
            sourceSpec("source.model"),
            AgentToolHandler {
                AgentToolResult(
                    AgentToolResultStatus.SUCCEEDED, "model summary read", mapOf("body" to shared),
                    mapOf("body" to AgentDataProvenanceDescriptor(
                        "model-summary-source", AgentDataOrigin.MODEL_GENERATED, AgentDataSensitivity.PERSONAL
                    ))
                )
            }
        )
        registry.register(
            AgentToolSpec(
                "mail.send", "Send a message.",
                mapOf("to" to AgentArgumentType.STRING, "body" to AgentArgumentType.STRING),
                setOf("to", "body"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE,
                targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") }
        )

        var captured: AgentApprovalRequest? = null
        val plan = AgentTaskPlan("task-provenance", "Send reviewed customer content", listOf(
            AgentTaskStep("public", "source.public", "Read public source", mapOf("query" to "public")),
            AgentTaskStep("private", "source.private", "Read private source", mapOf("query" to "private"), listOf("public")),
            AgentTaskStep("model", "source.model", "Read model summary", mapOf("query" to "summary"), listOf("private")),
            AgentTaskStep("send", "mail.send", "Send content", mapOf("to" to "owner@example.com", "body" to shared), listOf("model"))
        ))
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
            plan,
            "owner",
            AgentApprovalRequester { request ->
                captured = request
                approvals.issueAfterOwnerConfirmation(request, "owner")
            },
            AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED }
        )

        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        val provenance = captured?.provenance.orEmpty()
        assertTrue(provenance.any { it.sourceId == "public-source" && it.origin == AgentDataOrigin.EXTERNAL_CONTENT })
        assertTrue(provenance.any { it.sourceId == "private-source" && it.origin == AgentDataOrigin.APP_PRIVATE && it.sensitivity == AgentDataSensitivity.SECRET })
        assertTrue(provenance.any { it.sourceId == "model-summary-source" && it.origin == AgentDataOrigin.MODEL_GENERATED })
        assertTrue(provenance.any { it.origin == AgentDataOrigin.MODEL_GENERATED && it.sourceId.startsWith("tool:") })
        val sharedHash = AgentProvenanceLedger.hashValue(shared)
        val sharedSources = provenance.filter { it.valueSha256 == sharedHash }
        assertTrue(sharedSources.any { it.sensitivity == AgentDataSensitivity.SECRET })
        assertTrue(sharedSources.size >= 6)
        assertTrue(provenance.any {
            it.origin == AgentDataOrigin.MODEL_GENERATED && it.sensitivity == AgentDataSensitivity.SECRET
        })
        val exactReview = AgentApprovalReviewPolicy.evaluate(
            captured!!,
            captured!!.createdAtMillis,
            ownerSessionActive = true,
            paidBudgetVerified = false,
            provenanceAcknowledged = true
        )
        assertFalse("Acknowledgement cannot downgrade a secret parent inherited by the summary.", exactReview.canApprove)
    }

    @Test fun failedIndependentVerificationLeavesOutcomeUnknownAndBlocksReplay() = runBlocking {
        var now = 20_000L
        var handlerCalls = 0
        val journal = InMemoryAgentActionIdempotencyJournal()
        val approvals = AgentApprovalGrantManager({ it == "owner" }) { now }
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            approvals,
            envelopeFactory = AgentActionAuthorizationEnvelopeFactory(clock = { now }),
            authorizationPolicy = AgentActionAuthorizationPolicy { now },
            idempotencyJournal = journal,
            idempotencyClock = { now }
        ) { it == "owner" }
        registry.register(
            AgentToolSpec(
                "mail.send", "Send one message.",
                mapOf("to" to AgentArgumentType.STRING),
                setOf("to"),
                AgentActionRisk.EXTERNAL_WRITE,
                AgentToolAvailability.AVAILABLE,
                targetArgument = "to",
                destinationArgument = "to",
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler { _ ->
                handlerCalls += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent")
            }
        )
        val plan = AgentTaskPlan("task-unknown", "Send one message", listOf(
            AgentTaskStep("send", "mail.send", "Send", mapOf("to" to "owner@example.com"))
        ))
        val failed = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
            plan,
            "owner",
            AgentApprovalRequester { request -> approvals.issueAfterOwnerConfirmation(request, "owner") },
            AgentToolResultVerifier { _, _ -> false }
        )
        assertEquals(AgentTaskStatus.FAILED, failed.status)
        assertEquals(AgentActionDispatchState.OUTCOME_UNKNOWN, journal.findLatestForStep("task-unknown", "send")?.state)
        val ownerReview = registry.listActionsRequiringOwnerReview()
        assertEquals(1, ownerReview.size)
        assertEquals("task-unknown", ownerReview.single().taskId)
        assertEquals(AgentActionDispatchState.OUTCOME_UNKNOWN, ownerReview.single().state)

        val request = registry.createApprovalRequest(
            "mail.send", mapOf("to" to "owner@example.com"), "task-unknown", "send", "owner", "Send one message"
        )!!
        val freshGrant = approvals.issueAfterOwnerConfirmation(request, "owner")
        val replay = registry.execute("mail.send", mapOf("to" to "owner@example.com"), "owner", "task-unknown", "send", freshGrant, "Send one message")
        assertEquals(AgentToolResultStatus.UNAVAILABLE, replay.status)
        assertEquals(1, handlerCalls)
        assertEquals(AgentActionDispatchState.OUTCOME_UNKNOWN, journal.findLatestForStep("task-unknown", "send")?.state)
    }

    @Test fun concurrentApprovedDispatchesForOneStepInvokeHandlerOnlyOnce() = runBlocking {
        var now = 30_000L
        var handlerCalls = 0
        val journal = InMemoryAgentActionIdempotencyJournal()
        val approvals = AgentApprovalGrantManager({ it == "owner" }) { now }
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            approvals,
            envelopeFactory = AgentActionAuthorizationEnvelopeFactory(clock = { now }),
            authorizationPolicy = AgentActionAuthorizationPolicy { now },
            idempotencyJournal = journal,
            idempotencyClock = { now }
        ) { it == "owner" }
        registry.register(
            AgentToolSpec(
                "mail.send", "Send one message.",
                mapOf("to" to AgentArgumentType.STRING),
                setOf("to"),
                AgentActionRisk.EXTERNAL_WRITE,
                AgentToolAvailability.AVAILABLE,
                targetArgument = "to",
                destinationArgument = "to",
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler {
                handlerCalls += 1
                delay(25)
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent")
            }
        )
        val args = mapOf("to" to "owner@example.com")
        val request = registry.createApprovalRequest("mail.send", args, "task-race", "send", "owner", "Send")!!
        val grantA = approvals.issueAfterOwnerConfirmation(request, "owner")
        val grantB = approvals.issueAfterOwnerConfirmation(request, "owner")
        val outcomes = coroutineScope {
            listOf(
                async { registry.execute("mail.send", args, "owner", "task-race", "send", grantA, "Send") },
                async { registry.execute("mail.send", args, "owner", "task-race", "send", grantB, "Send") }
            ).map { it.await() }
        }
        assertEquals(1, outcomes.count { it.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(1, handlerCalls)
    }

    @Test fun deniedApprovalBlocksBeforeExternalHandler() = runBlocking {
        var sent = false
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { sent = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val validator = AgentTaskPlanValidator(registry)
        val plan = AgentTaskPlan("task-3", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val result = AgentTaskExecutor(registry, validator).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, _ -> true })
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertFalse(sent)
    }

    @Test fun approvalDeniedAfterEarlierStepReportsPartialCompletion() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan("task-partial-approval", "Read then send", listOf(
            AgentTaskStep("read", "local.read", "Read first", mapOf("id" to "1")),
            AgentTaskStep("send", "gmail.send", "Send message", mapOf("to" to "a@example.com"), listOf("read"))
        ))
        val result = AgentTaskExecutor(registry, validator).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.PARTIALLY_COMPLETED, result.status)
        assertEquals(1, result.stepResults.count { it.verified })
    }

    @Test fun taskWideBudgetLimitsEachStepToRemainingTime() = runBlocking {
        var elapsed = 0L
        val (registry, _, validator) = setup()
        registry.register(AgentToolSpec("local.advance", "Advance fake clock.", availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { elapsed = 1_500L; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "advanced") })
        val plan = AgentTaskPlan("task-budget", "Two steps", listOf(
            AgentTaskStep("one", "local.advance", "Advance", emptyMap()),
            AgentTaskStep("two", "local.read", "Read", mapOf("id" to "2"), listOf("one"))
        ))
        val result = AgentTaskExecutor(registry, validator, elapsedClock = { elapsed }, maxTaskDurationMillis = 1_000L).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.FAILED, result.status)
        assertFalse(result.stepResults.any { it.verified })
        assertTrue(result.failureReason.orEmpty().contains("before result verification"))
    }

    @Test fun resultVerificationIsBoundedByStepTimeout() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan("task-verification-timeout", "Read", listOf(
            AgentTaskStep("one", "local.read", "Read", mapOf("id" to "1"))
        ))
        val result = AgentTaskExecutor(
            registry, validator, stepTimeoutMillis = 100L, maxTaskDurationMillis = 2_000L
        ).execute(
            plan, "owner", AgentApprovalRequester { null },
            AgentToolResultVerifier { _, _ -> delay(5_000); true }
        )
        assertEquals(AgentTaskStatus.FAILED, result.status)
        assertFalse(result.stepResults.any { it.verified })
        assertTrue(result.failureReason.orEmpty().contains("verification"))
    }

    @Test fun unverifiedToolResultCannotCompleteTask() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan("task-4", "Read", listOf(AgentTaskStep("one", "local.read", "Read", mapOf("id" to "1"))))
        val result = AgentTaskExecutor(registry, validator).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, _ -> false })
        assertEquals(AgentTaskStatus.FAILED, result.status)
        assertFalse(result.stepResults.any { it.verified })
    }

    @Test fun laterFailureReportsPartialCompletion() = runBlocking {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("local.read", "Read.", mapOf("id" to AgentArgumentType.STRING), setOf("id"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { if (it["id"] == "2") AgentToolResult(AgentToolResultStatus.FAILED, "second failed") else AgentToolResult(AgentToolResultStatus.SUCCEEDED, "first ok") })
        val plan = AgentTaskPlan("task-5", "Two reads", listOf(AgentTaskStep("one", "local.read", "First", mapOf("id" to "1")), AgentTaskStep("two", "local.read", "Second", mapOf("id" to "2"), listOf("one"))))
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.PARTIALLY_COMPLETED, result.status)
        assertEquals(1, result.stepResults.count { it.verified })
    }


    @Test fun approvalWaitIsBoundedAndNeverExecutesAfterTimeout() = runBlocking {
        var sent = false
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { sent = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val plan = AgentTaskPlan("task-approval-timeout", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry), approvalTimeoutMillis = 100L)
            .execute(plan, "owner", AgentApprovalRequester { delay(5_000); null }, AgentToolResultVerifier { _, _ -> true })
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertFalse("External handler must not run after approval timeout", sent)
        assertTrue(result.failureReason.orEmpty().contains("approval timed out"))
        assertTrue(result.events.any { it.type == AgentExecutionEventType.APPROVAL_REQUIRED })
    }

    @Test fun parentCancellationDuringApprovalIsPropagated() = runBlocking {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val plan = AgentTaskPlan("task-approval-cancel", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val events = mutableListOf<AgentExecutionEvent>()
        val job = launch {
            AgentTaskExecutor(registry, AgentTaskPlanValidator(registry), approvalTimeoutMillis = 5_000L)
                .execute(plan, "owner", AgentApprovalRequester { delay(5_000); null }, AgentToolResultVerifier { _, _ -> true }) { events += it }
        }
        delay(50)
        job.cancelAndJoin()
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_CANCELLED })
    }


    @Test fun taskBudgetIncludesOwnerApprovalWait() = runBlocking {
        var elapsed = 0L
        var sent = false
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { sent = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val plan = AgentTaskPlan("task-approval-budget", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val result = AgentTaskExecutor(
            registry, AgentTaskPlanValidator(registry), elapsedClock = { elapsed },
            maxTaskDurationMillis = 1_000L, approvalTimeoutMillis = 5_000L
        ).execute(
            plan, "owner",
            AgentApprovalRequester { request ->
                approval.issueAfterOwnerConfirmation(request, "owner").also { elapsed = 1_500L }
            },
            AgentToolResultVerifier { _, _ -> true }
        )
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertFalse("External handler must not run after the task budget expires during approval", sent)
        assertTrue(result.failureReason.orEmpty().contains("time budget expired"))
    }

    @Test fun cancellationIsReportedAndPropagated() = runBlocking {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("local.wait", "Wait.", availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { delay(5_000); AgentToolResult(AgentToolResultStatus.SUCCEEDED, "done") })
        val plan = AgentTaskPlan("task-6", "Wait", listOf(AgentTaskStep("wait", "local.wait", "Wait", emptyMap())))
        val events = mutableListOf<AgentExecutionEvent>()
        val job = launch { AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, _ -> true }) { events += it } }
        delay(50)
        job.cancelAndJoin()
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_CANCELLED })
    }

    @Test fun orchestratorValidatesUntrustedPlannerOutput() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan("task-7", "Read", listOf(AgentTaskStep("one", "local.read", "Read", mapOf("id" to "1"))))
        val orchestrator = AgentTaskOrchestrator(AgentTaskPlanner { goal, max -> check(goal == "Read"); check(max == 12); plan }, AgentTaskExecutor(registry, validator))
        val result = orchestrator.execute("Read", "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
    }

    private fun journaledMailRegistry(
        journal: AgentActionIdempotencyJournal,
        handler: AgentToolHandler
    ): Pair<AgentToolRegistry, AgentApprovalGrantManager> {
        val approvals = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            approvals,
            idempotencyJournal = journal
        ) { it == "owner" }
        registry.register(
            AgentToolSpec(
                "mail.send", "Send one message.",
                mapOf("to" to AgentArgumentType.STRING),
                setOf("to"),
                AgentActionRisk.EXTERNAL_WRITE,
                AgentToolAvailability.AVAILABLE,
                targetArgument = "to",
                destinationArgument = "to",
                cost = CapabilityCost.FREE
            ),
            handler
        )
        return registry to approvals
    }

    @Test fun cancellationDuringConsequentialHandlerMarksOutcomeUnknownAndBlocksReplay() = runBlocking {
        val journal = InMemoryAgentActionIdempotencyJournal()
        val enteredHandler = CompletableDeferred<Unit>()
        val neverComplete = CompletableDeferred<AgentToolResult>()
        var handlerCalls = 0
        val (registry, approvals) = journaledMailRegistry(journal, AgentToolHandler {
            handlerCalls += 1
            enteredHandler.complete(Unit)
            neverComplete.await()
        })
        val args = mapOf("to" to "owner@example.com")
        val plan = AgentTaskPlan("task-cancel-handler", "Send one message", listOf(
            AgentTaskStep("send", "mail.send", "Send", args)
        ))
        val events = mutableListOf<AgentExecutionEvent>()
        val job = launch {
            AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
                plan,
                "owner",
                AgentApprovalRequester { request -> approvals.issueAfterOwnerConfirmation(request, "owner") },
                AgentToolResultVerifier { _, _ -> true }
            ) { events += it }
        }

        enteredHandler.await()
        assertEquals(
            AgentActionDispatchState.DISPATCH_STARTED,
            journal.findLatestForStep("task-cancel-handler", "send")?.state
        )
        job.cancelAndJoin()

        assertEquals(AgentActionDispatchState.OUTCOME_UNKNOWN, journal.findLatestForStep("task-cancel-handler", "send")?.state)
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_CANCELLED })
        val freshRequest = registry.createApprovalRequest(
            "mail.send", args, "task-cancel-handler", "send", "owner", "Send one message"
        )!!
        val freshGrant = approvals.issueAfterOwnerConfirmation(freshRequest, "owner")
        val replay = registry.execute("mail.send", args, "owner", "task-cancel-handler", "send", freshGrant, "Send one message")
        assertEquals(AgentToolResultStatus.UNAVAILABLE, replay.status)
        assertEquals(1, handlerCalls)
    }

    @Test fun cancellationDuringIndependentVerificationMarksOutcomeUnknownAndBlocksReplay() = runBlocking {
        val journal = InMemoryAgentActionIdempotencyJournal()
        val enteredVerifier = CompletableDeferred<Unit>()
        val neverVerify = CompletableDeferred<Boolean>()
        var handlerCalls = 0
        val (registry, approvals) = journaledMailRegistry(journal, AgentToolHandler {
            handlerCalls += 1
            AgentToolResult(AgentToolResultStatus.SUCCEEDED, "submitted")
        })
        val args = mapOf("to" to "owner@example.com")
        val plan = AgentTaskPlan("task-cancel-verifier", "Send one message", listOf(
            AgentTaskStep("send", "mail.send", "Send", args)
        ))
        val events = mutableListOf<AgentExecutionEvent>()
        val job = launch {
            AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
                plan,
                "owner",
                AgentApprovalRequester { request -> approvals.issueAfterOwnerConfirmation(request, "owner") },
                AgentToolResultVerifier { _, _ ->
                    enteredVerifier.complete(Unit)
                    neverVerify.await()
                }
            ) { events += it }
        }

        enteredVerifier.await()
        assertEquals(
            AgentActionDispatchState.DISPATCH_STARTED,
            journal.findLatestForStep("task-cancel-verifier", "send")?.state
        )
        job.cancelAndJoin()

        assertEquals(AgentActionDispatchState.OUTCOME_UNKNOWN, journal.findLatestForStep("task-cancel-verifier", "send")?.state)
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_CANCELLED })
        val freshRequest = registry.createApprovalRequest(
            "mail.send", args, "task-cancel-verifier", "send", "owner", "Send one message"
        )!!
        val freshGrant = approvals.issueAfterOwnerConfirmation(freshRequest, "owner")
        val replay = registry.execute("mail.send", args, "owner", "task-cancel-verifier", "send", freshGrant, "Send one message")
        assertEquals(AgentToolResultStatus.UNAVAILABLE, replay.status)
        assertEquals(1, handlerCalls)
    }


    @Test fun revokedCallerAuthorizationAfterJournalPreparationPreventsHandlerEntry() = runBlocking {
        var callerAuthorized = true
        var handlerCalls = 0
        val approvals = AgentApprovalGrantManager({ it == "owner" })
        val journal = RevokingJournal(InMemoryAgentActionIdempotencyJournal()) {
            callerAuthorized = false
        }
        val registry = AgentToolRegistry(
            GuestSessionManager(),
            approvals,
            idempotencyJournal = journal
        ) { it == "owner" }
        registry.register(
            AgentToolSpec(
                "mail.send", "Send one message.",
                mapOf("to" to AgentArgumentType.STRING),
                setOf("to"),
                AgentActionRisk.EXTERNAL_WRITE,
                AgentToolAvailability.AVAILABLE,
                targetArgument = "to",
                destinationArgument = "to",
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler {
                handlerCalls += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent")
            }
        )
        val plan = AgentTaskPlan(
            "task-revoked-after-journal",
            "Send one message",
            listOf(AgentTaskStep("send", "mail.send", "Send", mapOf("to" to "owner@example.com")))
        )
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
            plan,
            "owner",
            AgentApprovalRequester { request -> approvals.issueAfterOwnerConfirmation(request, "owner") },
            AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED },
            dispatchAuthorization = { callerAuthorized }
        )
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertEquals(0, handlerCalls)
        assertEquals(
            AgentActionDispatchState.CONFIRMED_NOT_APPLIED,
            journal.findLatestForStep("task-revoked-after-journal", "send")?.state
        )
    }

}
