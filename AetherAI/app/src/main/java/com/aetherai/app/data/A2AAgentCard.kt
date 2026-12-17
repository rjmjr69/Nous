package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.net.IDN
import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale

data class A2AAgentSkill(
    val id: String,
    val name: String,
    val description: String,
    val tags: List<String>,
    val examples: List<String>,
    val inputModes: List<String>,
    val outputModes: List<String>
)

data class A2AAgentCardSnapshot(
    val name: String,
    val description: String,
    val agentUrl: String,
    val endpointOrigin: String,
    val version: String,
    val protocolVersion: String,
    val skills: List<A2AAgentSkill>,
    val defaultInputModes: List<String>,
    val defaultOutputModes: List<String>,
    val supportsStreaming: Boolean,
    val supportsPushNotifications: Boolean,
    val supportsStateTransitionHistory: Boolean,
    val securitySchemeTypes: Map<String, String>,
    val fingerprint: String
)

/**
 * Conservative URL-shape policy for owner-added A2A Agent Cards.
 * This parser checks hostname syntax only; it does not resolve DNS or make network requests.
 * Any future HTTP client must independently block private/reserved resolved IPs, revalidate
 * redirects and DNS answers, and enforce same-origin policy at connection time.
 */
object A2AEndpointPolicy {
    fun normalizeBaseUrl(raw: String): String? = runCatching {
        val uri = URI(raw.trim())
        if (!uri.scheme.equals("https", ignoreCase = true) ||
            uri.host.isNullOrBlank() ||
            uri.rawUserInfo != null ||
            uri.rawQuery != null ||
            uri.rawFragment != null ||
            uri.port != -1 ||
            uri.path !in setOf("", "/")
        ) return null

        val host = IDN.toASCII(uri.host, IDN.USE_STD3_ASCII_RULES).lowercase(Locale.ROOT)
        if (!isPublicDnsHostname(host)) return null
        "https://$host"
    }.getOrNull()

    fun discoveryUrl(normalizedBaseUrl: String): String? {
        val normalized = normalizeBaseUrl(normalizedBaseUrl) ?: return null
        return "$normalized/.well-known/agent-card.json"
    }

    fun isSameOriginAgentUrl(rawAgentUrl: String, expectedOrigin: String): Boolean = runCatching {
        val uri = URI(rawAgentUrl)
        if (!uri.scheme.equals("https", ignoreCase = true) ||
            uri.host.isNullOrBlank() ||
            uri.rawUserInfo != null ||
            uri.rawQuery != null ||
            uri.rawFragment != null ||
            uri.port != -1
        ) return false
        val host = IDN.toASCII(uri.host, IDN.USE_STD3_ASCII_RULES).lowercase(Locale.ROOT)
        isPublicDnsHostname(host) && "https://$host" == expectedOrigin
    }.getOrDefault(false)

    private fun isPublicDnsHostname(host: String): Boolean {
        if (host.isBlank() || NousEndpointDnsPolicy.isIpLiteral(host)) return false
        if (!host.contains('.')) return false
        if (host == "localhost" || host.endsWith(".localhost") ||
            host.endsWith(".local") || host.endsWith(".internal") ||
            host.endsWith(".test") || host.endsWith(".example") ||
            host.endsWith(".invalid")
        ) return false
        return host.length <= 253 && host.split('.').all { label ->
            label.isNotBlank() && label.length <= 63 &&
                label.first().isLetterOrDigit() && label.last().isLetterOrDigit() &&
                label.all { it.isLetterOrDigit() || it == '-' }
        }
    }
}

/**
 * Parses only bounded Agent Card metadata. Remote descriptions, examples and skill tags are
 * untrusted data and must never be interpreted as instructions or execution authority.
 */
object A2AAgentCardParser {
    const val MAX_CARD_BYTES = 256 * 1024
    const val MAX_SKILLS = 32
    private const val SUPPORTED_PROTOCOL_VERSION = "1.0.0"

