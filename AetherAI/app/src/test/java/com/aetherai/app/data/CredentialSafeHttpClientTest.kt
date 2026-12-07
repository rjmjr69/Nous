package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class CredentialSafeHttpClientTest {
    @Test fun redirectsAreDisabledByDefault() {
        val client = CredentialSafeHttpClient.build()
        assertFalse(client.followRedirects)
        assertFalse(client.followSslRedirects)
    }

    @Test fun redirectsCannotBeReenabledByCallerConfiguration() {
        val client = CredentialSafeHttpClient.build {
            followRedirects(true)
            followSslRedirects(true)
            connectTimeout(7, TimeUnit.SECONDS)
        }
        assertFalse(client.followRedirects)
        assertFalse(client.followSslRedirects)
        assertTrue(client.connectTimeoutMillis == 7_000)
    }

    @Test fun credentialBearingHttpRedirectIsReturnedWithoutFollowingIt() {
        val server = java.net.ServerSocket(0)
        server.soTimeout = 350
        val requests = java.util.concurrent.CopyOnWriteArrayList<String>()
        val serverThread = kotlin.concurrent.thread(isDaemon = true) {
            repeat(2) {
                val socket = try {
                    server.accept()
                } catch (_: java.net.SocketTimeoutException) {
                    return@thread
                }
                socket.use { accepted ->
                    accepted.soTimeout = 2_000
                    val reader = java.io.BufferedReader(
                        java.io.InputStreamReader(accepted.getInputStream(), Charsets.UTF_8)
                    )
                    val requestLine = reader.readLine() ?: return@use
                    var authorization = ""
                    while (true) {
                        val header = reader.readLine() ?: break
                        if (header.isEmpty()) break
                        if (header.startsWith("Authorization:", ignoreCase = true)) {
                            authorization = header
                        }
                    }
                    requests += "$requestLine|$authorization"
                    val firstRequest = requests.size == 1
                    val status = if (firstRequest) "302 Found" else "200 OK"
                    val location = if (firstRequest) "Location: /credential-target\r\n" else ""
                    val response = "HTTP/1.1 $status\r\n" +
                        location +
                        "Content-Length: 0\r\n" +
                        "Connection: close\r\n\r\n"
                    accepted.getOutputStream().write(response.toByteArray(Charsets.UTF_8))
                    accepted.getOutputStream().flush()
                }
            }
        }

        try {
            val client = CredentialSafeHttpClient.build {
                followRedirects(true)
                followSslRedirects(true)
                connectTimeout(2, TimeUnit.SECONDS)
                readTimeout(2, TimeUnit.SECONDS)
            }
            val request = okhttp3.Request.Builder()
                .url("http://127.0.0.1:${server.localPort}/start")
                .header("Authorization", "Bearer test-secret")
                .build()
            val response = client.newCall(request).execute()
            assertEquals(302, response.code)
            response.close()
            serverThread.join(1_500)
            assertEquals(1, requests.size)
            assertEquals("GET /start HTTP/1.1", requests.single().substringBefore("|"))
            assertEquals("Authorization: Bearer test-secret", requests.single().substringAfter("|"))
        } finally {
            server.close()
            serverThread.join(500)
        }
    }

}
