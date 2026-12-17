package com.aetherai.app.data

import java.io.IOException
import java.net.Proxy
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.CookieJar
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okio.Buffer

/**
 * Retrieves a public A2A Agent Card as untrusted metadata only.
 *
 * No credentials, cookies, tool registration, task execution or owner data are sent during
 * discovery. Redirects are disabled, the response is byte-bounded, and every DNS answer is
 * checked and returned to OkHttp unchanged so the connection uses the validated addresses.
 */
object A2aAgentCardHttpClient {
    private const val CONNECT_TIMEOUT_SECONDS = 5L
    private const val READ_TIMEOUT_SECONDS = 8L
    private const val CALL_TIMEOUT_SECONDS = 15L
    private const val MAX_READ_CHUNK_BYTES = 8L * 1024L

    private val secureClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        createSecureClient()
    }

    suspend fun fetchPublicAgentCard(cardUrl: String): A2aAgentCardPolicy.AgentCardProfile =
        fetchWithClient(cardUrl, secureClient)

    internal suspend fun fetchWithClient(
        cardUrl: String,
        client: OkHttpClient
    ): A2aAgentCardPolicy.AgentCardProfile {
        val validatedUrl = A2aAgentCardPolicy.validatePublicCardUrl(cardUrl)
        val request = Request.Builder()
            .url(validatedUrl)
            .get()
            .header("Accept", "application/json")
            .header("Cache-Control", "no-store")
            .build()

        return suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(
                            IOException("Unable to retrieve the public A2A Agent Card.", e)
                        )
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        val profile = response.use { received ->
                            if (received.code in 300..399) {
                                throw IOException("Agent Card redirects are not followed.")
                            }
                            if (!received.isSuccessful) {
                                throw IOException("Agent Card request failed with HTTP ${received.code}.")
                            }
                            val json = readBoundedJson(received)
                            A2aAgentCardPolicy.parsePublicAgentCard(json, validatedUrl)
                        }
                        if (continuation.isActive) continuation.resume(profile)
                    } catch (failure: Exception) {
                        if (continuation.isActive) continuation.resumeWithException(failure)
                    }
                }
            })
        }
    }

    internal fun createSecureClient(): OkHttpClient {
        val remoteAgentDns = Dns { hostname ->
            val resolved = Dns.SYSTEM.lookup(hostname)
            NousEndpointDnsPolicy.validateResolvedAddresses(
                hostname = hostname,
                providerId = "a2a",
                addresses = resolved
            )
        }
        return OkHttpClient.Builder()
            .dns(remoteAgentDns)
            .proxy(Proxy.NO_PROXY)
            .cookieJar(CookieJar.NO_COOKIES)
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(false)
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    private fun readBoundedJson(response: Response): String {
        val body = response.body ?: throw IOException("Agent Card response body is missing.")
        val mediaType = body.contentType()
        val isJson = mediaType?.type == "application" &&
            (mediaType.subtype == "json" || mediaType.subtype.endsWith("+json"))
        if (!isJson) throw IOException("Agent Card response must use an application JSON content type.")
        if (body.contentLength() > A2aAgentCardPolicy.MAX_CARD_BYTES) {
            throw IOException("Agent Card response exceeds the supported size.")
        }

        val buffer = Buffer()
        val source = body.source()
        val maxBytes = A2aAgentCardPolicy.MAX_CARD_BYTES.toLong()
        while (buffer.size <= maxBytes) {
            val remaining = maxBytes + 1L - buffer.size
            val read = source.read(buffer, minOf(MAX_READ_CHUNK_BYTES, remaining))
            if (read == -1L) break
        }
        if (buffer.size > maxBytes) throw IOException("Agent Card response exceeds the supported size.")
        return buffer.readUtf8()
    }
}
