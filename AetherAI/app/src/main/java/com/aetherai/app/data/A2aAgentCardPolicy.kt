package com.aetherai.app.data

import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

/**
 * Parses public A2A 1.0 Agent Cards as untrusted discovery metadata.
 *
 * This class deliberately performs no network I/O, credential acquisition, tool registration,
 * or remote execution. A valid card is not a trust grant and does not prove that an agent is free.
 */
object A2aAgentCardPolicy {
    const val MAX_CARD_BYTES = 64 * 1024
    const val MAX_INTERFACES = 8
    const val MAX_SKILLS = 64
    const val MAX_SECURITY_SCHEMES = 16

    data class AgentCardInterface(
        val url: String,
        val protocolBinding: String,
        val protocolVersion: String
    )

    data class AgentCardSkill(
        val id: String,
        val name: String,
        val description: String,
        val tags: List<String>
    )

    data class AgentCardProfile(
        val name: String,
        val description: String,
        val version: String,
        val providerOrganization: String?,
        val selectedInterface: AgentCardInterface,
        val skills: List<AgentCardSkill>,
        val supportsStreaming: Boolean,
        val supportsPushNotifications: Boolean,
        val requiresAuthentication: Boolean,
        val advertisedSecuritySchemeIds: Set<String>,
        val signaturePresentButUnverified: Boolean,
        val cardSha256: String
    ) {
        /** A2A Agent Cards do not establish cost; pricing needs a separate trusted source. */
        val costIsVerifiedFree: Boolean = false

        /** Parsing metadata never grants the remote agent execution or owner-data access. */
        val executionAuthorized: Boolean = false
    }

    fun parsePublicAgentCard(json: String, cardUrl: String): AgentCardProfile {
        val bytes = json.toByteArray(StandardCharsets.UTF_8)
        require(bytes.isNotEmpty() && bytes.size <= MAX_CARD_BYTES) {
            "A2A Agent Card is empty or exceeds the supported size."
        }
        val cardUri = requireHttpsUri(cardUrl, "Agent Card URL")
        val root = JSONObject(json)

        val name = readRequiredString(root, "name", 128)
        val description = readOptionalString(root, "description", 1_024)
        val version = readRequiredString(root, "version", 64)
        val providerOrganization = root.optJSONObject("provider")
            ?.let { readOptionalString(it, "organization", 128) }
            ?.takeIf { it.isNotBlank() }

        val interfaces = readInterfaces(root.optJSONArray("supportedInterfaces"), cardUri)
        val selected = interfaces.firstOrNull {
            it.protocolBinding == JSON_RPC_BINDING && it.protocolVersion == A2A_VERSION
        } ?: throw IllegalArgumentException("Agent Card does not advertise a supported A2A 1.0 JSONRPC interface.")

        val skills = readSkills(root.optJSONArray("skills"))
        val securitySchemeIds = readSecuritySchemeIds(root)
        val securityRequirements = root.optJSONArray("security")
        val requiresAuthentication = securityRequirements != null && securityRequirements.length() > 0
        if (requiresAuthentication) {
            for (index in 0 until securityRequirements!!.length()) {
                val requirement = securityRequirements.optJSONObject(index)
                    ?: throw IllegalArgumentException("Agent Card contains an invalid security requirement.")
                val keys = requirement.keys()
                while (keys.hasNext()) {
                    val schemeId = keys.next()
                    require(schemeId in securitySchemeIds) {
                        "Agent Card security requirement references an undeclared scheme."
                    }
                }
            }
        }

        val capabilities = root.optJSONObject("capabilities")
        val supportsStreaming = readOptionalBoolean(capabilities, "streaming")
        val supportsPushNotifications = readOptionalBoolean(capabilities, "pushNotifications")
        val signaturePresent = root.optJSONArray("signatures")?.length()?.let { it > 0 } ?: false

        return AgentCardProfile(
            name = name,
            description = description,
            version = version,
            providerOrganization = providerOrganization,
            selectedInterface = selected,
            skills = skills,
            supportsStreaming = supportsStreaming,
            supportsPushNotifications = supportsPushNotifications,
            requiresAuthentication = requiresAuthentication,
            advertisedSecuritySchemeIds = securitySchemeIds,
            signaturePresentButUnverified = signaturePresent,
            cardSha256 = sha256(bytes)
        )
    }

