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

    def test_ci_measures_r8_minified_release_apks_with_ephemeral_signing(self):
        workflow = source(".github/workflows/build.yml")
        self.assertIn("Create ephemeral CI-only release signing key", workflow)
        self.assertIn("keytool -genkeypair -noprompt", workflow)
        self.assertIn("assembleFullRelease", workflow)
        self.assertIn("assembleLiteRelease", workflow)
        self.assertIn("lite-release-apk-size.json", workflow)
        self.assertIn("full-release-apk-size.json", workflow)
        self.assertIn("never uploaded as owner-installable APKs", workflow)

    def test_candidate_build_identity_advances_to_build380(self):
        gradle = source("AetherAI/app/build.gradle.kts")
        self.assertIn("versionCode = 380", gradle)
        self.assertIn('versionName = "1.10.326"', gradle)


    def test_route_details_are_collapsed_animated_and_actionable(self):
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        bubble = activity.split("private fun MessageBubble(", 1)[1]
        self.assertIn("rememberSaveable(message.id) { mutableStateOf(false) }", bubble)
        self.assertIn("AnimatedVisibility(", bubble)
        self.assertIn("fadeIn(animationSpec = tween(180))", bubble)
        self.assertIn("TextButton(", bubble)
        self.assertIn("heightIn(min = 48.dp)", bubble)
        self.assertIn("stateDescription = if (showRouteDetails)", bubble)
        self.assertIn("onClick = onCopyDiagnostics", bubble)
        route_metadata = bubble.split("if (!message.fromUser && (", 1)[1].split(
            "Spacer(Modifier.height(6.dp))", 1
        )[0]
        self.assertIn("fontSize = 11.sp", route_metadata)
        self.assertIn("lineHeight = 15.sp", route_metadata)


    def test_route_provenance_and_usage_are_provider_agnostic(self):
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        bubble = activity.split("private fun MessageBubble(", 1)[1]
        metadata = bubble.split("if (!message.fromUser && (", 1)[1].split(
            "Spacer(Modifier.height(6.dp))", 1
        )[0]
        self.assertIn("message.plannedRouteOrder.isNotBlank()", metadata)
        self.assertIn("message.actualProviderName.isNotBlank()", metadata)
        self.assertIn("message.totalTokens != null", metadata)
        self.assertIn("val hasProviderExecutionMetadata", metadata)
        self.assertIn("message.modelId.isNotBlank()", metadata)
        self.assertIn("message.providerName.isNotBlank()", metadata)
        self.assertGreaterEqual(metadata.count("message.modelId.isNotBlank()"), 2)
        self.assertGreaterEqual(metadata.count("message.providerName.isNotBlank()"), 2)
        self.assertIn("Served by:", metadata)
        self.assertIn('"Usage: ', metadata)
        self.assertNotIn("providerName.contains(\"OpenRouter\"", metadata)


if __name__ == "__main__":
    unittest.main(verbosity=2)
