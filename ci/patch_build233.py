#!/usr/bin/env python3
"""Apply Build233 portable encrypted Research Workspace backup support to verified Build228 source."""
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
if "versionCode = 233" in version and 'versionName = "1.10.187"' in version:
    if (agent / "ResearchWorkspacePortableBackup.kt").is_file():
        print("Build233 portable workspace backup is already applied.")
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

restore_signature_old = """        restoreAssistantData: Boolean = true,
        restoreConnectorTokens: Boolean = true
    ): Pair<Int, Int> {"""
restore_signature_new = """        restoreAssistantData: Boolean = true,
        restoreConnectorTokens: Boolean = true,
        restoreResearchWorkspace: Boolean = true,
        replaceExistingResearchWorkspace: Boolean = false
    ): Pair<Int, Int> {"""
if restore_signature_old in source:
    source = source.replace(restore_signature_old, restore_signature_new, 1)
elif restore_signature_new not in source:
    raise SystemExit("Could not add independent Research Workspace restore parameters.")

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


# Add fail-closed, read-back-verified store methods. Device-bound ciphertext is never exported.
store_file = agent / "ResearchWorkspace.kt"
store_text = store_file.read_text()
if "fun exportForBackup()" not in store_text:
    store_methods = '''
    /**
     * Portable JSON exists only in memory inside the outer passphrase-encrypted system backup.
     * Refuse export if the local workspace is corrupt or migration/save state is unresolved.
     */
    @Synchronized
    fun exportForBackup(): String {
        val loaded = loadResult()
        require(loaded.status !in setOf(
            ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED,
            ResearchWorkspaceLoadStatus.CORRUPT_LEGACY,
            ResearchWorkspaceLoadStatus.MIGRATION_FAILED,
            ResearchWorkspaceLoadStatus.SAVE_FAILED
        )) { "Research Workspace cannot be backed up because its local data is unreadable or migration failed." }
        return ResearchWorkspacePortableBackup.encode(ResearchWorkspacePolicy.normalize(loaded.snapshot))
    }

    /** Restore portable JSON by encrypting it with this device's Keystore key and verifying read-back. */
    @Synchronized
    fun restoreFromBackup(rawJson: String, replaceExisting: Boolean = false): Boolean {
        if (rawJson.isBlank() || rawJson.toByteArray(Charsets.UTF_8).size > ResearchWorkspacePortableBackup.MAX_PLAINTEXT_BYTES) return false
        val existing = loadResult()
        if (existing.status in setOf(
            ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED,
            ResearchWorkspaceLoadStatus.CORRUPT_LEGACY,
            ResearchWorkspaceLoadStatus.MIGRATION_FAILED,
            ResearchWorkspaceLoadStatus.SAVE_FAILED
        )) return false
        val hasExistingRecords = existing.snapshot.projects.isNotEmpty() || existing.snapshot.tasks.isNotEmpty() || existing.snapshot.evidence.isNotEmpty()
        if (hasExistingRecords && !replaceExisting) return false
        val imported = runCatching { ResearchWorkspacePortableBackup.decode(rawJson) }.getOrNull() ?: return false
        val normalized = ResearchWorkspacePolicy.normalize(imported)
        if (!save(normalized)) return false
        val verified = loadResult()
        if (verified.status != ResearchWorkspaceLoadStatus.ENCRYPTED) return false
        // The portable encoder includes a fresh exportedAt timestamp on every call.
        // Comparing serialized JSON therefore makes a successful restore look like failure.
        // Compare the normalized record snapshot, not the time-varying transport envelope.
        return ResearchWorkspacePolicy.normalize(verified.snapshot) == normalized
    }

'''
    anchor = "    @Synchronized\n    fun save(snapshot: ResearchWorkspaceSnapshot): Boolean {"
    if anchor not in store_text:
        raise SystemExit("Could not locate ResearchWorkspaceStore save method.")
    store_text = store_text.replace(anchor, store_methods + anchor, 1)
# A failed legacy migration must not be overwritten by an ordinary save.
old_guard = "if (lastLoadStatus in setOf(ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED, ResearchWorkspaceLoadStatus.CORRUPT_LEGACY)) {"
new_guard = "if (lastLoadStatus in setOf(ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED, ResearchWorkspaceLoadStatus.CORRUPT_LEGACY, ResearchWorkspaceLoadStatus.MIGRATION_FAILED)) {"
if old_guard in store_text:
    store_text = store_text.replace(old_guard, new_guard, 1)
elif new_guard not in store_text:
    raise SystemExit("Could not harden ResearchWorkspaceStore save guard after migration failure.")
store_file.write_text(store_text)

# Use the guarded export/restore methods in the outer encrypted backup envelope.
vault_text = vault.read_text()
old_export = '''put("portableResearchWorkspace",
            com.aetherai.app.agent.ResearchWorkspacePortableBackup.encode(
                com.aetherai.app.agent.ResearchWorkspaceStore.create(context).load()
            ))'''
new_export = '''put("portableResearchWorkspace",
            com.aetherai.app.agent.ResearchWorkspaceStore.create(context).exportForBackup())'''
