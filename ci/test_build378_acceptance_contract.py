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

    def test_candidate_build_identity_remains_build378(self):
        gradle = source("AetherAI/app/build.gradle.kts")
        self.assertIn("versionCode = 378", gradle)
        self.assertIn('versionName = "1.10.324"', gradle)


    def test_scheduler_restore_lock_precedes_policy_lock(self):
        coordinator = source("AetherAI/app/src/main/java/com/aetherai/app/data/NousBackgroundLifecycleCoordinator.kt")
        helper = coordinator.split("internal fun <T> withPolicyStateLock", 1)[1].split("\n\n", 1)[0]
        self.assertLess(
            helper.index("SecureKeyVault.withSystemRestoreLock"),
            helper.index("withPolicySyncLock")
        )
        self.assertIn("val queued = withPolicyStateLock", coordinator)
        self.assertIn("val result = withPolicyStateLock", coordinator)
        self.assertIn("val enqueued = try {\n            withPolicyStateLock", coordinator)
        self.assertIn("return withPolicyStateLock", coordinator)


    def test_restore_transaction_excludes_heartbeat_delivery_until_commit_or_rollback(self):
        activity = source("AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt")
        coordinator = source("AetherAI/app/src/main/java/com/aetherai/app/data/NousHeartbeatWorker.kt")
        lock_marker = "SecureKeyVault.withSystemRestoreLock {"
        lock_start = activity.index(lock_marker)
        lock_body_start = lock_start + len(lock_marker)
        lock_end = activity.index("\\n                                }\\n                            },", lock_body_start)
        restore = activity[lock_body_start:lock_end]
        self.assertIn("captureSystemRestoreRollbackSnapshot", restore)
        self.assertIn("markSystemRestoreCommitted", restore)
        self.assertIn("rollbackSystemRestore", restore)
        self.assertIn("SecureKeyVault.withSystemRestoreLock", coordinator.split(
            "internal object HeartbeatOccurrenceCommitCoordinator", 1
        )[1])


if __name__ == "__main__":
    unittest.main(verbosity=2)
