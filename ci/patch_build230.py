#!/usr/bin/env python3
"""Apply Build230 portable encrypted Research Workspace backup support to verified Build228 source."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
vault = root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt"
agent = root / "app/src/main/java/com/aetherai/app/agent"
tests = root / "app/src/test/java/com/aetherai/app/agent"

for path in (gradle, vault, agent / "ResearchWorkspace.kt"):
    if not path.is_file():
        raise SystemExit(f"Required Build228 source is missing: {path}")

version = gradle.read_text()
if "versionCode = 230" in version and 'versionName = "1.10.184"' in version:
    if (agent / "ResearchWorkspacePortableBackup.kt").is_file():
        print("Build230 portable workspace backup is already applied.")
        raise SystemExit(0)
if "versionCode = 228" not in version or 'versionName = "1.10.182"' not in version:
    raise SystemExit("Expected verified Build228 source (1.10.182 / 228); refusing unknown baseline.")

# A portable package is plaintext only in memory inside the already passphrase-encrypted
# system-backup envelope. It contains research records, never provider credentials or keys.
portable = r'''package com.aetherai.app.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * Versioned portable representation of the Research Workspace.
 * The returned JSON is intended to exist only inside the outer passphrase-encrypted backup.
 * It must never be written as a standalone plaintext file.
 */
object ResearchWorkspacePortableBackup {
    const val FORMAT = "nous_research_workspace_portable_v1"
    const val MAX_PLAINTEXT_BYTES = 1_500_000

    fun encode(snapshot: ResearchWorkspaceSnapshot): String {
        val safe = ResearchWorkspacePolicy.normalize(snapshot)
        val root = JSONObject().apply {
            put("format", FORMAT)
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("snapshot", JSONObject().apply {
                put("schemaVersion", 2)
                put("projects", JSONArray().apply {
                    safe.projects.forEach { p -> put(JSONObject()
                        .put("id", p.id).put("title", p.title).put("description", p.description)
                        .put("status", p.status.name).put("createdAt", p.createdAtMillis)
                        .put("updatedAt", p.updatedAtMillis)) }
                })
                put("tasks", JSONArray().apply {
                    safe.tasks.forEach { t -> put(JSONObject()
                        .put("id", t.id).put("projectId", t.projectId).put("title", t.title)
                        .put("objective", t.objective).put("criteria", JSONArray(t.acceptanceCriteria))
                        .put("status", t.status.name).put("createdAt", t.createdAtMillis)
                        .put("updatedAt", t.updatedAtMillis)) }
                })
                put("evidence", JSONArray().apply {
                    safe.evidence.forEach { e -> put(JSONObject()
                        .put("id", e.id).put("projectId", e.projectId).put("title", e.title)
                        .put("url", e.url).put("kind", e.kind.name).put("notes", e.notes)
                        .put("status", e.status.name).put("capturedAt", e.capturedAtMillis)
                        .put("retrievedAt", e.retrievedAtMillis ?: JSONObject.NULL)
                        .put("retrievedUrl", e.retrievedUrl).put("retrievedTitle", e.retrievedTitle)
                        .put("retrievedExcerpt", e.retrievedExcerpt).put("contentSha256", e.contentSha256)
                        .put("retrievalState", e.retrievalState.name)) }
                })
            })
        }
        val encoded = root.toString()
        require(encoded.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES) {
            "Research workspace is too large for portable backup."
        }
        return encoded
    }

    fun decode(raw: String): ResearchWorkspaceSnapshot {
        require(raw.isNotBlank()) { "Portable research workspace data is missing." }
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES) {
            "Portable research workspace data exceeds the size limit."
        }
        val root = JSONObject(raw)
        require(root.optString("format") == FORMAT && root.optInt("schemaVersion") == 1) {
            "Unsupported portable research workspace format."
        }
        val data = root.optJSONObject("snapshot")
            ?: throw IllegalArgumentException("Portable research workspace snapshot is missing.")
        require(data.optInt("schemaVersion") == 2) { "Unsupported research workspace schema version." }

        fun <T : Enum<T>> enumValue(type: Class<T>, rawValue: String, fallback: T): T =
            runCatching { java.lang.Enum.valueOf(type, rawValue) }.getOrDefault(fallback)

        val projectsJson = data.optJSONArray("projects") ?: JSONArray()
        val tasksJson = data.optJSONArray("tasks") ?: JSONArray()
        val evidenceJson = data.optJSONArray("evidence") ?: JSONArray()
        require(projectsJson.length() <= ResearchWorkspacePolicy.MAX_PROJECTS &&
            tasksJson.length() <= ResearchWorkspacePolicy.MAX_TASKS &&
            evidenceJson.length() <= ResearchWorkspacePolicy.MAX_EVIDENCE) {
            "Portable research workspace contains too many records."
        }
        val projects = (0 until projectsJson.length()).mapNotNull { i ->
            val o = projectsJson.optJSONObject(i) ?: return@mapNotNull null
            ResearchProject(
                id = o.optString("id"), title = o.optString("title"),
                description = o.optString("description"),
                status = enumValue(ResearchProjectStatus::class.java, o.optString("status"), ResearchProjectStatus.ACTIVE),
                createdAtMillis = o.optLong("createdAt"), updatedAtMillis = o.optLong("updatedAt")
            )
        }
        val tasks = (0 until tasksJson.length()).mapNotNull { i ->
            val o = tasksJson.optJSONObject(i) ?: return@mapNotNull null
            val criteria = o.optJSONArray("criteria") ?: JSONArray()
            require(criteria.length() <= 12) { "Portable research task has too many acceptance criteria." }
            ResearchTask(
                id = o.optString("id"), projectId = o.optString("projectId"), title = o.optString("title"),
                objective = o.optString("objective"),
                acceptanceCriteria = (0 until criteria.length()).map { n -> criteria.optString(n) },
                status = enumValue(ResearchTaskStatus::class.java, o.optString("status"), ResearchTaskStatus.BACKLOG),
                createdAtMillis = o.optLong("createdAt"), updatedAtMillis = o.optLong("updatedAt")
            )
        }
        val evidence = (0 until evidenceJson.length()).mapNotNull { i ->
            val o = evidenceJson.optJSONObject(i) ?: return@mapNotNull null
            ResearchEvidence(
                id = o.optString("id"), projectId = o.optString("projectId"), title = o.optString("title"),
                url = o.optString("url"),
                kind = enumValue(ResearchEvidenceKind::class.java, o.optString("kind"), ResearchEvidenceKind.OTHER),
                notes = o.optString("notes"),
                status = enumValue(ResearchEvidenceStatus::class.java, o.optString("status"), ResearchEvidenceStatus.UNREVIEWED),
                capturedAtMillis = o.optLong("capturedAt"),
                retrievedAtMillis = if (o.isNull("retrievedAt")) null else o.optLong("retrievedAt").takeIf { it > 0L },
                retrievedUrl = o.optString("retrievedUrl"), retrievedTitle = o.optString("retrievedTitle"),
                retrievedExcerpt = o.optString("retrievedExcerpt"), contentSha256 = o.optString("contentSha256"),
                retrievalState = enumValue(ResearchRetrievalState::class.java, o.optString("retrievalState"), ResearchRetrievalState.NOT_FETCHED)
            )
        }
        return ResearchWorkspacePolicy.normalize(ResearchWorkspaceSnapshot(projects, tasks, evidence, schemaVersion = 2))
    }
}
'''
(agent / "ResearchWorkspacePortableBackup.kt").parent.mkdir(parents=True, exist_ok=True)
(agent / "ResearchWorkspacePortableBackup.kt").write_text(portable)

test = r'''package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class ResearchWorkspacePortableBackupTest {
    private fun sample() = ResearchWorkspaceSnapshot(
        projects = listOf(ResearchProject("p1", "NOUS research", "Project notes", createdAtMillis = 10L)),
        tasks = listOf(ResearchTask("t1", "p1", "Review sources", "Compare primary sources",
            listOf("Read original paper"), ResearchTaskStatus.IN_PROGRESS, 11L)),
        evidence = listOf(ResearchEvidence("e1", "p1", "Android docs",
            "https://developer.android.com/develop/ui/compose/accessibility",
            ResearchEvidenceKind.OFFICIAL_DOCUMENTATION, "Useful accessibility notes",
            ResearchEvidenceStatus.REVIEWED, 12L))
    )

    @Test fun portablePackageRoundTripsAllWorkspaceRecordTypes() {
        val decoded = ResearchWorkspacePortableBackup.decode(ResearchWorkspacePortableBackup.encode(sample()))
        assertEquals(sample(), decoded)
    }

    @Test fun portablePackageRejectsUnknownFormatAndSchema() {
        val wrongFormat = """{"format":"other","schemaVersion":1,"snapshot":{"schemaVersion":2}}"""
        val wrongSchema = """{"format":"nous_research_workspace_portable_v1","schemaVersion":9,"snapshot":{"schemaVersion":2}}"""
        assertThrows(IllegalArgumentException::class.java) { ResearchWorkspacePortableBackup.decode(wrongFormat) }
        assertThrows(IllegalArgumentException::class.java) { ResearchWorkspacePortableBackup.decode(wrongSchema) }
    }

    @Test fun portablePackageRejectsOversizedAndMalformedInput() {
        assertThrows(IllegalArgumentException::class.java) { ResearchWorkspacePortableBackup.decode("x".repeat(1_500_001)) }
        assertThrows(Exception::class.java) { ResearchWorkspacePortableBackup.decode("{not-json") }
    }

    @Test fun decodeNormalizesOrphanedTasksAndInvalidEvidenceUrls() {
        val source = sample()
        val encoded = ResearchWorkspacePortableBackup.encode(source)
        val root = org.json.JSONObject(encoded)
        val snapshot = root.getJSONObject("snapshot")
        snapshot.getJSONArray("tasks").put(org.json.JSONObject()
            .put("id", "orphan").put("projectId", "missing").put("title", "Orphan"))
        snapshot.getJSONArray("evidence").put(org.json.JSONObject()
            .put("id", "bad-url").put("projectId", "p1").put("title", "Bad")
            .put("url", "file:///private/key").put("capturedAt", 20L))
        val decoded = ResearchWorkspacePortableBackup.decode(root.toString())
        assertEquals(1, decoded.tasks.size)
        assertEquals(1, decoded.evidence.size)
    }
}
'''
(tests / "ResearchWorkspacePortableBackupTest.kt").parent.mkdir(parents=True, exist_ok=True)
(tests / "ResearchWorkspacePortableBackupTest.kt").write_text(test)

source = vault.read_text()
# Do not copy the device-bound ciphertext into a portable backup. Export a normalized
# snapshot in memory; the caller wraps this JSON in the existing user-passphrase envelope.
old_list = '''listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",
                "nous_assistant_persona", "nous_persistent_memory", "nous_research_workspace").forEach'''
new_list = '''listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",
                "nous_assistant_persona", "nous_persistent_memory").forEach'''
if old_list not in source:
    raise SystemExit("Could not locate preference-file backup allowlist.")
source = source.replace(old_list, new_list, 1)
anchor = '''    }.toString()

    fun restoreWorkspaceData('''
insert = '''        put("portableResearchWorkspace",
            com.aetherai.app.agent.ResearchWorkspacePortableBackup.encode(
                com.aetherai.app.agent.ResearchWorkspaceStore.create(context).load()
            ))
    }.toString()

    fun restoreWorkspaceData('''
if anchor not in source:
    raise SystemExit("Could not locate workspace serializer end anchor.")
source = source.replace(anchor, insert, 1)

# Preflight the portable payload before mutating restore targets.
anchor = '''        val workspace = JSONObject(rawJson)
        var rulesCount = 0'''
insert = '''        val workspace = JSONObject(rawJson)
        val portableResearchWorkspace = workspace.optString("portableResearchWorkspace")
        val portableResearchSnapshot = if (portableResearchWorkspace.isNotBlank()) {
            com.aetherai.app.agent.ResearchWorkspacePortableBackup.decode(portableResearchWorkspace)
        } else null
        var rulesCount = 0'''
if anchor not in source:
    raise SystemExit("Could not locate restore preflight anchor.")
source = source.replace(anchor, insert, 1)

# New portable backups restore into a fresh device-local Keystore encryption context.
# Old backups without this field keep the legacy same-device ciphertext restore path.
anchor = '''                if (!allowed) return@forEach
                val values = prefFiles.optJSONObject(fileName) ?: return@forEach'''
insert = '''                if (!allowed) return@forEach
                if (fileName == "nous_research_workspace" && portableResearchSnapshot != null) return@forEach
                val values = prefFiles.optJSONObject(fileName) ?: return@forEach'''
if anchor not in source:
    raise SystemExit("Could not locate preference-file restore guard.")
source = source.replace(anchor, insert, 1)

anchor = '''        if (restoreConnectorTokens) {
            val connectorTokens = workspace.optJSONObject("connectorTokens")'''
insert = '''        if (restoreAssistantData && portableResearchSnapshot != null) {
            // ResearchWorkspaceStore.save encrypts with this installation's Keystore key and
            // commits atomically; the source device's ciphertext is never imported.
            com.aetherai.app.agent.ResearchWorkspaceStore.create(context).save(portableResearchSnapshot)
        }
        if (restoreConnectorTokens) {
            val connectorTokens = workspace.optJSONObject("connectorTokens")'''
if anchor not in source:
    raise SystemExit("Could not locate connector restore anchor.")
source = source.replace(anchor, insert, 1)

# Keep backup metadata explicit without changing the outer v3 envelope parser.
source = source.replace(
    'listOf("provider_api_keys", "linked_account_tokens", "provider_and_routing_settings", "appearance_and_assistant_preferences", "conversation_history_and_saved_previews", "trigger_rules", "pending_trigger_actions", "custom_skills_and_connectors", "connector_credentials", "assistant_persona", "persistent_memory", "safety_configuration")',
    'listOf("provider_api_keys", "linked_account_tokens", "provider_and_routing_settings", "appearance_and_assistant_preferences", "conversation_history_and_saved_previews", "trigger_rules", "pending_trigger_actions", "custom_skills_and_connectors", "connector_credentials", "assistant_persona", "persistent_memory", "safety_configuration", "research_workspace_portable")',
    1
)
source = source.replace(
    'Chat history includes retained text and saved previews; original full-resolution attachments are not retained by the current chat store.',
    'Research Workspace records are serialized in memory and re-encrypted with the destination device Keystore key on restore. Chat history includes retained text and saved previews; original full-resolution attachments are not retained by the current chat store.',
    1
)
vault.write_text(source)

# Version bump only after all source transformations have succeeded.
version_new = version.replace('versionCode = 228', 'versionCode = 230', 1).replace('versionName = "1.10.182"', 'versionName = "1.10.184"', 1)
if version_new == version:
    raise SystemExit("Could not update Build228 version to Build230.")
gradle.write_text(version_new)
print("Build230 portable workspace export/import source and regression tests applied.")
