package com.aetherai.app.data

import java.io.IOException
import java.net.InetAddress
import java.net.Proxy
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.CookieJar
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class A2aAgentCardHttpClientTest {
    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private lateinit var cardUrl: String

    @Before
    fun setUp() {
        val heldCertificate = HeldCertificate.Builder()
            .addSubjectAlternativeName("agent.example.com")
            .build()
        val serverCertificates = HandshakeCertificates.Builder()
            .heldCertificate(heldCertificate)
            .build()
        val clientCertificates = HandshakeCertificates.Builder()
            .addTrustedCertificate(heldCertificate.certificate)
            .build()

        server = MockWebServer()
        server.useHttps(serverCertificates.sslSocketFactory(), false)
        server.start()
        cardUrl = "https://agent.example.com:${server.port}/.well-known/agent-card.json"
        client = OkHttpClient.Builder()
            .sslSocketFactory(clientCertificates.sslSocketFactory(), clientCertificates.trustManager)
            .dns(Dns { hostname ->
                assertEquals("agent.example.com", hostname)
                listOf(InetAddress.getByName("127.0.0.1"))
            })
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun fetchesValidCardWithoutAuthorizationOrCookies() = runBlocking {
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body(validCardJson())
                .build()
        )

        val profile = A2aAgentCardHttpClient.fetchWithClient(cardUrl, client)
        val request = server.takeRequest(1, TimeUnit.SECONDS)

        assertEquals("Research Agent", profile.name)
        assertNotNull(request)
        assertEquals("GET", request?.method)
        assertEquals("application/json", request?.getHeader("Accept"))
        assertNull(request?.getHeader("Authorization"))
        assertNull(request?.getHeader("Cookie"))
        assertFalse(profile.executionAuthorized)
        assertFalse(profile.costIsVerifiedFree)
    }

    @Test
    fun rejectsRedirectWithoutFollowingIt() = runBlocking {
        server.enqueue(
            MockResponse.Builder()
                .code(302)
                .addHeader("Location", "https://agent.example.com/redirected-card.json")
                .build()
        )

        val error = runCatching { A2aAgentCardHttpClient.fetchWithClient(cardUrl, client) }.exceptionOrNull()
        val firstRequest = server.takeRequest(1, TimeUnit.SECONDS)
        val secondRequest = server.takeRequest(200, TimeUnit.MILLISECONDS)

        assertTrue(error is IOException)
        assertNotNull(firstRequest)
        assertNull(secondRequest)
    }

    @Test
    fun rejectsNonJsonContentType() = runBlocking {
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "text/html")
                .body(validCardJson())
                .build()
        )

        val error = runCatching { A2aAgentCardHttpClient.fetchWithClient(cardUrl, client) }.exceptionOrNull()
        assertTrue(error is IOException)
    }

    @Test
    fun rejectsOversizedResponseBeforeParsing() = runBlocking {
        val oversized = validCardJson().dropLast(1) + """, "padding": "${"x".repeat(A2aAgentCardPolicy.MAX_CARD_BYTES)}"}"""
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body(oversized)
                .build()
        )

        val error = runCatching { A2aAgentCardHttpClient.fetchWithClient(cardUrl, client) }.exceptionOrNull()
        assertTrue(error is IOException)
    }

    @Test
    fun rejectsPrivateAndMixedDnsAnswersForRemoteAgents() {
        listOf("127.0.0.1", "10.0.0.8", "192.168.1.10", "100.64.0.1", "169.254.1.2", "::1", "fd12:3456::1").forEach {
            val error = runCatching {
                NousEndpointDnsPolicy.validateResolvedAddresses(
                    hostname = "agent.example.com",
                    providerId = "a2a",
                    addresses = listOf(InetAddress.getByName(it))
                )
            }.exceptionOrNull()
            assertTrue("Expected $it to be rejected", error is UnknownHostException)
        }

        val mixedError = runCatching {
            NousEndpointDnsPolicy.validateResolvedAddresses(
                hostname = "agent.example.com",
                providerId = "a2a",
                addresses = listOf(InetAddress.getByName("1.1.1.1"), InetAddress.getByName("192.168.1.10"))
            )
        }.exceptionOrNull()
        assertTrue(mixedError is UnknownHostException)
        assertEquals(
            listOf(InetAddress.getByName("1.1.1.1"), InetAddress.getByName("2606:4700:4700::1111")),
            NousEndpointDnsPolicy.validateResolvedAddresses(
                hostname = "agent.example.com",
                providerId = "a2a",
                addresses = listOf(InetAddress.getByName("1.1.1.1"), InetAddress.getByName("2606:4700:4700::1111"))
            )
        )
    }

    @Test
    fun rejectsInvalidCardUrlBeforeNetworkRequest() = runBlocking {
        listOf(
            "http://agent.example.com/.well-known/agent-card.json",
            "https://user:password@agent.example.com/.well-known/agent-card.json",
            "https://agent.example.com/.well-known/agent-card.json?token=secret",
            "https://agent.example.com/.well-known/agent-card.json#fragment"
        ).forEach { invalid ->
            val error = runCatching { A2aAgentCardHttpClient.fetchWithClient(invalid, client) }.exceptionOrNull()
            assertTrue("Expected $invalid to be rejected", error is IllegalArgumentException)
        }
        assertNull(server.takeRequest(200, TimeUnit.MILLISECONDS))
    }

    @Test
    fun secureClientDisablesRedirectsCookiesAndSystemProxy() {
        val secure = A2aAgentCardHttpClient.createSecureClient()
        assertFalse(secure.followRedirects)
        assertFalse(secure.followSslRedirects)
        assertEquals(Proxy.NO_PROXY, secure.proxy)
        assertEquals(CookieJar.NO_COOKIES, secure.cookieJar)
    }

    private fun validCardJson() = """
        {
          "name": "Research Agent",
          "description": "Summarizes public documentation",
          "version": "1.2.0",
          "provider": {"organization": "Example Labs"},
          "supportedInterfaces": [
            {"url": "https://agent.example.com:${server.port}/a2a/v1", "protocolBinding": "JSONRPC", "protocolVersion": "1.0"}
          ],
          "capabilities": {"streaming": true, "pushNotifications": false},
          "securitySchemes": {},
          "securityRequirements": [],
          "defaultInputModes": ["text/plain"],
          "defaultOutputModes": ["text/plain", "application/json"],
          "skills": [
            {"id": "research", "name": "Research", "description": "Find public sources", "tags": ["research"]}
          ]
        }
    """.trimIndent()
}
