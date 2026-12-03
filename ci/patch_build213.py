#!/usr/bin/env python3
"""Build213: bind trusted agent runtime to owner sessions and expose fixed read-only tools."""
from pathlib import Path
import sys

root = Path(sys.argv[1])
controller = root / "app/src/main/java/com/aetherai/app/data/OwnerAccessController.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
schema = root / "app/src/main/java/com/aetherai/app/agent/AgentToolSchemaBuilder.kt"
runtime = root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
test = root / "app/src/test/java/com/aetherai/app/agent/AgentToolSchemaBuilderTest.kt"
gradle = root / "app/build.gradle.kts"

s = controller.read_text()
if 'private const val SESSION_ID = "session_id"' not in s:
    anchor = '    private const val SESSION_MODE = "session_mode"\n'
    if anchor not in s:
        raise SystemExit("OwnerAccessController session constant anchor missing")
    s = s.replace(anchor, anchor + '    private const val SESSION_ID = "session_id"\n', 1)
old = """    fun startOwnerSession(context: Context) {
        prefs(context).edit().putString(SESSION_MODE, "owner")
            .putLong(SESSION_EXPIRY, System.currentTimeMillis() + 12L * 60L * 60L * 1000L).apply()
    }

    fun clearSession(context: Context) {
        prefs(context).edit().remove(SESSION_MODE).remove(SESSION_EXPIRY).apply()
    }
"""
new = """    fun startOwnerSession(context: Context) {
        val p = prefs(context)
        val sessionId = java.util.UUID.randomUUID().toString()
        val saved = p.edit().putString(SESSION_MODE, "owner")
            .putString(SESSION_ID, sessionId)
            .putLong(SESSION_EXPIRY, System.currentTimeMillis() + 12L * 60L * 60L * 1000L)
            .commit()
        if (!saved) clearSession(context)
    }

    /** Opaque session binding for app-owned approvals; never derived from PIN or account identity. */
    fun currentOwnerSessionId(context: Context): String {
        if (!isOwnerSessionActive(context)) return ""
        val p = prefs(context)
        val existing = p.getString(SESSION_ID, "").orEmpty()
        if (existing.matches(Regex("^[0-9a-fA-F-]{36}$"))) return existing
        // Migrate an already-authenticated legacy session without extending its expiry.
        val generated = java.util.UUID.randomUUID().toString()
        return if (p.edit().putString(SESSION_ID, generated).commit()) generated else ""
    }

    fun clearSession(context: Context) {
        prefs(context).edit().remove(SESSION_MODE).remove(SESSION_EXPIRY).remove(SESSION_ID).commit()
    }
"""
if old in s:
    s = s.replace(old, new, 1)
elif "fun currentOwnerSessionId(context: Context)" not in s:
    raise SystemExit("OwnerAccessController session lifecycle anchor missing")
controller.write_text(s)

schema.write_text("""package com.aetherai.app.agent

import com.aetherai.app.data.ProviderToolDefinition
import org.json.JSONArray
import org.json.JSONObject

/** Converts app-owned tool specs to strict OpenAI-compatible function schemas. */
object AgentToolSchemaBuilder {
    fun fromSpec(spec: AgentToolSpec): ProviderToolDefinition {
        val properties = JSONObject()
        spec.argumentTypes.toSortedMap().forEach { (name, type) ->
            val jsonType = when (type) {
                AgentArgumentType.STRING -> "string"
                AgentArgumentType.BOOLEAN -> "boolean"
                AgentArgumentType.NUMBER -> "number"
            }
            properties.put(name, JSONObject().put("type", jsonType))
        }
        val parameters = JSONObject()
            .put("type", "object")
            .put("properties", properties)
            .put("additionalProperties", false)
        if (spec.requiredArguments.isNotEmpty()) {
            parameters.put("required", JSONArray(spec.requiredArguments.sorted()))
        }
        return ProviderToolDefinition(spec.name, spec.description, parameters.toString())
    }

    /** Only tools with registered trusted handlers are eligible for model advertisement. */
    fun executableDefinitions(registry: AgentToolRegistry): List<ProviderToolDefinition> =
        registry.listTools()
            .filter { registry.isExecutable(it.name) }
            .map(::fromSpec)
}
""")