if old_export in vault_text:
    vault_text = vault_text.replace(old_export, new_export, 1)
elif new_export not in vault_text:
    raise SystemExit("Could not replace unguarded portable workspace export.")

old_restore = '''        val portableResearchWorkspace = workspace.optString("portableResearchWorkspace")
        val portableResearchSnapshot = if (portableResearchWorkspace.isNotBlank()) {
            com.aetherai.app.agent.ResearchWorkspacePortableBackup.decode(portableResearchWorkspace)
        } else null
        var rulesCount = 0'''
new_restore = '''        val portableResearchWorkspace = workspace.optString("portableResearchWorkspace")
        val portableResearchWorkspacePresent = portableResearchWorkspace.isNotBlank()
        // Restore first and fail before changing other backup categories if the workspace
        // cannot be safely re-encrypted and verified on this device.
        if (restoreResearchWorkspace && portableResearchWorkspacePresent) {
            check(com.aetherai.app.agent.ResearchWorkspaceStore.create(context).restoreFromBackup(portableResearchWorkspace, replaceExistingResearchWorkspace)) {
                "Research Workspace restore failed verification. Existing local workspace data was preserved."
            }
        }
        var rulesCount = 0'''
if old_restore in vault_text:
    vault_text = vault_text.replace(old_restore, new_restore, 1)
elif new_restore not in vault_text:
    raise SystemExit("Could not locate portable workspace restore preflight block.")

vault_text = vault_text.replace(
    'if (fileName == "nous_research_workspace" && portableResearchSnapshot != null) return@forEach',
    'if (fileName == "nous_research_workspace" && (!restoreResearchWorkspace || portableResearchWorkspacePresent)) return@forEach',
    1
)
late_restore = '''        if (restoreAssistantData && portableResearchSnapshot != null) {
            // ResearchWorkspaceStore.save encrypts with this installation's Keystore key and
            // commits atomically; the source device's ciphertext is never imported.
            com.aetherai.app.agent.ResearchWorkspaceStore.create(context).save(portableResearchSnapshot)
        }
'''
if late_restore in vault_text:
    vault_text = vault_text.replace(late_restore, "", 1)
elif "portableResearchSnapshot" in vault_text:
    raise SystemExit("Unexpected unverified portable snapshot restore remains.")
vault.write_text(vault_text)

# Extend the existing test file using its in-file test cipher and SharedPreferences fake.
store_tests = tests / "ResearchWorkspaceStoreTest.kt"
test_text = store_tests.read_text()
if "import org.junit.Assert.assertFalse" not in test_text:
    test_text = test_text.replace(
        "import org.junit.Assert.assertEquals",
        "import org.junit.Assert.assertEquals\nimport org.junit.Assert.assertFalse",
        1
    )

