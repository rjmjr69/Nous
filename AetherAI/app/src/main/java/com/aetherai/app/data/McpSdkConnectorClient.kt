package com.aetherai.app.data

import com.aetherai.app.OwnerDataAccessGate
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.sse.SSE
import io.ktor.http.HttpHeaders
import io.ktor.http.headers
import io.modelcontextprotocol.kotlin.sdk.client.Client
import io.modelcontextprotocol.kotlin.sdk.client.StreamableHttpClientTransport
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import java.net.URI
import java.net.InetAddress
import okhttp3.Dns

/** Host policy for generic MCP discovery and two pre-verified read-only profiles. */
object McpSdkConnectorPolicy {
    const val CONTEXT7_ENDPOINT = "https://mcp.context7.com/mcp"
    const val PENPOT_ENDPOINT = "https://design.penpot.app/mcp/stream"

    private val penpotReadOnlyTools = setOf("high_level_overview", "penpot_api_info", "export_shape")

    fun isSecureEndpoint(candidate: String): Boolean = try {
        val uri = URI(candidate)
        uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() && uri.port == -1 &&
            uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null
    } catch (_: Exception) { false }

    fun isAllowedEndpoint(candidate: String, connectorId: String): Boolean = when (connectorId) {
        "builtin_context7_mcp" -> isContext7Endpoint(candidate)
        "builtin_penpot_mcp" -> isPenpotEndpoint(candidate)
        else -> isSecureEndpoint(candidate)
    }

    fun isPenpotHost(candidate: String): Boolean = try {
        URI(candidate).host.equals("design.penpot.app", ignoreCase = true)
    } catch (_: Exception) { false }

    fun isPenpotEndpoint(candidate: String): Boolean = try {
        val uri = URI(candidate)
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals("design.penpot.app", ignoreCase = true) &&
            uri.port == -1 && uri.rawUserInfo == null &&
            uri.rawQuery == null && uri.rawFragment == null &&
            uri.path == "/mcp/stream"
    } catch (_: Exception) { false }

    fun isContext7Endpoint(candidate: String): Boolean = try {
        val uri = URI(candidate)
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals("mcp.context7.com", ignoreCase = true) &&
            uri.port == -1 && uri.rawUserInfo == null &&
            uri.rawQuery == null && uri.rawFragment == null &&
            uri.path == "/mcp"
    } catch (_: Exception) { false }

    fun validateResolvedAddresses(
        hostname: String,
        connectorId: String,
        addresses: List<InetAddress>
    ): List<InetAddress> = NousEndpointDnsPolicy.validateResolvedAddresses(hostname, connectorId, addresses)

    fun isPenpotReadOnlyTool(name: String): Boolean =
        name in penpotReadOnlyTools || PenpotReadOnlyInspectionPolicy.Operation.fromToolName(name) != null
    fun isAlwaysBlockedTool(name: String): Boolean = name.equals("execute_code", ignoreCase = true)
    fun requiresExplicitSessionSelection(name: String): Boolean =
        name.equals("export_shape", ignoreCase = true) ||
            PenpotReadOnlyInspectionPolicy.Operation.fromToolName(name) != null

    /** The /docs pack expects the library name first, e.g. "/docs Ktor client SSE". */
    fun firstContext7LibraryName(queryText: String): String? =
        queryText.trim().split(Regex("\\s+")).firstOrNull()?.takeIf { it.isNotBlank() }

    fun parseContext7LibraryId(raw: String): String? =
        Regex("Context7-compatible library ID:\\s*(/[^\\s]+)")
            .find(raw)?.groupValues?.getOrNull(1)
}

/**
 * Short-lived official Kotlin MCP SDK client used by NOUS-owned connector workflows.
 * The SDK owns JSON-RPC, initialization and Streamable HTTP; this class exposes only
 * host-authored read-only profiles and never a generic model-call API.
 */