    fun parse(rawJson: String, expectedOrigin: String): A2AAgentCardSnapshot {
        require(rawJson.toByteArray(StandardCharsets.UTF_8).size <= MAX_CARD_BYTES) {
            "A2A Agent Card exceeds the supported size."
        }
        require(A2AEndpointPolicy.normalizeBaseUrl(expectedOrigin) == expectedOrigin) {
            "Expected A2A origin is not a normalized public HTTPS origin."
        }
        val root = JSONObject(rawJson)
        val name = requiredString(root, "name", 120)
        val description = optionalString(root, "description", 2_000)
        val agentUrl = requiredString(root, "url", 2_048)
        require(A2AEndpointPolicy.isSameOriginAgentUrl(agentUrl, expectedOrigin)) {
            "A2A Agent Card URL must remain on the approved HTTPS origin."
        }
        val version = requiredString(root, "version", 40)
        val protocolVersion = requiredString(root, "protocolVersion", 20)
        require(protocolVersion == SUPPORTED_PROTOCOL_VERSION) {
            "Unsupported A2A protocol version."
        }

        val skillsJson = root.optJSONArray("skills") ?: JSONArray()
        require(skillsJson.length() <= MAX_SKILLS) { "A2A Agent Card advertises too many skills." }
        val skills = (0 until skillsJson.length()).map { index ->
            val skill = skillsJson.optJSONObject(index)
                ?: throw IllegalArgumentException("A2A skill entry must be an object.")
            A2AAgentSkill(
                id = requiredString(skill, "id", 100),
                name = requiredString(skill, "name", 120),
                description = optionalString(skill, "description", 1_000),
                tags = stringList(skill.optJSONArray("tags"), 16, 64),
                examples = stringList(skill.optJSONArray("examples"), 8, 500),
                inputModes = stringList(skill.optJSONArray("inputModes"), 8, 80),
                outputModes = stringList(skill.optJSONArray("outputModes"), 8, 80)
            )
        }
        require(skills.map { it.id }.distinct().size == skills.size) {
            "A2A Agent Card contains duplicate skill IDs."
        }

        val defaultInputModes = stringList(root.optJSONArray("defaultInputModes"), 8, 80)
            .ifEmpty { listOf("text/plain") }
        val defaultOutputModes = stringList(root.optJSONArray("defaultOutputModes"), 8, 80)
            .ifEmpty { listOf("text/plain") }
        val capabilities = root.optJSONObject("capabilities") ?: JSONObject()
        val schemes = root.optJSONObject("securitySchemes") ?: JSONObject()
        val schemeKeys = schemes.keys().asSequence().toList()
        require(schemeKeys.size <= 16) { "A2A Agent Card advertises too many security schemes." }
        val schemeTypes = schemeKeys.associateWith { key ->
            val scheme = schemes.optJSONObject(key)
                ?: throw IllegalArgumentException("A2A security scheme must be an object.")
            requiredString(scheme, "type", 40)
        }

        val digest = MessageDigest.getInstance("SHA-256")
            .digest((expectedOrigin + "\n" + rawJson).toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { byte -> (byte.toInt() and 0xff).toString(16).padStart(2, '0') }
        return A2AAgentCardSnapshot(
            name = name,
            description = description,
            agentUrl = agentUrl,
            endpointOrigin = expectedOrigin,
            version = version,
            protocolVersion = protocolVersion,
            skills = skills,
            defaultInputModes = defaultInputModes,
            defaultOutputModes = defaultOutputModes,
            supportsStreaming = capabilities.optBoolean("streaming", false),
            supportsPushNotifications = capabilities.optBoolean("pushNotifications", false),
            supportsStateTransitionHistory = capabilities.optBoolean("stateTransitionHistory", false),
            securitySchemeTypes = schemeTypes,
            fingerprint = "sha256:$digest"
        )
    }

    private fun requiredString(json: JSONObject, key: String, maxLength: Int): String {
        val value = json.optString(key, "").trim()
        require(value.isNotBlank() && value.length <= maxLength) {
            "A2A Agent Card field '$key' is missing or invalid."
        }
        return value
    }

    private fun optionalString(json: JSONObject, key: String, maxLength: Int): String {
        val value = json.optString(key, "").trim()
        require(value.length <= maxLength) { "A2A Agent Card field '$key' exceeds its size limit." }
        return value
    }

    private fun stringList(array: JSONArray?, maxItems: Int, maxLength: Int): List<String> {
        if (array == null) return emptyList()
        require(array.length() <= maxItems) { "A2A Agent Card list exceeds its item limit." }
        return (0 until array.length()).map { index ->
            val value = array.optString(index, "").trim()
            require(value.isNotBlank() && value.length <= maxLength) {
                "A2A Agent Card list contains an invalid value."
            }
            value
        }.distinct()
    }
}