test_marker = "\n}\n\nprivate class TestResearchWorkspaceCipher"
new_tests = '''
    @Test fun portableBackupRestoresAndReencryptsWithDestinationCipher() {
        val sourcePrefs = MemorySharedPreferences()
        val source = ResearchWorkspaceStore(sourcePrefs, TestResearchWorkspaceCipher())
        val snapshot = ResearchWorkspaceSnapshot(
            projects = listOf(ResearchProject("p1", "Portable research", createdAtMillis = 1L)),
            tasks = listOf(ResearchTask("t1", "p1", "Verify destination restore", createdAtMillis = 2L)),
            evidence = listOf(ResearchEvidence("e1", "p1", "Android docs",
                "https://developer.android.com/privacy-and-security/keystore", capturedAtMillis = 3L))
        )
        assertTrue(source.save(snapshot))
        val portable = source.exportForBackup()
        assertFalse(portable.contains("test.v1:"))
        assertFalse(portable.contains("research_workspace_snapshot_encrypted_v2"))

        val destinationPrefs = MemorySharedPreferences()
        val destination = ResearchWorkspaceStore(
            destinationPrefs,
            TestResearchWorkspaceCipher(prefix = "destination.v1:")
        )
        assertTrue(destination.restoreFromBackup(portable))
        assertTrue(destinationPrefs.getString("research_workspace_snapshot_encrypted_v2", null)!!.startsWith("destination.v1:"))
        assertEquals(snapshot.projects, destination.load().projects)
        assertEquals(snapshot.tasks, destination.load().tasks)
        assertEquals(snapshot.evidence, destination.load().evidence)
    }

    @Test fun exportFailsClosedWhenLocalEncryptedWorkspaceIsUnreadable() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_encrypted_v2", "corrupt-ciphertext").commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        assertTrue(runCatching { store.exportForBackup() }.isFailure)
        assertEquals("corrupt-ciphertext", preferences.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun restoreRequiresExplicitReplacementForExistingWorkspaceRecords() {
        val preferences = MemorySharedPreferences()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        assertTrue(store.save(ResearchWorkspaceSnapshot(projects = listOf(ResearchProject("p1", "Existing project", createdAtMillis = 1L)))))
        val portable = ResearchWorkspacePortableBackup.encode(
            ResearchWorkspaceSnapshot(projects = listOf(ResearchProject("p2", "Incoming project", createdAtMillis = 2L)))
        )
        assertFalse(store.restoreFromBackup(portable))
        assertEquals("Existing project", store.load().projects.single().title)
        assertTrue(store.restoreFromBackup(portable, replaceExisting = true))
        assertEquals("Incoming project", store.load().projects.single().title)
    }

    @Test fun restoreDoesNotOverwriteCorruptDestinationWorkspace() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_encrypted_v2", "preserve-corrupt-ciphertext").commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        val portable = ResearchWorkspacePortableBackup.encode(
            ResearchWorkspaceSnapshot(projects = listOf(ResearchProject("p1", "Imported", createdAtMillis = 1L)))
        )
        assertFalse(store.restoreFromBackup(portable))
        assertEquals("preserve-corrupt-ciphertext", preferences.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun migrationFailureBlocksExportRestoreAndSaveWithoutDeletingLegacyData() {
        val preferences = MemorySharedPreferences()
        val legacy = """{"projects":[],"tasks":[],"evidence":[]}"""
        preferences.edit().putString("research_workspace_snapshot_v1", legacy).commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher(failEncrypt = true))
        assertEquals(ResearchWorkspaceLoadStatus.MIGRATION_FAILED, store.loadResult().status)
        val portable = ResearchWorkspacePortableBackup.encode(ResearchWorkspaceSnapshot())
        assertTrue(runCatching { store.exportForBackup() }.isFailure)
        assertFalse(store.restoreFromBackup(portable))
        assertFalse(store.save(ResearchWorkspaceSnapshot(projects = listOf(ResearchProject("p2", "Do not overwrite", createdAtMillis = 2L)))))
        assertEquals(legacy, preferences.getString("research_workspace_snapshot_v1", null))
        assertFalse(preferences.contains("research_workspace_snapshot_encrypted_v2"))
    }

    @Test fun restoreReturnsFailureWhenDestinationEncryptionFails() {
        val source = ResearchWorkspaceStore(MemorySharedPreferences(), TestResearchWorkspaceCipher())
        val portable = ResearchWorkspacePortableBackup.encode(
            ResearchWorkspaceSnapshot(projects = listOf(ResearchProject("p1", "Imported", createdAtMillis = 1L)))
        )
        val destinationPrefs = MemorySharedPreferences()
        val destination = ResearchWorkspaceStore(destinationPrefs, TestResearchWorkspaceCipher(failEncrypt = true))
        assertFalse(destination.restoreFromBackup(portable))
        assertFalse(destinationPrefs.contains("research_workspace_snapshot_encrypted_v2"))
    }

    @Test fun restoreRejectsMalformedAndOversizedPortableData() {
        val store = ResearchWorkspaceStore(MemorySharedPreferences(), TestResearchWorkspaceCipher())
        assertFalse(store.restoreFromBackup("{not-json"))
        assertFalse(store.restoreFromBackup("x".repeat(ResearchWorkspacePortableBackup.MAX_PLAINTEXT_BYTES + 1)))
    }
'''
if test_marker in test_text:
    test_text = test_text.replace(test_marker, "\n" + new_tests + test_marker, 1)
elif "portableBackupRestoresAndReencryptsWithDestinationCipher" not in test_text:
    raise SystemExit("Could not locate ResearchWorkspaceStoreTest insertion point.")
# Allow test cipher to model a different destination device key prefix.
old_cipher = '''private class TestResearchWorkspaceCipher(private val failEncrypt: Boolean = false) : AgentTaskCheckpointCipher {
    override fun encrypt(plaintext: String): String {
        check(!failEncrypt) { "test encryption failure" }
        return "test.v1:" + Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
    }
    override fun decrypt(ciphertext: String): String {
        require(ciphertext.startsWith("test.v1:"))
        return String(Base64.getDecoder().decode(ciphertext.removePrefix("test.v1:")), Charsets.UTF_8)
    }
}'''
new_cipher = '''private class TestResearchWorkspaceCipher(
    private val failEncrypt: Boolean = false,
    private val prefix: String = "test.v1:"
) : AgentTaskCheckpointCipher {
    override fun encrypt(plaintext: String): String {
        check(!failEncrypt) { "test encryption failure" }
        return prefix + Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
    }
    override fun decrypt(ciphertext: String): String {
        require(ciphertext.startsWith(prefix))
        return String(Base64.getDecoder().decode(ciphertext.removePrefix(prefix)), Charsets.UTF_8)
    }
}'''
if old_cipher in test_text:
    test_text = test_text.replace(old_cipher, new_cipher, 1)
elif 'private val prefix: String = "test.v1:"' not in test_text:
    raise SystemExit("Could not add destination-key prefix to workspace test cipher.")
store_tests.write_text(test_text)

# Make the encrypted backup verification and restore UI account for Research Workspace records.
activity_text = (agent.parent / "MainActivity.kt").read_text()

