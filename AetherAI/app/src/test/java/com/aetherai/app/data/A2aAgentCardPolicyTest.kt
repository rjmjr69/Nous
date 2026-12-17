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
        extra: String = ""
    ) = """
        {
          "name": "Research Agent",
          "description": "Summarizes public documentation",
          "version": "1.2.0",
          "provider": {"organization": "Example Labs"},
          "supportedInterfaces": [
            {"url": "$endpoint", "protocolBinding": "$binding", "protocolVersion": "$protocolVersion"}
          ],
          "capabilities": {"streaming": true, "pushNotifications": false},
          "securitySchemes": {
            "oauth": {"oauth2": {"authorizationUrl": "https://agent.example.com/oauth"}}
          },
          "security": [{"oauth": ["agent:read"]}],
          "skills": [
            {"id": "research", "name": "Research", "description": "Find and summarize public sources", "tags": ["research", "web"]}
          ]
          $extra
        }
    """.trimIndent()

    private val cardUrl = "https://agent.example.com/.well-known/agent-card.json"

    @Test
    fun parsesSupportedCardAsMetadataWithoutExecutionOrCostAuthorization() {
        val profile = A2aAgentCardPolicy.parsePublicAgentCard(card(), cardUrl)

        assertEquals("Research Agent", profile.name)
        assertEquals("1.2.0", profile.version)
        assertEquals("Example Labs", profile.providerOrganization)
        assertEquals("JSONRPC", profile.selectedInterface.protocolBinding)
        assertEquals("1.0", profile.selectedInterface.protocolVersion)
        assertEquals("research", profile.skills.single().id)
        assertTrue(profile.supportsStreaming)
        assertFalse(profile.supportsPushNotifications)
        assertTrue(profile.requiresAuthentication)
        assertTrue("oauth" in profile.advertisedSecuritySchemeIds)
        assertFalse(profile.costIsVerifiedFree)
        assertFalse(profile.executionAuthorized)
        assertEquals(64, profile.cardSha256.length)
    }

    @Test
    fun rejectsCardLargerThanBound() {
        val oversized = card().dropLast(1) + ", \"padding\": \"" + "x".repeat(A2aAgentCardPolicy.MAX_CARD_BYTES) + "\"}"
        val error = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(oversized, cardUrl)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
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
        val candidates = listOf(
            "https://user:secret@agent.example.com/a2a/v1",
            "https://agent.example.com/a2a/v1?token=secret",
            "https://agent.example.com/a2a/v1#fragment"
        )
        candidates.forEach { endpoint ->
            val error = runCatching {
                A2aAgentCardPolicy.parsePublicAgentCard(card(endpoint = endpoint), cardUrl)
            }.exceptionOrNull()
            assertTrue("Expected endpoint to be rejected: $endpoint", error is IllegalArgumentException)
        }
    }

    @Test
    fun rejectsUnsupportedProtocolBindingOrVersion() {
        listOf(
            card(binding = "GRPC"),
            card(protocolVersion = "0.3")
        ).forEach { unsupported ->
            val error = runCatching {
                A2aAgentCardPolicy.parsePublicAgentCard(unsupported, cardUrl)
            }.exceptionOrNull()
            assertTrue(error is IllegalArgumentException)
        }
    }

    @Test
    fun rejectsDuplicateSkillIds() {
        val duplicate = card(extra = """,
          "skills": [
            {"id": "research", "name": "Research"},
            {"id": "research", "name": "Second"}
          ]
        """)
        val error = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(duplicate, cardUrl)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun rejectsTooManySkillsAndTooManyTags() {
        val manySkills = (0..A2aAgentCardPolicy.MAX_SKILLS).joinToString(",") {
            """{"id":"skill-$it","name":"Skill $it"}"""
        }
        val tooManySkills = card(extra = """, "skills": [$manySkills]""")
        val skillsError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(tooManySkills, cardUrl)
        }.exceptionOrNull()
        assertTrue(skillsError is IllegalArgumentException)

        val manyTags = (0..16).joinToString(",") { "\"tag-$it\"" }
        val tooManyTags = card(extra = """,
          "skills": [{"id":"one","name":"One","tags": [$manyTags]}]
        """)
        val tagsError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(tooManyTags, cardUrl)
        }.exceptionOrNull()
        assertTrue(tagsError is IllegalArgumentException)
    }

    @Test
    fun rejectsInvalidCapabilityTypesAndUndeclaredSecuritySchemes() {
        val invalidCapability = card().replace("\"streaming\": true", "\"streaming\": \"yes\"")
        val capabilityError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(invalidCapability, cardUrl)
        }.exceptionOrNull()
        assertTrue(capabilityError is IllegalArgumentException)

        val invalidSecurity = card().replace("\"oauth\": [\"agent:read\"]", "\"missing\": [\"agent:read\"]")
        val securityError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(invalidSecurity, cardUrl)
        }.exceptionOrNull()
        assertTrue(securityError is IllegalArgumentException)
    }

    @Test
    fun reportsSignaturePresenceWithoutTrustingIt() {
        val signed = card().replace(
            "\"skills\": [",
            "\"signatures\": [{\"protected\": \"abc\", \"signature\": \"xyz\"}], \"skills\": ["
        )
        val profile = A2aAgentCardPolicy.parsePublicAgentCard(signed, cardUrl)
        assertTrue(profile.signaturePresentButUnverified)
        assertFalse(profile.executionAuthorized)
        assertFalse(profile.costIsVerifiedFree)
    }

    @Test
    fun rejectsMissingRequiredIdentityFieldsAndInvalidSecurityTypes() {
        val noName = card().replace("\"name\": \"Research Agent\",", "")
        val nameError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(noName, cardUrl)
        }.exceptionOrNull()
        assertTrue(nameError is IllegalArgumentException)

        val malformed = card().replace("\"security\": [{\"oauth\": [\"agent:read\"]}]", "\"security\": [\"oauth\"]")
        val securityError = runCatching {
            A2aAgentCardPolicy.parsePublicAgentCard(malformed, cardUrl)
        }.exceptionOrNull()
        assertTrue(securityError is IllegalArgumentException)
    }
}
