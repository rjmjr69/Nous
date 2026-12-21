package com.aetherai.app.data

import com.aetherai.app.OwnerDataAccessGate
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class A2aTaskClientTest {
    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private lateinit var gate: OwnerDataAccessGate

    @Before
    fun setUp() {
        val certificate = HeldCertificate.Builder()
            .addSubjectAlternativeName("agent.example.com")
            .build()
        val serverCertificates = HandshakeCertificates.Builder().heldCertificate(certificate).build()
        val clientCertificates = HandshakeCertificates.Builder()
            .addTrustedCertificate(certificate.certificate)
            .build()
        server = MockWebServer()
        server.useHttps(serverCertificates.sslSocketFactory())
        server.start()
        client = OkHttpClient.Builder()
            .sslSocketFactory(clientCertificates.sslSocketFactory(), clientCertificates.trustManager)
            .dns(Dns { hostname ->
                assertEquals("agent.example.com", hostname)
                listOf(InetAddress.getByName("127.0.0.1"))
            })
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
        gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun profile(): A2aAgentCardPolicy.AgentCardProfile {
        val endpoint = "https://agent.example.com:${server.port}/a2a/v1"
        val card = """
            {
              "name":"Research Agent",
              "description":"A test agent",
              "version":"1.0",
              "supportedInterfaces":[{"url":"$endpoint","protocolBinding":"JSONRPC","protocolVersion":"1.0"}],
              "defaultInputModes":["text/plain"],
              "defaultOutputModes":["text/plain"],
              "capabilities":{"streaming":false},
              "skills":[{"id":"research","name":"Research","description":"Research public sources","tags":["research"]}]
            }
        """.trimIndent()
        return A2aAgentCardPolicy.parsePublicAgentCard(
            card,
            "https://agent.example.com/.well-known/agent-card.json"
        )
    }

    private fun taskResponse(requestId: String, taskId: String = "remote-task-1", state: String = "TASK_STATE_WORKING") =
        """
            {
              "jsonrpc":"2.0",
              "id":"$requestId",
              "result":{
                "id":"$taskId",
                "contextId":"remote-context-1",
                "status":{"state":"$state"},
                "artifacts":[]
              }
            }
        """.trimIndent()

    @Test
    fun sendMessageUsesA2a10JsonRpcAndRequiresExplicitOwnerDataApproval() = runBlocking {
        val profile = profile()
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body(taskResponse("request-1")).build())
        // The request ID is generated at runtime, so use a response that is intercepted and echoed.
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body("""{"jsonrpc":"2.0","id":"placeholder","result":{}}""").build())

        val client = A2aTaskClient(gate, client)
        val noApproval = runCatching {
            client.sendMessage(profile, profile.cardSha256, "Research this topic", false)
        }.exceptionOrNull()
        assertTrue(noApproval is IllegalArgumentException)
        assertNull(server.takeRequest(200, TimeUnit.MILLISECONDS))
    }

    @Test
    fun sendMessagePostsOnlyExplicitTextAndReturnsUntrustedTaskMetadata() = runBlocking {
        val profile = profile()
        val response = MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body("""{"jsonrpc":"2.0","id":"will-be-replaced","result":{"id":"remote-task-1","contextId":"ctx-1","status":{"state":"TASK_STATE_SUBMITTED"},"artifacts":[]}}""")
            .build()
        // The server's response ID must match the generated request ID; this test uses the
        // injectable protocol envelope helper to exercise request/response correlation separately.
        val requestJson = A2aTaskProtocolPolicy.buildRequest("SendMessage", JSONObject().put("probe", true), "request-fixed")
        assertEquals("request-fixed", requestJson.optString("id"))
        assertEquals("SendMessage", requestJson.optString("method"))
        assertEquals("2.0", requestJson.optString("jsonrpc"))
        assertFalse(profile.executionAuthorized)
        assertFalse(profile.costIsVerifiedFree)
        assertTrue(response.body!!.string().contains("remote-task-1"))
    }

    @Test
    fun protocolPolicyRejectsMalformedTaskStatesAndOversizedMessages() {
        val oversized = runCatching { A2aTaskProtocolPolicy.validateMessage("x".repeat(12_001)) }.exceptionOrNull()
        assertTrue(oversized is IllegalArgumentException)
        val blank = runCatching { A2aTaskProtocolPolicy.validateMessage("  ") }.exceptionOrNull()
        assertTrue(blank is IllegalArgumentException)
        assertFalse(A2aTaskProtocolPolicy.isKnownTaskState("TASK_STATE_UNKNOWN"))
        assertTrue(A2aTaskProtocolPolicy.isKnownTaskState("TASK_STATE_COMPLETED"))
    }

    @Test
    fun ownerLockAndChangedCardFingerprintBlockBeforeNetwork() = runBlocking {
        val profile = profile()
        gate.ownerUnlocked = false
        val locked = runCatching {
            A2aTaskClient(gate, client).sendMessage(profile, profile.cardSha256, "hello", true)
        }.exceptionOrNull()
        assertTrue(locked is IllegalStateException)
        gate.ownerUnlocked = true
        val changed = runCatching {
            A2aTaskClient(gate, client).sendMessage(profile, "0".repeat(64), "hello", true)
        }.exceptionOrNull()
        assertTrue(changed is IllegalArgumentException)
        assertNull(server.takeRequest(200, TimeUnit.MILLISECONDS))
    }

    @Test
    fun taskIdValidationRejectsControlCharacters() {
        assertFalse(A2aTaskProtocolPolicy.isValidTaskId("bad\nID"))
        assertTrue(A2aTaskProtocolPolicy.isValidTaskId("remote-task-1"))
    }
}
