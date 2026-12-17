package com.aetherai.app.agent

import com.aetherai.app.data.ProviderToolCall
import com.aetherai.app.data.ProviderToolDefinition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.RandomAccessFile
import java.nio.file.Files

class FunctionGemmaToolRouterTest {
    private lateinit var root: File
    private lateinit var models: File
    private lateinit var modelFile: File

    @Before
    fun setUp() {
        root = Files.createTempDirectory("nous-functiongemma-test").toFile()
        models = File(root, "models").apply { mkdirs() }
        modelFile = File(models, "functiongemma-270m.litertlm")
        RandomAccessFile(modelFile, "rw").use { it.setLength(FunctionGemmaToolRouter.MIN_MODEL_BYTES) }
    }

    @After
    fun tearDown() {
        root.deleteRecursively()
    }

    private fun definition(name: String = "nous.web_search") = ProviderToolDefinition(
        name = name,
        description = "Search public web sources.",
        parametersJson = """{"type":"object","properties":{"query":{"type":"string"}},"required":["query"],"additionalProperties":false}"""
    )

    private class FakeInference(
        var calls: List<ProviderToolCall>
    ) : FunctionGemmaInference {
        var invocationCount = 0
        var receivedTools: List<ProviderToolDefinition> = emptyList()
        var receivedIntent: String? = null
        var failure: Throwable? = null

        override suspend fun propose(
            modelFile: File,
            userIntent: String,
            tools: List<ProviderToolDefinition>
        ): List<ProviderToolCall> {
            invocationCount++
            failure?.let { throw it }
            receivedTools = tools
            receivedIntent = userIntent
            return calls
        }
    }

    private fun router(
        inference: FakeInference,
        owner: () -> String = { "owner-session" },
        file: () -> File? = { modelFile },
        tools: () -> List<ProviderToolDefinition> = {
            listOf(definition(), definition("nous.notes.create"))
        },
        risk: (String) -> AgentActionRisk? = {
            when (it) {
                "nous.web_search" -> AgentActionRisk.READ_ONLY
                "nous.notes.create" -> AgentActionRisk.LOCAL_WRITE
                else -> null
            }
        }
    ) = FunctionGemmaToolRouter(
        modelsDirectory = models,
        modelFileProvider = file,
        currentOwnerSessionId = owner,
        availableTools = { tools() },
        riskForTool = risk,
        inference = inference
    )

    @Test
    fun rawModelResponseMustContainExactlyOneCallBeforeFiltering() {
        assertEquals(listOf("valid"), exactlyOneFunctionGemmaProposal(listOf("valid")))
        assertTrue(exactlyOneFunctionGemmaProposal(listOf("valid", "undeclared")).isEmpty())
        assertTrue(exactlyOneFunctionGemmaProposal(emptyList<String>()).isEmpty())
    }

    @Test
    fun promptBudgetRejectsOversizedToolSchemasBeforeInference() {
        val oversized = definition().copy(description = "x".repeat(1_500))
        assertTrue(!FunctionGemmaPromptBudget.fits("Search this", listOf(oversized)))
        assertTrue(FunctionGemmaPromptBudget.fits("Search this", listOf(definition())))
    }

    @Test
    fun returnsOneRegisteredReadOnlyProposalWithoutExecutingIt() = runBlocking {
        val inference = FakeInference(
            listOf(ProviderToolCall("model-id", "nous.web_search", """{"query":"when is Christmas"}"""))
        )
        val router = router(inference)

        val proposal = router.proposeReadOnlyCall("When is Christmas?")

        assertNotNull(proposal)
        assertEquals("nous.web_search", proposal?.name)
        assertTrue(proposal?.id?.startsWith("functiongemma-") == true)
        assertEquals(1, inference.invocationCount)
        assertEquals(listOf("nous.web_search"), inference.receivedTools.map { it.name })
        assertEquals("When is Christmas?", inference.receivedIntent)
    }

    @Test
    fun rejectsProposalWhenOwnerSessionIsMissing() = runBlocking {
        val inference = FakeInference(listOf(ProviderToolCall("id", "nous.web_search", """{"query":"x"}""")))

        val proposal = router(inference, owner = { "" }).proposeReadOnlyCall("Search this")

        assertNull(proposal)
        assertEquals(0, inference.invocationCount)
    }

    @Test
    fun rejectsMultipleToolCallsAsOneAmbiguousBatch() = runBlocking {
        val inference = FakeInference(listOf(
            ProviderToolCall("one", "nous.web_search", """{"query":"x"}"""),
            ProviderToolCall("two", "nous.web_search", """{"query":"y"}""")
        ))

        assertNull(router(inference).proposeReadOnlyCall("Search x and y"))
    }

