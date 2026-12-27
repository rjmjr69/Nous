package com.aetherai.app.data

import java.io.IOException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Fetches one user-supplied public Agent Card URL. Discovery never pairs, authorizes,
 * executes, or assumes the advertised agent is free. Redirects and oversized responses
 * are rejected; DNS and HTTPS restrictions are inherited from the secure A2A client.
 */
class A2aAgentCardDiscoveryClient(
    private val client: OkHttpClient = A2aTaskClient.secureClient()
) {
    suspend fun discover(cardUrl: String): A2aAgentCardPolicy.AgentCardProfile {
        val canonicalUrl = A2aAgentCardPolicy.validatePublicCardUrl(cardUrl)
        val request = Request.Builder()
            .url(canonicalUrl)
            .get()
            .header("Accept", "application/json, application/a2a+json")
            .header("Cache-Control", "no-store")
            .build()
        val body = execute(request)
        return A2aAgentCardPolicy.parsePublicAgentCard(body, canonicalUrl)
    }

    private suspend fun execute(request: Request): String =
        suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, error: IOException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(
                            IOException("Agent Card discovery failed. No pairing or remote task was created.", error)
                        )
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        val body = response.use { received ->
                            if (received.code in 300..399) throw IOException("Agent Card redirects are not followed.")
                            if (!received.isSuccessful) throw IOException("Agent Card endpoint returned HTTP ${received.code}.")
                            val type: MediaType? = received.body.contentType()
                            val isJson = type?.type == "application" &&
                                (type.subtype == "json" || type.subtype == "a2a+json" || type.subtype.endsWith("+json"))
                            if (!isJson) throw IOException("Agent Card response must use an application JSON content type.")
                            val source = received.body.source()
                            val buffer = Buffer()
                            val limit = A2aAgentCardPolicy.MAX_CARD_BYTES.toLong()
                            while (buffer.size <= limit) {
                                val read = source.read(buffer, minOf(4_096L, limit + 1L - buffer.size))
                                if (read == -1L) break
                            }
                            if (buffer.size > limit) throw IOException("Agent Card exceeds the 64 KiB size limit.")
                            buffer.readUtf8()
                        }
                        if (continuation.isActive) continuation.resume(body)
                    } catch (failure: Exception) {
                        if (continuation.isActive) continuation.resumeWithException(failure)
                    }
                }
            })
        }
}