    private fun readInterfaces(array: JSONArray?, cardUri: URI): List<AgentCardInterface> {
        require(array != null && array.length() in 1..MAX_INTERFACES) {
            "Agent Card must advertise between 1 and $MAX_INTERFACES supported interfaces."
        }
        val result = mutableListOf<AgentCardInterface>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("Agent Card contains an invalid interface.")
            val endpoint = readRequiredString(item, "url", 2_048)
            val uri = requireHttpsUri(endpoint, "Agent interface URL")
            require(sameOrigin(cardUri, uri)) {
                "Agent interface must use the same HTTPS origin as the Agent Card."
            }
            val binding = readRequiredString(item, "protocolBinding", 64)
            val version = readRequiredString(item, "protocolVersion", 32)
            result += AgentCardInterface(endpoint, binding, version)
        }
        return result
    }

    private fun readSkills(array: JSONArray?): List<AgentCardSkill> {
        if (array == null) return emptyList()
        require(array.length() <= MAX_SKILLS) { "Agent Card advertises too many skills." }
        val seenIds = mutableSetOf<String>()
        val result = mutableListOf<AgentCardSkill>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("Agent Card contains an invalid skill.")
            val id = readRequiredString(item, "id", 96)
            require(seenIds.add(id)) { "Agent Card contains duplicate skill IDs." }
            val name = readRequiredString(item, "name", 96)
            val description = readOptionalString(item, "description", 512)
            val tags = readStringArray(item.optJSONArray("tags"), 16, 48)
            result += AgentCardSkill(id, name, description, tags)
        }
        return result
    }

    private fun readSecuritySchemeIds(root: JSONObject): Set<String> {
        val schemes = root.optJSONObject("securitySchemes") ?: return emptySet()
        require(schemes.length() <= MAX_SECURITY_SCHEMES) {
            "Agent Card advertises too many security schemes."
        }
        return schemes.keys().asSequence().toSet()
    }

    private fun readStringArray(array: JSONArray?, maxItems: Int, maxLength: Int): List<String> {
        if (array == null) return emptyList()
        require(array.length() <= maxItems) { "Agent Card contains too many list entries." }
        return (0 until array.length()).map { index ->
            val value = array.opt(index)
            require(value is String) { "Agent Card list entries must be strings." }
            value.trim().also {
                require(it.isNotEmpty() && it.length <= maxLength) {
                    "Agent Card list entry is blank or too long."
                }
            }
        }
    }

    private fun readRequiredString(root: JSONObject, key: String, maxLength: Int): String =
        readOptionalString(root, key, maxLength).also {
            require(it.isNotBlank()) { "Agent Card field '$key' is required." }
        }

    private fun readOptionalString(root: JSONObject, key: String, maxLength: Int): String {
        val value = root.opt(key) ?: return ""
        require(value is String) { "Agent Card field '$key' must be text." }
        val trimmed = value.trim()
        require(trimmed.length <= maxLength) { "Agent Card field '$key' exceeds the supported length." }
        return trimmed
    }

    private fun readOptionalBoolean(root: JSONObject?, key: String): Boolean {
        if (root == null || !root.has(key)) return false
        val value = root.opt(key)
        require(value is Boolean) { "Agent Card capability '$key' must be a boolean." }
        return value
    }

    private fun requireHttpsUri(raw: String, field: String): URI {
        val uri = try {
            URI(raw).normalize()
        } catch (_: Exception) {
            throw IllegalArgumentException("$field is not a valid URL.")
        }
        require(uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()) {
            "$field must use HTTPS and include a host."
        }
        require(uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null) {
            "$field cannot contain credentials, a query or a fragment."
        }
        require(uri.port == -1 || uri.port in 1..65_535) { "$field contains an invalid port." }
        require(uri.path.isNotBlank() && !uri.path.startsWith("//")) {
            "$field must contain a valid absolute path."
        }
        return uri
    }

    private fun sameOrigin(first: URI, second: URI): Boolean =
        first.scheme.equals(second.scheme, ignoreCase = true) &&
            first.host.equals(second.host, ignoreCase = true) &&
            effectivePort(first) == effectivePort(second)

    private fun effectivePort(uri: URI): Int = if (uri.port == -1) 443 else uri.port

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private const val JSON_RPC_BINDING = "JSONRPC"
    private const val A2A_VERSION = "1.0"
}
