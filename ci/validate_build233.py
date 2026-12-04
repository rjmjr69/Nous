#!/usr/bin/env python3
"""Validate Build233 portable encrypted workspace backup and destination-key re-encryption."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
files = {
    "portable": root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspacePortableBackup.kt",
    "portable_tests": root / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspacePortableBackupTest.kt",
    "store_tests": root / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspaceStoreTest.kt",
    "backup_tests": root / "app/src/test/java/com/aetherai/app/SystemBackupCredentialRoundTripTest.kt",
    "vault": root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt",
    "store": root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in files.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build233 {label}: {path}")

portable = files["portable"].read_text()
for marker in ("nous_research_workspace_portable_v1", "MAX_PLAINTEXT_BYTES",
               "fun encode(snapshot: ResearchWorkspaceSnapshot)", "fun decode(raw: String)",
               "ResearchWorkspacePolicy.normalize", "ResearchWorkspacePolicy.MAX_PROJECTS",
               "ResearchWorkspacePolicy.MAX_TASKS", "ResearchWorkspacePolicy.MAX_EVIDENCE"):
    if marker not in portable:
        raise SystemExit(f"Missing portable workspace invariant: {marker}")

tests = files["portable_tests"].read_text()
for marker in ("portablePackageRoundTripsAllWorkspaceRecordTypes",
               "portablePackageRejectsUnknownFormatAndSchema",
               "portablePackageRejectsOversizedAndMalformedInput",
               "decodeNormalizesOrphanedTasksAndInvalidEvidenceUrls"):
    if marker not in tests:
        raise SystemExit(f"Missing Build233 regression test: {marker}")

vault = files["vault"].read_text()
for marker in ('"portableResearchWorkspace"',
               "ResearchWorkspaceStore.create(context).exportForBackup()",
               "ResearchWorkspaceStore.create(context).restoreFromBackup(portableResearchWorkspace, replaceExistingResearchWorkspace)",
               'fileName == "nous_research_workspace" && (!restoreResearchWorkspace || portableResearchWorkspacePresent)',
               "research_workspace_portable"):
    if marker not in vault:
        raise SystemExit(f"Missing portable backup/restore integration: {marker}")
if '"nous_research_workspace").forEach' in vault:
    raise SystemExit("Device-bound research workspace ciphertext must not be copied into new portable backups.")

store = files["store"].read_text()
for marker in ("SecureResearchWorkspaceCipher", "research_workspace_v2", "commit()"):
    if marker not in store:
        raise SystemExit(f"Missing Build228 encrypted-store requirement: {marker}")

version = files["gradle"].read_text()
if "versionCode = 233" not in version or 'versionName = "1.10.187"' not in version:
    raise SystemExit("Build233 version mismatch.")

store = files["store"].read_text()
for marker in (
    "fun exportForBackup()",
    "fun restoreFromBackup(rawJson: String, replaceExisting: Boolean = false): Boolean",
    "ResearchWorkspaceLoadStatus.MIGRATION_FAILED",
    "ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED",
    "val verified = loadResult()",
    "ResearchWorkspacePolicy.normalize(verified.snapshot) == normalized",
    "ResearchWorkspacePortableBackup.encode",
):
    if marker not in store:
        raise SystemExit(f"Missing fail-closed workspace store invariant: {marker}")
if "ResearchWorkspaceLoadStatus.MIGRATION_FAILED)) {" not in store:
    raise SystemExit("Ordinary save must not overwrite legacy data after failed migration.")

vault = files["vault"].read_text()
for marker in (
    'ResearchWorkspaceStore.create(context).exportForBackup()',
    'ResearchWorkspaceStore.create(context).restoreFromBackup(portableResearchWorkspace, replaceExistingResearchWorkspace)',
    'portableResearchWorkspacePresent',
    "Research Workspace restore failed verification",
    'fileName == "nous_research_workspace" && (!restoreResearchWorkspace || portableResearchWorkspacePresent)',
):
    if marker not in vault:
        raise SystemExit(f"Missing guarded portable backup/restore integration: {marker}")
if "ResearchWorkspacePortableBackup.encode(\n                com.aetherai.app.agent.ResearchWorkspaceStore.create(context).load()" in vault:
    raise SystemExit("Backup export must not silently serialize an empty snapshot from unreadable local storage.")

store_tests = files["store_tests"].read_text()
if "import org.junit.Assert.assertFalse" not in store_tests or "sampleSnapshot(" in store_tests:
    raise SystemExit("Build233 ResearchWorkspaceStoreTest import or replacement fixture is invalid.")
for marker in (
    "portableBackupRestoresAndReencryptsWithDestinationCipher",
    "exportFailsClosedWhenLocalEncryptedWorkspaceIsUnreadable",
    "restoreDoesNotOverwriteCorruptDestinationWorkspace",
    "restoreRequiresExplicitReplacementForExistingWorkspaceRecords",
    "migrationFailureBlocksExportRestoreAndSaveWithoutDeletingLegacyData",
    "restoreReturnsFailureWhenDestinationEncryptionFails",
    "restoreRejectsMalformedAndOversizedPortableData",
):
    if marker not in store_tests:
        raise SystemExit(f"Missing Build233 backup-safety regression: {marker}")

activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
if not activity.is_file():
    raise SystemExit(f"Missing Build233 activity: {activity}")
activity_text = activity.read_text()
for marker in (
    'workspaceCheck.has("portableResearchWorkspace")',
    "restoreResearchWorkspaceSelected by remember",
    "restoreResearchWorkspaceReplaceConfirmed by remember",
    "Research Workspace (projects, tasks and evidence)",
    "Replace existing Research Workspace if it already contains records",
    "restoreResearchWorkspace = restoreResearchWorkspaceSelected",
    "replaceExistingResearchWorkspace = restoreResearchWorkspaceReplaceConfirmed",
    "val researchWorkspaceCount = if (restoreResearchWorkspaceSelected)",
    "Research Workspace records: $researchWorkspaceCount",
):
    if marker not in activity_text:
        raise SystemExit(f"Missing owner-visible Research Workspace backup behavior: {marker}")


for marker in (
    'BACKUP_V4_FORMAT = "nous_system_backup_v4"',
    "BACKUP_V4_MIN_ITERATIONS = 310000",
    "BACKUP_V4_MAX_ITERATIONS = 600000",
    "backupV4AssociatedData",
    "cipher.updateAAD(",
    "MAX_BACKUP_JSON_CHARS",
    "deriveBackupAesKey",
    "require(cleanPass.length >= 20)",
):
    if marker not in vault:
        raise SystemExit(f"Missing authenticated v4 backup envelope invariant: {marker}")
if "backupV4AssociatedData(" not in vault or "schemaVersion" not in vault:
    raise SystemExit("The v4 authenticated header must bind schema and KDF metadata.")

backup_tests = files["backup_tests"].read_text()
for marker in (
    "newExportsUseV4AndAuthenticateHeaderMetadata",
    "v4RejectsTamperedAuthenticatedHeader",
    "v4RejectsKdfParametersOutsideBoundsBeforeDerivation",
    "newExportsRequireTwentyCharacterPassphrase",
    "legacyV2AndV3BackupsRemainReadable",
    "createLegacyBackupFixture",
):
    if marker not in backup_tests:
        raise SystemExit(f"Missing Build233 authenticated-envelope regression test: {marker}")

print("Build233 portable workspace schema, bounds, tests, destination-key re-encryption and version validated.")
