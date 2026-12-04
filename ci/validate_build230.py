#!/usr/bin/env python3
"""Validate Build230 portable encrypted workspace backup and destination-key re-encryption."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
files = {
    "portable": root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspacePortableBackup.kt",
    "portable_tests": root / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspacePortableBackupTest.kt",
    "vault": root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt",
    "store": root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in files.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build230 {label}: {path}")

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
        raise SystemExit(f"Missing Build230 regression test: {marker}")

vault = files["vault"].read_text()
for marker in ('"portableResearchWorkspace"', "ResearchWorkspacePortableBackup.encode",
               "ResearchWorkspacePortableBackup.decode", "ResearchWorkspaceStore.create(context).save",
               'fileName == "nous_research_workspace" && portableResearchSnapshot != null',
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
if "versionCode = 230" not in version or 'versionName = "1.10.184"' not in version:
    raise SystemExit("Build230 version mismatch.")
print("Build230 portable workspace schema, bounds, tests, destination-key re-encryption and version validated.")
