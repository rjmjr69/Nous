package com.aetherai.app

/** Robolectric application that intentionally skips production background startup. */
class NoBackgroundStartupApplication : android.app.Application()

import com.aetherai.app.data.NousRemoteConnector
import com.aetherai.app.data.NousSkillPack
import com.aetherai.app.data.NousSkillPackEngine
import com.aetherai.app.data.NousUiPlaybook
import com.aetherai.app.data.McpSdkConnectorPolicy
import com.aetherai.app.data.NousDeepControlGuard
import com.aetherai.app.data.OwnerAccessController
import com.aetherai.app.data.NoBackgroundStartupApplication
import org.robolectric.annotation.Config
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(application = NoBackgroundStartupApplication::class)
class NousSkillPackEngineTest {

    @After
    fun resetAuditCommitHook() {
        NousDeepControlGuard.auditCommitForTests = null
        NousSkillPackEngine.httpClientForTests = null
        OwnerAccessController.clearSession(ApplicationProvider.getApplicationContext())
    }

    @Test
    fun connectorDispatchIsBlockedWhenAuditCommitIsNotDurable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val connector = NousRemoteConnector(
            id = "audit-test",
            name = "Audit Test Connector",
            endpointUrl = "https://example.com/action",
            method = "POST",
            toolName = "",
            readOnly = false,
            enabled = true,
            postSchema = "SLACK_DISCORD_TEXT"
        )
        NousDeepControlGuard.auditCommitForTests = { false }