# Give the Research Workspace its own restore selection and explicit replacement consent.
old_state = '    var restoreTriggersSelected by remember { mutableStateOf(true) }'
new_state = old_state + '\n    var restoreResearchWorkspaceSelected by remember { mutableStateOf(true) }\n    var restoreResearchWorkspaceReplaceConfirmed by remember { mutableStateOf(false) }'
if old_state in activity_text:
    activity_text = activity_text.replace(old_state, new_state, 1)
elif 'restoreResearchWorkspaceReplaceConfirmed by remember' not in activity_text:
    raise SystemExit("Could not add Research Workspace restore state.")

old_trigger_row = '''                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreTriggersSelected, onCheckedChange = { restoreTriggersSelected = it })
                            Text("Triggers and pending actions", color = Muted, fontSize = 12.sp)
                        }'''
new_trigger_row = old_trigger_row + '''
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreResearchWorkspaceSelected, onCheckedChange = { restoreResearchWorkspaceSelected = it })
                            Text("Research Workspace (projects, tasks and evidence)", color = Muted, fontSize = 12.sp)
                        }
                        if (restoreResearchWorkspaceSelected) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = restoreResearchWorkspaceReplaceConfirmed, onCheckedChange = { restoreResearchWorkspaceReplaceConfirmed = it })
                                Text("Replace existing Research Workspace if it already contains records", color = Muted, fontSize = 11.sp)
                            }
                        }'''
if old_trigger_row in activity_text:
    activity_text = activity_text.replace(old_trigger_row, new_trigger_row, 1)
elif 'Research Workspace (projects, tasks and evidence)' not in activity_text:
    raise SystemExit("Could not add Research Workspace restore controls.")

old_selection_check = 'if (!(restoreCredentialsSelected || restoreSettingsSelected || restoreConversationsSelected || restoreAssistantDataSelected || restoreTriggersSelected))'
new_selection_check = 'if (!(restoreCredentialsSelected || restoreSettingsSelected || restoreConversationsSelected || restoreAssistantDataSelected || restoreTriggersSelected || restoreResearchWorkspaceSelected))'
if old_selection_check in activity_text:
    activity_text = activity_text.replace(old_selection_check, new_selection_check, 1)

old_restore_call = 'restoreConnectorTokens = restoreCredentialsSelected'
new_restore_call = 'restoreConnectorTokens = restoreCredentialsSelected,\n                                        restoreResearchWorkspace = restoreResearchWorkspaceSelected,\n                                        replaceExistingResearchWorkspace = restoreResearchWorkspaceReplaceConfirmed'
if old_restore_call in activity_text:
    activity_text = activity_text.replace(old_restore_call, new_restore_call, 1)
elif 'replaceExistingResearchWorkspace = restoreResearchWorkspaceReplaceConfirmed' not in activity_text:
    raise SystemExit("Could not pass Research Workspace restore consent to SecureKeyVault.")

activity_text = activity_text.replace(
    'restoreTriggersSelected = true',
    'restoreTriggersSelected = true\n                                        restoreResearchWorkspaceSelected = true\n                                        restoreResearchWorkspaceReplaceConfirmed = false'
)

old_verify = '''check(workspaceCheck.has("triggerRules") && workspaceCheck.has("pendingTriggerActions") &&
                    workspaceCheck.has("preferenceFiles") && workspaceCheck.has("connectorTokens")) {
                    "Backup verification failed: assistant workspace data is incomplete."
                }'''
new_verify = '''check(workspaceCheck.has("triggerRules") && workspaceCheck.has("pendingTriggerActions") &&
                    workspaceCheck.has("preferenceFiles") && workspaceCheck.has("connectorTokens") &&
                    workspaceCheck.has("portableResearchWorkspace")) {
                    "Backup verification failed: assistant or Research Workspace data is incomplete."
                }
                val researchCheck = JSONObject(workspaceCheck.getString("portableResearchWorkspace"))
                    .optJSONObject("snapshot")
                check(researchCheck != null && researchCheck.has("projects") &&
                    researchCheck.has("tasks") && researchCheck.has("evidence")) {
                    "Backup verification failed: Research Workspace snapshot is incomplete."
                }'''
if old_verify in activity_text:
    activity_text = activity_text.replace(old_verify, new_verify, 1)
elif 'workspaceCheck.has("portableResearchWorkspace")' not in activity_text:
    raise SystemExit("Could not update MainActivity backup verification for Research Workspace.")

activity_text = activity_text.replace(
    'Text("Assistant memory, persona, skills and safety settings", color = Muted, fontSize = 12.sp)',
    'Text("Assistant memory, persona, skills and safety settings", color = Muted, fontSize = 12.sp)',
    1
)
old_count = '''                                    val connectorTokenCount = workspacePayload.optJSONObject("connectorTokens")?.length() ?: 0
                                    val totalImported = (if (restoreCredentialsSelected) cleanRestoredKeys.size + restoredLinked.size + connectorTokenCount else 0) +
                                        (if (restoreSettingsSelected) restored.settings.size else 0) + restoredChats + restoredRules + restoredPending + preferenceValueCount'''
