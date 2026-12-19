#!/usr/bin/env python3
"""Regression contracts for Build378 restore, updater, AppFunctions and release fixes."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]


def source(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")


class Build378AcceptanceContractTest(unittest.TestCase):
    def test_authenticated_restore_authority_is_separate_from_unreadable_replacement(self):
        vault = source("AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt")
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        self.assertIn("allowAuthenticatedRestoreTransaction: Boolean", vault)
        self.assertIn("allowUnreadableExisting = replaceUnreadableExisting", vault)
        self.assertIn("allowAuthenticatedRestoreTransaction = true", vault)
        self.assertIn("if (allowVerifiedCredentialRecovery)", activity)
        self.assertIn("replaceUnreadableExisting = providerKeysReadFailure != null", activity)
        self.assertIn("replaceUnreadableExisting = linkedAccountsReadFailure != null", activity)

    def test_appfunctions_readers_are_nonblocking_and_saved_consent_is_separate(self):
        service = source("AetherAI/app/src/main/java/com/aetherai/app/agent/NousAppFunctionService.kt")
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        gate = service.split("internal class AppFunctionAvailabilityGeneration", 1)[1].split(
            "/** A cold AppFunctions process", 1
        )[0]
        self.assertIn("AtomicLong", gate)
        self.assertIn("AtomicBoolean", gate)
        self.assertIn("writerLock", gate)
        self.assertNotIn("@Synchronized", gate)
        self.assertIn("fun isRequestedEnabled(context: Context)", service)
        self.assertIn("NousAppFunctionRuntimeBridge.isRequestedEnabled(context)", activity)

    def test_github_updater_selects_installed_edition_and_requires_asset_digest(self):
        updater = source("AetherAI/app/src/main/java/com/aetherai/app/AppUpdateManager.kt")
        tests = source("AetherAI/app/src/test/java/com/aetherai/app/AppUpdateManagerTest.kt")
        self.assertIn("installedPackageName?.endsWith(\".lite\"", updater)
        self.assertIn("assetName.contains(expectedEdition", updater)
        self.assertIn("val hasUsableDigest", updater)
        self.assertIn("context.packageName)", updater)
        self.assertIn("githubReleaseSelectsApkForInstalledEditionAndUsesItsDigest", tests)
        self.assertIn("githubReleaseWithoutSelectedAssetDigestIsNotOfferedForInstall", tests)

    def test_html_active_content_recognizes_self_closing_tag_boundary(self):
        helper = source("AetherAI/app/src/main/java/com/aetherai/app/data/WebSearchHelper.kt")
        tests = source("AetherAI/app/src/test/java/com/aetherai/app/agent/ResearchSourceIntelligenceTest.kt")
        self.assertIn("boundary == '/'", helper)
        self.assertIn("htmlConversionStripsSelfClosingActiveContentOpeningTag", tests)

    def test_release_workflow_is_repository_explicit_and_keeps_complete_evidence_bundle(self):
        workflow = source(".github/workflows/release.yml")
        self.assertIn('--repo "$GITHUB_REPOSITORY"', workflow)
        self.assertIn("zip -qr ../release-assets/supply-chain-evidence.zip supply-chain", workflow)
        self.assertIn("release-assets/supply-chain-evidence.zip", workflow)

    def test_litert_lm_uses_artifact_context_metadata_and_optional_gpu_libraries(self):
        engine = source("AetherAI/app/src/full/java/com/aetherai/app/data/LocalEngineHolder.kt")
        manifest = source("AetherAI/app/src/main/AndroidManifest.xml")
        self.assertNotIn("maxNumTokens = 2048", engine)
        self.assertIn('<uses-native-library android:name="libvndksupport.so" android:required="false" />', manifest)
        self.assertIn('<uses-native-library android:name="libOpenCL.so" android:required="false" />', manifest)

    def test_litert_lm_unload_guards_first_collection_and_cancels_before_engine_close(self):
        engine = source("AetherAI/app/src/full/java/com/aetherai/app/data/LocalEngineHolder.kt")
        self.assertIn("cached !== this@ActiveSession || closing", engine)
        self.assertIn("fun requestClose()", engine)
        self.assertIn("private val streamMutex = Mutex()", engine)
        self.assertIn("streamMutex.withLock {", engine)
        self.assertIn("activeConversation?.let", engine)
        self.assertIn("conversation.cancelProcess()", engine)
        self.assertIn("existing.closeCompleted.await()", engine)
        self.assertIn("private var closingSession: ActiveSession?", engine)
        self.assertIn("closing.closeCompleted.await()", engine)
        self.assertIn("conversation.close()", engine)
        self.assertIn("closeEngineIfIdle()", engine)
        self.assertNotIn("conversation.use", engine)
        self.assertIn("closeEngineIfIdle()", engine)

    def test_litert_lm_initialization_rethrows_cancellation_and_closes_only_successful_engine(self):
        engine = source("AetherAI/app/src/full/java/com/aetherai/app/data/LocalEngineHolder.kt")
        self.assertIn("catch (error: CancellationException)", engine)
        self.assertIn("currentCoroutineContext().ensureActive()", engine)
        self.assertIn("if (initialized) runCatching { engine?.close() }", engine)
        self.assertIn("var newlyPublished: ActiveSession? = null", engine)
        self.assertIn("newlyPublished = session", engine)
        self.assertIn("withContext(NonCancellable + ownerDispatcher)", engine)
        self.assertIn("existing.handoffObserved = true", engine)
        self.assertIn("var handoffObserved: Boolean = false", engine)
        self.assertIn("if (cached === orphan && !orphan.handoffObserved)", engine)
        self.assertIn("closingSession = orphan", engine)
        self.assertIn("Engine whose initialize() threw must not", engine)
        self.assertIn("Backend.CPU(threadCount = cpuCores)", engine)
        self.assertIn("streamMutex.withLock {", engine)
        self.assertIn("cancelActiveConversation(conversation)", engine)
        self.assertIn("markCleanupFailure(error)", engine)
        self.assertIn("closeCompleted.completeExceptionally", engine)
        self.assertIn("private var engineCloseAttempted: Boolean = false", engine)

    def test_candidate_build_identity_is_build381(self):
        gradle = source("AetherAI/app/build.gradle.kts")
        self.assertIn("versionCode = 381", gradle)
        self.assertIn('versionName = "1.10.327"', gradle)


if __name__ == "__main__":
    unittest.main(verbosity=2)
