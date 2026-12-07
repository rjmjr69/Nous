package com.aetherai.app.data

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
}
