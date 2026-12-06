package com.aetherai.app.agent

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
