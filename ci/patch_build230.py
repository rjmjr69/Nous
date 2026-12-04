#!/usr/bin/env python3
"""Apply Build230 least-privilege capability requirements to the verified Build229 source."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
main = root / "app/src/main/java/com/aetherai/app"
tests = root / "app/src/test/java/com/aetherai/app"
gradle = root / "app/build.gradle.kts"
registry = main / "agent/AgentToolRegistry.kt"
schema = main / "agent/AgentToolSchemaBuilder.kt"
runtime = main / "agent/NousAgentToolRuntime.kt"

for path in (gradle, registry, schema, runtime):
    if not path.is_file():
        raise SystemExit(f"Required Build229 source missing: {path}")

version = gradle.read_text()
if 'versionCode = 230' in version and 'versionName = "1.10.184"' in version:
    if (main / "agent/AgentCapabilityPolicy.kt").is_file():
        print("Build230 is already applied.")
        raise SystemExit(0)
if 'versionCode = 229' not in version or 'versionName = "1.10.183"' not in version:
    raise SystemExit("Expected Build229 source (1.10.183 / 229); refusing unknown baseline.")

policy_source = r'''package com.aetherai.app.agent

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

/**
 * Validates least-privilege tool declarations and evaluates only exact owner-granted scopes.
 * Wildcards, broad super-scopes, empty rationales and unbounded declarations fail closed.
 */
object AgentCapabilityPolicy {
    const val MAX_REQUIREMENTS = 16
    private val scopePattern = Regex("[a-z][a-z0-9_.-]{1,63}")
    private val forbiddenBroadScopes = setOf("all", "owner", "admin", "root", "system", "*", "device")

    fun validate(requirements: List<AgentCapabilityRequirement>): AgentCapabilityEvaluation {
        if (requirements.size > MAX_REQUIREMENTS) {
            return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Too many capability requirements.")
        }
        if (requirements.map { it.scope }.distinct().size != requirements.size) {
            return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Duplicate capability scopes are not allowed.")
        }
        for (requirement in requirements) {
            val scope = requirement.scope.trim()
            if (!scopePattern.matches(scope) || scope in forbiddenBroadScopes || scope.contains("*")) {
                return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Capability scope is invalid or too broad.")
            }
            if (requirement.rationale.trim().length !in 12..240) {
                return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Every capability needs a specific owner-facing rationale.")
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
        else AgentCapabilityEvaluation(AgentCapabilityDecision.NEEDS_OWNER_PERMISSION, missing, "The owner has not granted every required capability.")
    }
}
'''
policy_file = main / "agent/AgentCapabilityPolicy.kt"
policy_file.write_text(policy_source)

test_source = r'''package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentCapabilityPolicyTest {
    @Test fun exactGrantedScopesAreAccepted() {
        val requirements = listOf(
            AgentCapabilityRequirement("web.public_read", "Retrieve public web pages for this task.", AgentDataSensitivity.PUBLIC),
            AgentCapabilityRequirement("files.read_selected", "Read only files selected by the owner.", AgentDataSensitivity.PERSONAL)
        )
        val result = AgentCapabilityPolicy.evaluate(requirements) { it == "web.public_read" || it == "files.read_selected" }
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
            val result = AgentCapabilityPolicy.validate(listOf(AgentCapabilityRequirement(scope, "This broad scope must not be accepted.")))
            assertEquals(scope, AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, result.decision)
        }
    }

    @Test fun missingRationaleAndDuplicateScopesFailClosed() {
        assertEquals(
            AgentCapabilityDecision.DENY_INVALID_REQUIREMENT,
            AgentCapabilityPolicy.validate(listOf(AgentCapabilityRequirement("files.read", "short"))).decision
        )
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
(tests / "agent/AgentCapabilityPolicyTest.kt").write_text(test_source)

s = registry.read_text()
old = '    val capabilityTags: Set<String> = emptySet(),\n    val targetArgument: String? = null,'
new = '    val capabilityTags: Set<String> = emptySet(),\n    val capabilityRequirements: List<AgentCapabilityRequirement> = emptyList(),\n    val targetArgument: String? = null,'
if old in s:
    s = s.replace(old, new, 1)
elif 'val capabilityRequirements: List<AgentCapabilityRequirement>' not in s:
    raise SystemExit("AgentToolSpec capabilityTags insertion anchor missing.")
anchor = '        require(description.isNotBlank()) { "Tool descriptions cannot be blank." }\n'
if 'AgentCapabilityPolicy.validate(capabilityRequirements)' not in s:
    s = s.replace(anchor, anchor + '        require(AgentCapabilityPolicy.validate(capabilityRequirements).decision != AgentCapabilityDecision.DENY_INVALID_REQUIREMENT) { "Tool capability requirements must be narrow and justified." }\n', 1)
# Add exact-grant callback without breaking trailing-lambda call sites.
old = '    private val isPaidUseAuthorized: (String) -> Boolean = { false },\n    private val isOwnerSessionActive: (String) -> Boolean'
new = '    private val isPaidUseAuthorized: (String) -> Boolean = { false },\n    private val hasCapabilityGrant: (String, String) -> Boolean = { _, _ -> false },\n    private val isOwnerSessionActive: (String) -> Boolean'
if old in s:
    s = s.replace(old, new, 1)
elif 'private val hasCapabilityGrant:' not in s:
    raise SystemExit("AgentToolRegistry constructor anchor missing.")
old = '    @Synchronized fun isExecutable(name: String): Boolean {\n        val registration = registrations[name] ?: return false\n        return registration.spec.availability == AgentToolAvailability.AVAILABLE && registration.handler != null\n    }'
new = '''    @Synchronized fun isExecutable(name: String): Boolean {
        val registration = registrations[name] ?: return false
        return registration.spec.availability == AgentToolAvailability.AVAILABLE &&
            registration.handler != null && registration.spec.capabilityRequirements.isEmpty()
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
# Gate execution immediately after resolving the registered spec.
anchor = '        val spec = registration.spec\n        if (spec.availability != AgentToolAvailability.AVAILABLE || registration.handler == null) {'
replacement = '''        val spec = registration.spec
        val capabilityEvaluation = AgentCapabilityPolicy.evaluate(spec.capabilityRequirements) { scope ->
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
        if (spec.availability != AgentToolAvailability.AVAILABLE || registration.handler == null) {'''
if anchor in s:
    s = s.replace(anchor, replacement, 1)
elif 'val capabilityEvaluation = AgentCapabilityPolicy.evaluate(spec.capabilityRequirements)' not in s:
    raise SystemExit("AgentToolRegistry execute gate anchor missing.")
registry.write_text(s)

s = schema.read_text()
s = s.replace(
    '    fun executableReadOnlyDefinitions(registry: AgentToolRegistry): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { it.risk == AgentActionRisk.READ_ONLY && registry.isExecutable(it.name) }',
    '    fun executableReadOnlyDefinitions(registry: AgentToolRegistry, ownerSessionId: String = ""): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { it.risk == AgentActionRisk.READ_ONLY && registry.isExecutableForOwner(it.name, ownerSessionId) }'
)
s = s.replace(
    '    fun executableDefinitions(registry: AgentToolRegistry): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { registry.isExecutable(it.name) }',
    '    fun executableDefinitions(registry: AgentToolRegistry, ownerSessionId: String = ""): List<ProviderToolDefinition> =\n        registry.listTools()\n            .filter { registry.isExecutableForOwner(it.name, ownerSessionId) }'
)
if 'ownerSessionId: String = ""' not in s:
    raise SystemExit("AgentToolSchemaBuilder capability-aware filter update failed.")
schema.write_text(s)

s = runtime.read_text()
s = s.replace('registry.isExecutable(call.name)', 'registry.isExecutableForOwner(call.name, expectedOwnerSessionId)')
s = s.replace('AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)', 'AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry, currentOwnerSessionId())')
if 'isExecutableForOwner(call.name, expectedOwnerSessionId)' not in s or 'executableReadOnlyDefinitions(registry, currentOwnerSessionId())' not in s:
    raise SystemExit("NousAgentToolRuntime did not apply owner capability filtering.")
runtime.write_text(s)

version = version.replace('versionCode = 229', 'versionCode = 230', 1).replace('versionName = "1.10.183"', 'versionName = "1.10.184"', 1)
gradle.write_text(version)
print("Build230 exact-scope capability requirements, owner-grant gate, tool-advertisement filter and tests applied.")