new_count = '''                                    val connectorTokenCount = workspacePayload.optJSONObject("connectorTokens")?.length() ?: 0
                                    val researchWorkspaceCount = if (restoreResearchWorkspaceSelected) {
                                        workspacePayload.optString("portableResearchWorkspace").takeIf { it.isNotBlank() }?.let { raw ->
                                            val snapshot = JSONObject(raw).optJSONObject("snapshot")
                                            (snapshot?.optJSONArray("projects")?.length() ?: 0) +
                                                (snapshot?.optJSONArray("tasks")?.length() ?: 0) +
                                                (snapshot?.optJSONArray("evidence")?.length() ?: 0)
                                        } ?: 0
                                    } else 0
                                    val totalImported = (if (restoreCredentialsSelected) cleanRestoredKeys.size + restoredLinked.size + connectorTokenCount else 0) +
                                        (if (restoreSettingsSelected) restored.settings.size else 0) + restoredChats + restoredRules + restoredPending + preferenceValueCount + researchWorkspaceCount'''
if old_count in activity_text:
    activity_text = activity_text.replace(old_count, new_count, 1)
elif "val researchWorkspaceCount = if (restoreAssistantDataSelected)" not in activity_text:
    raise SystemExit("Could not add Research Workspace restore count to MainActivity.")

old_message = 'workspace preference values: $preferenceValueCount.$chatDetail Excluded: $excluded.'
new_message = 'workspace preference values: $preferenceValueCount; Research Workspace records: $researchWorkspaceCount.$chatDetail Excluded: $excluded.'
if old_message in activity_text:
    activity_text = activity_text.replace(old_message, new_message, 1)
elif "Research Workspace records: $researchWorkspaceCount" not in activity_text:
    raise SystemExit("Could not update MainActivity restore summary.")
(agent.parent / "MainActivity.kt").write_text(activity_text)


# Upgrade new exports to an authenticated v4 envelope while preserving v1/v2/v3 readers.
vault_text = vault.read_text()
export_start = vault_text.find("    fun exportEncryptedVaultBackup(")
data_class_start = vault_text.find("    data class RestoredVaultData(", export_start)
import_start = vault_text.find("    fun importEncryptedVaultBackup(", data_class_start)
import_end = vault_text.find("    private const val PREF_VAULT_URI", import_start)
if min(export_start, data_class_start, import_start, import_end) < 0:
    raise SystemExit("Could not locate SecureKeyVault backup export/import methods.")