runtime.write_text("""package com.aetherai.app.agent

import android.content.Context
import com.aetherai.app.data.OwnerAccessController
import com.aetherai.app.data.ProviderToolDefinition
import com.aetherai.app.data.WebSearchHelper

/**
 * App-owned composition root for the first read-only agent tools.
 * Model output cannot register handlers, change availability or issue approval grants.
 */
class NousAgentToolRuntime private constructor(
    private val guestSessionManager: GuestSessionManager,
    private val ownerSessionIdProvider: () -> String,
    val approvalGrantManager: AgentApprovalGrantManager,
    val registry: AgentToolRegistry,
    val planValidator: AgentTaskPlanValidator,
    val taskExecutor: AgentTaskExecutor
) {
    fun currentOwnerSessionId(): String = ownerSessionIdProvider()

    /** Tools are not even advertised in guest mode or without a live owner session. */
    fun availableToolDefinitions(): List<ProviderToolDefinition> {
        if (currentOwnerSessionId().isBlank()) return emptyList()
        if (guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION) {
            return emptyList()
        }
        return AgentToolSchemaBuilder.executableDefinitions(registry)
    }

    companion object {
        fun create(context: Context, guestSessionManager: GuestSessionManager): NousAgentToolRuntime {
            val appContext = context.applicationContext
            val ownerSessionId = { OwnerAccessController.currentOwnerSessionId(appContext) }
            val approvals = AgentApprovalGrantManager(isOwnerSessionActive = { candidate -> ownerSessionId() == candidate })
            val registry = AgentToolRegistry(
                guestSessionManager = guestSessionManager,
                approvalGrantManager = approvals,
                isOwnerSessionActive = { candidate -> candidate.isNotBlank() && ownerSessionId() == candidate }
            )

            registry.register(
                AgentToolSpec(
                    name = "nous.web_search",
                    description = "Search public web sources for a user-requested topic and return bounded excerpts and citations.",
                    argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                    requiredArguments = setOf("query"),
                    risk = AgentActionRisk.READ_ONLY,
                    availability = AgentToolAvailability.AVAILABLE,
                    capabilityTags = setOf("web", "research", "read_only")
                ),
                AgentToolHandler { arguments ->
                    val query = (arguments["query"] as? String).orEmpty().trim()
                    val result = WebSearchHelper.lookupInstantContext(query)
                    if (result == null) {
                        AgentToolResult(AgentToolResultStatus.FAILED, "No public search result was available for that query.")
                    } else {
                        AgentToolResult(
                            AgentToolResultStatus.SUCCEEDED,
                            "Retrieved public search context. Retrieval is not independent fact verification.",
                            mapOf(
                                "query" to result.query.take(500),
                                "title" to result.sourceTitle.take(300),
                                "sourceUrl" to result.sourceUrl.take(2_000),
                                "summary" to result.summary.take(6_000),
                                "citations" to result.citations.take(8).map { citation ->
                                    mapOf(
                                        "index" to citation.index,
                                        "title" to citation.title.take(300),
                                        "url" to citation.url.take(2_000),
                                        "domain" to citation.domain.take(300),
                                        "snippet" to citation.snippet.take(500)
                                    )
                                }
                            )
                        )
                    }
                }
            )

            registry.register(
                AgentToolSpec(
                    name = "nous.fetch_source_preview",
                    description = "Fetch a bounded text-only preview from a public URL with private-network and redirect protections.",
                    argumentTypes = mapOf("url" to AgentArgumentType.STRING),
                    requiredArguments = setOf("url"),
                    risk = AgentActionRisk.READ_ONLY,
                    availability = AgentToolAvailability.AVAILABLE,
                    capabilityTags = setOf("web", "research", "source_preview", "read_only")
                ),
                AgentToolHandler { arguments ->
                    val url = (arguments["url"] as? String).orEmpty().trim()
                    val capture = ResearchSourceIntelligence.retrieve(url)
                    if (capture == null) {
                        AgentToolResult(
                            AgentToolResultStatus.FAILED,
                            "The URL could not be safely retrieved. It may be blocked, unsupported or unavailable."
                        )
                    } else {
                        AgentToolResult(
                            AgentToolResultStatus.SUCCEEDED,
                            "Retrieved a bounded source preview. This records provenance and does not verify factual accuracy.",
                            mapOf(
                                "requestedUrl" to capture.requestedUrl,
                                "finalUrl" to capture.finalUrl,
                                "title" to capture.title,
                                "excerpt" to capture.excerpt,
                                "retrievedAtMillis" to capture.retrievedAtMillis,
                                "contentSha256" to capture.contentSha256
                            )
                        )
                    }
                }
            )

            val validator = AgentTaskPlanValidator(registry)
            val executor = AgentTaskExecutor(registry, validator)
            return NousAgentToolRuntime(
                guestSessionManager, ownerSessionId, approvals, registry, validator, executor
            )
        }
    }
}
""")

