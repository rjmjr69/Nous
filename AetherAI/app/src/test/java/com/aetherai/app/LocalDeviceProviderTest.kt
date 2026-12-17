package com.aetherai.app

import com.aetherai.app.data.ChatMessage
import com.aetherai.app.data.LocalAcceleratorMode
import com.aetherai.app.data.LocalEngineHolder
import com.aetherai.app.data.LocalEngineSessionGate
import com.aetherai.app.data.LocalDeviceProvider
import com.aetherai.app.data.LocalModelDownloadGate
import com.aetherai.app.data.ProviderCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class LocalDeviceProviderTest {

    @Test
    fun catalogContainsLocalDeviceProviderWithoutApiKeyRequirement() {
        val spec = ProviderCatalog.byId("local_device")
        assertEquals("local_device", spec.id)
        assertTrue(spec.isFreeTierDefault)
        assertTrue(!spec.requiresApiKey)
        assertTrue(ProviderCatalog.isModelFreeTier("local_device", "gemma-4-e2b-it"))
    }

    @Test
    fun backendCandidateChainFollowsRequestedAcceleratorPriority() {
        val autoChainWithoutRuntime = LocalDeviceProvider.buildBackendCandidates(
            LocalAcceleratorMode.AUTO,
            socHint = "Qualcomm SM8550"
        )
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), autoChainWithoutRuntime)

        val autoChainWithQnnButGenericModel = LocalDeviceProvider.buildBackendCandidates(
            LocalAcceleratorMode.AUTO,
            socHint = "Qualcomm SM8550",
            npuRuntimeAvailable = true,
            npuModelCompatible = false
        )
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), autoChainWithQnnButGenericModel)

        val autoChainWithMatchingNpuModel = LocalDeviceProvider.buildBackendCandidates(
            LocalAcceleratorMode.AUTO,
            socHint = "Qualcomm SM8550",
            npuRuntimeAvailable = true,
            npuModelCompatible = true
        )
        assertEquals(listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), autoChainWithMatchingNpuModel)

        val explicitNpuWithoutRuntime = LocalDeviceProvider.buildBackendCandidates(
            LocalAcceleratorMode.NPU,
            socHint = "Qualcomm SM8550"
        )
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), explicitNpuWithoutRuntime)

        val gpuChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.GPU)
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), gpuChain)

        val cpuChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.CPU)
        assertEquals(listOf(LocalAcceleratorMode.CPU), cpuChain)
    }

    @Test
    fun localRuntimeAvailabilityMatchesFlavorImplementation() {
        val provider = LocalDeviceProvider(
            appContext = org.robolectric.RuntimeEnvironment.getApplication(),
            modelPathProvider = { "" },
            acceleratorModeProvider = { LocalAcceleratorMode.AUTO }
        )
        if (LocalEngineHolder.isAvailable) {
            assertTrue(provider.displayName.contains("GPU / CPU") || provider.displayName.contains("NPU / GPU / CPU"))
        } else {
            assertTrue(provider.displayName.contains("full runtime required"))
            assertTrue(LocalEngineHolder.currentStatusLabel().contains("NOUS Lite"))
        }
    }

    @Test
    fun formatsMultiTurnPromptCleanlyForLocalEngine() {
        val history = listOf(
            ChatMessage(text = "Hello", fromUser = true),
            ChatMessage(text = "Hi there!", fromUser = false),
            ChatMessage(text = "Summarize quantum entanglement.", fromUser = true)
        )
        val formatted = LocalDeviceProvider.buildConversationPrompt(history)
        assertTrue(formatted.contains("User: Hello"))
        assertTrue(formatted.contains("Assistant: Hi there!"))
        assertTrue(formatted.endsWith("User: Summarize quantum entanglement."))
    }

    @Test
    fun npuModelMustMatchTheExactQualcommSoc() {
        assertTrue(LocalDeviceProvider.isNpuOptimizedModel(
            "Gemma3-1B-IT_q4_ekv1280_sm8550.litertlm",
            "Qualcomm SM8550"
        ))
        assertTrue(!LocalDeviceProvider.isNpuOptimizedModel(
            "Gemma3-1B-IT_q4_ekv1280_sm8650.litertlm",
            "Qualcomm SM8550"
        ))
        assertTrue(!LocalDeviceProvider.isNpuOptimizedModel(
            LocalDeviceProvider.STARTER_MODEL_FILE_NAME,
            "Qualcomm SM8550"
        ))
    }

    @Test
    fun qnnNpuRequiresThePackagedQualcommRuntimeAndHtpStub() {
        val directory = java.io.File(
            org.robolectric.RuntimeEnvironment.getApplication().cacheDir,
            "qnn-runtime-test-${System.nanoTime()}"
        ).apply { mkdirs() }
        try {
            listOf("libQnnHtp.so", "libQnnSystem.so", "libQnnHtpPrepare.so").forEach { name ->
                java.io.File(directory, name).writeBytes(byteArrayOf(1))
            }
            assertTrue(!LocalDeviceProvider.hasQnnNpuRuntime(directory.absolutePath))
            java.io.File(directory, "libQnnHtpV79Stub.so").writeBytes(byteArrayOf(1))
            assertTrue(LocalDeviceProvider.hasQnnNpuRuntime(directory.absolutePath))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun recognizesSupportedModelExtensionsAndSkipsQnnNpuOnNonQualcommSocs() {
        assertTrue(LocalDeviceProvider.isSupportedModelFileName("gemma-4-E2B-it.litertlm"))
        assertTrue(LocalDeviceProvider.isSupportedModelFileName("gemma-3-1b-it-int4.task"))
        assertTrue(!LocalDeviceProvider.isSupportedModelFileName("notes.txt"))

        val mtkChain = LocalDeviceProvider.buildBackendCandidates(
            LocalAcceleratorMode.AUTO,
            socHint = "MediaTek MT6989"
        )
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), mtkChain)
    }

    @Test
    fun matchesCatalogTiersAndRecommendsAppropriateSizeForDeviceRam() {
        val lowRamTier = LocalDeviceProvider.recommendedTierForDevice(4096L)
        assertEquals("functiongemma-270m", lowRamTier.id)

        val midRamTier = LocalDeviceProvider.recommendedTierForDevice(8192L)
        assertEquals("gemma4-e2b", midRamTier.id)

        val highRamTier = LocalDeviceProvider.recommendedTierForDevice(12288L)
        assertEquals("gemma4-e4b", highRamTier.id)

        val matched = LocalDeviceProvider.matchCatalogByFileName("gemma-4-E2B-it.litertlm")
        assertEquals("gemma4-e2b", matched?.id)
    }

    @Test
    fun returnsNullForMissingModelPathDuringIntrospection() {
        assertNull(LocalDeviceProvider.inspectLocalModelFile(
            org.robolectric.RuntimeEnvironment.getApplication(),
            "/nonexistent/path/model.litertlm"
        ))
    }
    @Test
    fun starterModelHasPinnedHttpsArtifactAndExactCatalogMatch() {
        assertTrue(LocalDeviceProvider.STARTER_MODEL_DOWNLOAD_URL.startsWith("https://"))
        assertEquals(347_251_840L, LocalDeviceProvider.STARTER_MODEL_SIZE_BYTES)
        assertEquals(64, LocalDeviceProvider.STARTER_MODEL_SHA256.length)
        assertEquals(
            "qwen3-0.6b-int4-starter",
            LocalDeviceProvider.matchCatalogByFileName(LocalDeviceProvider.STARTER_MODEL_FILE_NAME)?.id
        )
    }

    @Test
    fun modelContextLimitHonorsEmbeddedQwenKvCacheSize() {
        assertEquals(
            LocalDeviceProvider.QWEN3_06B_CONTEXT_TOKENS,
            LocalDeviceProvider.maxContextTokensForModel(LocalDeviceProvider.STARTER_MODEL_FILE_NAME)
        )
        assertEquals(
            LocalDeviceProvider.DEFAULT_LOCAL_CONTEXT_TOKENS,
            LocalDeviceProvider.maxContextTokensForModel("gemma-4-E2B-it.litertlm")
        )
    }

    @Test
    fun starterDownloadRequiresUnmeteredNetworkUnlessOwnerExplicitlyAllowsMetered() {
        assertTrue(LocalDeviceProvider.isStarterDownloadNetworkAllowed(isUnmetered = true, allowMetered = false))
        assertTrue(!LocalDeviceProvider.isStarterDownloadNetworkAllowed(isUnmetered = false, allowMetered = false))
        assertTrue(LocalDeviceProvider.isStarterDownloadNetworkAllowed(isUnmetered = false, allowMetered = true))
    }

    @Test
    fun importedModelNameCannotEscapePrivateModelDirectory() {
        assertEquals(
            "qwen_model.litertlm",
            LocalDeviceProvider.sanitizeImportedModelName("../../qwen model.litertlm")
        )
        assertEquals(
            "qwen_model.litertlm",
            LocalDeviceProvider.sanitizeImportedModelName("..\\\\qwen model.litertlm")
        )
    }

    @Test
    fun importingSameModelNamePreservesExistingFileAndChoosesNewName() {
        val directory = java.io.File(
            org.robolectric.RuntimeEnvironment.getApplication().cacheDir,
            "model-import-name-test-${System.nanoTime()}"
        ).apply { mkdirs() }
        try {
            java.io.File(directory, "qwen.litertlm").writeText("existing")
            java.io.File(directory, "qwen (2).litertlm").writeText("also existing")

            assertEquals(
                "qwen (3).litertlm",
                LocalDeviceProvider.availableImportedModelName(directory, "qwen.litertlm")
            )
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun modelVaultRejectsPathsOutsideItsCanonicalPrivateDirectory() {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val outside = java.io.File(context.filesDir, "outside-model.litertlm").apply {
            writeBytes(ByteArray(2048) { 1 })
        }
        val managedDirectory = LocalDeviceProvider.modelsDirectory(context)
        val managed = java.io.File(managedDirectory, "owned-model.litertlm").apply {
            writeBytes(ByteArray(2048) { 2 })
        }

        assertNull(LocalDeviceProvider.managedModelFile(context, outside.absolutePath))
        assertNull(
            LocalDeviceProvider.managedModelFile(
                context,
                java.io.File(managedDirectory, "../outside-model.litertlm").path
            )
        )
        assertEquals(
            managed.canonicalPath,
            LocalDeviceProvider.managedModelFile(context, managed.absolutePath)?.canonicalPath
        )
    }

    @Test
    fun modelVaultDeletionCannotDeleteFilesOutsideItsPrivateDirectory() = runBlocking {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val outside = java.io.File(context.filesDir, "keep-me.litertlm").apply {
            writeBytes(ByteArray(2048) { 3 })
        }

        assertTrue(!LocalDeviceProvider.deleteImportedModel(context, outside.absolutePath))
        assertTrue(outside.exists())

        val managed = java.io.File(LocalDeviceProvider.modelsDirectory(context), "delete-me.litertlm").apply {
            writeBytes(ByteArray(2048) { 4 })
        }
        assertTrue(LocalDeviceProvider.deleteImportedModel(context, managed.absolutePath))
        assertTrue(!managed.exists())
    }

    @Test
    fun importSafetyLimitAllowsLargestPublishedCatalogModelWithStorageReserve() {
        val largestCatalogModel = LocalDeviceProvider.recommendedCatalog.maxOf { it.approxSizeBytes }
        assertTrue(LocalDeviceProvider.MAX_IMPORTED_MODEL_SIZE_BYTES >= largestCatalogModel)
        assertEquals(512L * 1024L * 1024L, LocalDeviceProvider.MIN_IMPORT_FREE_SPACE_BYTES)
    }

    @Test
    fun starterModelDownloadGateSerializesConcurrentTransfers() = runBlocking {
        val gate = LocalModelDownloadGate()
        val firstStarted = CompletableDeferred<Unit>()
        val finishFirst = CompletableDeferred<Unit>()
        val secondStarted = CompletableDeferred<Unit>()

        val first = async {
            gate.withExclusiveDownload {
                firstStarted.complete(Unit)
                finishFirst.await()
                "first"
            }
        }
        firstStarted.await()

        val second = async {
            gate.withExclusiveDownload {
                secondStarted.complete(Unit)
                "second"
            }
        }
        yield()
        assertTrue(!secondStarted.isCompleted)

        finishFirst.complete(Unit)
        assertEquals("first", first.await())
        assertEquals("second", second.await())
        assertTrue(secondStarted.isCompleted)
    }

    @Test
    fun localEngineSessionGateWaitsForActiveGenerationBeforeClosingAndRejectsNewWork() = runBlocking {
        val gate = LocalEngineSessionGate()
        val operationStarted = CompletableDeferred<Unit>()
        val finishOperation = CompletableDeferred<Unit>()
        val closeRequested = CompletableDeferred<Unit>()
        var closed = false

        val activeGeneration = launch {
            gate.withOpenSession {
                operationStarted.complete(Unit)
                finishOperation.await()
            }
        }
        operationStarted.await()

        val close = async {
            closeRequested.complete(Unit)
            gate.close { closed = true }
        }
        closeRequested.await()
        yield()
        assertTrue(!close.isCompleted)

        val lateGeneration = async {
            runCatching { gate.withOpenSession { error("Closed engine must not accept work.") } }.isFailure
        }

        finishOperation.complete(Unit)
        activeGeneration.join()
        close.await()

        assertTrue(closed)
        assertTrue(lateGeneration.await())
    }

    @Test
    fun localPromptExcludesToolProtocolAndBoundsHistory() {
        val history = (0 until 9).map { index ->
            ChatMessage(text = "turn-$index " + "x".repeat(1_500), fromUser = index % 2 == 0)
        } + listOf(
            ChatMessage(
                text = "secret tool result",
                fromUser = false,
                protocolRole = "tool",
                toolCallId = "call-1"
            ),
            ChatMessage(text = "current question", fromUser = true)
        )

        val prompt = LocalDeviceProvider.buildConversationPrompt(history)

        assertTrue(prompt.length <= 8_000)
        assertTrue(prompt.contains("current question"))
        assertTrue(!prompt.contains("secret tool result"))
    }

}
