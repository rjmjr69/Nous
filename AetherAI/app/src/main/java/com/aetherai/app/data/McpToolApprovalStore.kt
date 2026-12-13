package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.OwnerDataAccessGate
import com.aetherai.app.SecureKeyVault
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * A snapshot of the complete MCP tool definition reviewed by the owner.
 * The schema and annotations are data from an untrusted remote server.
 */
data class McpToolDefinitionSnapshot(
    val serverId: String,
    val endpointUrl: String,
    val toolName: String,
    val description: String,
    val inputSchemaJson: String,
    val outputSchemaJson: String = "{}",
    val annotationsJson: String = "{}"
)

/**
 * Stable fingerprint of the complete definition. This detects tool poisoning and
 * post-approval "rug pulls"; it does not prove that the server implementation is benign.
 */
object McpToolTrustFingerprint {
    fun compute(snapshot: McpToolDefinitionSnapshot): String {
        require(snapshot.serverId.matches(SERVER_ID_PATTERN)) { "Invalid MCP server identifier." }
        require(McpSdkConnectorPolicy.isSecureEndpoint(snapshot.endpointUrl)) {
            "MCP tool approval requires a credential-free HTTPS endpoint."
        }
        require(snapshot.toolName.matches(TOOL_NAME_PATTERN)) { "Invalid MCP tool name." }
        require(
            listOf(
                snapshot.serverId, snapshot.endpointUrl, snapshot.toolName, snapshot.description,
                snapshot.inputSchemaJson, snapshot.outputSchemaJson, snapshot.annotationsJson
            ).all(::hasWellFormedUnicode)
        ) { "MCP tool definitions must contain well-formed Unicode." }
        require(snapshot.description.length <= MAX_DESCRIPTION_CHARS)
        require(snapshot.inputSchemaJson.length in 2..MAX_SCHEMA_CHARS)
        require(snapshot.outputSchemaJson.length in 2..MAX_SCHEMA_CHARS)
        require(snapshot.annotationsJson.length in 2..MAX_ANNOTATION_CHARS)
        JSONObject(snapshot.inputSchemaJson)
        JSONObject(snapshot.outputSchemaJson)
        JSONObject(snapshot.annotationsJson)

        // Include every field that can influence model interpretation or invocation.
        // Raw JSON order changes intentionally invalidate approval rather than being normalized.
        val canonical = JSONObject()
            .put("serverId", snapshot.serverId)
            .put("endpointUrl", snapshot.endpointUrl)
            .put("toolName", snapshot.toolName)
            .put("description", snapshot.description)
            .put("inputSchema", snapshot.inputSchemaJson)
            .put("outputSchema", snapshot.outputSchemaJson)
            .put("annotations", snapshot.annotationsJson)
            .toString()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun hasWellFormedUnicode(value: String): Boolean {
        var index = 0
        while (index < value.length) {
            val current = value[index]
            when {
                Character.isHighSurrogate(current) -> {
                    if (index + 1 >= value.length || !Character.isLowSurrogate(value[index + 1])) return false
                    index += 2
                }
                Character.isLowSurrogate(current) -> return false
                else -> index++
            }
        }
        return true
    }

    private val SERVER_ID_PATTERN = Regex("[a-z0-9][a-z0-9._-]{0,63}")
    private val TOOL_NAME_PATTERN = Regex("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
    private const val MAX_DESCRIPTION_CHARS = 2_000
    private const val MAX_SCHEMA_CHARS = 16_384
    private const val MAX_ANNOTATION_CHARS = 4_096
}

/**
 * Encrypted owner-approved MCP tool-definition pins.
 *
 * Approval only records that the owner reviewed a particular server/tool definition.
 * It is NOT permission to invoke a generic remote tool. Invocation still requires a
 * host-authored adapter, local risk policy, current owner approval and execution-time
 * argument validation.
 */
class McpToolApprovalStore(
    context: Context,
    private val ownerDataGate: OwnerDataAccessGate,
    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
) {
    private val appContext = context.applicationContext
    fun approve(snapshot: McpToolDefinitionSnapshot, ownerConfirmed: Boolean): Boolean =
        synchronized(REGISTRY_LOCK) {
            if (!ownerConfirmed || !ownerDataGate.canAccessOwnerData()) return@synchronized false
            val digest = runCatching { McpToolTrustFingerprint.compute(snapshot) }.getOrNull() ?: return@synchronized false
            val existing = readRegistry() ?: return@synchronized false
            if (existing.size >= MAX_APPROVALS && approvalKey(snapshot) !in existing) return@synchronized false
            val updated = existing.toMutableMap()
            updated[approvalKey(snapshot)] = Approval(
                serverId = snapshot.serverId,
                endpointUrl = snapshot.endpointUrl,
                toolName = snapshot.toolName,
                definitionSha256 = digest,
                approvedAtMillis = System.currentTimeMillis()
            )
            persist(updated)
        }

    fun isApproved(snapshot: McpToolDefinitionSnapshot): Boolean =
        synchronized(REGISTRY_LOCK) {
            if (!ownerDataGate.canAccessOwnerData()) return@synchronized false
            val digest = runCatching { McpToolTrustFingerprint.compute(snapshot) }.getOrNull() ?: return@synchronized false
            val approval = readRegistry()?.get(approvalKey(snapshot)) ?: return@synchronized false
            val now = System.currentTimeMillis()
            approval.approvedAtMillis in (now - MAX_APPROVAL_AGE_MILLIS)..now &&
                approval.endpointUrl == snapshot.endpointUrl &&
                approval.toolName == snapshot.toolName &&
                MessageDigest.isEqual(
                    approval.definitionSha256.toByteArray(StandardCharsets.US_ASCII),
                    digest.toByteArray(StandardCharsets.US_ASCII)
                )
        }

    fun revokeServer(serverId: String): Boolean =
        synchronized(REGISTRY_LOCK) {
            if (!ownerDataGate.canAccessOwnerData() || !serverId.matches(Regex("[a-z0-9][a-z0-9._-]{0,63}"))) return@synchronized false
            val existing = readRegistry() ?: return@synchronized false
            val updated = existing.filterValues { it.serverId != serverId }
            persist(updated)
        }

    private fun readRegistry(): Map<String, Approval>? {
        // SharedPreferences may retain a failed commit in its process cache. Once a write
        // is unverified, do not treat that cached approval as durable until process reload.
        if (UNVERIFIED_PREFERENCES[preferences] == true) return null
        val encrypted = preferences.getString(KEY, null) ?: return emptyMap()
        return runCatching {
            val plaintext = SecureKeyVault.decryptLocalData(appContext, PURPOSE, encrypted)
            require(plaintext.toByteArray(StandardCharsets.UTF_8).size <= MAX_REGISTRY_BYTES)
            val root = JSONObject(plaintext)
            val array = root.optJSONArray("approvals") ?: JSONArray()
            require(array.length() <= MAX_APPROVALS)
            buildMap {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val approval = Approval(
                        serverId = item.getString("serverId"),
                        endpointUrl = item.getString("endpointUrl"),
                        toolName = item.getString("toolName"),
                        definitionSha256 = item.getString("definitionSha256"),
                        approvedAtMillis = item.getLong("approvedAtMillis")
                    )
                    require(approval.serverId.matches(Regex("[a-z0-9][a-z0-9._-]{0,63}")))
                    require(McpSdkConnectorPolicy.isSecureEndpoint(approval.endpointUrl))
                    require(approval.toolName.matches(Regex("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")))
                    require(approval.definitionSha256.matches(Regex("[a-f0-9]{64}")))
                    val key = "${approval.serverId}::${approval.toolName}"
                    require(!containsKey(key)) { "Duplicate MCP tool approval record." }
                    require(approval.approvedAtMillis > 0)
                    put(key, approval)
                }
            }
        }.getOrNull()
    }

    private fun persist(values: Map<String, Approval>): Boolean {
        if (!ownerDataGate.canAccessOwnerData() || values.size > MAX_APPROVALS) return false
        val payload = JSONObject().put("approvals", JSONArray().apply {
            values.values.sortedWith(compareBy<Approval> { it.serverId }.thenBy { it.toolName }).forEach { item ->
                put(JSONObject()
                    .put("serverId", item.serverId)
                    .put("endpointUrl", item.endpointUrl)
                    .put("toolName", item.toolName)
                    .put("definitionSha256", item.definitionSha256)
                    .put("approvedAtMillis", item.approvedAtMillis))
            }
        }).toString()
        if (payload.toByteArray(StandardCharsets.UTF_8).size > MAX_REGISTRY_BYTES) return false
        val encrypted = runCatching {
            SecureKeyVault.encryptLocalData(appContext, PURPOSE, payload)
        }.getOrNull() ?: return false
        UNVERIFIED_PREFERENCES[preferences] = true
        val committed = runCatching { preferences.edit().putString(KEY, encrypted).commit() }.getOrDefault(false)
        if (!committed) return false
        val readBack = preferences.getString(KEY, null) ?: return false
        val verified = runCatching {
            SecureKeyVault.decryptLocalData(appContext, PURPOSE, readBack)
        }.getOrNull() ?: return false
        if (verified != payload || !ownerDataGate.canAccessOwnerData()) return false
        UNVERIFIED_PREFERENCES.remove(preferences)
        return true
    }

    private fun approvalKey(snapshot: McpToolDefinitionSnapshot): String =
        "${snapshot.serverId}::${snapshot.toolName}"

    private data class Approval(
        val serverId: String,
        val endpointUrl: String,
        val toolName: String,
        val definitionSha256: String,
        val approvedAtMillis: Long
    )

    private companion object {
        val REGISTRY_LOCK = Any()
        val UNVERIFIED_PREFERENCES = java.util.WeakHashMap<SharedPreferences, Boolean>()
        const val PREFS_NAME = "mcp_tool_trust_v1"
        const val KEY = "encrypted_approval_registry"
        const val PURPOSE = "mcp_tool_trust_registry_v1"
        const val MAX_APPROVALS = 256
        const val MAX_REGISTRY_BYTES = 256 * 1024
        const val MAX_APPROVAL_AGE_MILLIS = 90L * 24 * 60 * 60 * 1000
    }
}
