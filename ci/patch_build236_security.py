#!/usr/bin/env python3
"""Build236 exact-scope host authorization and transactional workspace restore hardening."""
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
        raise SystemExit(f"Build236 required source missing: {path}")
version = gradle.read_text()
if "versionCode = 236" not in version or 'versionName = "1.10.190"' not in version:
    raise SystemExit("Build236 security patch requires versionCode 236 / 1.10.190.")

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
                "Owner permission required: \${capabilityEvaluation.missingScopes.joinToString(", ")}."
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
activity_file.write_text(activity_text)

store_tests = tests / "ResearchWorkspaceStoreTest.kt"
test_text = store_tests.read_text()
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

print("Build236 exact-scope capability gates and transactional workspace restore hardening applied.")
