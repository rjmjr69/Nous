package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class A2aAgentCardPolicyTest {
    private fun card(
        endpoint: String = "https://agent.example.com/a2a/v1",
        binding: String = "JSONRPC",
        protocolVersion: String = "1.0",
        skillsJson: String = """[{"id":"research","name":"Research","description":"Find and summarize public sources","tags":["research","web"]}]""",
        securitySchemesJson: String = """{"oauth":{"openIdConnectSecurityScheme":{"openIdConnectUrl":"https://agent.example.com/.well-known/openid-configuration"}}}""",
        securityRequirementsJson: String = """[{"schemes":{"oauth":{"list":["openid","profile"]}}}]""",
        capabilitiesField: String = """"capabilities":{"streaming":true,"pushNotifications":false},""",
        defaultInputModesField: String = """"defaultInputModes":["text/plain"],"""
    ) = """
        {
          "name": "Research Agent",
          "description": "Summarizes public documentation",
          "version": "1.2.0",
          "provider": {"organization": "Example Labs"},
          "supportedInterfaces": [
            {"url": "$endpoint", "protocolBinding": "$binding", "protocolVersion": "$protocolVersion"}
          ],
          $capabilitiesField
          "securitySchemes": $securitySchemesJson,
          "securityRequirements": $securityRequirementsJson,
          $defaultInputModesField
          "defaultOutputModes": ["text/plain", "application/json"],
          "skills": $skillsJson
        }
    """.trimIndent()

    private val cardUrl = "https://agent.example.com/.well-known/agent-card.json"

    @Test
    fun parsesSupportedCardAsMetadataWithoutExecutionOrCostAuthorization() {
        val profile = A2aAgentCardPolicy.parsePublicAgentCard(card(), cardUrl)

        assertEquals("Research Agent", profile.name)
        assertEquals("Summarizes public documentation", profile.description)
        assertEquals("1.2.0", profile.version)
        assertEquals("Example Labs", profile.providerOrganization)
        assertEquals("JSONRPC", profile.selectedInterface.protocolBinding)
        assertEquals("1.0", profile.selectedInterface.protocolVersion)
        assertEquals("research", profile.skills.single().id)
        assertEquals(listOf("text/plain"), profile.defaultInputModes)
        assertEquals(listOf("text/plain", "application/json"), profile.defaultOutputModes)
        assertTrue(profile.supportsStreaming)
        assertFalse(profile.supportsPushNotifications)
        assertTrue(profile.requiresAuthentication)
        assertEquals("openIdConnectSecurityScheme", profile.advertisedSecuritySchemeTypes["oauth"])
        assertFalse(profile.costIsVerifiedFree)
        assertFalse(profile.executionAuthorized)
        assertEquals(64, profile.cardSha256.length)
    }

    @Test
    fun rejectsCardLargerThanBound() {
        val oversized = card().dropLast(1) + ", \"padding\": \"" +
            "x".repeat(A2aAgentCardPolicy.MAX_CARD_BYTES) + "\"}"
        val error = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(oversized, cardUrl)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun rejectsIpv4Ipv6AndNumericHostLiterals() {
        listOf(
            "https://127.0.0.1/.well-known/agent-card.json",
            "https://[::1]/.well-known/agent-card.json",
            "https://2130706433/.well-known/agent-card.json"
        ).forEach { url ->
            val error = runCatching { A2aAgentCardPolicy.validatePublicCardUrl(url) }.exceptionOrNull()
            assertTrue("Expected IP literal to be rejected: $url", error is IllegalArgumentException)
        }
    }

    @Test
    fun rejectsNonHttpsCardUrl() {
        val error = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(card(), "http://agent.example.com/.well-known/agent-card.json")
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun rejectsNonHttpsAgentInterface() {
        val error = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(card(endpoint = "http://agent.example.com/a2a/v1"), cardUrl)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun rejectsCrossOriginAgentInterface() {
        val error = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(card(endpoint = "https://other.example.com/a2a/v1"), cardUrl)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun rejectsCredentialQueryAndFragmentInInterfaceUrl() {
        listOf(
            "https://user:secret@agent.example.com/a2a/v1",
            "https://agent.example.com/a2a/v1?token=secret",
            "https://agent.example.com/a2a/v1#fragment"
        ).forEach { endpoint ->
            val error = runCatching {
                A2aAgentCardPolicy.parsePublicAgentCard(card(endpoint = endpoint), cardUrl)
            }.exceptionOrNull()
            assertTrue("Expected endpoint to be rejected: $endpoint", error is IllegalArgumentException)
        }
    }

    @Test
    fun rejectsUnsupportedProtocolBindingOrVersion() {
        listOf(card(binding = "GRPC"), card(protocolVersion = "0.3")).forEach { unsupported ->
            val error = runCatching {
                A2aAgentCardPolicy.parsePublicAgentCard(unsupported, cardUrl)
            }.exceptionOrNull()
            assertTrue(error is IllegalArgumentException)
        }
    }

    @Test
    fun rejectsDuplicateSkillIds() {
        val duplicate = card(skillsJson = """[
            {"id":"research","name":"Research","description":"One","tags":["research"]},
            {"id":"research","name":"Second","description":"Two","tags":["research"]}
        ]""")
        val error = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(duplicate, cardUrl)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun rejectsMissingRequiredFieldsAndMalformedArrays() {
        val missingDescription = card().replace(
            "\"description\": \"Summarizes public documentation\",",
            ""
        )
        val missingCapabilities = card(capabilitiesField = "")
        val missingModes = card(defaultInputModesField = "")
        val missingSkills = card(skillsJson = "[]")
        listOf(missingDescription, missingCapabilities, missingModes, missingSkills).forEach { json ->
            val error = runCatching {
                A2aAgentCardPolicy.parsePublicAgentCard(json, cardUrl)
            }.exceptionOrNull()
            assertTrue(error is IllegalArgumentException)
        }
    }

    @Test
    fun rejectsTooManySkillsAndTooManyTags() {
        val manySkills = (0..A2aAgentCardPolicy.MAX_SKILLS).joinToString(",") {
            """{"id":"skill-$it","name":"Skill $it","description":"Skill description","tags":["test"]}"""
        }
        val tooManySkills = card(skillsJson = "[$manySkills]")
        val skillsError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(tooManySkills, cardUrl)
        }.exceptionOrNull()
        assertTrue(skillsError is IllegalArgumentException)

        val manyTags = (0..16).joinToString(",") { "\"tag-$it\"" }
        val tooManyTags = card(skillsJson =
            """[{"id":"one","name":"One","description":"One skill","tags":[$manyTags]}]"""
        )
        val tagsError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(tooManyTags, cardUrl)
        }.exceptionOrNull()
        assertTrue(tagsError is IllegalArgumentException)
    }

    @Test
    fun rejectsMalformedOneOfSecuritySchemeAndUndeclaredRequirement() {
        val malformedScheme = card(
            securitySchemesJson = """{"oauth":{"openIdConnectSecurityScheme":{},"httpAuthSecurityScheme":{"scheme":"Bearer"}}}"""
        )
        val malformedError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(malformedScheme, cardUrl)
        }.exceptionOrNull()
        assertTrue(malformedError is IllegalArgumentException)

        val undeclared = card(
            securityRequirementsJson = """[{"schemes":{"missing":{"list":["scope"]}}}]"""
        )
        val undeclaredError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(undeclared, cardUrl)
        }.exceptionOrNull()
        assertTrue(undeclaredError is IllegalArgumentException)
    }

    @Test
    fun reportsSignaturePresenceWithoutTrustingIt() {
        val signed = card().replace(
            "\"skills\":",
            "\"signatures\": [{\"protected\": \"abc\", \"signature\": \"xyz\"}], \"skills\":"
        )
        val profile = A2aAgentCardPolicy.parsePublicAgentCard(signed, cardUrl)
        assertTrue(profile.signaturePresentButUnverified)
        assertFalse(profile.executionAuthorized)
        assertFalse(profile.costIsVerifiedFree)
    }
}
