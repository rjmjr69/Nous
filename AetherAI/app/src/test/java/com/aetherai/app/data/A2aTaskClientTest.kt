package com.aetherai.app.data

import android.content.Context
import com.aetherai.app.OwnerDataAccessGate
import com.aetherai.app.agent.AgentTaskCheckpointCipher
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.Base64
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class A2aTaskClientTest {
    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private lateinit var gate: OwnerDataAccessGate

    @Before
    fun setUp() {
        val certificate = HeldCertificate.Builder().addSubjectAlternativeName("agent.example.com").build()
        val serverCertificates = HandshakeCertificates.Builder().heldCertificate(certificate).build()
        val clientCertificates = HandshakeCertificates.Builder()
            .addTrustedCertificate(certificate.certificate).build()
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
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val body = JSONObject(request.body!!.utf8())
                val method = body.optString("method")
                val params = body.optJSONObject("params") ?: JSONObject()
                val taskId = params.optString("id").ifBlank { "remote-task-1" }
                val state = if (method == "CancelTask") "TASK_STATE_CANCELED" else "TASK_STATE_WORKING"
                val task = JSONObject()
                    .put("id", taskId)
                    .put("contextId", "remote-context-1")
                    .put("status", JSONObject().put("state", state))
                    .put("artifacts", org.json.JSONArray())
                val result = if (method == "SendMessage") JSONObject().put("task", task) else task
                val response = JSONObject()
                    .put("jsonrpc", "2.0")
                    .put("id", body.optString("id"))
                    .put("result", result)
                return MockResponse.Builder()
                    .code(200)
                    .addHeader("Content-Type", "application/json")
                    .body(response.toString())
                    .build()
            }
        }
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun profile(requiresAuth: Boolean = false): A2aAgentCardPolicy.AgentCardProfile {
        val endpoint = "https://agent.example.com:${server.port}/a2a/v1"
        val security = if (requiresAuth) """"securitySchemes":{"bearer":{"httpAuthSecurityScheme":{"scheme":"bearer"}}},"""
            else ""
        val requirements = if (requiresAuth) """"securityRequirements":[{"schemes":{"bearer":{}}}],""" else ""
        val card = """
            {
              "name":"Research Agent",
              "description":"A test agent",
              "version":"1.0",
              "supportedInterfaces":[{"url":"$endpoint","protocolBinding":"JSONRPC","protocolVersion":"1.0"}],
              "defaultInputModes":["text/plain"],
              "defaultOutputModes":["text/plain"],
              "capabilities":{"streaming":false},
              $security
              $requirements
              "skills":[{"id":"research","name":"Research","description":"Research public sources","tags":["research"]}]
            }
        """.trimIndent()
        return A2aAgentCardPolicy.parsePublicAgentCard(card, "https://agent.example.com:${server.port}/.well-known/agent-card.json")
    }

    private fun pairingStore(profile: A2aAgentCardPolicy.AgentCardProfile, name: String): A2aAgentPairingStore {
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences(name, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        return A2aAgentPairingStore(RuntimeEnvironment.getApplication(), gate, prefs).also {
            assertTrue(it.approve(profile, ownerConfirmed = true))
        }
    }

    @Test
    fun sendMessageUsesA2a10JsonRpcAndOnlySendsExplicitText() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_task_send_pairing")
        val result = A2aTaskClient(gate, store, client).sendMessage(
            profile, "Research this public topic", true, bearerToken = "approved-token"
        )
        val request = server.takeRequest(1, TimeUnit.SECONDS)
        val body = JSONObject(request!!.body!!.utf8())
        val params = body.getJSONObject("params")
        val message = params.getJSONObject("message")

        assertEquals("remote-task-1", result.taskId)
        assertEquals("TASK_STATE_WORKING", result.state)
        assertEquals("2.0", body.getString("jsonrpc"))
        assertEquals("SendMessage", body.getString("method"))
        assertEquals("1.0", request.headers["A2A-Version"])
        assertEquals("ROLE_USER", message.getString("role"))
        assertEquals("Research this public topic", message.getJSONArray("parts").getJSONObject(0).getString("text"))
        assertEquals("text/plain", message.getJSONArray("parts").getJSONObject(0).getString("mediaType"))
        assertEquals("Bearer approved-token", request.headers["Authorization"])
        assertNull(request.headers["Cookie"])
    }

    @Test
    fun getAndCancelUseExactRemoteTaskIdAndReportRemoteState() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_task_status_pairing")
        val taskClient = A2aTaskClient(gate, store, client)
        val fetched = taskClient.getTask(profile, "task-42", true)
        val getRequest = server.takeRequest(1, TimeUnit.SECONDS)!!
        assertEquals("GetTask", JSONObject(getRequest.body!!.utf8()).getString("method"))
        assertEquals("1.0", getRequest.headers["A2A-Version"])
        assertEquals("task-42", fetched.taskId)

        val cancelled = taskClient.cancelTask(profile, "task-42", true)
        val cancelRequest = server.takeRequest(1, TimeUnit.SECONDS)!!
        assertEquals("CancelTask", JSONObject(cancelRequest.body!!.utf8()).getString("method"))
        assertEquals("1.0", cancelRequest.headers["A2A-Version"])
        assertEquals("TASK_STATE_CANCELED", cancelled.state)
    }

    @Test
    fun getAndCancelRejectResponseForDifferentTaskId() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_task_mismatched_id_pairing")
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val body = JSONObject(request.body!!.utf8())
                val response = JSONObject()
                    .put("jsonrpc", "2.0")
                    .put("id", body.optString("id"))
                    .put("result", JSONObject()
                        .put("id", "different-task")
                        .put("status", JSONObject().put("state", "TASK_STATE_WORKING")))
                return MockResponse.Builder().code(200)
                    .addHeader("Content-Type", "application/json")
                    .body(response.toString()).build()
            }
        }
        val taskClient = A2aTaskClient(gate, store, client)
        assertTrue(runCatching { taskClient.getTask(profile, "requested-task", true) }.isFailure)
        assertTrue(runCatching { taskClient.cancelTask(profile, "requested-task", true) }.isFailure)
    }

    @Test
    fun sendMessageRequestIsOneShotAndIsNotRetriedAfterRetryAfterZero() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_task_one_shot_pairing")
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse =
                MockResponse.Builder().code(503)
                    .addHeader("Retry-After", "0")
                    .addHeader("Content-Type", "application/json")
                    .body("""{"error":"temporary"}""")
                    .build()
        }
        val retryingClient = client.newBuilder().retryOnConnectionFailure(true).build()
        val taskClient = A2aTaskClient(gate, store, retryingClient)
        assertTrue(runCatching {
            taskClient.sendMessage(profile, "Do not replay this task", true)
        }.isFailure)
        assertTrue("Exactly one SendMessage request may leave the device",
            server.takeRequest(1, TimeUnit.SECONDS) != null)
        assertNull("A one-shot body must prevent an automatic second POST",
            server.takeRequest(500, TimeUnit.MILLISECONDS))
    }

    @Test
    fun requiresOwnerUnlockExactCardFingerprintAndFreshEgressApproval() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_task_owner_pairing")
        val taskClient = A2aTaskClient(gate, store, client)
        val noEgress = runCatching {
            taskClient.sendMessage(profile, "hello", false)
        }.exceptionOrNull()
        assertTrue(noEgress is IllegalArgumentException)

        val changed = profile.copy(cardSha256 = "0".repeat(64))
        val changedCard = runCatching {
            taskClient.sendMessage(changed, "hello", true)
        }.exceptionOrNull()
        assertTrue(changedCard is IllegalArgumentException)

        gate.ownerUnlocked = false
        val locked = runCatching {
            taskClient.sendMessage(profile, "hello", true)
        }.exceptionOrNull()
        assertTrue(locked is IllegalStateException)
        assertNull(server.takeRequest(200, TimeUnit.MILLISECONDS))
    }

    @Test
    fun authenticationRequiredCardRejectsMissingToken() = runBlocking {
        val profile = profile(requiresAuth = true)
        val error = runCatching {
            A2aTaskClient(gate, pairingStore(profile, "a2a_task_auth_pairing"), client).sendMessage(profile, "hello", true)
        }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertNull(server.takeRequest(200, TimeUnit.MILLISECONDS))
    }

    @Test
    fun discoveryFetchesOnlyUserSuppliedHttpsCardAndDoesNotPairIt() = runBlocking {
        val cardUrl = "https://agent.example.com:${server.port}/.well-known/agent-card.json"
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
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse =
                MockResponse.Builder().code(200)
                    .addHeader("Content-Type", "application/a2a+json")
                    .body(card)
                    .build()
        }
        val discovered = A2aAgentCardDiscoveryClient(client).discover(cardUrl)
        val request = server.takeRequest(1, TimeUnit.SECONDS)!!
        assertEquals("GET", request.method)
        assertEquals("/.well-known/agent-card.json", request.url.encodedPath)
        assertEquals("Research Agent", discovered.name)
        assertEquals("JSONRPC", discovered.selectedInterface.protocolBinding)
        assertFalse(discovered.executionAuthorized)
        assertFalse(discovered.costIsVerifiedFree)
    }

    @Test
    fun discoveryRejectsRedirectsAndOversizedAgentCards() = runBlocking {
        val cardUrl = "https://agent.example.com:${server.port}/.well-known/agent-card.json"
        val responses = ArrayDeque<MockResponse>().apply {
            add(MockResponse.Builder().code(302).addHeader("Location", "/elsewhere").build())
            add(
                MockResponse.Builder().code(200)
                    .addHeader("Content-Type", "application/json")
                    .body("x".repeat(A2aAgentCardPolicy.MAX_CARD_BYTES + 1))
                    .build()
            )
        }
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = responses.removeFirst()
        }
        assertTrue(runCatching {
            A2aAgentCardDiscoveryClient(client).discover(cardUrl)
        }.isFailure)
        assertTrue(runCatching {
            A2aAgentCardDiscoveryClient(client).discover(cardUrl)
        }.isFailure)
    }

    @Test
    fun coordinatorPersistsRemoteTaskIdentityAndNeverStoresSubmittedText() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_coordinator_pairing")
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_coordinator_journal", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val cipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String): String =
                Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
            override fun decrypt(ciphertext: String): String =
                Base64.getDecoder().decode(ciphertext).toString(Charsets.UTF_8)
        }
        val journal = A2aRemoteTaskJournal(prefs, cipher, gate)
        val coordinator = A2aDelegationCoordinator(
            gate, store, journal, A2aTaskClient(gate, store, client)
        )
        val blocked = runCatching {
            coordinator.submit(profile, "private prompt must not be stored", dataEgressApproved = false)
        }.exceptionOrNull()
        assertTrue(blocked is IllegalArgumentException)
        assertTrue(journal.list().isEmpty())

        val receipt = coordinator.submit(
            profile, "Research this public topic", dataEgressApproved = true
        )
        assertEquals("remote-task-1", receipt.journalEntry.remoteTaskId)
        assertEquals(A2aRemoteJournalState.WORKING, receipt.journalEntry.state)
        val encrypted = prefs.getString("encrypted_a2a_remote_task_journal_v1", "").orEmpty()
        assertFalse(cipher.decrypt(encrypted).contains("Research this public topic"))
    }

    @Test
    fun coordinatorRejectsRemoteControlsForSingleRowRetainedByIdentityQuarantine() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_tombstone_pairing")
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_tombstone_journal", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val cipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String): String =
                Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
            override fun decrypt(ciphertext: String): String =
                Base64.getDecoder().decode(ciphertext).toString(Charsets.UTF_8)
        }
        val journal = A2aRemoteTaskJournal(prefs, cipher, gate)
        val origin = "https://agent.example.com:${server.port}"
        val first = journal.createSubmission(profile.cardSha256, origin, "First task")
        journal.recordRemoteTask(first.localId, "reused-task-id", null, A2aRemoteJournalState.WORKING, "Working")
        val second = journal.createSubmission(profile.cardSha256, origin, "Second task")
        journal.recordRemoteTask(second.localId, "reused-task-id", null, A2aRemoteJournalState.WORKING, "Working")
        assertTrue(journal.dismissAmbiguousTaskGroupAfterOwnerReview(
            first.localId, setOf(first.localId, second.localId)
        ))

        val later = journal.createSubmission(profile.cardSha256, origin, "Later task")
        val receipt = journal.recordRemoteTask(
            later.localId, "reused-task-id", null, A2aRemoteJournalState.WORKING, "Working"
        )
        assertEquals(A2aRemoteJournalState.IDENTITY_AMBIGUOUS, receipt.state)

        val coordinator = A2aDelegationCoordinator(
            gate, store, journal, A2aTaskClient(gate, store, client)
        )
        assertTrue(runCatching {
            coordinator.refresh(profile, "reused-task-id", dataEgressApproved = true)
        }.isFailure)
        assertTrue(runCatching {
            coordinator.cancel(profile, "reused-task-id", dataEgressApproved = true)
        }.isFailure)
        assertEquals("An identity-quarantined task must never reach the remote agent.", 0, server.requestCount)
    }

    @Test
    fun secureClientRejectsPrivateIpLiteralBeforeAnyConnectionAttempt() {
        val secure = A2aTaskClient.secureClient()
        val request = Request.Builder()
            .url("https://127.0.0.1:${server.port}/a2a/v1")
            .get()
            .build()

        val failure = runCatching { secure.newCall(request).execute().close() }.exceptionOrNull()
        assertTrue("Private IP literal must be rejected by the host policy.", failure is UnknownHostException)
        assertEquals("No socket request may reach the loopback server.", 0, server.requestCount)
        assertEquals(
            1,
            NousEndpointDnsPolicy.validateResolvedAddresses(
                "8.8.8.8",
                "a2a",
                listOf(InetAddress.getByName("8.8.8.8"))
            ).size
        )
    }

    @Test
    fun cancellationAfterSendStartsPersistsUnknownOutcomeWithoutReplay() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_coordinator_cancel_pairing")
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_coordinator_cancel_journal", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val cipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String): String =
                Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
            override fun decrypt(ciphertext: String): String =
                Base64.getDecoder().decode(ciphertext).toString(Charsets.UTF_8)
        }
        val journal = A2aRemoteTaskJournal(prefs, cipher, gate)
        val requestReceived = CountDownLatch(1)
        val releaseServer = CountDownLatch(1)
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                requestReceived.countDown()
                releaseServer.await(5, TimeUnit.SECONDS)
                return MockResponse.Builder().code(200).body("{}").build()
            }
        }
        val coordinator = A2aDelegationCoordinator(
            gate, store, journal, A2aTaskClient(gate, store, client)
        )
        val submission = launch(Dispatchers.IO) {
            coordinator.submit(profile, "Approved public research", dataEgressApproved = true)
        }
        val reachedServer = requestReceived.await(10, TimeUnit.SECONDS)
        if (!reachedServer && submission.isCompleted) {
            submission.join() // Surface any pre-network authorization or journal failure.
        }
        assertTrue("A2A request should reach the server before cancellation", reachedServer)
        submission.cancelAndJoin()
        releaseServer.countDown()
        val recovered = journal.list().single()
        assertEquals(A2aRemoteJournalState.UNKNOWN_OUTCOME, recovered.state)
        assertNull(recovered.remoteTaskId)
        assertEquals("The remote send outcome is unknown. Check the agent before retrying.", recovered.safeSummary)
        assertEquals(1, journal.list().size)
        assertEquals("Cancelled A2A submission must never be replayed.", 1, server.requestCount)
    }

    @Test
    fun coordinatorPersistsRemoteReceiptIfOwnerLocksDuringNetworkWait() = runBlocking {
        val profile = profile()
        val store = pairingStore(profile, "a2a_coordinator_lock_pairing")
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_coordinator_lock_journal", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val cipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String): String =
                Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
            override fun decrypt(ciphertext: String): String =
                Base64.getDecoder().decode(ciphertext).toString(Charsets.UTF_8)
        }
        val journal = A2aRemoteTaskJournal(prefs, cipher, gate)
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                gate.ownerUnlocked = false
                val body = JSONObject(request.body!!.utf8())
                val task = JSONObject()
                    .put("id", "remote-during-lock")
                    .put("contextId", "context-1")
                    .put("status", JSONObject().put("state", "TASK_STATE_WORKING"))
                val response = JSONObject().put("jsonrpc", "2.0")
                    .put("id", body.optString("id"))
                    .put("result", JSONObject().put("task", task))
                return MockResponse.Builder().code(200)
                    .addHeader("Content-Type", "application/json")
                    .body(response.toString()).build()
            }
        }
        val coordinator = A2aDelegationCoordinator(
            gate, store, journal, A2aTaskClient(gate, store, client)
        )
        val receipt = coordinator.submit(profile, "Approved task", dataEgressApproved = true)
        assertEquals("remote-during-lock", receipt.journalEntry.remoteTaskId)
        gate.ownerUnlocked = true
        assertEquals("remote-during-lock", journal.list().single().remoteTaskId)
    }

    @Test
    fun protocolPolicyBoundsMessageTaskIdsAndTaskStates() {
        assertTrue(runCatching { A2aTaskProtocolPolicy.validateMessage("x".repeat(12_001)) }.isFailure)
        assertTrue(runCatching { A2aTaskProtocolPolicy.validateMessage("  ") }.isFailure)
        assertFalse(A2aTaskProtocolPolicy.isValidTaskId("bad\nID"))
        assertTrue(A2aTaskProtocolPolicy.isValidTaskId("remote-task-1"))
        assertFalse(A2aTaskProtocolPolicy.isKnownTaskState("TASK_STATE_UNKNOWN"))
        assertTrue(A2aTaskProtocolPolicy.isKnownTaskState("TASK_STATE_COMPLETED"))
        assertTrue(runCatching {
            A2aTaskProtocolPolicy.buildRequest("ArbitraryMethod", JSONObject(), "request-1")
        }.isFailure)
    }
}
