package com.aetherai.app.data

import com.aetherai.app.OwnerDataAccessGate
import java.io.IOException
import java.net.InetAddress
import java.net.Proxy
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.CookieJar
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import okhttp3.Response
import okio.Buffer
import org.json.JSONObject

/**
 * Bounded A2A 1.0 JSON-RPC task transport.
 *
 * This is deliberately not a generic tool runner. A host caller must have an exact encrypted
 * owner-paired Agent Card profile and a fresh data-egress approval for every operation.
 * It sends only the explicit task text; no chat history, files, location, or credentials are
 * inferred or attached. Remote output remains untrusted and is never treated as verified work.
 */
class A2aTaskClient(
    private val ownerDataGate: OwnerDataAccessGate,
    private val pairingStore: A2aAgentPairingStore,
    private val client: OkHttpClient = secureClient()
) {
    suspend fun sendMessage(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        text: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aRemoteTaskSnapshot {
        validateAuthorization(profile, dataEgressApproved, bearerToken)
        A2aTaskProtocolPolicy.validateMessage(text)
        val messageId = UUID.randomUUID().toString()
        val requestId = UUID.randomUUID().toString()
        val params = JSONObject()
            .put("message", JSONObject()
                .put("messageId", messageId)
                .put("role", "ROLE_USER")
                .put("parts", org.json.JSONArray().put(JSONObject().put("text", text).put("mediaType", "text/plain"))))
            .put("configuration", JSONObject().put("acceptedOutputModes", org.json.JSONArray().put("text/plain")))
        val response = call(profile, "SendMessage", params, requestId, bearerToken)
        val result = response.getJSONObject("result")
        val task = result.optJSONObject("task")
            ?: throw IOException("The remote agent returned no task object. A direct message is not accepted as a delegated task.")
        return parseTask(task)
    }

    suspend fun getTask(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        taskId: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aRemoteTaskSnapshot {
        validateAuthorization(profile, dataEgressApproved, bearerToken)
        A2aTaskProtocolPolicy.requireValidTaskId(taskId)
        val params = JSONObject().put("id", taskId).put("historyLength", 10)
        val response = call(profile, "GetTask", params, UUID.randomUUID().toString(), bearerToken)
        return parseTask(response.getJSONObject("result")).also { returned ->
            require(returned.taskId == taskId) { "A2A returned a different task ID than the requested task." }
        }
    }

    suspend fun cancelTask(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        taskId: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aRemoteTaskSnapshot {
        validateAuthorization(profile, dataEgressApproved, bearerToken)
        A2aTaskProtocolPolicy.requireValidTaskId(taskId)
        val params = JSONObject().put("id", taskId)
        val response = call(profile, "CancelTask", params, UUID.randomUUID().toString(), bearerToken)
        return parseTask(response.getJSONObject("result")).also { returned ->
            require(returned.taskId == taskId) { "A2A returned a different task ID than the requested task." }
        }
    }

    private fun validateAuthorization(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        dataEgressApproved: Boolean,
        bearerToken: String?
    ) {
        check(ownerDataGate.canAccessOwnerData()) {
            "Unlock NOUS owner mode before delegating work to an external agent."
        }
        require(dataEgressApproved) {
            "Explicit owner approval is required before sending task data to an external agent."
        }
        require(pairingStore.isApproved(profile)) {
            "This Agent Card is not paired or its fingerprint changed; review and pair it again before connecting."
        }
        require(profile.selectedInterface.protocolBinding == "JSONRPC" &&
            profile.selectedInterface.protocolVersion == "1.0") {
            "Only the reviewed A2A 1.0 JSON-RPC interface is supported."
        }
        val endpoint = A2aAgentCardPolicy.validatePublicCardUrl(profile.selectedInterface.url)
        require(endpoint == profile.selectedInterface.url) {
            "The approved A2A endpoint is not in canonical HTTPS form."
        }
        require(bearerToken == null || (bearerToken.length in 1..MAX_TOKEN_CHARS &&
            bearerToken.none { it.isISOControl() })) {
            "The external-agent credential is invalid or too large."
        }
        if (profile.requiresAuthentication) {
            require(!bearerToken.isNullOrBlank()) {
                "This agent requires authentication; connect an approved credential first."
            }
        }
    }

    private suspend fun call(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        method: String,
        params: JSONObject,
        requestId: String,
        bearerToken: String?
    ): JSONObject {
        val endpoint = profile.selectedInterface.url
        val payload = A2aTaskProtocolPolicy.buildRequest(method, params, requestId).toString()
        val payloadBytes = payload.toByteArray(Charsets.UTF_8)
        val oneShotBody = object : RequestBody() {
            override fun contentType() = JSON_MEDIA_TYPE
            override fun contentLength() = payloadBytes.size.toLong()
            override fun isOneShot() = true
            override fun writeTo(sink: BufferedSink) {
                sink.write(payloadBytes)
            }
        }
        val request = Request.Builder()
            .url(endpoint)
            .post(oneShotBody)
            .header("Accept", "application/json")
            .header("A2A-Version", "1.0")
            .header("Cache-Control", "no-store")
            .apply {
                if (!bearerToken.isNullOrBlank()) header("Authorization", "Bearer $bearerToken")
            }
            .build()
        return suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, error: IOException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(
                            IOException("A2A request outcome may be unknown; NOUS will not automatically replay it.", error)
                        )
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        val parsed = response.use { received ->
                            if (received.code in 300..399) throw IOException("A2A redirects are not followed.")
                            if (!received.isSuccessful) throw IOException("A2A agent returned HTTP ${received.code}.")
                            val mediaType = received.body.contentType()
                            val jsonType = mediaType?.type == "application" &&
                                (mediaType.subtype == "json" || mediaType.subtype == "a2a+json" || mediaType.subtype.endsWith("+json"))
                            if (!jsonType) throw IOException("A2A response must use an application JSON content type.")
                            val source = received.body.source()
                            val buffer = Buffer()
                            val limit = MAX_RESPONSE_BYTES.toLong()
                            while (buffer.size <= limit) {
                                val read = source.read(buffer, minOf(8L * 1024L, limit + 1L - buffer.size))
                                if (read == -1L) break
                            }
                            if (buffer.size > limit) throw IOException("A2A response exceeds the supported size.")
                            val envelope = JSONObject(buffer.readUtf8())
                            require(envelope.optString("jsonrpc") == "2.0") { "A2A response is not JSON-RPC 2.0." }
                            require(envelope.optString("id") == requestId) { "A2A response ID does not match the request." }
                            if (envelope.has("error")) {
                                val error = envelope.optJSONObject("error") ?: JSONObject()
                                throw IOException("A2A error ${error.optInt("code")}: ${error.optString("message").take(300)}")
                            }
                            require(envelope.optJSONObject("result") != null) { "A2A response is missing its result object." }
                            envelope
                        }
                        if (continuation.isActive) continuation.resume(parsed)
                    } catch (failure: Exception) {
                        if (continuation.isActive) continuation.resumeWithException(failure)
                    }
                }
            })
        }
    }

    private fun parseTask(task: JSONObject): A2aRemoteTaskSnapshot {
        val id = task.optString("id").trim()
        A2aTaskProtocolPolicy.requireValidTaskId(id)
        val contextId = task.optString("contextId").takeIf { it.isNotBlank() }
        val status = task.optJSONObject("status")
            ?: throw IOException("A2A task response is missing status.")
        val state = status.optString("state").trim()
        require(A2aTaskProtocolPolicy.isKnownTaskState(state)) { "A2A task returned an unknown state." }
        val artifactCount = task.optJSONArray("artifacts")?.length() ?: 0
        require(artifactCount <= MAX_ARTIFACTS) { "A2A task returned too many artifacts." }
        return A2aRemoteTaskSnapshot(id, contextId, state, artifactCount)
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private const val MAX_TOKEN_CHARS = 8_192
        private const val MAX_RESPONSE_BYTES = 256 * 1024
        private const val MAX_ARTIFACTS = 32
        internal fun secureClient(): OkHttpClient {
            val dns = Dns { hostname ->
                NousEndpointDnsPolicy.validateResolvedAddresses(
                    hostname = hostname,
                    providerId = "a2a",
                    addresses = Dns.SYSTEM.lookup(hostname)
                )
            }
            return OkHttpClient.Builder()
                .addInterceptor { chain ->
                    // OkHttp bypasses the custom Dns resolver for IP-literal hosts.
                    // Apply the same public-address policy before any connection attempt.
                    val host = chain.request().url.host
                    if (NousEndpointDnsPolicy.isIpLiteral(host) || host.matches(Regex("[0-9]+"))) {
                        val address = InetAddress.getByName(host)
                        NousEndpointDnsPolicy.validateResolvedAddresses(
                            hostname = host,
                            providerId = "a2a",
                            addresses = listOf(address)
                        )
                    }
                    chain.proceed(chain.request())
                }
                .dns(dns)
                .proxy(Proxy.NO_PROXY)
                .cookieJar(CookieJar.NO_COOKIES)
                .followRedirects(false)
                .followSslRedirects(false)
                .retryOnConnectionFailure(false)
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .callTimeout(30, TimeUnit.SECONDS)
                .build()
        }
    }
}

data class A2aRemoteTaskSnapshot(
    val taskId: String,
    val contextId: String?,
    val state: String,
    val artifactCount: Int
)