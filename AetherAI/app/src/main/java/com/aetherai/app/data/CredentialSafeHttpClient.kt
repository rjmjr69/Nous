package com.aetherai.app.data

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Builds clients for requests carrying credentials or sensitive account metadata.
 *
 * Redirects are disabled after caller configuration so a later timeout/configuration
 * call cannot accidentally re-enable forwarding credentials to a redirected host.
 */
internal object CredentialSafeHttpClient {
    fun build(configure: OkHttpClient.Builder.() -> Unit = {}): OkHttpClient {
        val builder = OkHttpClient.Builder().apply(configure)
        return builder
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    fun standardConnectTimeout(): Long = TimeUnit.SECONDS.toMillis(15)
}
