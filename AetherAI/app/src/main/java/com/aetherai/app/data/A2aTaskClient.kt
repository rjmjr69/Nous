package com.aetherai.app.data

import com.aetherai.app.OwnerDataAccessGate
import java.io.IOException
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
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.Buffer
import org.json.JSONObject

/**
 * Bounded A2A 1.0 JSON-RPC task transport.
 *
 * This is deliberately not a generic tool runner. A host caller must present the exact
 * owner-approved Agent Card fingerprint and a fresh data-egress approval for every operation.
 * It sends only the explicit task text; no chat history, files, location, or credentials are
 * inferred or attached. Remote output remains untrusted and is never treated as verified work.
 */
class A2aTaskClient(
    private val ownerDataGate: OwnerDataAccessGate,
    private val client: OkHttpClient = secureClient()
) {
    suspend fun sendMessage(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        approvedCardSha256: String,
        text: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aRemoteTaskSnapshot {
        validateAuthorization(profile, approvedCardSha256, dataEgressApproved, bearerToken)
        A2aTaskProtocolPolicy.validateMessage(text)
        val messageId = UUID.randomUUID().toString()
        val requestId = UUID.randomUUID().toString()
        val params = JSONObject()
            .put("message", JSONObject()
                .put("messageId", messageId)
                .put("role", "ROLE_USER")
                .put("parts", org.json.JSONArray().put(JSONObject().put("text", text))))
            .put("configuration", JSONObject().put("acceptedOutputModes", org.json.JSONArray().put("text/plain")))
        val response = call(profile, "SendMessage", params, requestId, bearerToken)
        val result = response.getJSONObject("result")
        val task = result.optJSONObject("task")
            ?: throw IOException("The remote agent returned no task object. A direct message is not accepted as a delegated task.")
        return parseTask(task)
    }

    suspend fun getTask(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        approvedCardSha256: String,
        taskId: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aRemoteTaskSnapshot {
        validateAuthorization(profile, approvedCardSha256, dataEgressApproved, bearerToken)
        A2aTaskProtocolPolicy.requireValidTaskId(taskId)
        val params = JSONObject().put("id", taskId).put("historyLength", 10)
        val response = call(profile, "GetTask", params, UUID.randomUUID().toString(), bearerToken)
        return parseTask(response.getJSONObject("result"))
    }

    suspend fun cancelTask(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        approvedCardSha256: String,
        taskId: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aRemoteTaskSnapshot {
        validateAuthorization(profile, approvedCardSha256, dataEgressApproved, bearerToken)
        A2aTaskProtocolPolicy.requireValidTaskId(taskId)
        val params = JSONObject().put("id", taskId)
        val response = call(profile, "CancelTask", params, UUID.randomUUID().toString(), bearerToken)
        return parseTask(response.getJSONObject("result"))
    }

    private fun validateAuthorization(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        approvedCardSha256: String,
        dataEgressApproved: Boolean,
        bearerToken: String?
    ) {
        check(ownerDataGate.canAccessOwnerData()) {
            "Unlock NOUS owner mode before delegating work to an external agent."
        }
        require(dataEgressApproved) {
            "Explicit owner approval is required before sending task data to an external agent."
        }
        require(approvedCardSha256.matches(Regex("[a-f0-9]{64}")) &&
            MessageDigestCompat.constantTimeEquals(profile.cardSha256, approvedCardSha256)) {
            "The Agent Card has not been approved or its fingerprint changed; review it again before connecting."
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
        val request = Request.Builder()
            .url(endpoint)
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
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

/** Constant-time comparison for the persisted owner-approved Agent Card fingerprint. */
private object MessageDigestCompat {
    fun constantTimeEquals(left: String, right: String): Boolean {
        val a = left.toByteArray(Charsets.US_ASCII)
        val b = right.toByteArray(Charsets.US_ASCII)
        return java.security.MessageDigest.isEqual(a, b)
    }
}

/** Pure protocol validation shared by the transport and regression tests. */
internal object A2aTaskProtocolPolicy {
    private const val MAX_MESSAGE_CHARS = 12_000
    private val METHODS = setOf("SendMessage", "GetTask", "CancelTask")
    private val TASK_STATES = setOf(
        "TASK_STATE_UNSPECIFIED", "TASK_STATE_SUBMITTED", "TASK_STATE_WORKING",
        "TASK_STATE_COMPLETED", "TASK_STATE_FAILED", "TASK_STATE_CANCELED",
        "TASK_STATE_INPUT_REQUIRED", "TASK_STATE_REJECTED", "TASK_STATE_AUTH_REQUIRED"
    )

    fun validateMessage(text: String) {
        require(text.isNotBlank() && text.length <= MAX_MESSAGE_CHARS && text.none { it.isISOControl() && it != '\\n' && it != '\\t' }) {
            "Delegated task text is empty, contains unsupported control characters, or exceeds the supported size."
        }
    }

    fun isValidTaskId(taskId: String): Boolean =
        taskId.isNotBlank() && taskId.length <= 256 && taskId.none { it.isISOControl() }

    fun requireValidTaskId(taskId: String) {
        require(isValidTaskId(taskId)) { "A2A task ID is invalid." }
    }

    fun isKnownTaskState(state: String): Boolean = state in TASK_STATES

    fun buildRequest(method: String, params: JSONObject, requestId: String): JSONObject {
        require(method in METHODS) { "Unsupported A2A method." }
        require(requestId.isNotBlank() && requestId.length <= 128 && requestId.none { it.isISOControl() }) {
            "A2A JSON-RPC request ID is invalid."
        }
        return JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", requestId)
            .put("method", method)
            .put("params", params)
    }
}
