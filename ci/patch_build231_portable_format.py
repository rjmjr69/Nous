#!/usr/bin/env python3
"""Add a versioned portable envelope to Research Workspace backup snapshots."""
from pathlib import Path
import sys
root = Path(sys.argv[1]).resolve()
store_path = root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt"
tests_path = root / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspaceStoreTest.kt"
if not store_path.is_file() or not tests_path.is_file():
    raise SystemExit("Build231 portable workspace source/tests are missing.")
s, t = store_path.read_text(), tests_path.read_text()
if 'PORTABLE_BACKUP_FORMAT = "nous_research_workspace_portable_v1"' in s and 'portableRoot.optString("format")' in s:
    print("Versioned portable workspace envelope is already applied.")
    raise SystemExit(0)
old_export = '''        val normalized = ResearchWorkspacePolicy.normalize(result.snapshot)
        val json = encode(normalized).toString()'''
new_export = '''        val normalized = ResearchWorkspacePolicy.normalize(result.snapshot)
        val json = JSONObject().apply {
            put("format", PORTABLE_BACKUP_FORMAT)
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("snapshot", encode(normalized))
        }.toString()'''
old_restore = '''        val parsedRoot = runCatching { JSONObject(rawJson) }.getOrNull() ?: return false
        val schema = parsedRoot.optInt("schemaVersion", -1)
        val projects = parsedRoot.optJSONArray("projects") ?: return false
        val tasks = parsedRoot.optJSONArray("tasks") ?: return false
        val evidence = parsedRoot.optJSONArray("evidence") ?: return false
        if (schema !in 1..2 || projects.length() > ResearchWorkspacePolicy.MAX_PROJECTS ||
            tasks.length() > ResearchWorkspacePolicy.MAX_TASKS || evidence.length() > ResearchWorkspacePolicy.MAX_EVIDENCE) return false
        val parsed = runCatching { decode(parsedRoot) }.getOrNull() ?: return false'''
new_restore = '''        val portableRoot = runCatching { JSONObject(rawJson) }.getOrNull() ?: return false
        if (portableRoot.optString("format") != PORTABLE_BACKUP_FORMAT || portableRoot.optInt("schemaVersion", -1) != 1) return false
        val parsedRoot = portableRoot.optJSONObject("snapshot") ?: return false
        val schema = parsedRoot.optInt("schemaVersion", -1)
        val projects = parsedRoot.optJSONArray("projects") ?: return false
        val tasks = parsedRoot.optJSONArray("tasks") ?: return false
        val evidence = parsedRoot.optJSONArray("evidence") ?: return false
        if (schema !in 1..2 || projects.length() > ResearchWorkspacePolicy.MAX_PROJECTS ||
            tasks.length() > ResearchWorkspacePolicy.MAX_TASKS || evidence.length() > ResearchWorkspacePolicy.MAX_EVIDENCE) return false
        val parsed = runCatching { decode(parsedRoot) }.getOrNull() ?: return false'''
if s.count(old_export) != 1 or s.count(old_restore) != 1:
    raise SystemExit("Expected exactly one Build231 portable export/restore block; refusing ambiguous patch.")
s = s.replace(old_export, new_export, 1).replace(old_restore, new_restore, 1)
const_anchor = '        private const val KEY_ENCRYPTED = "research_workspace_snapshot_encrypted_v2"'
if s.count(const_anchor) != 1:
    raise SystemExit("Research Workspace key constants anchor missing or ambiguous.")
s = s.replace(const_anchor, const_anchor + '\n        private const val PORTABLE_BACKUP_FORMAT = "nous_research_workspace_portable_v1"', 1)
old_corrupt = '''        val portable = """{"schemaVersion":2,"projects":[{"id":"p1","title":"Imported","createdAt":1}],"tasks":[],"evidence":[]}"""'''
new_corrupt = '''        val portable = """{"format":"nous_research_workspace_portable_v1","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[{"id":"p1","title":"Imported","createdAt":1}],"tasks":[],"evidence":[]}}"""'''
old_incomplete = '''        assertTrue(!store.restoreFromBackup("""{"schemaVersion":2,"projects":[],"tasks":[]}"""))'''
new_incomplete = '''        assertTrue(!store.restoreFromBackup("""{"format":"nous_research_workspace_portable_v1","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[],"tasks":[]}}"""))
        assertTrue(!store.restoreFromBackup("""{"format":"unknown","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[],"tasks":[],"evidence":[]}}"""))'''
old_oversized = '''        val oversized = """{"schemaVersion":2,"projects":[$tooManyProjects],"tasks":[],"evidence":[]}"""'''
new_oversized = '''        val oversized = """{"format":"nous_research_workspace_portable_v1","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[$tooManyProjects],"tasks":[],"evidence":[]}}"""'''
for old in (old_corrupt, old_incomplete, old_oversized):
    if t.count(old) != 1:
        raise SystemExit("Expected Build231 portable backup test fixture missing or ambiguous.")
t = t.replace(old_corrupt, new_corrupt, 1).replace(old_incomplete, new_incomplete, 1).replace(old_oversized, new_oversized, 1)
store_path.write_text(s)
tests_path.write_text(t)
if 'PORTABLE_BACKUP_FORMAT = "nous_research_workspace_portable_v1"' not in store_path.read_text() or '"format":"unknown"' not in tests_path.read_text():
    raise SystemExit("Versioned portable backup patch did not verify.")
print("Versioned portable workspace envelope and format-rejection tests applied.")