    @Test
    fun rejectsUnknownAndWriteCapableToolNames() = runBlocking {
        val unknown = FakeInference(listOf(ProviderToolCall("id", "nous.delete_file", """{"path":"x"}""")))
        assertNull(router(unknown).proposeReadOnlyCall("Delete a file"))

        val write = FakeInference(listOf(ProviderToolCall("id", "nous.notes.create", """{"title":"x","body":"y"}""")))
        assertNull(router(write).proposeReadOnlyCall("Create a note"))
    }

    @Test
    fun rejectsMalformedOrOversizedArguments() = runBlocking {
        val malformed = FakeInference(listOf(ProviderToolCall("id", "nous.web_search", "{bad")))
        assertNull(router(malformed).proposeReadOnlyCall("Search this"))

        val oversized = FakeInference(listOf(
            ProviderToolCall("id", "nous.web_search", """{"query":"${"x".repeat(20_000)}"}""")
        ))
        assertNull(router(oversized).proposeReadOnlyCall("Search this"))
    }

    @Test
    fun rejectsModelOutsidePrivateModelsDirectory() = runBlocking {
        val outside = File(root, "outside/functiongemma.litertlm").apply {
            parentFile?.mkdirs()
            RandomAccessFile(this, "rw").use { it.setLength(FunctionGemmaToolRouter.MIN_MODEL_BYTES) }
        }
        val inference = FakeInference(listOf(ProviderToolCall("id", "nous.web_search", """{"query":"x"}""")))

        assertNull(router(inference, file = { outside }).proposeReadOnlyCall("Search this"))
        assertEquals(0, inference.invocationCount)
    }

    @Test
    fun rejectsMissingModelFileAndOversizedIntent() = runBlocking {
        val inference = FakeInference(listOf(ProviderToolCall("id", "nous.web_search", """{"query":"x"}""")))
        assertNull(router(inference, file = { null }).proposeReadOnlyCall("Search this"))
        assertNull(router(inference).proposeReadOnlyCall("x".repeat(FunctionGemmaToolRouter.MAX_INTENT_CHARS + 1)))
        assertNull(router(inference, tools = { listOf(definition().copy(description = "x".repeat(1_500))) }).proposeReadOnlyCall("Search this"))
        assertEquals(0, inference.invocationCount)
    }

    @Test
    fun propagatesCancellationInsteadOfConvertingItToNoProposal() = runBlocking {
        val inference = FakeInference(emptyList()).apply {
            failure = CancellationException("owner stopped local inference")
        }

        try {
            router(inference).proposeReadOnlyCall("Search this")
            throw AssertionError("Expected cancellation to propagate.")
        } catch (cancelled: CancellationException) {
            assertEquals("owner stopped local inference", cancelled.message)
        }
    }

    @Test
    fun rejectsNonFunctionGemmaLitertModelEvenWhenPathAndSizeAreValid() = runBlocking {
        val wrongModel = File(models, "qwen3-0.6b.litertlm").apply {
            RandomAccessFile(this, "rw").use { it.setLength(FunctionGemmaToolRouter.MIN_MODEL_BYTES) }
        }
        val inference = FakeInference(listOf(ProviderToolCall("id", "nous.web_search", """{"query":"x"}""")))

        assertNull(router(inference, file = { wrongModel }).proposeReadOnlyCall("Search this"))
        assertEquals(0, inference.invocationCount)
    }

    @Test
    fun rejectsOwnerSessionChangeDuringInference() = runBlocking {
        var reads = 0
        val owner = { if (reads++ == 0) "owner-session" else "different-session" }
        val inference = FakeInference(listOf(ProviderToolCall("id", "nous.web_search", """{"query":"x"}""")))

        assertNull(router(inference, owner = owner).proposeReadOnlyCall("Search this"))
    }

    @Test
    fun rejectsNonLitertlmOrInvalidSizeModelFiles() = runBlocking {
        val wrongExtension = File(models, "model.bin").apply {
            writeBytes(ByteArray(1024 * 1024))
        }
        val tooSmall = File(models, "small.litertlm").apply { writeText("tiny") }
        val inference = FakeInference(listOf(ProviderToolCall("id", "nous.web_search", """{"query":"x"}""")))

        assertNull(router(inference, file = { wrongExtension }).proposeReadOnlyCall("Search this"))
        assertNull(router(inference, file = { tooSmall }).proposeReadOnlyCall("Search this"))
        assertEquals(0, inference.invocationCount)
    }
}