test.write_text("""package com.aetherai.app.agent

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolSchemaBuilderTest {
    @Test
    fun emitsStrictObjectSchemaFromAppOwnedSpec() {
        val spec = AgentToolSpec(
            name = "nous.web_search",
            description = "Search public sources.",
            argumentTypes = mapOf(
                "query" to AgentArgumentType.STRING,
                "limit" to AgentArgumentType.NUMBER,
                "includeArchived" to AgentArgumentType.BOOLEAN
            ),
            requiredArguments = setOf("query", "limit"),
            risk = AgentActionRisk.READ_ONLY,
            availability = AgentToolAvailability.AVAILABLE
        )

        val definition = AgentToolSchemaBuilder.fromSpec(spec)
        val schema = JSONObject(definition.parametersJson)
        val properties = schema.getJSONObject("properties")

        assertEquals("nous.web_search", definition.name)
        assertEquals("object", schema.getString("type"))
        assertFalse(schema.getBoolean("additionalProperties"))
        assertEquals("string", properties.getJSONObject("query").getString("type"))
        assertEquals("number", properties.getJSONObject("limit").getString("type"))
        assertEquals("boolean", properties.getJSONObject("includeArchived").getString("type"))
        assertEquals("limit", schema.getJSONArray("required").getString(0))
        assertEquals("query", schema.getJSONArray("required").getString(1))
    }

    @Test
    fun doesNotAdvertiseToolsWithoutTrustedHandlers() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { false }
        registry.register(
            AgentToolSpec(
                name = "nous.unavailable",
                description = "Not wired.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.AVAILABLE
            )
        )

        assertTrue(AgentToolSchemaBuilder.executableDefinitions(registry).isEmpty())
    }

    @Test
    fun rejectsExtraArgumentsAtRegistryBoundary() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { false }
        registry.register(
            AgentToolSpec(
                name = "nous.read",
                description = "Read-only test tool.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )

        assertTrue(registry.validateArgumentsFor("nous.read", mapOf("query" to "ok")).isEmpty())
        assertTrue(registry.validateArgumentsFor("nous.read", mapOf("query" to "ok", "extra" to "no")).isNotEmpty())
    }
}
""")

s = activity.read_text()
if "private var nousAgentToolRuntime:" not in s:
    anchor = "class MainActivity : ComponentActivity() {"
    if anchor not in s:
        raise SystemExit("MainActivity class anchor missing")
    s = s.replace(anchor, anchor + "\n    private var nousAgentToolRuntime: com.aetherai.app.agent.NousAgentToolRuntime? = null", 1)
anchor = '        val guestSessionManager = com.aetherai.app.agent.GuestSessionManager { android.os.SystemClock.elapsedRealtime() }\n'
replacement = anchor + '        nousAgentToolRuntime = com.aetherai.app.agent.NousAgentToolRuntime.create(applicationContext, guestSessionManager)\n'
if anchor in s:
    s = s.replace(anchor, replacement, 1)
elif "NousAgentToolRuntime.create(applicationContext, guestSessionManager)" not in s:
    raise SystemExit("MainActivity guest manager runtime composition anchor missing")
activity.write_text(s)

lines = gradle.read_text().splitlines(keepends=True)
code_i = next((i for i, line in enumerate(lines) if "versionCode" in line and "=" in line), None)
name_i = next((i for i, line in enumerate(lines) if "versionName" in line and "=" in line), None)
if code_i is None or name_i is None:
    raise SystemExit("Could not safely locate NOUS version declarations.")
code_line = lines[code_i]
left, right = code_line.split("=", 1)
current = int(right.strip())
if current == 212:
    lines[code_i] = left.rstrip() + " = 213" + ("\n" if code_line.endswith("\n") else "")
    name_line = lines[name_i]
    q1, q2 = name_line.find('"'), name_line.find('"', name_line.find('"') + 1)
    if q1 < 0 or q2 < 0:
        raise SystemExit("NOUS versionName is not a quoted string.")
    parts = name_line[q1 + 1:q2].split(".")
    if len(parts) < 3 or not parts[-1].isdigit():
        raise SystemExit("Unexpected NOUS versionName format.")
    parts[-1] = str(int(parts[-1]) + 1)
    lines[name_i] = name_line[:q1 + 1] + ".".join(parts) + name_line[q2:]
    gradle.write_text("".join(lines))
elif current != 213:
    raise SystemExit(f"Unexpected NOUS versionCode {current}; expected 212 or 213.")

print("Build213 owner-session binding and trusted read-only tool runtime applied.")