crypto_helpers = '''
    private const val BACKUP_V4_FORMAT = "nous_system_backup_v4"
    private const val BACKUP_V4_TYPE = "FULL_SYSTEM_BACKUP"
    private const val BACKUP_V4_KDF = "PBKDF2-HMAC-SHA256"
    private const val BACKUP_V4_CIPHER = "AES-256-GCM"
    private const val BACKUP_V4_PURPOSE = "nous-system-backup-v4"
    private const val BACKUP_V4_SCHEMA = 4
    private const val BACKUP_V4_ITERATIONS = 310000
    private const val BACKUP_V4_MIN_ITERATIONS = 310000
    private const val BACKUP_V4_MAX_ITERATIONS = 600000
    private const val MAX_BACKUP_JSON_CHARS = 50_000_000
    private const val MAX_BACKUP_CIPHER_B64_CHARS = 49_000_000

    private fun deriveBackupAesKey(passphrase: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val passChars = passphrase.toCharArray()
        val spec = PBEKeySpec(passChars, salt, iterations, 256)
        val keyBytes = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            passChars.fill('\\u0000')
        }
        return try {
            SecretKeySpec(keyBytes, "AES")
        } finally {
            keyBytes.fill(0)
        }
    }

    private fun backupV4AssociatedData(
        format: String,
        schemaVersion: Int,
        backupType: String,
        kdf: String,
        iterations: Int,
        cipherName: String,
        purpose: String,
        saltB64: String,
        ivB64: String
    ): ByteArray = listOf(
        "product=NOUS",
        "format=$format",
        "schemaVersion=$schemaVersion",
        "backupType=$backupType",
        "kdf=$kdf",
        "kdfIterations=$iterations",
        "cipher=$cipherName",
        "purpose=$purpose",
        "saltB64=$saltB64",
        "ivB64=$ivB64"
    ).joinToString("\\\\n").toByteArray(Charsets.UTF_8)

'''
export_method = '''
    fun exportEncryptedVaultBackup(
        passphrase: String,
        keysMap: Map<String, String>,
        linkedAccountsJson: String,
        settingsMap: Map<String, Any?>,
        conversationsJson: String = "",
        workspaceDataJson: String = ""
    ): String {
        val cleanPass = passphrase.trim()
        require(cleanPass.length >= 20) { "Use a memorable backup passphrase of at least 20 characters for new backups." }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val saltB64 = java.util.Base64.getEncoder().encodeToString(salt)
        val ivB64 = java.util.Base64.getEncoder().encodeToString(iv)
        val secretKey = deriveBackupAesKey(cleanPass, salt, BACKUP_V4_ITERATIONS)

        val payloadObj = JSONObject().apply {
            put("keys", JSONObject().apply {
                keysMap.filterValues { it.isNotBlank() }.forEach { (k, v) -> put(k, v) }
            })
            put("linkedAccountsJson", linkedAccountsJson.ifBlank { "{}" })
            put("settings", JSONObject().apply {
                settingsMap.forEach { (k, v) -> if (v != null) put(k, v) }
            })
            if (conversationsJson.isNotBlank()) put("conversationsJson", conversationsJson)
            if (workspaceDataJson.isNotBlank()) put("workspaceData", JSONObject(workspaceDataJson))
            put("backupManifest", JSONObject().apply {
                put("product", "NOUS")
                put("backupType", BACKUP_V4_TYPE)
                put("formatVersion", BACKUP_V4_SCHEMA)
                put("included", JSONArray(listOf(
                    "provider_api_keys", "linked_account_tokens", "provider_and_routing_settings",
                    "appearance_and_assistant_preferences", "conversation_history_and_saved_previews",
                    "trigger_rules", "pending_trigger_actions", "custom_skills_and_connectors",
                    "connector_credentials", "assistant_persona", "persistent_memory",
                    "safety_configuration", "research_workspace_portable"
                )))
                put("excluded", JSONArray(listOf(
                    "installed_apk_and_android_os", "downloaded_local_ai_models_and_rebuildable_cache",
                    "android_permission_grants_and_device_bound_keystore_keys",
                    "original_full_resolution_chat_attachments_not_retained_by_chat_history"
                )))
                put("notes", "NOUS system backup v4. PBKDF2-HMAC-SHA256 with bounded 310000 iterations and AES-256-GCM. Header metadata is authenticated as GCM associated data. Credentials are re-encrypted on restore. Research Workspace records are serialized in memory and re-encrypted with the destination device Keystore key on restore.")
            })
            put("exportedAt", System.currentTimeMillis())
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
        cipher.updateAAD(backupV4AssociatedData(
            BACKUP_V4_FORMAT, BACKUP_V4_SCHEMA, BACKUP_V4_TYPE, BACKUP_V4_KDF,
            BACKUP_V4_ITERATIONS, BACKUP_V4_CIPHER, BACKUP_V4_PURPOSE, saltB64, ivB64
        ))
        val payloadBytes = payloadObj.toString().toByteArray(Charsets.UTF_8)
        require(payloadBytes.size <= MAX_BACKUP_CIPHER_B64_CHARS * 3 / 4) {
            "Backup contents exceed the supported size limit."
        }
        val cipherText = cipher.doFinal(payloadBytes)
        val cipherB64 = java.util.Base64.getEncoder().encodeToString(cipherText)
        val wrapper = JSONObject().apply {
            put("format", BACKUP_V4_FORMAT)
            put("schemaVersion", BACKUP_V4_SCHEMA)
            put("backupType", BACKUP_V4_TYPE)
            put("kdf", BACKUP_V4_KDF)
            put("kdfIterations", BACKUP_V4_ITERATIONS)
            put("cipher", BACKUP_V4_CIPHER)
            put("purpose", BACKUP_V4_PURPOSE)
            put("saltB64", saltB64)
            put("ivB64", ivB64)
            put("cipherB64", cipherB64)
        }.toString(2)
        require(wrapper.length <= MAX_BACKUP_JSON_CHARS) { "Encrypted backup exceeds the supported size limit." }
        return wrapper
    }

'''
import_method = '''
    fun importEncryptedVaultBackup(rawJson: String, passphrase: String): RestoredVaultData {
        require(rawJson.isNotBlank() && rawJson.length <= MAX_BACKUP_JSON_CHARS) {
            "Selected backup is empty or exceeds the supported size limit."
        }
        val cleanPass = passphrase.trim()
        require(cleanPass.isNotEmpty()) { "Enter the passphrase used when exporting this vault backup." }
        val wrapper = JSONObject(rawJson)
        val format = wrapper.optString("format")
        val isV4 = format == BACKUP_V4_FORMAT
        require(format == "aether_encrypted_vault_v1" ||
            format == "nous_system_backup_v2" ||
            format == "nous_system_backup_v3" ||
            isV4
        ) { "Selected file is not a supported NOUS backup." }

        val saltB64 = wrapper.getString("saltB64")
        val ivB64 = wrapper.getString("ivB64")
        val cipherB64 = wrapper.getString("cipherB64")
        require(cipherB64.isNotBlank() && cipherB64.length <= MAX_BACKUP_CIPHER_B64_CHARS) {
            "Encrypted backup payload is missing or too large."
        }
        if (isV4) {
            require(wrapper.optInt("schemaVersion", -1) == BACKUP_V4_SCHEMA) { "Unsupported backup schema version." }
            require(wrapper.optString("backupType") == BACKUP_V4_TYPE) { "Unsupported backup type." }
            require(wrapper.optString("kdf") == BACKUP_V4_KDF) { "Unsupported backup key-derivation algorithm." }
            require(wrapper.optString("cipher") == BACKUP_V4_CIPHER) { "Unsupported backup encryption algorithm." }
            require(wrapper.optString("purpose") == BACKUP_V4_PURPOSE) { "Unsupported backup purpose." }
            require(saltB64.length == 24 && ivB64.length == 16) { "Backup salt or nonce length is invalid." }
        }

        val salt = java.util.Base64.getDecoder().decode(saltB64)
        val iv = java.util.Base64.getDecoder().decode(ivB64)
        val cipherBytes = java.util.Base64.getDecoder().decode(cipherB64)
        if (isV4) {
            require(salt.size == 16 && iv.size == 12 && cipherBytes.size >= 16) {
                "Backup salt, nonce or authenticated payload is invalid."
            }
            require(java.util.Base64.getEncoder().encodeToString(salt) == saltB64 &&
                java.util.Base64.getEncoder().encodeToString(iv) == ivB64) {
                "Backup header encoding is not canonical."
            }
        }

        val iterations = if (isV4) {
            wrapper.optInt("kdfIterations", -1).also {
                require(it in BACKUP_V4_MIN_ITERATIONS..BACKUP_V4_MAX_ITERATIONS) {
                    "Backup key-derivation work factor is outside the supported range."
                }
            }
        } else {
            wrapper.optInt("kdfIterations", 65536).coerceIn(65536, 600000)
        }
        val secretKey = deriveBackupAesKey(cleanPass, salt, iterations)
        val plainBytes = runCatching {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            if (isV4) {
                cipher.updateAAD(backupV4AssociatedData(
                    format,
                    wrapper.getInt("schemaVersion"),
                    wrapper.getString("backupType"),
                    wrapper.getString("kdf"),
                    iterations,
                    wrapper.getString("cipher"),
                    wrapper.getString("purpose"),
                    saltB64,
                    ivB64
                ))
            }
            cipher.doFinal(cipherBytes)
        }.getOrElse {
            throw IllegalArgumentException("Incorrect passphrase, tampered backup header or corrupted backup file.")
        }

        val payload = JSONObject(String(plainBytes, Charsets.UTF_8))
        if (isV4) {
            require(payload.optJSONObject("backupManifest")?.optInt("formatVersion", -1) == BACKUP_V4_SCHEMA) {
                "Backup manifest version does not match the authenticated envelope."
            }
        }
        val keysObj = payload.optJSONObject("keys") ?: JSONObject()
        val restoredKeys = buildMap {
            keysObj.keys().forEach { k ->
                val v = keysObj.optString(k, "")
                if (v.isNotBlank()) put(k, v)
            }
        }
        val settingsObj = payload.optJSONObject("settings") ?: JSONObject()
        val restoredSettings = buildMap<String, Any?> {
            settingsObj.keys().forEach { k -> put(k, settingsObj.opt(k)) }
        }
        return RestoredVaultData(
            keys = restoredKeys,
            linkedAccountsJson = payload.optString("linkedAccountsJson", "{}"),
            settings = restoredSettings,
            conversationsJson = payload.optString("conversationsJson", ""),
            workspaceDataJson = payload.optJSONObject("workspaceData")?.toString().orEmpty(),
            backupManifestJson = payload.optJSONObject("backupManifest")?.toString().orEmpty().ifBlank { "{}" },
            formatVersion = payload.optJSONObject("backupManifest")?.optInt("formatVersion", 1) ?: 1
        )
    }

'''
vault_text = (vault_text[:export_start] + crypto_helpers + export_method +
              vault_text[data_class_start:import_start] + import_method + vault_text[import_end:])
