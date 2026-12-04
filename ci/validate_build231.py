#!/usr/bin/env python3
"""Validate Build231 portable encrypted Research Workspace backup and recovery boundaries."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
paths = {
    "gradle": root / "app/build.gradle.kts",
    "store": root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt",
    "vault": root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt",
    "activity": root / "app/src/main/java/com/aetherai/app/MainActivity.kt",
    "tests": root / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspaceStoreTest.kt",
}
for label, path in paths.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build231 {label}: {path}")

version = paths["gradle"].read_text()
if "versionCode = 231" not in version or 'versionName = "1.10.185"' not in version:
    raise SystemExit("Build231 version mismatch")
if "https://maven-central.storage-download.googleapis.com/maven2/" not in version or "google-maven-central" not in version:
    raise SystemExit("Robolectric test runtime must use the GCS Maven Central mirror to avoid Maven Central rate limits.")

store = paths["store"].read_text()
for marker in (
    "fun exportForBackup()",
    "fun restoreFromBackup(rawJson: String)",
    "ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED",
    "ResearchWorkspaceLoadStatus.MIGRATION_FAILED",
    "ResearchWorkspacePolicy.normalize",
    "val verified = loadResult()",
    "schema !in 1..2",
):
    if marker not in store:
        raise SystemExit(f"Missing Research Workspace portable backup invariant: {marker}")

vault = paths["vault"].read_text()
for marker in (
    'put("researchWorkspaceSnapshot", com.aetherai.app.agent.ResearchWorkspaceStore.create(context).exportForBackup())',
    'workspace.optString("researchWorkspaceSnapshot", "")',
    ".restoreFromBackup(researchSnapshot)",
    'if (fileName == "nous_research_workspace") return@forEach',
    '"research_workspace_projects_tasks_and_evidence"',
    "Research Workspace data are re-encrypted on restore",
):
    if marker not in vault:
        raise SystemExit(f"Missing portable backup/restore boundary: {marker}")
list_start = vault.find('listOf("aether_settings", "nous_skill_packs_v1"')
list_end = vault.find(").forEach { fileName ->", list_start)
if list_start < 0 or list_end < 0 or '"nous_research_workspace"' in vault[list_start:list_end]:
    raise SystemExit("Device-bound Research Workspace preference file must not be copied into portable backups.")

activity = paths["activity"].read_text()
for marker in (
    'researchCheck.has("projects")',
    'researchCheck.has("tasks")',
    'researchCheck.has("evidence")',
    "Research Workspace and safety settings",
    "val researchWorkspaceCount = if (restoreAssistantDataSelected)",
    "Research Workspace records: $researchWorkspaceCount",
):
    if marker not in activity:
        raise SystemExit(f"Missing owner-visible Research Workspace backup behavior: {marker}")

tests = paths["tests"].read_text()
for marker in (
    "backupExportContainsPortableJsonButNeverDeviceCiphertext",
    "portableBackupRestoresAndReencryptsWithDestinationCipher",
    "restoreDoesNotOverwriteCorruptDeviceWorkspace",
    "restoreRejectsIncompleteOrOversizedPortableSnapshot",
    "exportFailsClosedWhenLocalEncryptedWorkspaceIsUnreadable",
    'TestResearchWorkspaceCipher(prefix = "destination.v1:")',
):
    if marker not in tests:
        raise SystemExit(f"Missing Build231 regression test: {marker}")
print("Build231 version, portable workspace JSON, device-key re-encryption, corrupt-data preservation, manifest and regression tests validated.")