class McpSdkConnectorClient {
    suspend fun queryReadOnly(
        endpointUrl: String,
        bearerToken: String,
        connectorId: String,
        toolName: String,
        queryText: String,
        selectedSessionId: String? = null,
        ownerDataGate: OwnerDataAccessGate? = null
    ): String {
        require(McpSdkConnectorPolicy.isAllowedEndpoint(endpointUrl, connectorId)) {
            "MCP endpoints must use HTTPS without URL credentials; the built-in Context7 profile is pinned to its official endpoint."
        }
        require(bearerToken.length <= 4096) { "Connector credential exceeds the supported size." }
        if (McpSdkConnectorPolicy.isPenpotEndpoint(endpointUrl)) {
            require(ownerDataGate?.canAccessOwnerData() == true) {
                "Unlock NOUS owner mode before accessing Penpot design data."
            }
        }

        return withClient(endpointUrl, bearerToken, connectorId) { client ->
            val isPenpot = McpSdkConnectorPolicy.isPenpotEndpoint(endpointUrl)
            if (isPenpot) {
                require(ownerDataGate?.canAccessOwnerData() == true) {
                    "Unlock NOUS owner mode before accessing Penpot design data."
                }
            }

            // Penpot's documented workflow requires high_level_overview before any other tool call.
            val penpotOverview = if (isPenpot) {
                try {
                    extractPenpotToolText(client.callTool("high_level_overview", emptyMap()), selectedSessionId)
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (diagnosed: PenpotConnectionHealthPolicy.DiagnosedFailure) {
                    throw diagnosed
                } catch (error: Exception) {
                    throw PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)
                }
            } else ""

            val tools = client.listTools().tools
            val availableNames = tools.map { it.name }.toSet()
            if (isPenpot && toolName.isNotBlank()) {
                require(ownerDataGate?.canAccessOwnerData() == true) {
                    "Owner access closed before the Penpot operation could start."
                }
            }

            if (connectorId == "builtin_context7_mcp") {
                require("resolve-library-id" in availableNames && "query-docs" in availableNames) {
                    "Context7 did not expose the expected read-only documentation tools."
                }
                val libraryName = McpSdkConnectorPolicy.firstContext7LibraryName(queryText)
                    ?: throw IllegalArgumentException("Use /docs [library name] [question], for example: /docs Ktor Streamable HTTP client.")
                val resolved = client.callTool(
                    "resolve-library-id",
                    mapOf("libraryName" to libraryName, "query" to queryText)
                )
                val libraryId = McpSdkConnectorPolicy.parseContext7LibraryId(extractText(resolved))
                    ?: throw IllegalStateException("Context7 did not return a recognizable library ID. No documentation query was sent.")
                val docs = client.callTool(
                    "query-docs",
                    mapOf("libraryId" to libraryId, "query" to queryText)
                )
                "Context7 library: $libraryId\n\n" + extractText(docs)
            } else if (isPenpot) {
                val safeTools = tools.filter { McpSdkConnectorPolicy.isPenpotReadOnlyTool(it.name) }
                if (toolName.isBlank() || toolName == "high_level_overview") {
                    buildString {
                        appendLine(penpotOverview)
                        appendLine()
                        appendLine("Candidate read-only Penpot tools (typed arguments still required for API info/export):")
                        safeTools.forEach { appendLine("- ${it.name}: ${it.description.orEmpty().take(300)}") }
                        appendLine("Penpot write execution is not enabled. Raw execute_code is blocked.")
                    }.trim()
                } else {
                    require(!McpSdkConnectorPolicy.isAlwaysBlockedTool(toolName)) {
                        "Raw Penpot code execution is permanently blocked by NOUS."
                    }
                    require(McpSdkConnectorPolicy.isPenpotReadOnlyTool(toolName)) {
                        "Penpot tool '$toolName' is not on the NOUS read-only allowlist."
                    }
                    if (McpSdkConnectorPolicy.requiresExplicitSessionSelection(toolName)) {
                        val selected = (PenpotSessionRegistry.selection() as? PenpotSessionRegistry.Selection.Selected)?.sessionId
                        require(!selectedSessionId.isNullOrBlank() && selectedSessionId == selected) {
                            "Select a verified Penpot design tab in owner mode before requesting this operation."
                        }
                    }
                    val operation = PenpotReadOnlyInspectionPolicy.Operation.fromToolName(toolName)
                        ?: throw IllegalStateException(
                            "This Penpot tool requires typed arguments. No host-authored read mapping is available."
                        )
                    val selected = selectedSessionId?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("Select a verified Penpot design tab before inspecting it.")
                    require(ownerDataGate?.canAccessOwnerData() == true) {
                        "Unlock NOUS owner mode before reading Penpot design data."
                    }
                    executePenpotReadOnlyInspection(client, operation, selected, ownerDataGate)
                }
            } else {
                val summary = tools.joinToString("\n") { tool ->
                    "- ${tool.name}: ${tool.description.orEmpty().take(300)}"
                }.ifBlank { "The MCP server did not advertise any tools." }
                if (toolName.isNotBlank()) {
                    throw IllegalStateException(
                        "This connector is in discovery-only mode. No host-authored read-only profile exists for '$toolName'."
                    )
                }
                summary
            }
        }
    }

