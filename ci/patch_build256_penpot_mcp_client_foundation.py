#!/usr/bin/env python3
"""Build256: add a read-only Penpot MCP transport foundation without UI or credentials."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
source = root / "app/src/main/java/com/aetherai/app/data/PenpotMcpClient.kt"
tests = root / "app/src/test/java/com/aetherai/app/data/PenpotMcpClientPolicyTest.kt"
for path in (gradle, root / "app/src/main/java/com/aetherai/app/data"):
    if not path.exists():
        raise SystemExit("Build256 required source path missing: " + str(path))

g = gradle.read_text()
if 'versionCode = 256' in g and 'versionName = "1.10.210"' in g:
    print("Build256 already applied.")
    raise SystemExit(0)
if 'versionCode = 253' not in g or 'versionName = "1.10.207"' not in g:
    raise SystemExit("Build256 requires Build253 baseline (1.10.207 / 253).")

deps = [
    'implementation("io.modelcontextprotocol:kotlin-sdk-client:0.16.0")',
    'implementation("io.ktor:ktor-client-okhttp:3.5.2")',
    'implementation("io.ktor:ktor-client-sse:3.5.2")',
]
for dep in deps:
    if dep not in g:
        anchor = '    implementation("com.squareup.okhttp3:okhttp:4.12.0")'
        if anchor not in g:
            raise SystemExit("Build256 dependency insertion anchor missing.")
        g = g.replace(anchor, anchor + "\n    " + dep, 1)

kotlin = r'''package com.aetherai.app.data

import com.aetherai.app.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.sse.SSE
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.HttpHeaders
import io.ktor.http.headers
import io.modelcontextprotocol.kotlin.sdk.client.Client
import io.modelcontextprotocol.kotlin.sdk.client.StreamableHttpClientTransport
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import java.net.URI

/** A tool discovered from Penpot, reduced to non-secret descriptive metadata. */
data class PenpotMcpToolDescriptor(
    val name: String,
    val description: String
)

/** Connection evidence from the read-only MCP preflight. */
data class PenpotMcpConnectionSnapshot(
    val serverName: String,
    val serverVersion: String,
    val overviewLoaded: Boolean,
    val exposedReadOnlyTools: List<PenpotMcpToolDescriptor>,
    val hiddenToolCount: Int
)

/**
 * Policy for the official Penpot SaaS endpoint and the first read-only capability surface.
 *
 * This deliberately excludes execute_code. Penpot executes that tool inside the live design
 * plugin, so arbitrary model-supplied JavaScript must never cross the NOUS host boundary.
 */
object PenpotMcpClientPolicy {
    const val ENDPOINT = "https://design.penpot.app/mcp/stream"

    private val modelVisibleReadOnlyTools = setOf(
        "high_level_overview",
        "penpot_api_info",
        "export_shape"
    )

    fun isTrustedEndpoint(candidate: String): Boolean {
        return try {
            val uri = URI(candidate)
            uri.scheme.equals("https", ignoreCase = true) &&
                uri.host.equals("design.penpot.app", ignoreCase = true) &&
                uri.port == -1 &&
                uri.rawUserInfo == null &&
                uri.rawQuery == null &&
                uri.rawFragment == null &&
                uri.path == "/mcp/stream"
        } catch (_: Exception) {
            false
        }
    }

    fun isModelVisibleReadOnlyTool(name: String): Boolean =
        name in modelVisibleReadOnlyTools

    fun filterModelVisibleReadOnlyTools(
        tools: List<PenpotMcpToolDescriptor>
    ): List<PenpotMcpToolDescriptor> =
        tools.filter { isModelVisibleReadOnlyTool(it.name) }.sortedBy { it.name }
}

/**
 * Read-only Penpot MCP handshake and discovery adapter.
 *
 * No generic callTool API is exposed. The only tool call made in this foundation is the
 * documented read-only high_level_overview preflight; arbitrary execute_code is never called.
 * OAuth and encrypted credential storage are intentionally implemented in the next workstream.
 */
class PenpotMcpClient {
    private var httpClient: HttpClient? = null
    private var mcpClient: Client? = null

    suspend fun connect(accessToken: String): PenpotMcpConnectionSnapshot {
        require(accessToken.isNotBlank() && accessToken.length <= 4096) {
            "A valid Penpot access token is required."
        }
        check(PenpotMcpClientPolicy.isTrustedEndpoint(PenpotMcpClientPolicy.ENDPOINT)) {
            "Penpot MCP endpoint is not trusted."
        }
        disconnect()

        val http = HttpClient(OkHttp) {
            install(SSE)
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                requestTimeoutMillis = 30_000
                socketTimeoutMillis = 45_000
            }
        }
        val client = Client(
            clientInfo = Implementation(
                name = "NOUS",
                version = BuildConfig.VERSION_NAME
            )
        )
        val transport = StreamableHttpClientTransport(
            client = http,
            url = PenpotMcpClientPolicy.ENDPOINT,
            requestBuilder = {
                headers.append(HttpHeaders.Authorization, "Bearer $accessToken")
            }
        )

        try {
            client.connect(transport)
            // Penpot AI Kit requires this read-only overview before any other Penpot tool call.
            val overview = client.callTool("high_level_overview", emptyMap())
            val discovered = client.listTools().tools.map {
                PenpotMcpToolDescriptor(
                    name = it.name,
                    description = it.description.orEmpty().take(500)
                )
            }
            val exposed = PenpotMcpClientPolicy.filterModelVisibleReadOnlyTools(discovered)
            httpClient = http
            mcpClient = client
            return PenpotMcpConnectionSnapshot(
                serverName = client.serverVersion?.name.orEmpty(),
                serverVersion = client.serverVersion?.version.orEmpty(),
                overviewLoaded = overview.content.isNotEmpty(),
                exposedReadOnlyTools = exposed,
                hiddenToolCount = (discovered.size - exposed.size).coerceAtLeast(0)
            )
        } catch (error: Throwable) {
            runCatching { client.close() }
            http.close()
            throw error
        }
    }

    suspend fun disconnect() {
        val client = mcpClient
        mcpClient = null
        runCatching { client?.close() }
        val http = httpClient
        httpClient = null
        http?.close()
    }

    fun isConnected(): Boolean = mcpClient != null && httpClient != null
}
'''
source.parent.mkdir(parents=True, exist_ok=True)
if source.exists():
    existing = source.read_text()
    if existing != kotlin:
        raise SystemExit("Build256 source file already exists with different content; refusing to overwrite.")
else:
    source.write_text(kotlin)

test = r'''package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PenpotMcpClientPolicyTest {
    @Test
    fun officialEndpointOnlyIsTrusted() {
        assertTrue(PenpotMcpClientPolicy.isTrustedEndpoint("https://design.penpot.app/mcp/stream"))
        assertFalse(PenpotMcpClientPolicy.isTrustedEndpoint("http://design.penpot.app/mcp/stream"))
        assertFalse(PenpotMcpClientPolicy.isTrustedEndpoint("https://evil.example/mcp/stream"))
        assertFalse(PenpotMcpClientPolicy.isTrustedEndpoint("https://design.penpot.app.evil.example/mcp/stream"))
        assertFalse(PenpotMcpClientPolicy.isTrustedEndpoint("https://design.penpot.app/mcp/stream?userToken=secret"))
        assertFalse(PenpotMcpClientPolicy.isTrustedEndpoint("https://user@design.penpot.app/mcp/stream"))
        assertFalse(PenpotMcpClientPolicy.isTrustedEndpoint("https://design.penpot.app/mcp/stream/"))
    }

    @Test
    fun rawCodeExecutionAndUnknownToolsAreNeverModelVisible() {
        assertFalse(PenpotMcpClientPolicy.isModelVisibleReadOnlyTool("execute_code"))
        assertFalse(PenpotMcpClientPolicy.isModelVisibleReadOnlyTool("import_image"))
        assertFalse(PenpotMcpClientPolicy.isModelVisibleReadOnlyTool("submit_feedback"))
        assertFalse(PenpotMcpClientPolicy.isModelVisibleReadOnlyTool("unknown_tool"))
    }

    @Test
    fun onlyExplicitReadOnlyToolsPassAllowlist() {
        val input = listOf(
            PenpotMcpToolDescriptor("execute_code", "Runs JavaScript"),
            PenpotMcpToolDescriptor("export_shape", "Exports a preview"),
            PenpotMcpToolDescriptor("penpot_api_info", "Reads API docs"),
            PenpotMcpToolDescriptor("high_level_overview", "Reads usage guidance"),
            PenpotMcpToolDescriptor("unknown", "Unknown")
        )
        val output = PenpotMcpClientPolicy.filterModelVisibleReadOnlyTools(input)
        assertEquals(
            listOf("export_shape", "high_level_overview", "penpot_api_info"),
            output.map { it.name }
        )
    }
}
'''
tests.parent.mkdir(parents=True, exist_ok=True)
if tests.exists():
    if tests.read_text() != test:
        raise SystemExit("Build256 test file already exists with different content; refusing to overwrite.")
else:
    tests.write_text(test)

g = g.replace("versionCode = 253", "versionCode = 256", 1)
g = g.replace('versionName = "1.10.207"', 'versionName = "1.10.210"', 1)
gradle.write_text(g)
print("Build256 read-only Penpot MCP client foundation applied; OAuth and tool execution remain out of scope.")
