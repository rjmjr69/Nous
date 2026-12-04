#!/usr/bin/env python3
"""Build240 exact-scope host authorization and transactional workspace restore hardening."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
app = root / "app/src/main/java/com/aetherai/app"
agent = app / "agent"
tests = root / "app/src/test/java/com/aetherai/app/agent"
gradle = root / "app/build.gradle.kts"
for path in (gradle, agent / "AgentToolRegistry.kt", agent / "AgentToolSchemaBuilder.kt",
             agent / "NousAgentToolRuntime.kt", agent / "ResearchWorkspace.kt",
             app / "SecureKeyVault.kt", app / "MainActivity.kt",
             tests / "ResearchWorkspaceStoreTest.kt"):
    if not path.is_file():
        raise SystemExit(f"Build240 required source missing: {path}")
version = gradle.read_text()
if "versionCode = 240" not in version or 'versionName = "1.10.194"' not in version:
    raise SystemExit("Build240 security patch requires versionCode 236 / 1.10.194.")

policy = r'''package com.aetherai.app.agent

/** A narrow, human-readable capability required by one registered host tool. */
data class AgentCapabilityRequirement(
    val scope: String,
    val rationale: String,
    val dataSensitivity: AgentDataSensitivity = AgentDataSensitivity.UNKNOWN
)

enum class AgentCapabilityDecision { GRANTED, NEEDS_OWNER_PERMISSION, DENY_INVALID_REQUIREMENT }

data class AgentCapabilityEvaluation(
    val decision: AgentCapabilityDecision,
    val missingScopes: List<String> = emptyList(),
    val reason: String? = null
)

/** Validates least-privilege declarations and evaluates only exact owner-granted scopes. */
object AgentCapabilityPolicy {
    const val MAX_REQUIREMENTS = 16
    private val scopePattern = Regex("[a-z][a-z0-9_.-]{1,63}")
    private val forbiddenBroadScopes = setOf("all", "owner", "admin", "root", "system", "*", "device")

    fun validate(requirements: List<AgentCapabilityRequirement>): AgentCapabilityEvaluation {
        if (requirements.size > MAX_REQUIREMENTS) return AgentCapabilityEvaluation(
            AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Too many capability requirements."
        )
        if (requirements.map { it.scope }.distinct().size != requirements.size) return AgentCapabilityEvaluation(
            AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Duplicate capability scopes are not allowed."
        )
        for (requirement in requirements) {
            val scope = requirement.scope.trim()
            if (!scopePattern.matches(scope) || scope in forbiddenBroadScopes || scope.contains("*")) {
                return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT,
                    reason = "Capability scope is invalid or too broad.")
            }
            if (requirement.rationale.trim().length !in 12..240) {
                return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT,
                    reason = "Every capability needs a specific owner-facing rationale.")
            }
        }
        return AgentCapabilityEvaluation(AgentCapabilityDecision.GRANTED)
    }

    fun evaluate(
        requirements: List<AgentCapabilityRequirement>,
        hasExactOwnerGrant: (String) -> Boolean
    ): AgentCapabilityEvaluation {
        val validation = validate(requirements)
        if (validation.decision == AgentCapabilityDecision.DENY_INVALID_REQUIREMENT) return validation
        val missing = requirements.map { it.scope }.filterNot(hasExactOwnerGrant).distinct().sorted()
        return if (missing.isEmpty()) AgentCapabilityEvaluation(AgentCapabilityDecision.GRANTED)
        else AgentCapabilityEvaluation(AgentCapabilityDecision.NEEDS_OWNER_PERMISSION, missing,
            "The owner has not granted every required capability.")
    }
}
'''
policy_file = agent / "AgentCapabilityPolicy.kt"
if not policy_file.exists():
    policy_file.write_text(policy)

policy_test = r'''package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentCapabilityPolicyTest {
    @Test fun exactGrantedScopesAreAccepted() {
        val requirements = listOf(
            AgentCapabilityRequirement("web.public_read", "Retrieve public web pages for this task.", AgentDataSensitivity.PUBLIC),
            AgentCapabilityRequirement("files.read_selected", "Read only files selected by the owner.", AgentDataSensitivity.PERSONAL)
        )
        val result = AgentCapabilityPolicy.evaluate(requirements) {
            it == "web.public_read" || it == "files.read_selected"
        }
        assertEquals(AgentCapabilityDecision.GRANTED, result.decision)
    }

    @Test fun missingScopeRequiresOwnerPermission() {
        val result = AgentCapabilityPolicy.evaluate(
            listOf(AgentCapabilityRequirement("gmail.read", "Read mail only when this task requires it.", AgentDataSensitivity.SENSITIVE))
        ) { false }
        assertEquals(AgentCapabilityDecision.NEEDS_OWNER_PERMISSION, result.decision)
        assertEquals(listOf("gmail.read"), result.missingScopes)
    }

    @Test fun wildcardAndBroadScopesFailClosed() {
        for (scope in listOf("*", "device", "owner", "system", "admin")) {
            val result = AgentCapabilityPolicy.validate(
                listOf(AgentCapabilityRequirement(scope, "This broad scope must not be accepted."))
            )
            assertEquals(scope, AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, result.decision)
        }
    }

    @Test fun missingRationaleAndDuplicateScopesFailClosed() {
        assertEquals(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT,
            AgentCapabilityPolicy.validate(listOf(AgentCapabilityRequirement("files.read", "short"))).decision)
        val duplicate = listOf(
            AgentCapabilityRequirement("files.read", "Read selected files for this task."),
            AgentCapabilityRequirement("files.read", "Read a second file for this task.")
        )
        assertEquals(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, AgentCapabilityPolicy.validate(duplicate).decision)
    }

    @Test fun requirementCountIsBounded() {
        val many = (1..17).map { AgentCapabilityRequirement("scope.$it", "Specific rationale for capability $it.") }
        assertEquals(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, AgentCapabilityPolicy.validate(many).decision)
    }
}
'''
policy_test_file = tests / "AgentCapabilityPolicyTest.kt"
if not policy_test_file.exists():
    policy_test_file.write_text(policy_test)

registry_file = agent / "AgentToolRegistry.kt"
s = registry_file.read_text()
old = '    val capabilityTags: Set<String> = emptySet(),\n    val targetArgument: String? = null,'
new = '    val capabilityTags: Set<String> = emptySet(),\n    val capabilityRequirements: List<AgentCapabilityRequirement> = emptyList(),\n    val targetArgument: String? = null,'
if old in s:
    s = s.replace(old, new, 1)
elif 'val capabilityRequirements: List<AgentCapabilityRequirement>' not in s:
    raise SystemExit("AgentToolSpec capability requirement anchor missing.")
anchor = '        require(description.isNotBlank()) { "Tool descriptions cannot be blank." }\n'
if 'AgentCapabilityPolicy.validate(capabilityRequirements)' not in s:
    if anchor not in s: raise SystemExit("AgentToolSpec validation anchor missing.")
    s = s.replace(anchor, anchor + '        require(AgentCapabilityPolicy.validate(capabilityRequirements).decision != AgentCapabilityDecision.DENY_INVALID_REQUIREMENT) { "Tool capability requirements must be narrow and justified." }\n', 1)

old = '    private val isPaidUseAuthorized: (String) -> Boolean = { false },\n    private val isOwnerSessionActive: (String) -> Boolean'
new = '    private val isPaidUseAuthorized: (String) -> Boolean = { false },\n    private val hasCapabilityGrant: (String, String) -> Boolean = { _, _ -> false },\n    private val isOwnerSessionActive: (String) -> Boolean'
if old in s:
    s = s.replace(old, new, 1)
elif 'private val hasCapabilityGrant:' not in s:
    raise SystemExit("AgentToolRegistry constructor callback anchor missing.")

old = '''    @Synchronized fun isExecutable(name: String): Boolean {
        val registration = registrations[name] ?: return false
        return registration.spec.availability == AgentToolAvailability.AVAILABLE && registration.handler != null
    }'''
new = '''    @Synchronized fun isExecutable(name: String): Boolean {
        val registration = registrations[name] ?: return false
        return registration.spec.availability == AgentToolAvailability.AVAILABLE && registration.handler != null &&
            registration.spec.capabilityRequirements.isEmpty()
    }

    @Synchronized fun isExecutableForOwner(name: String, ownerSessionId: String): Boolean {
        val registration = registrations[name] ?: return false
        val spec = registration.spec
        if (spec.availability != AgentToolAvailability.AVAILABLE || registration.handler == null) return false
        if (spec.capabilityRequirements.isEmpty()) return true
        if (ownerSessionId.isBlank() || !isOwnerSessionActive(ownerSessionId)) return false
        return AgentCapabilityPolicy.evaluate(spec.capabilityRequirements) { scope ->
            hasCapabilityGrant(ownerSessionId, scope)
        }.decision == AgentCapabilityDecision.GRANTED
    }'''
if old in s:
    s = s.replace(old, new, 1)
elif 'fun isExecutableForOwner(' not in s:
    raise SystemExit("AgentToolRegistry isExecutable anchor missing.")

execution_anchor = '        val errors = validateArguments(spec, arguments)'
execution_guard = '''        val capabilityEvaluation = AgentCapabilityPolicy.evaluate(spec.capabilityRequirements) { scope ->
            hasCapabilityGrant(ownerSessionId, scope)
        }
        if (capabilityEvaluation.decision == AgentCapabilityDecision.DENY_INVALID_REQUIREMENT) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The tool declares an invalid capability requirement.")
        }
        if (capabilityEvaluation.decision == AgentCapabilityDecision.NEEDS_OWNER_PERMISSION) {
            return AgentToolResult(
                AgentToolResultStatus.UNAVAILABLE,
                "Owner permission required: ${capabilityEvaluation.missingScopes.joinToString(", ")}."
            )
        }
'''
if 'val capabilityEvaluation = AgentCapabilityPolicy.evaluate(spec.capabilityRequirements)' not in s:
    if execution_anchor not in s: raise SystemExit("AgentToolRegistry execution gate anchor missing.")
    s = s.replace(execution_anchor, execution_guard + execution_anchor, 1)
registry_file.write_text(s)

schema_file = agent / "AgentToolSchemaBuilder.kt"
s = schema_file.read_text()
s = s.replace(
    'fun executableReadOnlyDefinitions(registry: AgentToolRegistry): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { it.risk == AgentActionRisk.READ_ONLY && registry.isExecutable(it.name) }',
    'fun executableReadOnlyDefinitions(registry: AgentToolRegistry, ownerSessionId: String = ""): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { it.risk == AgentActionRisk.READ_ONLY && registry.isExecutableForOwner(it.name, ownerSessionId) }'
)
s = s.replace(
    'fun executableDefinitions(registry: AgentToolRegistry): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { registry.isExecutable(it.name) }',
    'fun executableDefinitions(registry: AgentToolRegistry, ownerSessionId: String = ""): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { registry.isExecutableForOwner(it.name, ownerSessionId) }'
)
if 'ownerSessionId: String = ""' not in s:
    raise SystemExit("AgentToolSchemaBuilder owner-scope filtering failed.")
schema_file.write_text(s)

runtime_file = agent / "NousAgentToolRuntime.kt"
s = runtime_file.read_text()
s = s.replace('registry.isExecutable(call.name)', 'registry.isExecutableForOwner(call.name, expectedOwnerSessionId)')
s = s.replace('AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)', 'AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry, currentOwnerSessionId())')
if 'isExecutableForOwner(call.name, expectedOwnerSessionId)' not in s or 'executableReadOnlyDefinitions(registry, currentOwnerSessionId())' not in s:
    raise SystemExit("NousAgentToolRuntime owner-session capability gate failed.")
runtime_file.write_text(s)

store_file = agent / "ResearchWorkspace.kt"
store_text = store_file.read_text()
start = store_text.find("    @Synchronized\n    fun restoreFromBackup(rawJson: String): Boolean {")
end = store_text.find("    @Synchronized\n    fun save(snapshot: ResearchWorkspaceSnapshot): Boolean {", start)
if start < 0 or end < 0:
    raise SystemExit("ResearchWorkspaceStore restore method boundaries not found.")
restore_method = r'''    @Synchronized
    fun restoreFromBackup(rawJson: String, replaceExisting: Boolean = false): Boolean {
        if (rawJson.isBlank() || rawJson.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) return false
        val existing = loadResult()
        if (existing.status in setOf(
            ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED,
            ResearchWorkspaceLoadStatus.CORRUPT_LEGACY,
            ResearchWorkspaceLoadStatus.MIGRATION_FAILED,
            ResearchWorkspaceLoadStatus.SAVE_FAILED
        )) return false
        val hasExistingRecords = existing.snapshot.projects.isNotEmpty() ||
            existing.snapshot.tasks.isNotEmpty() || existing.snapshot.evidence.isNotEmpty()
        if (hasExistingRecords && !replaceExisting) return false
        val portableRoot = runCatching { JSONObject(rawJson) }.getOrNull() ?: return false
        if (portableRoot.optString("format") != PORTABLE_BACKUP_FORMAT ||
            portableRoot.optInt("schemaVersion", -1) != 1) return false
        val parsedRoot = portableRoot.optJSONObject("snapshot") ?: return false
        val schema = parsedRoot.optInt("schemaVersion", -1)
        val projects = parsedRoot.optJSONArray("projects") ?: return false
        val tasks = parsedRoot.optJSONArray("tasks") ?: return false
        val evidence = parsedRoot.optJSONArray("evidence") ?: return false
        if (schema !in 1..2 || projects.length() > ResearchWorkspacePolicy.MAX_PROJECTS ||
            tasks.length() > ResearchWorkspacePolicy.MAX_TASKS ||
            evidence.length() > ResearchWorkspacePolicy.MAX_EVIDENCE) return false
        val parsed = runCatching { decode(parsedRoot) }.getOrNull() ?: return false
        val normalized = ResearchWorkspacePolicy.normalize(parsed)
        val expected = encode(normalized).toString()
        val encryptedCandidate = runCatching { cipher.encrypt(expected) }.getOrNull()
        if (encryptedCandidate.isNullOrBlank() || encryptedCandidate.length > MAX_CIPHERTEXT_CHARS) return false

        val hadEncrypted = preferences.contains(KEY_ENCRYPTED)
        val previousEncrypted = preferences.getString(KEY_ENCRYPTED, null)
        val hadLegacy = preferences.contains(KEY_LEGACY)
        val previousLegacy = preferences.getString(KEY_LEGACY, null)

        fun rollback(): Boolean {
            val editor = preferences.edit()
            if (hadEncrypted && previousEncrypted != null) editor.putString(KEY_ENCRYPTED, previousEncrypted)
            else editor.remove(KEY_ENCRYPTED)
            if (hadLegacy && previousLegacy != null) editor.putString(KEY_LEGACY, previousLegacy)
            else editor.remove(KEY_LEGACY)
            if (!editor.commit()) {
                lastLoadStatus = ResearchWorkspaceLoadStatus.SAVE_FAILED
                return false
            }
            val restored = loadResult()
            return when {
                hadEncrypted -> restored.status == ResearchWorkspaceLoadStatus.ENCRYPTED &&
                    preferences.getString(KEY_ENCRYPTED, null) == previousEncrypted
                hadLegacy -> restored.status == ResearchWorkspaceLoadStatus.MIGRATED &&
                    preferences.getString(KEY_LEGACY, null) == previousLegacy
                else -> restored.status == ResearchWorkspaceLoadStatus.EMPTY &&
                    !preferences.contains(KEY_ENCRYPTED) && !preferences.contains(KEY_LEGACY)
            }
        }

        val committed = preferences.edit().putString(KEY_ENCRYPTED, encryptedCandidate).remove(KEY_LEGACY).commit()
        if (!committed) {
            rollback()
            return false
        }
        val verified = loadResult()
        if (verified.status == ResearchWorkspaceLoadStatus.ENCRYPTED &&
            ResearchWorkspacePolicy.normalize(verified.snapshot) == normalized) return true
        rollback()
        return false
    }

'''
store_text = store_text[:start] + restore_method + store_text[end:]
store_text = store_text.replace(
    'if (lastLoadStatus in setOf(ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED, ResearchWorkspaceLoadStatus.CORRUPT_LEGACY)) {',
    'if (lastLoadStatus in setOf(ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED, ResearchWorkspaceLoadStatus.CORRUPT_LEGACY, ResearchWorkspaceLoadStatus.MIGRATION_FAILED)) {',
    1
)
store_file.write_text(store_text)

vault_file = app / "SecureKeyVault.kt"
vault_text = vault_file.read_text()
old_sig = '''        restoreAssistantData: Boolean = true,
        restoreConnectorTokens: Boolean = true
    ): Pair<Int, Int> {'''
new_sig = '''        restoreAssistantData: Boolean = true,
        restoreConnectorTokens: Boolean = true,
        restoreResearchWorkspace: Boolean = true,
        replaceExistingResearchWorkspace: Boolean = false
    ): Pair<Int, Int> {'''
if old_sig in vault_text:
    vault_text = vault_text.replace(old_sig, new_sig, 1)
elif 'replaceExistingResearchWorkspace: Boolean = false' not in vault_text:
    raise SystemExit("SecureKeyVault.restoreWorkspaceData signature anchor missing.")
vault_text = vault_text.replace(
    'if (restoreAssistantData && researchSnapshot.isNotBlank()) {',
    'if (restoreResearchWorkspace && researchSnapshot.isNotBlank()) {',
    1
)
vault_text = vault_text.replace(
    '.restoreFromBackup(researchSnapshot)) {',
    '.restoreFromBackup(researchSnapshot, replaceExistingResearchWorkspace)) {',
    1
)
vault_file.write_text(vault_text)

activity_file = app / "MainActivity.kt"
activity_text = activity_file.read_text()
activity_text = activity_text.replace(
    '    var restoreTriggersSelected by remember { mutableStateOf(true) }',
    '    var restoreTriggersSelected by remember { mutableStateOf(true) }\n    var restoreResearchWorkspaceSelected by remember { mutableStateOf(true) }\n    var restoreResearchWorkspaceReplaceConfirmed by remember { mutableStateOf(false) }',
    1
)
activity_text = activity_text.replace(
    'Text("Assistant memory, persona, skills, Research Workspace and safety settings", color = Muted, fontSize = 12.sp)',
    'Text("Assistant memory, persona, skills and safety settings", color = Muted, fontSize = 12.sp)',
    1
)
row_anchor = '''                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreTriggersSelected, onCheckedChange = { restoreTriggersSelected = it })
                            Text("Triggers and pending actions", color = Muted, fontSize = 12.sp)
                        }'''
row_new = row_anchor + '''
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreResearchWorkspaceSelected, onCheckedChange = {
                                restoreResearchWorkspaceSelected = it
                                if (!it) restoreResearchWorkspaceReplaceConfirmed = false
                            })
                            Text("Research Workspace (projects, tasks and evidence)", color = Muted, fontSize = 12.sp)
                        }
                        if (restoreResearchWorkspaceSelected) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = restoreResearchWorkspaceReplaceConfirmed, onCheckedChange = {
                                    restoreResearchWorkspaceReplaceConfirmed = it
                                })
                                Text("Replace existing Research Workspace if it already contains records", color = Muted, fontSize = 11.sp)
                            }
                        }'''
if row_anchor in activity_text:
    activity_text = activity_text.replace(row_anchor, row_new, 1)
elif 'Text("Research Workspace (projects, tasks and evidence)"' not in activity_text:
    raise SystemExit("MainActivity Research Workspace restore UI anchor missing.")

activity_text = activity_text.replace(
    'restoreAssistantDataSelected || restoreTriggersSelected))',
    'restoreAssistantDataSelected || restoreTriggersSelected || restoreResearchWorkspaceSelected))',
    1
)
call_anchor = 'restoreConnectorTokens = restoreCredentialsSelected\n                                    )'
call_new = 'restoreConnectorTokens = restoreCredentialsSelected,\n                                        restoreResearchWorkspace = restoreResearchWorkspaceSelected,\n                                        replaceExistingResearchWorkspace = restoreResearchWorkspaceReplaceConfirmed\n                                    )'
if call_anchor in activity_text:
    activity_text = activity_text.replace(call_anchor, call_new, 1)
elif 'replaceExistingResearchWorkspace = restoreResearchWorkspaceReplaceConfirmed' not in activity_text:
    raise SystemExit("MainActivity restoreWorkspaceData call anchor missing.")
activity_text = activity_text.replace(
    'val researchWorkspaceCount = if (restoreAssistantDataSelected) {',
    'val researchWorkspaceCount = if (restoreResearchWorkspaceSelected) {',
    1
)
activity_text = activity_text.replace(
    'restoreTriggersSelected = true\n',
    'restoreTriggersSelected = true\n                                        restoreResearchWorkspaceSelected = true\n                                        restoreResearchWorkspaceReplaceConfirmed = false\n',
    1
)
activity_text = activity_text.replace(
    'if (restoredChats > 0) chats = store.list()\n                                    vaultPendingRestoreJson = null',
    'if (restoredChats > 0) chats = store.list()\n                                    check(SecureKeyVault.markSystemRestoreCommitted(context)) { "Restore could not be marked committed; recovery will restore the previous data." }\n                                    SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)\n                                    vaultPendingRestoreJson = null',
    1
)
activity_text = activity_text.replace(
    'chats = store.list()\n                                        vaultPendingRestoreJson = null',
    'chats = store.list()\n                                        check(SecureKeyVault.markSystemRestoreCommitted(context)) { "Legacy restore could not be marked committed." }\n                                        SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)\n                                        vaultPendingRestoreJson = null',
    1
)
activity_file.write_text(activity_text)

store_tests = tests / "ResearchWorkspaceStoreTest.kt"
test_text = store_tests.read_text()
if "import org.junit.Assert.assertFalse" not in test_text:
    test_text = test_text.replace(
        "import org.junit.Assert.assertEquals\n",
        "import org.junit.Assert.assertEquals\nimport org.junit.Assert.assertFalse\n",
        1
    )
if "restoreRollsBackPreviousWorkspaceWhenPostCommitReadBackFails" not in test_text:
    test_block = r'''
    @Test fun restoreRollsBackPreviousWorkspaceWhenPostCommitReadBackFails() {
        val preferences = MemorySharedPreferences()
        val stableCipher = TestResearchWorkspaceCipher()
        val original = ResearchWorkspaceSnapshot(
            projects = listOf(ResearchProject("old", "Keep existing workspace", createdAtMillis = 1L))
        )
        val stableStore = ResearchWorkspaceStore(preferences, stableCipher)
        assertTrue(stableStore.save(original))
        val originalCiphertext = preferences.getString("research_workspace_snapshot_encrypted_v2", null)
        val incomingStore = ResearchWorkspaceStore(MemorySharedPreferences(), stableCipher)
        assertTrue(incomingStore.save(ResearchWorkspaceSnapshot(
            projects = listOf(ResearchProject("new", "Incoming workspace", createdAtMillis = 2L))
        )))
        val incoming = incomingStore.exportForBackup()

        val failingReadBackCipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String): String = stableCipher.encrypt(plaintext)
            override fun decrypt(ciphertext: String): String {
                if (preferences.getString("research_workspace_snapshot_encrypted_v2", null) != originalCiphertext) {
                    throw IllegalStateException("Forced post-commit verification failure.")
                }
                return stableCipher.decrypt(ciphertext)
            }
        }
        val restoringStore = ResearchWorkspaceStore(preferences, failingReadBackCipher)
        assertFalse(restoringStore.restoreFromBackup(incoming, replaceExisting = true))
        assertEquals(originalCiphertext, preferences.getString("research_workspace_snapshot_encrypted_v2", null))
        assertEquals(original, ResearchWorkspaceStore(preferences, stableCipher).load())
    }
'''
    marker = "\n}\n\nprivate class TestResearchWorkspaceCipher"
    if marker not in test_text:
        raise SystemExit("ResearchWorkspaceStoreTest insertion point missing.")
    test_text = test_text.replace(marker, "\n" + test_block + marker, 1)
store_tests.write_text(test_text)


# Capture and restore all app-owned restore categories if a later category fails.
vault_text = vault_file.read_text()
rollback_block = r'''
    data class SystemRestoreRollbackSnapshot(
        val preferenceFiles: Map<String, Map<String, Any?>>,
        val conversationIds: Set<String>
    )

    private const val RESTORE_JOURNAL_FILENAME = "nous_restore_transaction_v1.enc"
    private const val RESTORE_JOURNAL_COMMIT_FILENAME = "nous_restore_transaction_v1.committed"
    private const val RESTORE_JOURNAL_PURPOSE = "system_restore_transaction_v1"
    private const val MAX_RESTORE_JOURNAL_BYTES = 8 * 1024 * 1024

    private val RESTORE_ROLLBACK_PREFERENCE_FILES = listOf(
        "aether_settings",
        "nous_skill_packs_v1",
        "nous_deep_control_guard_v1",
        "nous_assistant_persona",
        "nous_persistent_memory",
        "nous_triggers_v1",
        "nous_research_workspace"
    )

    private fun restoreJournalFile(context: Context) =
        java.io.File(context.noBackupFilesDir, RESTORE_JOURNAL_FILENAME)

    private fun restoreJournalCommitFile(context: Context) =
        java.io.File(context.noBackupFilesDir, RESTORE_JOURNAL_COMMIT_FILENAME)

    private fun encodeRestoreRollbackSnapshot(snapshot: SystemRestoreRollbackSnapshot): String {
        val preferenceFiles = JSONObject()
        snapshot.preferenceFiles.forEach { (fileName, values) ->
            val fileObject = JSONObject()
            values.forEach { (key, value) ->
                val entry = JSONObject()
                when (value) {
                    is String -> { entry.put("type", "string"); entry.put("value", value) }
                    is Boolean -> { entry.put("type", "boolean"); entry.put("value", value) }
                    is Int -> { entry.put("type", "int"); entry.put("value", value) }
                    is Long -> { entry.put("type", "long"); entry.put("value", value) }
                    is Float -> { entry.put("type", "float"); entry.put("value", value.toDouble()) }
                    is Set<*> -> {
                        entry.put("type", "string_set")
                        entry.put("value", JSONArray(value.filterIsInstance<String>()))
                    }
                    else -> throw IllegalArgumentException("Unsupported preference value in restore journal: $fileName/$key")
                }
                fileObject.put(key, entry)
            }
            preferenceFiles.put(fileName, fileObject)
        }
        return JSONObject()
            .put("schemaVersion", 1)
            .put("preferenceFiles", preferenceFiles)
            .put("conversationIds", JSONArray(snapshot.conversationIds.toList()))
            .toString()
    }

    private fun decodeRestoreRollbackSnapshot(raw: String): SystemRestoreRollbackSnapshot {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_RESTORE_JOURNAL_BYTES) {
            "Restore journal exceeds the supported size."
        }
        val root = JSONObject(raw)
        require(root.optInt("schemaVersion", -1) == 1) { "Unsupported restore journal version." }
        val fileObject = root.optJSONObject("preferenceFiles")
            ?: throw IllegalArgumentException("Restore journal is missing preference snapshots.")
        val allowedFiles = RESTORE_ROLLBACK_PREFERENCE_FILES.toSet()
        val preferenceFiles = linkedMapOf<String, Map<String, Any?>>()
        val fileKeys = fileObject.keys()
        while (fileKeys.hasNext()) {
            val fileName = fileKeys.next()
            require(fileName in allowedFiles) { "Restore journal contains an unexpected preference file." }
            val valuesObject = fileObject.optJSONObject(fileName)
                ?: throw IllegalArgumentException("Restore journal preference file is malformed.")
            val values = linkedMapOf<String, Any?>()
            val keys = valuesObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val entry = valuesObject.optJSONObject(key)
                    ?: throw IllegalArgumentException("Restore journal preference entry is malformed.")
                val value = when (entry.optString("type")) {
                    "string" -> entry.getString("value")
                    "boolean" -> entry.getBoolean("value")
                    "int" -> entry.getInt("value")
                    "long" -> entry.getLong("value")
                    "float" -> entry.getDouble("value").toFloat()
                    "string_set" -> {
                        val array = entry.optJSONArray("value")
                            ?: throw IllegalArgumentException("Restore journal string set is malformed.")
                        (0 until array.length()).map { array.getString(it) }.toSet()
                    }
                    else -> throw IllegalArgumentException("Restore journal contains an unknown value type.")
                }
                values[key] = value
            }
            preferenceFiles[fileName] = values
        }
        val ids = root.optJSONArray("conversationIds")
            ?: throw IllegalArgumentException("Restore journal is missing conversation identifiers.")
        val conversationIds = (0 until ids.length()).map { ids.getString(it) }.toSet()
        require(conversationIds.all { com.aetherai.app.data.NousSecurityHardening.isValidConversationId(it) }) {
            "Restore journal contains an invalid conversation identifier."
        }
        return SystemRestoreRollbackSnapshot(preferenceFiles, conversationIds)
    }

    fun captureSystemRestoreRollbackSnapshot(
        context: Context,
        store: ConversationStore
    ): SystemRestoreRollbackSnapshot {
        val journal = restoreJournalFile(context)
        val commitMarker = restoreJournalCommitFile(context)
        check(!journal.exists() && !commitMarker.exists()) {
            "An earlier restore transaction still needs recovery before another restore can start."
        }
        val snapshots = RESTORE_ROLLBACK_PREFERENCE_FILES.associateWith { fileName ->
            context.getSharedPreferences(fileName, Context.MODE_PRIVATE).all.mapValues { (_, value) ->
                if (value is Set<*>) value.filterIsInstance<String>().toSet() else value
            }
        }
        val snapshot = SystemRestoreRollbackSnapshot(
            preferenceFiles = snapshots,
            conversationIds = store.list().map { it.id }.toSet()
        )
        val encrypted = encryptLocalData(context, RESTORE_JOURNAL_PURPOSE, encodeRestoreRollbackSnapshot(snapshot))
        val temporary = java.io.File(context.noBackupFilesDir, "$RESTORE_JOURNAL_FILENAME.tmp")
        java.io.FileOutputStream(temporary).use { stream ->
            stream.write(encrypted.toByteArray(Charsets.UTF_8))
            stream.fd.sync()
        }
        check(temporary.renameTo(journal)) { "Could not atomically persist the secure restore journal." }
        return snapshot
    }

    fun markSystemRestoreCommitted(context: Context): Boolean = runCatching {
        check(restoreJournalFile(context).exists()) { "Restore journal is missing." }
        val marker = restoreJournalCommitFile(context)
        val temporary = java.io.File(context.noBackupFilesDir, "$RESTORE_JOURNAL_COMMIT_FILENAME.tmp")
        java.io.FileOutputStream(temporary).use { stream ->
            stream.write("COMMITTED".toByteArray(Charsets.UTF_8))
            stream.fd.sync()
        }
        check(temporary.renameTo(marker)) { "Could not atomically commit the restore journal." }
        true
    }.getOrDefault(false)

    fun clearSystemRestoreRollbackSnapshot(context: Context): Boolean {
        val journal = restoreJournalFile(context)
        val marker = restoreJournalCommitFile(context)
        // A valid commit marker must survive if the journal cannot be deleted.
        // Otherwise a later launch could mistake a committed restore for an interrupted one.
        val journalDeleted = !journal.exists() || journal.delete()
        if (!journalDeleted) return false
        val markerDeleted = !marker.exists() || marker.delete()
        return markerDeleted
    }

    fun recoverPendingSystemRestore(context: Context, store: ConversationStore): String? {
        val journal = restoreJournalFile(context)
        val marker = restoreJournalCommitFile(context)
        if (marker.exists() && runCatching { marker.readText() == "COMMITTED" }.getOrDefault(false)) {
            clearSystemRestoreRollbackSnapshot(context)
            return null
        }
        if (!journal.exists()) return null
        return runCatching {
            require(journal.length() <= 16L * 1024L * 1024L) { "Restore journal file exceeds the supported size." }
            val encrypted = journal.readText()
            val raw = decryptLocalData(context, RESTORE_JOURNAL_PURPOSE, encrypted)
            val snapshot = decodeRestoreRollbackSnapshot(raw)
            val failures = rollbackSystemRestore(context, store, snapshot)
            if (failures.isEmpty()) "An interrupted system restore was safely rolled back to the previous data."
            else "An interrupted system restore could not be fully rolled back: " + failures.joinToString(", ") + "."
        }.getOrElse {
            "An interrupted system restore needs recovery, but the secure rollback journal could not be opened: " + (it.message ?: "secure storage unavailable") + "."
        }
    }

    fun rollbackSystemRestore(
        context: Context,
        store: ConversationStore,
        snapshot: SystemRestoreRollbackSnapshot
    ): List<String> {
        val failures = mutableListOf<String>()
        for ((fileName, values) in snapshot.preferenceFiles) {
            runCatching {
                val editor = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit().clear()
                values.forEach { (key, value) ->
                    when (value) {
                        is String -> editor.putString(key, value)
                        is Boolean -> editor.putBoolean(key, value)
                        is Int -> editor.putInt(key, value)
                        is Long -> editor.putLong(key, value)
                        is Float -> editor.putFloat(key, value)
                        is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                    }
                }
                check(editor.commit()) { "Could not restore preference file $fileName." }
            }.onFailure { failures += fileName }
        }
        runCatching {
            val addedIds = store.list().map { it.id }.filterNot { it in snapshot.conversationIds }.toSet()
            addedIds.forEach { store.delete(it) }
            check(store.list().none { it.id in addedIds }) { "New conversations could not be removed during restore rollback." }
        }.onFailure { failures += "conversation_history" }
        if (failures.isEmpty() && !clearSystemRestoreRollbackSnapshot(context)) {
            failures += "restore_journal_cleanup"
        }
        return failures
    }
'''
markerVault = '    private const val PREF_VAULT_URI = "persistent_vault_backup_uri"'
if 'data class SystemRestoreRollbackSnapshot(' not in vault_text:
    if markerVault not in vault_text: raise SystemExit("SecureKeyVault rollback helper insertion point missing.")
    vault_text = vault_text.replace(markerVault, rollback_block + "\n" + markerVault, 1)
vault_file.write_text(vault_text)

# Keep the encrypted rollback journal bounded but large enough for all selected categories.
vault_text = vault_file.read_text()
vault_text = vault_text.replace(
    'val maxBytes = if (purpose == "research_workspace_v2") 1_500_000 else 128 * 1024',
    'val maxBytes = when (purpose) { "research_workspace_v2" -> 1_500_000; "system_restore_transaction_v1" -> 8 * 1024 * 1024; else -> 128 * 1024 }'
)
vault_text = vault_text.replace(
    'val maxCiphertextChars = if (purpose == "research_workspace_v2") 2_500_000 else 200_000',
    'val maxCiphertextChars = when (purpose) { "research_workspace_v2" -> 2_500_000; "system_restore_transaction_v1" -> 16 * 1024 * 1024; else -> 200_000 }'
)
if 'system_restore_transaction_v1" -> 8 * 1024 * 1024' not in vault_text or 'system_restore_transaction_v1" -> 16 * 1024 * 1024' not in vault_text:
    raise SystemExit("SecureKeyVault encrypted journal size bounds did not apply.")
vault_file.write_text(vault_text)

# Verify trigger and connector persistence instead of counting silent writes as success.
vault_text = vault_file.read_text()
vault_text = vault_text.replace(
    '            com.aetherai.app.data.NousTriggerEngine.saveRules(context, rules)',
    '            com.aetherai.app.data.NousTriggerEngine.saveRules(context, rules)\n            check(com.aetherai.app.data.NousTriggerEngine.loadRules(context) == rules) { "Restored trigger rules could not be verified." }',
    1
)
vault_text = vault_text.replace(
    '            com.aetherai.app.data.NousTriggerEngine.savePendingActions(context, pending)',
    '            com.aetherai.app.data.NousTriggerEngine.savePendingActions(context, pending)\n            check(com.aetherai.app.data.NousTriggerEngine.loadPendingActions(context) == pending.takeLast(25)) { "Restored pending trigger actions could not be verified." }',
    1
)
vault_text = vault_text.replace(
    'if (token.isNotBlank()) com.aetherai.app.data.NousSkillPackEngine.saveConnectorToken(context, connectorId, token)',
    'if (token.isNotBlank()) {\n                    com.aetherai.app.data.NousSkillPackEngine.saveConnectorToken(context, connectorId, token)\n                    check(com.aetherai.app.data.NousSkillPackEngine.loadConnectorToken(context, connectorId) == token) { "Connector credential $connectorId could not be verified after restore." }\n                }',
    1
)
vault_file.write_text(vault_text)

ui_snapshot = r'''package com.aetherai.app

import com.aetherai.app.data.LinkedProviderAccount

data class VaultRestoreUiSnapshot(
    val providerKeys: Map<String, String>,
    val linkedAccounts: Map<String, LinkedProviderAccount>,
    val selectedProvider: String,
    val providerModels: Map<String, String>,
    val customEndpointUrl: String,
    val upgradeServiceUrl: String,
    val instructions: String,
    val voiceStyle: String,
    val attitudeStyle: String,
    val personalityPreset: String,
    val responseStyle: String,
    val proactiveFollowUps: Boolean,
    val allowAdultContent: Boolean,
    val tipsEnabled: Boolean,
    val webSearch: Boolean,
    val freeOnlyMode: Boolean,
    val automaticFallback: Boolean,
    val allowPaidApi: Boolean,
    val fallbackOrder: List<String>,
    val themeMode: String,
    val textScale: Float,
    val accentColor: String
)
'''
ui_snapshot_file = app / "VaultRestoreUiSnapshot.kt"
if not ui_snapshot_file.exists():
    ui_snapshot_file.write_text(ui_snapshot)

rollback_test = r'''package com.aetherai.app

import android.content.Context
import com.aetherai.app.data.ChatMessage
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.junit.rules.TemporaryFolder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SystemRestoreTransactionTest {
    @get:Rule val tmp = TemporaryFolder()

    @After fun cleanup() {
        SecureKeyVault.clearSystemRestoreRollbackSnapshot(RuntimeEnvironment.getApplication())
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        prefs.edit().remove("build236_restore_rollback_test")
            .remove("build236_restore_rollback_test_set")
            .remove("build236_restore_crash_test")
            .remove("build236_restore_commit_test").commit()
    }

    @Test fun rollbackRestoresExactPreferencesAndRemovesOnlyNewConversations() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_rollback_test"
        val setMarker = "build236_restore_rollback_test_set"
        prefs.edit().remove(marker).remove(setMarker).commit()
        val store = ConversationStore(tmp.root)
        val existingId = store.newId()
        store.save(existingId, listOf(ChatMessage(text = "Existing owner conversation", fromUser = true)))
        val snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(marker, "mutated").putStringSet(setMarker, setOf("new")).commit()
        val addedId = store.newId()
        store.save(addedId, listOf(ChatMessage(text = "New imported conversation", fromUser = true)))
        val failures = SecureKeyVault.rollbackSystemRestore(context, store, snapshot)
        assertTrue("Rollback failures: $failures", failures.isEmpty())
        assertFalse(prefs.contains(marker))
        assertFalse(prefs.contains(setMarker))
        assertEquals(listOf(existingId), store.list().map { it.id })
        assertEquals("Existing owner conversation", store.load(existingId).single().text)
    }

    @Test fun startupRecoveryRollsBackInterruptedRestore() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_crash_test"
        prefs.edit().remove(marker).commit()
        val store = ConversationStore(tmp.newFolder("crash-recovery"))
        SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(marker, "partially-restored").commit()
        val notice = SecureKeyVault.recoverPendingSystemRestore(context, store)
        assertTrue(notice?.contains("safely rolled back") == true)
        assertFalse(prefs.contains(marker))
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
    }

    @Test fun committedRestoreJournalIsCleanedWithoutRollingBackSuccessfulData() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_commit_test"
        prefs.edit().remove(marker).commit()
        val store = ConversationStore(tmp.newFolder("committed-recovery"))
        SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(marker, "restored").commit()
        assertTrue(SecureKeyVault.markSystemRestoreCommitted(context))
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertEquals("restored", prefs.getString(marker, null))
    }

    @Test fun committedRestoreKeepsCommitMarkerWhenJournalCleanupFails() {
        val context = RuntimeEnvironment.getApplication() as Context
        val store = ConversationStore(tmp.newFolder("committed-cleanup-failure"))
        SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        assertTrue(SecureKeyVault.markSystemRestoreCommitted(context))
        val journal = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.enc")
        val marker = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.committed")
        assertTrue(journal.delete())
        assertTrue(journal.mkdir())
        val blocker = java.io.File(journal, "blocker")
        blocker.writeText("keep journal undeletable")
        assertFalse(SecureKeyVault.clearSystemRestoreRollbackSnapshot(context))
        assertTrue(marker.exists())
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertTrue(marker.exists())
        assertTrue(blocker.delete())
        assertTrue(journal.delete())
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertFalse(marker.exists())
    }
}
'''
rollback_test_file = root / "app/src/test/java/com/aetherai/app/SystemRestoreTransactionTest.kt"
if not rollback_test_file.exists():
    rollback_test_file.write_text(rollback_test)

activity_text = activity_file.read_text()
activity_text = activity_text.replace(
    '        val store = ConversationStore(filesDir) { ownerDataGate.canAccessOwnerData() }',
    '        val store = ConversationStore(filesDir) { ownerDataGate.canAccessOwnerData() }\n        runCatching { SecureKeyVault.recoverPendingSystemRestore(this, store) }.getOrNull()?.let { notice ->\n            android.widget.Toast.makeText(this, notice, android.widget.Toast.LENGTH_LONG).show()\n        }',
    1
)
click_anchor = '''                            onClick = {
                                runCatching {'''
click_new = '''                            onClick = {
                                val rollbackStorageSnapshot = runCatching {
                                    SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
                                }.getOrElse {
                                    vaultStatusMsg = "Restore was not started because a secure rollback journal could not be prepared: " + (it.message ?: "secure storage unavailable")
                                    return@Button
                                }
                                val rollbackUiSnapshot = VaultRestoreUiSnapshot(
                                    providerKeys, linkedAccounts, selectedProvider, providerModels,
                                    customEndpointUrl, upgradeServiceUrl, instructions, voiceStyle,
                                    attitudeStyle, personalityPreset, responseStyle, proactiveFollowUps,
                                    allowAdultContent, tipsEnabled, webSearch, freeOnlyMode,
                                    automaticFallback, allowPaidApi, fallbackOrder, themeMode,
                                    textScale, accentColor
                                )
                                var restoreMutationStarted = false
                                runCatching {'''
if click_anchor in activity_text:
    activity_text = activity_text.replace(click_anchor, click_new, 1)
elif 'val rollbackStorageSnapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)' not in activity_text:
    raise SystemExit("MainActivity restore click rollback boundary anchor missing.")

activity_text = activity_text.replace(
    'val legacyChats = if (restoreConversationsSelected)',
    'restoreMutationStarted = true\n                                        val legacyChats = if (restoreConversationsSelected)',
    1
)
activity_text = activity_text.replace(
    'val mergedKeys = providerKeys + cleanRestoredKeys\n                                    providerKeys = mergedKeys',
    'val mergedKeys = providerKeys + cleanRestoredKeys\n                                    restoreMutationStarted = true\n                                    providerKeys = mergedKeys',
    1
)
old_failure = '''                                }.onFailure {
                                    vaultStatusMsg = it.message ?: "Failed to decrypt backup."
                                }'''
new_failure = '''                                }.onFailure { failure ->
                                    if (restoreMutationStarted) {
                                        val rollbackFailures = SecureKeyVault.rollbackSystemRestore(context, store, rollbackStorageSnapshot)
                                        providerKeys = rollbackUiSnapshot.providerKeys
                                        linkedAccounts = rollbackUiSnapshot.linkedAccounts
                                        selectedProvider = rollbackUiSnapshot.selectedProvider
                                        providerModels = rollbackUiSnapshot.providerModels
                                        customEndpointUrl = rollbackUiSnapshot.customEndpointUrl
                                        upgradeServiceUrl = rollbackUiSnapshot.upgradeServiceUrl
                                        instructions = rollbackUiSnapshot.instructions
                                        voiceStyle = rollbackUiSnapshot.voiceStyle
                                        attitudeStyle = rollbackUiSnapshot.attitudeStyle
                                        personalityPreset = rollbackUiSnapshot.personalityPreset
                                        responseStyle = rollbackUiSnapshot.responseStyle
                                        proactiveFollowUps = rollbackUiSnapshot.proactiveFollowUps
                                        allowAdultContent = rollbackUiSnapshot.allowAdultContent
                                        tipsEnabled = rollbackUiSnapshot.tipsEnabled
                                        webSearch = rollbackUiSnapshot.webSearch
                                        freeOnlyMode = rollbackUiSnapshot.freeOnlyMode
                                        automaticFallback = rollbackUiSnapshot.automaticFallback
                                        allowPaidApi = rollbackUiSnapshot.allowPaidApi
                                        fallbackOrder = rollbackUiSnapshot.fallbackOrder
                                        themeMode = rollbackUiSnapshot.themeMode
                                        textScale = rollbackUiSnapshot.textScale
                                        accentColor = rollbackUiSnapshot.accentColor
                                        onAppearanceChanged(rollbackUiSnapshot.themeMode, rollbackUiSnapshot.textScale, rollbackUiSnapshot.accentColor)
                                        chats = store.list()
                                        vaultStatusMsg = if (rollbackFailures.isEmpty()) {
                                            "Restore failed; all selected categories were rolled back to their previous state. " + (failure.message ?: "")
                                        } else {
                                            "Restore failed and rollback was incomplete for: " + rollbackFailures.joinToString(", ") + ". Do not assume the previous state is fully restored. " + (failure.message ?: "")
                                        }
                                    } else {
                                        SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)
                                        vaultStatusMsg = failure.message ?: "Failed to decrypt backup."
                                    }
                                }'''
if old_failure in activity_text:
    activity_text = activity_text.replace(old_failure, new_failure, 1)
elif 'all selected categories were rolled back' not in activity_text:
    raise SystemExit("MainActivity restore failure handler anchor missing.")

activity_text = activity_text.replace(
    '                                    }.apply()\n                                    val chatReport = if (restoreConversationsSelected)',
    '                                    }.commit().also { check(it) { "Restored settings could not be committed." } }\n                                    val chatReport = if (restoreConversationsSelected)',
    1
)
activity_text = activity_text.replace(
    'restoreAssistantDataSelected || restoreTriggersSelected))',
    'restoreAssistantDataSelected || restoreTriggersSelected || restoreResearchWorkspaceSelected))',
    1
)
activity_file.write_text(activity_text)

print("Build240 multi-category restore rollback, state restoration and per-category persistence verification applied.")

print("Build240 exact-scope capability gates and transactional workspace restore hardening applied.")
