package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class A2AAgentCardTest {
    private val origin = "https://agent.example.com"

    private fun validCard(
        protocolVersion: String = "1.0.0",
        agentUrl: String = "$origin/a2a",
        skills: String = """[{"id":"research","name":"Research","description":"Read-only web research","tags":["research"],"examples":["Compare two public sources"],"inputModes":["text/plain"],"outputModes":["text/plain"]}]"""
    ) = """
        {
          "name":"Research Agent",
          "description":"A remote public research agent.",
          "url":"$agentUrl",
          "version":"2.4.1",
          "protocolVersion":"$protocolVersion",
          "capabilities":{"streaming":true,"pushNotifications":false,"stateTransitionHistory":true},
          "defaultInputModes":["text/plain"],
          "defaultOutputModes":["text/plain","application/json"],
          "skills":$skills,
          "securitySchemes":{"bearer":{"type":"http","scheme":"bearer"}}
        }
    """.trimIndent()

    @Test
    fun normalizesOnlyPublicHttpsOrigins() {
        assertEquals(origin, A2AEndpointPolicy.normalizeBaseUrl("$origin/"))
        assertEquals("$origin/.well-known/agent-card.json", A2AEndpointPolicy.discoveryUrl(origin))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("http://agent.example.com"))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("https://user:pass@agent.example.com"))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("https://agent.example.com:8443"))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("https://127.0.0.1"))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("https://localhost"))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("https://agent.local"))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("https://agent.example.com/path"))
        assertEquals(null, A2AEndpointPolicy.normalizeBaseUrl("https://agent.example.com?token=x"))
    }

    @Test
    fun acceptsOnlySameOriginHttpsAgentUrl() {
        assertTrue(A2AEndpointPolicy.isSameOriginAgentUrl("$origin/a2a", origin))
        assertFalse(A2AEndpointPolicy.isSameOriginAgentUrl("https://other.example.com/a2a", origin))
        assertFalse(A2AEndpointPolicy.isSameOriginAgentUrl("http://agent.example.com/a2a", origin))
        assertFalse(A2AEndpointPolicy.isSameOriginAgentUrl("https://agent.example.com:8443/a2a", origin))
        assertFalse(A2AEndpointPolicy.isSameOriginAgentUrl("https://user@agent.example.com/a2a", origin))
    }

    @Test
    fun parsesBoundedAgentCardAndCapturesOnlySafeMetadata() {
        val card = A2AAgentCardParser.parse(validCard(), origin)

        assertEquals("Research Agent", card.name)
        assertEquals("$origin/a2a", card.agentUrl)
        assertEquals("1.0.0", card.protocolVersion)
        assertEquals("research", card.skills.single().id)
        assertEquals(listOf("text/plain"), card.defaultInputModes)
        assertEquals(listOf("text/plain", "application/json"), card.defaultOutputModes)
        assertTrue(card.supportsStreaming)
        assertFalse(card.supportsPushNotifications)
        assertEquals("http", card.securitySchemeTypes["bearer"])
        assertTrue(card.fingerprint.startsWith("sha256:"))
        assertEquals(71, card.fingerprint.length)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedProtocolVersion() {
        A2AAgentCardParser.parse(validCard(protocolVersion = "0.3.0"), origin)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsCrossOriginAgentEndpoint() {
        A2AAgentCardParser.parse(validCard(agentUrl = "https://other.example.com/a2a"), origin)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateSkillIds() {
        val duplicate = """[
          {"id":"research","name":"Research"},
          {"id":"research","name":"Other research"}
        ]"""
        A2AAgentCardParser.parse(validCard(skills = duplicate), origin)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOversizedAgentCard() {
        A2AAgentCardParser.parse(validCard() + " ".repeat(A2AAgentCardParser.MAX_CARD_BYTES), origin)
    }

    @Test
    fun cardFingerprintChangesWhenApprovedMetadataChanges() {
        val first = A2AAgentCardParser.parse(validCard(), origin)
        val second = A2AAgentCardParser.parse(validCard().replace("2.4.1", "2.4.2"), origin)

        assertNotEquals(first.fingerprint, second.fingerprint)
    }
}
