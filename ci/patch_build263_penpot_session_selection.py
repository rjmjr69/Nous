#!/usr/bin/env python3
"""Build263: owner-pasted Penpot session verification and explicit selection."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app"
data = main / "data"
tests = root / "app/src/test/java/com/aetherai/app/data"
activity = main / "MainActivity.kt"
engine = data / "NousSkillPackEngine.kt"
for path in (gradle, data, tests, activity, engine):
    if not path.exists():
        raise SystemExit("Build263 required path missing: " + str(path))

g = gradle.read_text()
if 'versionCode = 263' in g and 'versionName = "1.10.217"' in g:
    print("Build263 already applied.")
    raise SystemExit(0)
if 'versionCode = 262' not in g or 'versionName = "1.10.216"' not in g:
    raise SystemExit("Build263 requires Build262 baseline (1.10.216 / 262).")

for name, target in [
    ("PenpotSessionRegistry.kt", data / "PenpotSessionRegistry.kt"),
    ("PenpotWorkspaceMetadataParser.kt", data / "PenpotWorkspaceMetadataParser.kt"),
    ("McpSdkConnectorClient.kt", data / "McpSdkConnectorClient.kt"),
    ("PenpotSessionRegistryTest.kt", tests / "PenpotSessionRegistryTest.kt"),
    ("PenpotWorkspaceMetadataParserTest.kt", tests / "PenpotWorkspaceMetadataParserTest.kt"),
    ("McpSdkConnectorPolicySessionTest.kt", tests / "McpSdkConnectorPolicySessionTest.kt"),
    ("OwnerDataAccessGatePenpotTest.kt", root / "app/src/test/java/com/aetherai/app/OwnerDataAccessGatePenpotTest.kt"),
]:
    source = repo / "ci/overlays/build263" / name
    if not source.is_file():
        raise SystemExit("Build263 overlay missing: " + str(source))
    shutil.copyfile(source, target)

activity_text = activity.read_text()
for item in [
    "import com.aetherai.app.data.McpSdkConnectorClient",
    "import com.aetherai.app.data.PenpotSessionRegistry",
]:
    if item not in activity_text:
        anchor = "import com.aetherai.app.data.PenpotOAuthCallbackResult"
        if anchor not in activity_text:
            raise SystemExit("Build263 could not find Build262 MainActivity import anchor.")
        activity_text = activity_text.replace(anchor, anchor + "\n" + item, 1)

ui_marker = '                    Text("1. Workflow & Skill Packs ('
if ui_marker not in activity_text:
    raise SystemExit("Build263 could not find Skill Pack dialog insertion point.")
ui = """                    Text("Penpot design tabs", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Open a Penpot tab, choose its MCP menu, and copy the session ID. Paste it here. NOUS verifies that exact tab, then waits for your separate selection—even if it is the only tab.",
                        color = Muted,
                        fontSize = 10.sp
                    )
                    var penpotSessionIdInput by remember { mutableStateOf("") }
                    var penpotSessions by remember { mutableStateOf(PenpotSessionRegistry.snapshot()) }
                    var selectedPenpotSessionId by remember { mutableStateOf(PenpotSessionRegistry.selectedSessionId()) }
                    LaunchedEffect(canAccessPenpot) {
                        if (!canAccessPenpot) {
                            PenpotSessionRegistry.clear()
                            penpotSessions = emptyList()
                            selectedPenpotSessionId = null
                            penpotSessionIdInput = ""
                        }
                    }
                    OutlinedTextField(
                        value = penpotSessionIdInput,
                        onValueChange = { penpotSessionIdInput = it.trim().take(PenpotSessionRegistry.MAX_SESSION_ID_LENGTH) },
                        label = { Text("Penpot MCP session ID") },
                        placeholder = { Text("o37vgcqsvt") },
                        singleLine = true,
                        enabled = canAccessPenpot && penpotStore.hasStoredToken(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            if (!canAccessPenpot) {
                                packStatusMsg = "Unlock owner mode before managing Penpot tabs."
                            } else {
                                packStatusMsg = "Verifying the exact Penpot tab with a read-only metadata probe…"
                                scope.launch {
                                    runCatching {
                                        check(ownerDataGate.canAccessOwnerData()) {
                                            "Unlock NOUS owner mode before reading the saved Penpot token."
                                        }
                                        val token = penpotStore.loadToken(
                                            PenpotOAuthClientMetadata.ISSUER,
                                            PenpotOAuthClientMetadata.RESOURCE
                                        ) ?: error("Authorize Penpot first.")
                                        val verified = McpSdkConnectorClient().verifyPenpotSession(
                                            ownerDataGate,
                                            token.accessToken,
                                            penpotSessionIdInput.trim()
                                        )
                                        check(ownerDataGate.canAccessOwnerData()) {
                                            "Owner access closed before the Penpot tab could be added."
                                        }
                                        check(PenpotSessionRegistry.observeVerifiedSession(verified, System.currentTimeMillis())) {
                                            "NOUS already holds the maximum number of verified Penpot tabs. Remove one before adding another."
                                        }
                                        penpotSessions = PenpotSessionRegistry.snapshot()
                                        selectedPenpotSessionId = PenpotSessionRegistry.selectedSessionId()
                                        penpotSessionIdInput = ""
                                        verified
                                    }.onSuccess { verified ->
                                        packStatusMsg = if (verified.workspaceState == "ready") {
                                            "Verified: " + (verified.fileName ?: "Penpot design tab") + ". Tap Select below; NOUS has not selected it automatically."
                                        } else {
                                            "Penpot tab verified, but no ready file is open. Open a file in that tab and verify its session ID again."
                                        }
                                    }.onFailure { err ->
                                        packStatusMsg = err.message ?: "Could not verify that Penpot tab."
                                    }
                                }
                            }
                        },
                        enabled = canAccessPenpot && penpotStore.hasStoredToken() &&
                            penpotSessionIdInput.length == PenpotSessionRegistry.MAX_SESSION_ID_LENGTH,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Verify & add Penpot tab", color = Cyan, fontSize = 11.sp)
                    }
                    if (!canAccessPenpot) {
                        Text("Unlock owner mode to view or manage verified Penpot tabs.", color = Muted, fontSize = 10.sp)
                    } else if (penpotSessions.isEmpty()) {
                        Text("No Penpot tabs have been verified in this NOUS session.", color = Muted, fontSize = 10.sp)
                    } else {
                        penpotSessions.forEach { session ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Text(session.label + " • " + session.status.name, color = if (session.status == PenpotSessionRegistry.Status.ACTIVE) Cyan else Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Session: " + session.sessionId + " • File: " + (session.fileId ?: "none") + " • Workspace: " + session.workspaceState.name.lowercase(),
                                    color = Muted,
                                    fontSize = 9.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val selected = PenpotSessionRegistry.selectSession(session.sessionId)
                                            selectedPenpotSessionId = PenpotSessionRegistry.selectedSessionId()
                                            packStatusMsg = if (selected) {
                                                "Owner selected " + session.label + ". Future design operations must use this exact tab; no fallback is allowed."
                                            } else {
                                                "This tab is not ready. Open a Penpot file and verify it again."
                                            }
                                        },
                                        enabled = canAccessPenpot && session.status == PenpotSessionRegistry.Status.ACTIVE
                                    ) {
                                        Text(if (selectedPenpotSessionId == session.sessionId) "Selected" else "Select", fontSize = 10.sp)
                                    }
                                    TextButton(
                                        onClick = {
                                            PenpotSessionRegistry.disconnectSession(session.sessionId)
                                            penpotSessions = PenpotSessionRegistry.snapshot()
                                            selectedPenpotSessionId = PenpotSessionRegistry.selectedSessionId()
                                            packStatusMsg = "Removed this tab from the NOUS in-memory session registry."
                                        },
                                        enabled = canAccessPenpot
                                    ) {
                                        Text("Remove", color = Color(0xFFFF8A80), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

"""
if "Verify & add Penpot tab" not in activity_text:
    activity_text = activity_text.replace(ui_marker, ui + ui_marker, 1)
activity_text = activity_text.replace(
    "NousSkillPackEngine.resolveForPrompt(context, latestUserQuery)",
    "NousSkillPackEngine.resolveForPrompt(context, latestUserQuery, ownerDataGate)",
    1
)
activity_text = activity_text.replace(
    """LaunchedEffect(ownerDataGate.canAccessOwnerData()) {
        if (!ownerDataGate.canAccessOwnerData()) oauthStatusBanner = null
    }""",
    """LaunchedEffect(ownerDataGate.canAccessOwnerData()) {
        if (!ownerDataGate.canAccessOwnerData()) {
            oauthStatusBanner = null
            PenpotSessionRegistry.clear()
        }
    }""",
    1
)

activity.write_text(activity_text)

engine_text = engine.read_text()
if "import com.aetherai.app.OwnerDataAccessGate" not in engine_text:
    engine_text = engine_text.replace(
        "package com.aetherai.app.data",
        "package com.aetherai.app.data\n\nimport com.aetherai.app.OwnerDataAccessGate",
        1
    )
engine_start = engine_text.find("    suspend fun queryConnectorReadOnly(")
engine_end = engine_text.find("\n    /** Builds a validated, schema-specific JSON payload", engine_start)
if engine_start < 0 or engine_end < 0:
    raise SystemExit("Build263 could not locate the generic connector read-only routing method.")
new_engine_method = """    suspend fun queryConnectorReadOnly(
        context: Context,
        connector: NousRemoteConnector,
        queryText: String,
        ownerDataGate: OwnerDataAccessGate? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(connector.endpointUrl.startsWith("https://", ignoreCase = true)) {
                "Insecure HTTP connector blocked. Reconfigure this connector using HTTPS."
            }
            if (McpSdkConnectorPolicy.isPenpotHost(connector.endpointUrl)) {
                require(ownerDataGate?.canAccessOwnerData() == true) {
                    "Unlock NOUS owner mode before accessing Penpot design data."
                }
                require(McpSdkConnectorPolicy.isPenpotEndpoint(connector.endpointUrl)) {
                    "The hosted Penpot connector is pinned to its official MCP endpoint."
                }
                val token = PenpotOAuthEncryptedStore(context)
                    .loadToken(PenpotOAuthClientMetadata.ISSUER, PenpotOAuthClientMetadata.RESOURCE)
                    ?.accessToken ?: error("Authorize Penpot in owner mode before using its MCP connector.")
                val selectedSessionId =
                    (PenpotSessionRegistry.selection() as? PenpotSessionRegistry.Selection.Selected)?.sessionId
                McpSdkConnectorClient().queryReadOnly(
                    endpointUrl = connector.endpointUrl,
                    bearerToken = token,
                    connectorId = connector.id,
                    toolName = connector.toolName,
                    queryText = queryText,
                    selectedSessionId = selectedSessionId,
                    ownerDataGate = ownerDataGate
                )
            } else {
                val token = loadConnectorToken(context, connector.id)
                when (connector.method.uppercase()) {
                    "GET" -> {
                        val reqBuilder = Request.Builder()
                            .url(connector.endpointUrl)
                            .header("Accept", "application/json, text/event-stream, text/plain")
                        if (token.isNotBlank()) reqBuilder.header("Authorization", "Bearer " + token)
                        reqBuilder.get()
                        httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                            val body = resp.body?.string().orEmpty()
                            if (!resp.isSuccessful) {
                                throw IllegalStateException("Connector HTTP " + resp.code + ": " + body.take(180))
                            }
                            truncateToolOutput(body.ifBlank { "Connector returned empty response." })
                        }
                    }
                    "POST" -> throw IllegalStateException(
                        "POST is not permitted for a read-only connector. Configure it as an approval-gated action."
                    )
                    else -> truncateToolOutput(
                        McpSdkConnectorClient().queryReadOnly(
                            endpointUrl = connector.endpointUrl,
                            bearerToken = token,
                            connectorId = connector.id,
                            toolName = connector.toolName,
                            queryText = queryText
                        )
                    )
                }
            }
        }
    }"""
engine_text = engine_text[:engine_start] + new_engine_method + engine_text[engine_end:]
engine_text = engine_text.replace(
    "suspend fun resolveForPrompt(context: Context, rawPrompt: String): SkillPackResolution",
    "suspend fun resolveForPrompt(context: Context, rawPrompt: String, ownerDataGate: OwnerDataAccessGate? = null): SkillPackResolution",
    1
)
engine_text = engine_text.replace(
    "queryConnectorReadOnly(context, conn, cleanedQuery).getOrElse",
    "queryConnectorReadOnly(context, conn, cleanedQuery, ownerDataGate).getOrElse",
    1
)
engine.write_text(engine_text)
g = g.replace("versionCode = 262", "versionCode = 263", 1)
g = g.replace('versionName = "1.10.216"', 'versionName = "1.10.217"', 1)
gradle.write_text(g)
print("Build263 explicit Penpot session verification and owner selection applied.")
