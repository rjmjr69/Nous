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

    def test_github_updater_selects_installed_edition_and_test_variant_and_requires_package_identity(self):
        updater = source("AetherAI/app/src/main/java/com/aetherai/app/AppUpdateManager.kt")
        tests = source("AetherAI/app/src/test/java/com/aetherai/app/AppUpdateManagerTest.kt")
        workflow = source(".github/workflows/release.yml")
        self.assertIn("isLitePackageName(installedPackageName)", updater)
        self.assertIn("isTestPackageName(installedPackageName)", updater)
        self.assertIn("isTestAssetName(assetName) != expectedTestVariant", updater)
        self.assertIn("packageName?.split('.')?.any", updater)
        self.assertIn("assetName.contains(expectedEdition", updater)
        self.assertIn("val hasUsableDigest", updater)
        self.assertIn("requireMatchingPackageName(context.packageName, archiveInfo.packageName)", updater)
        self.assertIn("archiveInfo.packageName", updater)
        self.assertIn("githubReleaseSelectsOnlyTheInstalledTestEditionAndUsesItsDigest", tests)
        self.assertIn("productionPackageCannotSelectSideBySideTestPreviewAsset", tests)
        self.assertIn("downloadedApkMustMatchInstalledPackageIdentity", tests)
        self.assertIn("githubReleaseWithoutSelectedAssetDigestIsNotOfferedForInstall", tests)
        self.assertIn('full_apk="NOUS-Full-Test-v${version_name}-build${version_code}.apk"', workflow)
        self.assertIn('lite_apk="NOUS-Lite-Test-v${version_name}-build${version_code}.apk"', workflow)
        self.assertIn("name=\'com.aetherai.app.test\'", workflow)
        self.assertIn("name=\'com.aetherai.app.lite.test\'", workflow)
        self.assertIn("versionName=\'$version_name-test\'", workflow)
        self.assertIn("versionName=\'$version_name-lite-test\'", workflow)

    def test_late_model_rollback_requires_a_live_activation_marker(self):
        provider = source("AetherAI/app/src/main/java/com/aetherai/app/data/LocalDeviceProvider.kt")
        tests = source("AetherAI/app/src/test/java/com/aetherai/app/LocalDeviceProviderTest.kt")
        self.assertIn("if (!marker.isFile) return@runCatching false", provider)
        self.assertIn("lateRollbackAfterStartupRecoveryDoesNotRejectRestoredPreviousModel", tests)
        self.assertIn("lateRollbackDoesNotRejectAcceptedCandidateWhenBackupCleanupWasInterrupted", tests)

    def test_deleted_conversation_ids_cannot_be_revived_by_stale_saves(self):
        store = source("AetherAI/app/src/main/java/com/aetherai/app/ConversationStore.kt")
        tests = source("AetherAI/app/src/test/java/com/aetherai/app/ConversationStoreTest.kt")
        self.assertIn("deletedIds.add(canonicalId)", store)
        self.assertIn("canonicalId in deletedIds", store)
        self.assertIn("deletedConversationCannotBeResurrectedByAStaleSave", tests)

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

    def test_full_local_engine_respects_model_declared_kv_cache_limit(self):
        holder = source("AetherAI/app/src/full/java/com/aetherai/app/data/LocalEngineHolder.kt")
        self.assertIn("EngineConfig(", holder)
        self.assertIn("modelPath = config.modelPath,", holder)
        self.assertIn("backend = when (config.backend)", holder)
        self.assertIn("Respect each model artifact's declared KV-cache metadata", holder)
        self.assertNotIn("maxNumTokens = 2048", holder)
    def test_code_export_temp_file_cleanup_is_cancellation_safe(self):
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        export_flow = activity[activity.index("var pendingCodeExportPath"):activity.index("var busy by remember")]
        self.assertIn("catch (cancelled: kotlinx.coroutines.CancellationException)", export_flow)
        self.assertIn("finally", export_flow)
        self.assertIn("kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO", export_flow)
        self.assertIn("sourceFile.delete()", export_flow)

    def test_debug_app_name_uses_source_resource_not_res_value(self):
        gradle = source("AetherAI/app/build.gradle.kts")
        self.assertNotIn('resValue("string", "app_name", "NOUS Test")', gradle)
        debug_name = ROOT / "AetherAI/app/src/debug/res/values/strings.xml"
        self.assertTrue(debug_name.exists(), "debug app name must be declared in a source resource")
        if debug_name.exists():
            self.assertIn('<string name="app_name">NOUS Test</string>', debug_name.read_text(encoding="utf-8"))
    def test_local_model_use_and_file_mutations_share_one_lifecycle_gate(self):
        provider = source("AetherAI/app/src/main/java/com/aetherai/app/data/LocalDeviceProvider.kt")
        coordinator = source("AetherAI/app/src/main/java/com/aetherai/app/data/LocalModelPathCoordinator.kt")
        main_activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        self.assertIn("LocalModelPathCoordinator.withModelUse", provider)
        self.assertIn("LocalModelPathCoordinator.withModelMutation", provider)
        self.assertIn("LocalEngineHolder.unloadAndWait", provider)
        self.assertIn("promoteVerifiedModelFile", provider)
        self.assertIn("stagedFile", provider)
        self.assertIn("isManagedModelPath", provider)
        self.assertIn("suspend fun deleteImportedModel", provider)
        self.assertIn("modelFileOperationGate.withExclusiveOperation", provider)
        self.assertIn("recoverAllModelPromotionBackups", provider)
        self.assertIn("recoverModelFiles", provider)
        self.assertIn("LocalDeviceProvider.recoverModelFiles(context)", main_activity)
        self.assertIn("LocalDeviceProvider.deleteImportedModel(context, fileInfo.absolutePath)", main_activity)
        self.assertIn("private val lease = Mutex()", coordinator)
        self.assertIn("instanceFollowRedirects = false", provider)
        self.assertIn("for (redirectCount in 0..5)", provider)
        self.assertIn("resolveStarterModelRedirect", provider)
        self.assertIn("requestUrl = resolveStarterModelRedirect(requestUrl, location)", provider)
        self.assertNotIn("instanceFollowRedirects = true", provider)
        self.assertGreaterEqual(main_activity.count("ConversationSwitchCoordinator.cancelReplyAndSave"), 2)
        self.assertGreaterEqual(main_activity.count("busy = isSwitchingConversation"), 3)
        self.assertIn("conversationSwitchMutex.withLock", main_activity)
        self.assertIn("if (isSwitchingConversation) return", main_activity)
    def test_build391_recovery_base_is_preserved_across_followup_builds(self):
        gradle = source("AetherAI/app/build.gradle.kts")
        base_changelog = source("AetherAI/BUILD391_CHANGELOG.md")
        version_code_line = next(line for line in gradle.splitlines() if "versionCode =" in line)
        version_name_line = next(line for line in gradle.splitlines() if "versionName =" in line)
        version_code = int(version_code_line.split("=", 1)[1].strip())
        version_name = version_name_line.split('"')[1]
        current_changelog = source(f"AetherAI/BUILD{version_code}_CHANGELOG.md")
        self.assertGreaterEqual(version_code, 391)
        self.assertIn(f"**Version code:** {version_code}", current_changelog)
        self.assertIn(f"**Version:** {version_name}", current_changelog)
        self.assertIn("Build381 recovery candidate", base_changelog)
        self.assertIn("347,251,840", base_changelog)
        self.assertIn("2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139", base_changelog)


    def test_candidate_build_identity_advances_to_build396(self):
        gradle = source("AetherAI/app/build.gradle.kts")
        self.assertIn("versionCode = 396", gradle)
        self.assertIn('versionName = "1.10.342"', gradle)
        changelog = source("AetherAI/BUILD396_CHANGELOG.md")
        self.assertIn("**Date:** 2026-12-23", changelog)
        self.assertIn("**Version code:** 396", changelog)
        self.assertIn("**Version:** 1.10.342", changelog)

    def test_route_details_are_collapsed_animated_and_actionable(self):
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        bubble = activity.split("private fun MessageBubble(", 1)[1]
        self.assertIn("rememberSaveable(message.id) { mutableStateOf(false) }", bubble)
        self.assertIn("AnimatedVisibility(", bubble)
        self.assertIn("fadeIn(animationSpec = tween(180))", bubble)
        self.assertIn("TextButton(", bubble)
        self.assertIn("heightIn(min = 48.dp)", bubble)
        self.assertIn("stateDescription = if (routeDetailsExpanded)", bubble)
        self.assertIn("onClick = onCopyDiagnostics", bubble)

    def test_route_provenance_and_usage_are_provider_agnostic(self):
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        bubble = activity.split("private fun MessageBubble(", 1)[1]
        metadata = bubble.split("if (!message.fromUser && (", 1)[1].split(
            "Spacer(Modifier.height(6.dp))", 1
        )[0]
        self.assertIn("val hasProviderExecutionMetadata", metadata)
        self.assertIn("message.actualProviderName.isNotBlank()", metadata)
        self.assertIn("message.actualModelId.isNotBlank()", metadata)
        self.assertIn("message.providerName.isNotBlank()", metadata)
        self.assertIn("message.modelId.isNotBlank()", metadata)
        self.assertIn("message.totalTokens?.let", metadata)
        self.assertIn("Served by:", metadata)
        self.assertNotIn('providerName.contains("OpenRouter"', metadata)

if __name__ == "__main__":
    unittest.main(verbosity=2)
