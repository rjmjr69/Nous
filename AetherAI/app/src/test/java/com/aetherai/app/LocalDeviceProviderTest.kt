package com.aetherai.app

import com.aetherai.app.data.ChatMessage
import com.aetherai.app.data.LocalEngineSessionGate
import com.aetherai.app.data.LocalModelDownloadGate
import kotlinx.coroutines.launch
import com.aetherai.app.data.LocalAcceleratorMode
import com.aetherai.app.data.LocalEngineHolder
import com.aetherai.app.data.LocalDeviceProvider
import com.aetherai.app.data.promoteVerifiedModelFile
import kotlinx.coroutines.yield
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.async
import kotlinx.coroutines.CompletableDeferred
import com.aetherai.app.data.LocalModelFileOperationGate
import com.aetherai.app.data.ProviderCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory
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
        assertTrue(ProviderCatalog.isModelFreeTier("local_device", "auto-local"))
        assertTrue(ProviderCatalog.isModelFreeTier("local_device", "gemma-4-e2b-it"))
    }

    @Test
    fun backendCandidateChainFollowsRequestedAcceleratorPriority() {
        val autoChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.AUTO)
        assertEquals(listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), autoChain)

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
            assertTrue(provider.displayName.contains("NPU / GPU"))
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
        val formatted = LocalDeviceProvider.buildConversationPrompt(history, "Be concise.")
        assertTrue(formatted.contains("User: Hello"))
        assertTrue(formatted.contains("Assistant: Hi there!"))
        assertTrue(formatted.endsWith("User: Summarize quantum entanglement."))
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
    fun genericStarterModelNeverAttemptsNpuEvenOnQualcommHardware() {
        val candidates = LocalDeviceProvider.buildBackendCandidates(
            LocalAcceleratorMode.AUTO,
            socHint = "Qualcomm Snapdragon",
            supportsNpu = false
        )
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), candidates)
    }

    @Test
    fun matchesCatalogTiersAndRecommendsAppropriateSizeForDeviceRam() {
        val lowRamTier = LocalDeviceProvider.recommendedTierForDevice(4096L)
        assertEquals("functiongemma-270m", lowRamTier.id)

        val midRamTier = LocalDeviceProvider.recommendedTierForDevice(8192L)
        assertEquals("qwen3-0.6b", midRamTier.id)

        val highRamTier = LocalDeviceProvider.recommendedTierForDevice(12288L)
        assertEquals("qwen3-0.6b", highRamTier.id)

        val matched = LocalDeviceProvider.matchCatalogByFileName("gemma-4-E2B-it.litertlm")
        assertEquals("gemma4-e2b", matched?.id)
    }

    @Test
    fun largerModelDownloadLinksPointToLiteRtLmFilesAndHaveDeviceAwareTiers() {
        val gemma = LocalDeviceProvider.recommendedCatalog.first { it.id == "gemma3-1b" }
        assertTrue(gemma.downloadUrl.orEmpty().endsWith("gemma3-1b-it-int4.litertlm?download=true"))
        assertTrue(gemma.downloadNote.orEmpty().contains("Gemma terms"))
        assertEquals(700L * 1024L * 1024L, gemma.approxSizeBytes)
        assertTrue(gemma.approxSizeLabel.contains("700 MB"))

        val qwen = LocalDeviceProvider.recommendedCatalog.first { it.id == "qwen2.5-1.5b" }
        assertTrue(qwen.downloadUrl.orEmpty().endsWith("Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm"))
        assertEquals(8, qwen.minTotalRamGb)
        assertEquals("qwen3-0.6b", LocalDeviceProvider.recommendedTierForDevice(8192L).id)
        assertEquals("qwen2.5-1.5b", LocalDeviceProvider.recommendedCatalog.first { it.id == "qwen2.5-1.5b" }.id)

        val gemma4 = LocalDeviceProvider.recommendedCatalog.first { it.id == "gemma4-e2b" }
        assertEquals(12, gemma4.minTotalRamGb)
        assertNull(gemma4.downloadUrl)
    }

    @Test
    fun returnsNullForMissingModelPathDuringIntrospection() {
        assertNull(LocalDeviceProvider.inspectLocalModelFile(
            org.robolectric.RuntimeEnvironment.getApplication(),
            "/nonexistent/path/model.litertlm"
        ))
    }
    @Test
    fun starterModelSourceIsPinnedToReviewedImmutableRevisionAndIntegrityMetadata() {
        assertTrue(LocalDeviceProvider.STARTER_MODEL_DOWNLOAD_URL.contains(
            "/resolve/677c3daa175e7950962460ef052355a7f92e3049/"
        ))
        assertTrue(LocalDeviceProvider.STARTER_MODEL_DOWNLOAD_URL.endsWith("?download=true"))
        assertEquals(
            "2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139",
            LocalDeviceProvider.STARTER_MODEL_SHA256
        )
        assertEquals(347_251_840L, LocalDeviceProvider.STARTER_MODEL_SIZE_BYTES)
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "us.aws.cdn.hf.co", 443))
    }

    @Test
    fun starterModelDownloadRedirectsRequireApprovedHttpsHostsAndPorts() {
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "huggingface.co", -1))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "huggingface.co", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "CAS-SERVER.XETHUB.HF.CO", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "cas-server.xethub-eu.hf.co", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "transfer.xethub.hf.co", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "transfer.xethub-eu.hf.co", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "us.aws.cdn.hf.co", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "us.gcp.cdn.hf.co", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "cdn-lfs-us-1.hf.co", 443))
        assertTrue(LocalDeviceProvider.isStarterModelRedirectAllowed("https", "cdn-lfs-eu-1.hf.co", 443))
        assertTrue(!LocalDeviceProvider.isStarterModelRedirectAllowed("http", "huggingface.co", 80))
        assertTrue(!LocalDeviceProvider.isStarterModelRedirectAllowed("https", "attacker.example", 443))
        assertTrue(!LocalDeviceProvider.isStarterModelRedirectAllowed("https", "huggingface.co", 8443))
        assertTrue(!LocalDeviceProvider.isStarterModelRedirectAllowed("https", "cas-bridge.xethub.hf.co", 443))
        assertTrue(!LocalDeviceProvider.isStarterModelRedirectAllowed("https", "cdn-lfs.huggingface.co", 443))
    }

    @Test
    fun starterModelRedirectLocationsAreResolvedAndValidated() {
        val initial = java.net.URI("https://huggingface.co/litert-community/model").toURL()
        val relative = LocalDeviceProvider.resolveStarterModelRedirect(initial, "model?download=true")
        assertTrue(relative.toExternalForm() == "https://huggingface.co/litert-community/model?download=true")
        val approved = LocalDeviceProvider.resolveStarterModelRedirect(initial, "https://transfer.xethub.hf.co/signed/model")
        assertTrue(approved.host == "transfer.xethub.hf.co")
        assertTrue(runCatching { LocalDeviceProvider.resolveStarterModelRedirect(initial, "http://huggingface.co/model") }.isFailure)
        assertTrue(runCatching { LocalDeviceProvider.resolveStarterModelRedirect(initial, "https://attacker.example/model") }.isFailure)
        assertTrue(runCatching { LocalDeviceProvider.resolveStarterModelRedirect(initial, "https://huggingface.co:8443/model") }.isFailure)
        assertTrue(runCatching { LocalDeviceProvider.resolveStarterModelRedirect(initial, "https://user@huggingface.co/model") }.isFailure)
        assertTrue(runCatching { LocalDeviceProvider.resolveStarterModelRedirect(initial, "#fragment") }.isFailure)
        assertTrue(runCatching { LocalDeviceProvider.resolveStarterModelRedirect(initial, null) }.isFailure)
    }

    @Test
    fun starterModelDownloadRequiresUnmeteredNetworkUnlessOwnerAllowsMetered() {
        assertTrue(!LocalDeviceProvider.isStarterDownloadNetworkAllowed(isUnmetered = false, allowMetered = false))
        assertTrue(LocalDeviceProvider.isStarterDownloadNetworkAllowed(isUnmetered = true, allowMetered = false))
        assertTrue(LocalDeviceProvider.isStarterDownloadNetworkAllowed(isUnmetered = false, allowMetered = true))
    }


    @Test
    fun failedPromotionRestoresPreviousModelWhenBackupIsAvailable() {
        val directory = createTempDirectory("nous-model-rollback-").toFile()
        try {
            val backup = File(directory, "starter.previous").apply { writeText("known-good-model") }
            val target = File(directory, "starter.litertlm")

            assertTrue(com.aetherai.app.data.restorePreviousModelAfterFailedPromotion(backup, target, hadPrevious = true))
            assertTrue(target.isFile)
            assertEquals("known-good-model", target.readText())
            assertTrue(!backup.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun rejectedCandidateRestoresPreviousAcceptedModelDuringStartupRecovery() {
        val directory = createTempDirectory("nous-model-rejected-recovery-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("new-candidate") }
            val backup = File(directory, "starter.litertlm.previous").apply { writeText("previous-accepted-model") }
            File(directory, "starter.litertlm.activation-rejected").writeText("pending")

            assertTrue(com.aetherai.app.data.recoverModelPromotionBackup(target))
            assertEquals("previous-accepted-model", target.readText())
            assertFalse(backup.exists())
            assertFalse(File(directory, "starter.litertlm.activation-rejected").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun pendingPromotionKeepsPreviousModelUntilRuntimeAcceptance() {
        val directory = createTempDirectory("nous-model-pending-promotion-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("previous-accepted-model") }
            val staged = File(directory, "starter.litertlm.download").apply {
                writeBytes(ByteArray(2048) { 9 })
            }

            assertTrue(promoteVerifiedModelFile(
                staged,
                target,
                retainPreviousUntilAcceptance = true,
                markPendingUntilAcceptance = true
            ))
            assertFalse(LocalDeviceProvider.isModelActivationAccepted(target))
            assertTrue(File(directory, "starter.litertlm.previous").exists())
            assertTrue(LocalDeviceProvider.rejectModelActivationAndRestorePrevious(target))
            assertEquals("previous-accepted-model", target.readText())
            assertFalse(File(directory, "starter.litertlm.previous").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun newPromotionDoesNotTreatRejectedCandidateAsKnownGoodBackup() {
        val directory = createTempDirectory("nous-model-rejected-replacement-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeBytes(ByteArray(2048) { 1 }) }
            val marker = File(directory, "starter.litertlm.activation-rejected").apply {
                writeText("activation rejected")
            }
            val staged = File(directory, "starter.litertlm.download").apply { writeBytes(ByteArray(2048) { 2 }) }
            val backup = File(directory, "starter.litertlm.previous")

            assertTrue(promoteVerifiedModelFile(
                staged,
                target,
                retainPreviousUntilAcceptance = true,
                markPendingUntilAcceptance = true
            ))
            assertEquals(2, target.readBytes().first().toInt())
            assertFalse(backup.exists())
            assertTrue(marker.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun startupRecoveryClearsPendingMarkerWhenPreviousTargetWasNotRenamed() {
        val directory = createTempDirectory("nous-model-promotion-before-rename-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("previous-accepted-model") }
            val marker = File(directory, "starter.litertlm.activation-rejected").apply {
                writeText("promotion-pending-with-previous")
            }

            assertTrue(com.aetherai.app.data.recoverAllModelPromotionBackups(directory))
            assertEquals("previous-accepted-model", target.readText())
            assertFalse(marker.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun startupRecoveryMarksPromotedCandidateRejectedWhenNoPreviousModelExisted() {
        val directory = createTempDirectory("nous-model-promotion-no-previous-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("new-candidate") }
            val marker = File(directory, "starter.litertlm.activation-rejected").apply {
                writeText("promotion-pending-without-previous")
            }

            assertTrue(com.aetherai.app.data.recoverAllModelPromotionBackups(directory))
            assertTrue(marker.exists())
            assertFalse(LocalDeviceProvider.isModelActivationAccepted(target))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun promotionMarksCandidatePendingBeforeRetainingPreviousBackup() {
        val directory = createTempDirectory("nous-model-promotion-pending-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeBytes(ByteArray(2048) { 1 }) }
            val staged = File(directory, "starter.litertlm.download").apply { writeBytes(ByteArray(2048) { 2 }) }
            val backup = File(directory, "starter.litertlm.previous")
            val marker = File(directory, "starter.litertlm.activation-rejected")

            assertTrue(com.aetherai.app.data.promoteVerifiedModelFile(
                staged, target, retainPreviousUntilAcceptance = true
            ))
            assertEquals(2, target.readBytes().first().toInt())
            assertEquals(1, backup.readBytes().first().toInt())
            assertEquals("activation rejected", marker.readText())
            assertFalse(LocalDeviceProvider.isModelActivationAccepted(target))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun failedRuntimeActivationImmediatelyRestoresPreviousModel() {
        val directory = createTempDirectory("nous-model-activation-rollback-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("new-candidate") }
            val backup = File(directory, "starter.litertlm.previous").apply { writeText("previous-accepted-model") }
            File(directory, "starter.litertlm.activation-rejected").writeText("activation rejected")

            assertTrue(LocalDeviceProvider.rejectModelActivationAndRestorePrevious(target))
            assertEquals("previous-accepted-model", target.readText())
            assertFalse(backup.exists())
            assertFalse(File(directory, "starter.litertlm.activation-rejected").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun lateRollbackAfterStartupRecoveryDoesNotRejectRestoredPreviousModel() {
        val directory = createTempDirectory("nous-model-late-rollback-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("previous-accepted-model") }
            val staged = File(directory, "starter.litertlm.download").apply { writeBytes(ByteArray(2048) { 7 }) }
            assertTrue(promoteVerifiedModelFile(
                staged, target,
                retainPreviousUntilAcceptance = true,
                markPendingUntilAcceptance = true
            ))
            assertFalse(LocalDeviceProvider.isModelActivationAccepted(target))

            // Simulate startup recovery winning the race and consuming the marker/backup.
            assertTrue(com.aetherai.app.data.recoverModelPromotionBackup(target))
            assertEquals("previous-accepted-model", target.readText())
            assertTrue(LocalDeviceProvider.isModelActivationAccepted(target))

            // A delayed cancellation callback must not create a new rejection marker.
            assertFalse(LocalDeviceProvider.rejectModelActivationAndRestorePrevious(target))
            assertTrue(LocalDeviceProvider.isModelActivationAccepted(target))
            assertFalse(File(directory, "starter.litertlm.activation-rejected").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun lateRollbackDoesNotRejectAcceptedCandidateWhenBackupCleanupWasInterrupted() {
        val directory = createTempDirectory("nous-model-late-accepted-rollback-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("accepted-candidate") }
            val backup = File(directory, "starter.litertlm.previous").apply { writeText("old-predecessor") }
            // Simulate acceptance marker removal having committed before backup deletion.
            assertTrue(LocalDeviceProvider.isModelActivationAccepted(target))

            assertFalse(LocalDeviceProvider.rejectModelActivationAndRestorePrevious(target))
            assertEquals("accepted-candidate", target.readText())
            assertEquals("old-predecessor", backup.readText())
            assertTrue(LocalDeviceProvider.isModelActivationAccepted(target))
            assertFalse(File(directory, "starter.litertlm.activation-rejected").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun failedPromotionReportsWhenPreviousModelCannotBeRestored() {
        val directory = createTempDirectory("nous-model-rollback-failure-").toFile()
        try {
            val backup = File(directory, "missing.previous")
            val target = File(directory, "starter.litertlm").apply { writeText("current-target") }

            assertTrue(!com.aetherai.app.data.restorePreviousModelAfterFailedPromotion(backup, target, hadPrevious = true))
            assertEquals("current-target", target.readText())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun promotionBackupRecoveryRestoresKnownGoodFileWhenTargetIsMissing() {
        val directory = createTempDirectory("nous-model-recovery-").toFile()
        try {
            val target = File(directory, "model.litertlm")
            val backup = File(directory, "model.litertlm.previous").apply { writeText("known-good") }

            assertTrue(com.aetherai.app.data.recoverModelPromotionBackup(target))
            assertTrue(target.isFile)
            assertEquals("known-good", target.readText())
            assertFalse(backup.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun promotionBackupRecoveryKeepsTargetAndRemovesStaleBackup() {
        val directory = createTempDirectory("nous-model-stale-backup-").toFile()
        try {
            val target = File(directory, "model.litertlm").apply { writeText("current") }
            val backup = File(directory, "model.litertlm.previous").apply { writeText("old") }

            assertTrue(com.aetherai.app.data.recoverModelPromotionBackup(target))
            assertEquals("current", target.readText())
            assertFalse(backup.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun startupRecoveryRestoresInterruptedPromotionAndRemovesStaleStagingFiles() {
        val directory = createTempDirectory("nous-model-startup-recovery-").toFile()
        try {
            val target = File(directory, "model.litertlm")
            val backup = File(directory, "model.litertlm.previous").apply { writeText("known-good") }
            val partial = File(directory, "starter.litertlm.download").apply { writeText("partial") }
            val import = File(directory, "other-model.litertlm.123.import").apply { writeText("staged") }

            assertTrue(com.aetherai.app.data.recoverAllModelPromotionBackups(directory))
            assertEquals("known-good", target.readText())
            assertFalse(backup.exists())
            assertFalse(partial.exists())
            assertFalse(import.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun stagedModelPromotionReplacesExistingFileAfterValidation() {
        val directory = createTempDirectory("nous-model-promote-").toFile()
        try {
            val target = File(directory, "model.litertlm").apply { writeBytes(ByteArray(2048) { 1 }) }
            val staged = File(directory, "model.litertlm.import").apply { writeBytes(ByteArray(2048) { 2 }) }
            val backup = File(directory, "model.litertlm.previous")

            assertTrue(com.aetherai.app.data.promoteVerifiedModelFile(staged, target))
            assertEquals(2, target.readBytes().first().toInt())
            assertFalse(backup.exists())
            assertFalse(staged.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun stagedModelPromotionRejectsFilesOutsideTargetDirectory() {
        val targetDirectory = createTempDirectory("nous-model-target-").toFile()
        val stagingDirectory = createTempDirectory("nous-model-staging-").toFile()
        try {
            val target = File(targetDirectory, "model.litertlm")
            val staged = File(stagingDirectory, "model.import").apply { writeBytes(ByteArray(2048) { 2 }) }

            assertFalse(com.aetherai.app.data.promoteVerifiedModelFile(staged, target))
            assertFalse(target.exists())
            assertTrue(staged.exists())
        } finally {
            targetDirectory.deleteRecursively()
            stagingDirectory.deleteRecursively()
        }
    }

    @Test
    fun managedModelPathMustStayInsidePrivateModelDirectoryAndUseSupportedExtension() {
        val directory = createTempDirectory("nous-model-path-").toFile()
        try {
            val inside = File(directory, "good.litertlm")
            val outside = File(directory.parentFile, "outside.litertlm")
            val unsupported = File(directory, "notes.txt")

            assertTrue(com.aetherai.app.data.isManagedModelPath(directory, inside))
            assertFalse(com.aetherai.app.data.isManagedModelPath(directory, outside))
            assertFalse(com.aetherai.app.data.isManagedModelPath(directory, unsupported))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun activationMarkerReplacementPublishesCompleteValueAndCleansTemporaryFile() {
        val directory = createTempDirectory("nous-activation-marker-atomic-").toFile()
        try {
            val marker = File(directory, "starter.litertlm.activation-rejected")
            marker.writeText("promotion-pending-without-previous")

            assertTrue(com.aetherai.app.data.writeTextAtomically(marker, "activation rejected"))
            assertEquals("activation rejected", marker.readText())
            assertEquals(setOf(marker.name), directory.listFiles()?.map { it.name }?.toSet())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun unreadableMarkerBlocksPromotionWithoutTouchingTarget() {
        val directory = createTempDirectory("nous-model-marker-write-failure-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("previous-accepted-model") }
            val staged = File(directory, "starter.litertlm.download").apply { writeBytes(ByteArray(2048) { 2 }) }
            val marker = File(target.absolutePath + ".activation-rejected").apply {
                mkdirs()
                File(this, "blocker").writeText("keep marker path non-replaceable")
            }

            assertFalse(promoteVerifiedModelFile(staged, target, retainPreviousUntilAcceptance = true))
            assertEquals("previous-accepted-model", target.readText())
            assertFalse(File(directory, "starter.litertlm.previous").exists())
            assertTrue(marker.isDirectory)
            assertTrue(marker.resolve("blocker").exists())
            assertTrue(LocalDeviceProvider.isModelActivationAccepted(target).not())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun markRejectedModelReportsAtomicMarkerPublicationFailure() {
        val directory = createTempDirectory("nous-model-rejected-marker-failure-").toFile()
        try {
            val target = File(directory, "starter.litertlm").apply { writeText("candidate") }
            val marker = File(target.absolutePath + ".activation-rejected").apply {
                mkdirs()
                File(this, "blocker").writeText("block marker replacement")
            }

            assertFalse(LocalDeviceProvider.markModelActivationRejected(target))
            assertTrue(marker.isDirectory)
            assertTrue(marker.resolve("blocker").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun localModelFileInfoDistinguishesReusedAcceptedStarterFromNewCandidate() {
        val fresh = com.aetherai.app.data.LocalModelFileInfo("fresh.litertlm", "/models/fresh.litertlm", 2048L)
        val reused = com.aetherai.app.data.LocalModelFileInfo(
            "starter.litertlm", "/models/starter.litertlm", 2048L, reusedAcceptedModel = true
        )

        assertFalse(fresh.reusedAcceptedModel)
        assertTrue(reused.reusedAcceptedModel)
    }

    @Test
    fun partialModelDownloadCleanupRemovesIncompleteFile() {
        val directory = createTempDirectory("nous-model-partial-").toFile()
        try {
            val partial = File(directory, "starter.litertlm.download").apply { writeText("partial") }

            assertTrue(com.aetherai.app.data.cleanupPartialModelDownload(partial))
            assertTrue(!partial.exists())
            assertTrue(com.aetherai.app.data.cleanupPartialModelDownload(partial))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun failedActivationIsExcludedFromInventoryAndRoutingUntilLaterActivationIsAccepted() {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val modelDirectory = File(context.filesDir, "models").apply { mkdirs() }
        val candidate = File(modelDirectory, "retry-candidate.litertlm").apply {
            writeBytes(ByteArray(2048) { 7 })
        }
        try {
            assertTrue(LocalDeviceProvider.isModelActivationAccepted(candidate))
            assertTrue(LocalDeviceProvider.listImportedModels(context).any { it.absolutePath == candidate.absolutePath })

            assertTrue(LocalDeviceProvider.markModelActivationRejected(candidate))
            assertFalse(LocalDeviceProvider.isModelActivationAccepted(candidate))
            assertFalse(LocalDeviceProvider.listImportedModels(context).any { it.absolutePath == candidate.absolutePath })
            assertNull(LocalDeviceProvider.resolveModelFilePath(context, candidate.absolutePath, "auto-local"))

            // A retry that completes runtime smoke inference clears the rejection marker.
            assertTrue(LocalDeviceProvider.markModelActivationAccepted(candidate))
            assertTrue(LocalDeviceProvider.isModelActivationAccepted(candidate))
            assertTrue(LocalDeviceProvider.listImportedModels(context).any { it.absolutePath == candidate.absolutePath })
            assertEquals(candidate.absolutePath, LocalDeviceProvider.resolveModelFilePath(context, candidate.absolutePath, "auto-local"))
        } finally {
            File(candidate.absolutePath + ".activation-rejected").delete()
            candidate.delete()
        }
    }

    @Test
    fun modelFileOperationGateSerializesConcurrentFileOperations() = runBlocking {
        val gate = LocalModelFileOperationGate()
        val firstStarted = CompletableDeferred<Unit>()
        val finishFirst = CompletableDeferred<Unit>()
        val secondStarted = CompletableDeferred<Unit>()

        val first = async {
            gate.withExclusiveOperation {
                firstStarted.complete(Unit)
                finishFirst.await()
                "first"
            }
        }
        firstStarted.await()

        val second = async {
            gate.withExclusiveOperation {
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
    fun pendingActivationResolverUsesOnlyTheExactMarkedCandidate() {
        val context = org.robolectric.RuntimeEnvironment.getApplication()
        val models = LocalDeviceProvider.modelsDirectory(context)
        val candidate = File(models, "pending-candidate.litertlm").apply { writeBytes(ByteArray(2048) { 7 }) }
        val marker = File(candidate.absolutePath + ".activation-rejected").apply { writeText("activation rejected") }
        val accepted = File(models, "already-accepted.litertlm").apply { writeBytes(ByteArray(2048) { 3 }) }
        try {
            assertEquals(
                candidate.absolutePath,
                LocalDeviceProvider.resolvePendingModelPathForActivation(context, candidate.absolutePath)
            )
            assertNull(LocalDeviceProvider.resolvePendingModelPathForActivation(context, accepted.absolutePath))
            assertNull(LocalDeviceProvider.resolvePendingModelPathForActivation(context, File(context.cacheDir, "outside.litertlm").absolutePath))
        } finally {
            marker.delete()
            candidate.delete()
            accepted.delete()
        }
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