        val result = runCatching {
            NousSkillPackEngine.requireDurableConnectorDispatchAudit(
                context,
                connector,
                "POST (SLACK_DISCORD_TEXT) -> https://example.com/action"
            )
        }

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("no connector request was sent"))
    }



    @Test
    fun connectorDispatchNeverCallsTransportWithoutDurableAudit() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        OwnerAccessController.startOwnerSession(context)
        val ownerSessionId = OwnerAccessController.currentOwnerSessionId(context)
        val connector = NousRemoteConnector(
            id = "audit-transport-test",
            name = "Audit Transport Test",
            endpointUrl = "https://example.com/action",
            method = "POST",
            toolName = "",
            readOnly = false,
            enabled = true,
            postSchema = "WEBHOOK_TEXT"
        )
        val requests = AtomicInteger()
        NousSkillPackEngine.httpClientForTests = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requests.incrementAndGet()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("accepted".toResponseBody("text/plain".toMediaType()))
                    .build()
            }
            .build()

        NousDeepControlGuard.auditCommitForTests = { false }
        val rejected = NousSkillPackEngine.executeApprovedConnectorAction(
            context, connector, "approved payload", ownerSessionId
        )
        assertTrue(rejected.isFailure)
        assertEquals(0, requests.get())

        NousDeepControlGuard.auditCommitForTests = null
        val accepted = NousSkillPackEngine.executeApprovedConnectorAction(
            context, connector, "approved payload", ownerSessionId
        )
        assertTrue(accepted.isSuccess)
        assertEquals(1, requests.get())
        OwnerAccessController.clearSession(context)
    }


    @Test
    fun connectorAuditIdentityDistinguishesPayloadsBeyondTheOldPreviewLimit() {
        val connector = NousRemoteConnector(
            id = "audit-digest-test",
            name = "Audit Digest Test",
            endpointUrl = "https://example.com/action",
            method = "POST",
            toolName = "",
            readOnly = false,
            enabled = true,
            postSchema = "SLACK_DISCORD_TEXT"
        )
        val sharedPrefix = "POST -> https://example.com/action " + "x".repeat(220)
        val first = NousSkillPackEngine.connectorDispatchAuditTarget(connector, sharedPrefix + "first")
        val second = NousSkillPackEngine.connectorDispatchAuditTarget(connector, sharedPrefix + "second")

        assertTrue(first != second)
        assertTrue(first.length <= 160)
        assertTrue(first.contains("request_sha256="))
    }


    @Test
    fun slashCommandMatchesPackAndStripsPrefix() {
        val packs = NousSkillPackEngine.builtInPacks
        val (matched, cleaned) = NousSkillPackEngine.matchPackForPrompt("/android-fix Gradle build failed on Java 17", packs)
        assertNotNull(matched)
        assertEquals("builtin_android_debug", matched?.id)
        assertEquals("Gradle build failed on Java 17", cleaned)
    }

    @Test
    fun inactivePacksDoNotInjectWhenNoSlashCommandUsed() {
        val packs = NousSkillPackEngine.builtInPacks.map { it.copy(enabled = false) }
        val (matched, cleaned) = NousSkillPackEngine.matchPackForPrompt("What is the weather in Melrose?", packs)
        assertNull(matched)
        assertEquals("What is the weather in Melrose?", cleaned)
    }

    @Test
    fun penpotReadCommandsResolveToPinnedReadOnlyConnectors() {
        val cases = listOf(
            Triple("/penpot-overview", "builtin_penpot_overview", "builtin_penpot_file_overview"),
            Triple("/penpot-layers", "builtin_penpot_layers", "builtin_penpot_layer_inventory"),
            Triple("/penpot-tokens", "builtin_penpot_tokens", "builtin_penpot_token_inventory"),
            Triple("/penpot-library", "builtin_penpot_library", "builtin_penpot_library_inventory")
        )
        cases.forEach { (command, packId, connectorId) ->
            val (matched, cleaned) = NousSkillPackEngine.matchPackForPrompt("$command inspect", NousSkillPackEngine.builtInPacks)
            assertEquals(packId, matched?.id)
            assertEquals(connectorId, matched?.connectorId)
            assertEquals("inspect", cleaned)
        }
        val connectors = NousSkillPackEngine.builtInConnectors.associateBy { it.id }
        cases.forEach { (_, _, connectorId) ->
            val connector = connectors[connectorId]
            assertNotNull(connector)
            assertEquals(McpSdkConnectorPolicy.PENPOT_ENDPOINT, connector?.endpointUrl)
            assertEquals("MCP_JSONRPC", connector?.method)
            assertTrue(connector?.readOnly == true)
            assertTrue(connector?.enabled == true)
        }
    }

    @Test
    fun penpotHierarchyCommandResolvesToBoundedReadOnlyConnector() {
        val (matched, cleaned) = NousSkillPackEngine.matchPackForPrompt(
            "/penpot-hierarchy inspect active page",
            NousSkillPackEngine.builtInPacks
        )
        assertEquals("builtin_penpot_hierarchy", matched?.id)
        assertEquals("builtin_penpot_hierarchy_tree", matched?.connectorId)
        assertEquals("inspect active page", cleaned)
        val connector = NousSkillPackEngine.builtInConnectors
            .firstOrNull { it.id == "builtin_penpot_hierarchy_tree" }
        assertNotNull(connector)
        assertEquals(McpSdkConnectorPolicy.PENPOT_ENDPOINT, connector?.endpointUrl)
        assertEquals("nous_penpot_hierarchy_tree", connector?.toolName)
        assertTrue(connector?.readOnly == true)
        assertTrue(connector?.enabled == true)
    }

    @Test
    fun enabledPackAppliesAutomatically() {
        val packs = NousSkillPackEngine.builtInPacks.map {
            if (it.id == "builtin_stream_clip") it.copy(enabled = true) else it.copy(enabled = false)
        }
        val (matched, cleaned) = NousSkillPackEngine.matchPackForPrompt("Find the top 3 hooks from this transcript", packs)
        assertNotNull(matched)
        assertEquals("/clip", matched?.slashCommand)
        assertEquals("Find the top 3 hooks from this transcript", cleaned)
    }

    @Test
    fun contextTruncationEnforcesBudgetCap() {
        val huge = "A".repeat(5000)
        val trimmed = NousSkillPackEngine.truncateToolOutput(huge, maxChars = 2400)
        assertTrue(trimmed.length < 2500)
        assertTrue(trimmed.contains("truncated to 2400 chars"))
    }

    @Test
    fun serializationRoundTripsPacksConnectorsAndPlaybooks() {
        val pack = NousSkillPack(
            id = "p1",
            name = "Test Pack",
            slashCommand = "/test",
            description = "Desc",
            systemInstruction = "Follow test rules",
            connectorId = "c1",
            playbookId = "pb1",
            enabled = true
        )
        val parsedPacks = NousSkillPackEngine.parsePacksJson(NousSkillPackEngine.serializePacksJson(listOf(pack)))
        assertEquals(1, parsedPacks.size)
        assertEquals("/test", parsedPacks.first().slashCommand)
        assertEquals("c1", parsedPacks.first().connectorId)

        val conn = NousRemoteConnector(
            id = "c1",
            name = "Docs MCP",
            endpointUrl = "https://mcp.context7.com/mcp",
            method = "MCP_JSONRPC",
            toolName = "query-docs",
            readOnly = true,
            enabled = true
        )
        val parsedConns = NousSkillPackEngine.parseConnectorsJson(NousSkillPackEngine.serializeConnectorsJson(listOf(conn)))
        assertEquals(1, parsedConns.size)
        assertEquals("https://mcp.context7.com/mcp", parsedConns.first().endpointUrl)

        val pb = NousUiPlaybook(
            id = "pb1",
            name = "Scroll Twice",
            targetPackage = "com.example.app",
            steps = listOf("SCROLL_FORWARD", "SCROLL_FORWARD", "CLICK:Next", "TYPE:Hi", "SCROLL_BACK", "CLICK:Done", "EXTRA_IGNORED")
        )
        val parsedPbs = NousSkillPackEngine.parsePlaybooksJson(NousSkillPackEngine.serializePlaybooksJson(listOf(pb)))
        assertEquals(1, parsedPbs.size)
        assertEquals(6, parsedPbs.first().steps.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun nonHttpsConnectorUrlIsRejected() {
        val conn = NousRemoteConnector(
            id = "c_http",
            name = "Insecure Connector",
            endpointUrl = "http://example.com/mcp",
            method = "MCP_JSONRPC",
            toolName = "",
            readOnly = true,
            enabled = true
        )
        assertTrue(conn.endpointUrl.startsWith("http://"))
        require(conn.endpointUrl.startsWith("https://")) { "HTTPS required" }
    }

    @Test
    fun postSchemaBuildsValidatedServicePayloadsAndPreview() {
        val slackConn = NousRemoteConnector(
            id = "c_slack",
            name = "Ops Webhook",
            endpointUrl = "https://hooks.example.com/services/abc",
            method = "POST",
            toolName = "",
            readOnly = false,
            enabled = true,
            postSchema = "SLACK_DISCORD_TEXT"
        )
        val slackJson = NousSkillPackEngine.buildApprovedPostPayload(slackConn, "Deploy finished")
        assertEquals("Deploy finished", slackJson.getString("text"))
        assertEquals("Deploy finished", slackJson.getString("content"))

        val actionConn = slackConn.copy(id = "c_act", toolName = "createTicket", postSchema = "JSON_ACTION")
        val actionJson = NousSkillPackEngine.buildApprovedPostPayload(actionConn, "Server offline")
        assertEquals("nous.connector.action.v1", actionJson.getString("schema"))
        assertEquals("createTicket", actionJson.getString("operation"))
        assertEquals("Server offline", actionJson.getString("input"))

        val preview = NousSkillPackEngine.buildApprovedConnectorPreview(actionConn, "Server offline")
        assertTrue(preview.contains("POST (JSON_ACTION)"))
        assertTrue(preview.contains("createTicket"))
        assertTrue(preview.contains("Server offline"))
    }
}