    /**
     * Verifies one owner-pasted session ID with a fixed host-authored metadata-only probe.
     * This is the sole internal use of execute_code; model-authored code remains blocked.
     */
    internal suspend fun verifyPenpotSession(
        ownerDataGate: OwnerDataAccessGate,
        bearerToken: String,
        sessionId: String,
        endpointUrl: String = McpSdkConnectorPolicy.PENPOT_ENDPOINT
    ): PenpotWorkspaceMetadata {
        require(ownerDataGate.canAccessOwnerData()) {
            "Unlock NOUS owner mode before verifying Penpot tabs."
        }
        require(McpSdkConnectorPolicy.isPenpotEndpoint(endpointUrl)) {
            "Penpot session verification is pinned to the official HTTPS MCP endpoint."
        }
        require(bearerToken.isNotBlank() && bearerToken.length <= 4096 &&
            bearerToken.matches(Regex("[A-Za-z0-9._~+/-]+=*"))) {
            "Penpot authorization token is missing or invalid."
        }
        require(PenpotSessionRegistry.isValidSessionId(sessionId)) {
            "Paste the 10-character session ID copied from the Penpot MCP menu."
        }
        return withClient(endpointUrl, bearerToken, "builtin_penpot_mcp") { client ->
            // This server-side overview is static guidance and does not route to a design tab.
            try {
                extractPenpotToolText(client.callTool("high_level_overview", emptyMap()), sessionId)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (diagnosed: PenpotConnectionHealthPolicy.DiagnosedFailure) {
                throw diagnosed
            } catch (error: Exception) {
                throw PenpotConnectionHealthPolicy.asSafeException(error, sessionId)
            }
            val tools = client.listTools().tools
            require(tools.any { it.name == "execute_code" }) {
                "Penpot did not advertise the required metadata-probe tool."
            }
            require(ownerDataGate.canAccessOwnerData()) {
                "Owner access closed before Penpot session verification completed."
            }
            val result = try {
                client.callTool(
                    "execute_code",
                    mapOf(
                        "code" to PENPOT_WORKSPACE_METADATA_PROBE,
                        "sessionId" to sessionId
                    )
                )
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                throw PenpotConnectionHealthPolicy.asSafeException(error, sessionId)
            }
            val text = extractPenpotToolText(result, sessionId)
            PenpotWorkspaceMetadataParser.parse(text, sessionId)
        }
    }

    private suspend fun executePenpotReadOnlyInspection(
        client: Client,
        operation: PenpotReadOnlyInspectionPolicy.Operation,
        selectedSessionId: String,
        ownerDataGate: OwnerDataAccessGate?
    ): String {
        val gate = ownerDataGate
            ?: throw IllegalStateException("Owner access gate is unavailable.")
        require(gate.canAccessOwnerData()) {
            "Owner access closed before the Penpot inspection could start."
        }
        val currentSelection =
            (PenpotSessionRegistry.selection() as? PenpotSessionRegistry.Selection.Selected)?.sessionId
        require(currentSelection == selectedSessionId) {
            "The selected Penpot tab changed. Select the intended design tab again."
        }
        val availableTools = client.listTools().tools
        require(availableTools.any { it.name == "execute_code" }) {
            "Penpot did not advertise the required internal inspection capability."
        }
        // listTools() is a suspension point. Revalidate both owner access and the selected
        // design tab after discovery and immediately before dispatching the read.
        require(gate.canAccessOwnerData()) {
            "Owner access closed during Penpot tool discovery; no design read was sent."
        }
        val selectionAfterDiscovery =
            (PenpotSessionRegistry.selection() as? PenpotSessionRegistry.Selection.Selected)?.sessionId
        require(selectionAfterDiscovery == selectedSessionId) {
            "The selected Penpot tab changed during tool discovery. No design read was sent."
        }
        val script = PenpotReadOnlyInspectionPolicy.scriptFor(operation.toolName)
            ?: throw IllegalStateException("Penpot inspection operation is not supported.")
        val response = try {
            client.callTool(
                "execute_code",
                mapOf("code" to script, "sessionId" to selectedSessionId)
            )
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (diagnosed: PenpotConnectionHealthPolicy.DiagnosedFailure) {
            throw diagnosed
        } catch (error: Exception) {
            throw PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)
        }
        require(gate.canAccessOwnerData()) {
            "Owner access closed while Penpot inspection was running; the result was discarded."
        }
        val afterSelection =
            (PenpotSessionRegistry.selection() as? PenpotSessionRegistry.Selection.Selected)?.sessionId
        require(afterSelection == selectedSessionId) {
            "The selected Penpot tab changed while inspection was running; the result was discarded."
        }
        return PenpotReadOnlyInspectionPolicy.parseResponse(extractPenpotToolText(response, selectedSessionId), operation)
    }

    private fun extractPenpotToolText(
        result: io.modelcontextprotocol.kotlin.sdk.types.CallToolResult,
        selectedSessionId: String?
    ): String {
        val text = extractText(result)
        if (result.isError == true) {
            throw PenpotConnectionHealthPolicy.asSafeException(
                IllegalStateException(text),
                selectedSessionId
            )
        }
        return text
    }

    private suspend fun <T> withClient(
        endpointUrl: String,
        bearerToken: String,
        connectorId: String,
        block: suspend (Client) -> T
    ): T {
        val http = HttpClient(OkHttp) {
            // Connector bearer tokens must never be forwarded to a redirect target.
            followRedirects = false
            engine {
                config {
                    followRedirects(false)
                    followSslRedirects(false)
                    dns(object : Dns {
                        override fun lookup(hostname: String): List<InetAddress> =
                            McpSdkConnectorPolicy.validateResolvedAddresses(
                                hostname,
                                connectorId,
                                Dns.SYSTEM.lookup(hostname)
                            )
                    })
                }
            }
            install(SSE)
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                requestTimeoutMillis = 30_000
                socketTimeoutMillis = 45_000
            }
        }
        val client = Client(
            clientInfo = Implementation(name = "NOUS", version = "1.10.220")
        )
        val transport = StreamableHttpClientTransport(
            client = http,
            url = endpointUrl,
            requestBuilder = {
                if (bearerToken.isNotBlank()) {
                    headers.append(HttpHeaders.Authorization, "Bearer $bearerToken")
                }
            }
        )
        try {
            client.connect(transport)
            return block(client)
        } finally {
            runCatching { client.close() }
            http.close()
        }
    }

    private companion object {
        /**
         * Read-only metadata only. Never interpolate model text or user-controlled code.
         * The caller supplies the explicit sessionId as a separate MCP tool argument.
         */
        const val PENPOT_WORKSPACE_METADATA_PROBE = """
const workspace = penpotMgmt ? penpotMgmt.workspace : {
  status: penpot.currentFile ? "ready" : "none",
  fileId: penpot.currentFile?.id ?? null,
  fileName: penpot.currentFile?.name ?? null
};
return {
  fileId: workspace.fileId ?? null,
  fileName: workspace.fileName ?? null,
  workspaceState: workspace.status
};
"""
    }

    private fun extractText(result: io.modelcontextprotocol.kotlin.sdk.types.CallToolResult): String {
        if (result.isError == true) {
            val detail = result.content.filterIsInstance<TextContent>().joinToString("\n") { it.text }
            throw IllegalStateException(detail.ifBlank { "MCP tool returned an error." }.take(500))
        }
        return result.content.filterIsInstance<TextContent>()
            .joinToString("\n") { it.text }
            .ifBlank { "MCP tool returned no text content." }
    }
}