vault.write_text(vault_text)

# New exports require a strong multi-word passphrase; restore continues to accept legacy phrases.
activity_text = (agent.parent / "MainActivity.kt").read_text()
activity_text = activity_text.replace(
    'label = { Text("System Backup Passphrase (12+ characters)") }',
    'label = { Text("System Backup Passphrase (20+ characters for new backups)") }',
    1
)
activity_text = activity_text.replace(
    'if (vaultPassphrase.trim().length < 12) {\\n                                    vaultStatusMsg = "Use a passphrase of at least 12 characters first."',
    'if (vaultPassphrase.trim().length < 20) {\\n                                    vaultStatusMsg = "Use a memorable backup passphrase of at least 20 characters for new backups."',
    1
)
(agent.parent / "MainActivity.kt").write_text(activity_text)

# Add v4 authenticated-header and legacy compatibility tests.
backup_tests = root / "app/src/test/java/com/aetherai/app/SystemBackupCredentialRoundTripTest.kt"
test_text = backup_tests.read_text()
if "v4RejectsTamperedAuthenticatedHeader" not in test_text:
    new_test_block = '''
    @Test fun newExportsUseV4AndAuthenticateHeaderMetadata() {
        val passphrase = "correct horse battery staple test phrase"
        val backup = SecureKeyVault.exportEncryptedVaultBackup(
            passphrase, mapOf("gemini" to "test-secret"), "{}", emptyMap()
        )
        val wrapper = org.json.JSONObject(backup)
        assertEquals("nous_system_backup_v4", wrapper.getString("format"))
        assertEquals(4, wrapper.getInt("schemaVersion"))
        assertEquals(310000, wrapper.getInt("kdfIterations"))
        assertEquals("PBKDF2-HMAC-SHA256", wrapper.getString("kdf"))
        assertEquals("AES-256-GCM", wrapper.getString("cipher"))
        assertEquals(4, SecureKeyVault.importEncryptedVaultBackup(backup, passphrase).formatVersion)
    }

    @Test fun v4RejectsTamperedAuthenticatedHeader() {
        val passphrase = "correct horse battery staple test phrase"
        val backup = SecureKeyVault.exportEncryptedVaultBackup(passphrase, emptyMap(), "{}", emptyMap())
        val original = org.json.JSONObject(backup)
        val tampered = listOf(
            org.json.JSONObject(backup).put("kdfIterations", 310001),
            org.json.JSONObject(backup).put("purpose", "different-purpose"),
            org.json.JSONObject(backup).put("backupType", "OTHER"),
            org.json.JSONObject(backup).put("schemaVersion", 3),
            org.json.JSONObject(backup).put("saltB64", java.util.Base64.getEncoder().encodeToString(ByteArray(16) { 7 })),
            org.json.JSONObject(backup).put("ivB64", java.util.Base64.getEncoder().encodeToString(ByteArray(12) { 9 }))
        )
        assertTrue(original.getString("cipherB64").isNotBlank())
        tampered.forEach { altered ->
            assertThrows(IllegalArgumentException::class.java) {
                SecureKeyVault.importEncryptedVaultBackup(altered.toString(), passphrase)
            }
        }
    }

    @Test fun v4RejectsKdfParametersOutsideBoundsBeforeDerivation() {
        val passphrase = "correct horse battery staple test phrase"
        val backup = SecureKeyVault.exportEncryptedVaultBackup(passphrase, emptyMap(), "{}", emptyMap())
        for (iterations in listOf(309999, 600001)) {
            val altered = org.json.JSONObject(backup).put("kdfIterations", iterations)
            assertThrows(IllegalArgumentException::class.java) {
                SecureKeyVault.importEncryptedVaultBackup(altered.toString(), passphrase)
            }
        }
    }

    @Test fun newExportsRequireTwentyCharacterPassphrase() {
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.exportEncryptedVaultBackup("short-passphrase", emptyMap(), "{}", emptyMap())
        }
    }

    @Test fun legacyV2AndV3BackupsRemainReadable() {
        val passphrase = "legacy-test-passphrase"
        for ((format, version) in listOf("nous_system_backup_v2" to 2, "nous_system_backup_v3" to 3)) {
            val legacy = createLegacyBackupFixture(format, version, passphrase)
            val restored = SecureKeyVault.importEncryptedVaultBackup(legacy, passphrase)
            assertEquals("legacy-value", restored.keys["legacy-provider"])
            assertEquals(version, restored.formatVersion)
        }
    }

    private fun createLegacyBackupFixture(format: String, version: Int, passphrase: String): String {
        val salt = ByteArray(16) { it.toByte() }
        val iv = ByteArray(12) { (it + 1).toByte() }
        val payload = org.json.JSONObject().apply {
            put("keys", org.json.JSONObject().put("legacy-provider", "legacy-value"))
            put("linkedAccountsJson", "{}")
            put("settings", org.json.JSONObject())
            put("backupManifest", org.json.JSONObject().put("formatVersion", version))
        }
        val chars = passphrase.toCharArray()
        val spec = javax.crypto.spec.PBEKeySpec(chars, salt, 65536, 256)
        val bytes = try {
            javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\\u0000')
        }
        val key = javax.crypto.spec.SecretKeySpec(bytes, "AES")
        bytes.fill(0)
        val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key, javax.crypto.spec.GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(payload.toString().toByteArray(Charsets.UTF_8))
        return org.json.JSONObject().apply {
            put("format", format)
            put("kdfIterations", 65536)
            put("saltB64", java.util.Base64.getEncoder().encodeToString(salt))
            put("ivB64", java.util.Base64.getEncoder().encodeToString(iv))
            put("cipherB64", java.util.Base64.getEncoder().encodeToString(encrypted))
        }.toString()
    }

'''
    marker = "\n}"
    last = test_text.rfind(marker)
    if last < 0:
        raise SystemExit("Could not locate SystemBackupCredentialRoundTripTest class end.")
    test_text = test_text[:last] + "\n" + new_test_block + test_text[last:]
backup_tests.write_text(test_text)

# Version bump only after all source transformations have succeeded.
version_new = version.replace('versionCode = 228', 'versionCode = 233', 1).replace('versionName = "1.10.182"', 'versionName = "1.10.187"', 1)
if version_new == version:
    raise SystemExit("Could not update Build228 version to Build233.")
gradle.write_text(version_new)
print("Build233 portable workspace export/import source and regression tests applied.")
