package com.aetherai.app.data

import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

/**
 * Parses public A2A 1.0 Agent Cards as untrusted discovery metadata.
 *
 * Parsing performs no network I/O, credential acquisition, tool registration, or remote
 * execution. A valid card is not a trust grant and does not prove that an agent is free.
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
        val tags: List<String>,
        val inputModes: List<String>,
        val outputModes: List<String>
    )

    data class AgentCardProfile(
        val name: String,
        val description: String,
        val version: String,
        val providerOrganization: String?,
        val selectedInterface: AgentCardInterface,
        val skills: List<AgentCardSkill>,
        val defaultInputModes: List<String>,
        val defaultOutputModes: List<String>,
        val supportsStreaming: Boolean,
        val supportsPushNotifications: Boolean,
        val requiresAuthentication: Boolean,
        val advertisedSecuritySchemeTypes: Map<String, String>,
        val signaturePresentButUnverified: Boolean,
        val cardSha256: String
    ) {
        /** An Agent Card does not establish cost; pricing needs a separate trusted source. */
        val costIsVerifiedFree: Boolean = false

        /** Parsing metadata never grants the remote agent execution or owner-data access. */
        val executionAuthorized: Boolean = false
    }

    /** Validates a user-supplied public card URL before any network request is made. */
    fun validatePublicCardUrl(cardUrl: String): String =
        requireHttpsUri(cardUrl, "Agent Card URL").toASCIIString()

    fun parsePublicAgentCard(json: String, cardUrl: String): AgentCardProfile {
        val bytes = json.toByteArray(StandardCharsets.UTF_8)
        require(bytes.isNotEmpty() && bytes.size <= MAX_CARD_BYTES) {
            "A2A Agent Card is empty or exceeds the supported size."
        }
        val cardUri = requireHttpsUri(cardUrl, "Agent Card URL")
        val root = JSONObject(json)

        val name = readRequiredString(root, "name", 128)
        val description = readRequiredString(root, "description", 1_024)
        val version = readRequiredString(root, "version", 64)
        val providerOrganization = root.optJSONObject("provider")
            ?.let { readOptionalString(it, "organization", 128) }
            ?.takeIf { it.isNotBlank() }

        val interfaces = readInterfaces(root.optJSONArray("supportedInterfaces"), cardUri)
        val selected = interfaces.firstOrNull {
            it.protocolBinding == JSON_RPC_BINDING && it.protocolVersion == A2A_VERSION
        } ?: throw IllegalArgumentException(
            "Agent Card does not advertise a supported A2A 1.0 JSONRPC interface."
        )

        val defaultInputModes = readStringArray(
            root.optJSONArray("defaultInputModes"),
            maxItems = 16,
            maxLength = 128,
            required = true,
            field = "defaultInputModes"
        )
        val defaultOutputModes = readStringArray(
            root.optJSONArray("defaultOutputModes"),
            maxItems = 16,
            maxLength = 128,
            required = true,
            field = "defaultOutputModes"
        )
        require((defaultInputModes + defaultOutputModes).all(::isMediaType)) {
            "Agent Card default input/output modes must be valid media types."
        }

        val skills = readSkills(root.optJSONArray("skills"))
        val securitySchemeTypes = readSecuritySchemes(root.optJSONObject("securitySchemes"))
        val securityRequirements = readSecurityRequirements(
            root.optJSONArray("securityRequirements"),
            securitySchemeTypes.keys
        )

        val capabilities = root.optJSONObject("capabilities")
            ?: throw IllegalArgumentException("Agent Card must declare capabilities.")
        val supportsStreaming = readOptionalBoolean(capabilities, "streaming")
        val supportsPushNotifications = readOptionalBoolean(capabilities, "pushNotifications")
        readOptionalBoolean(capabilities, "extendedAgentCard")

        root.opt("documentationUrl")?.let {
            require(it is String) { "Agent Card documentationUrl must be text." }
            requireHttpsUri(it, "Agent Card documentation URL")
        }
        root.opt("iconUrl")?.let {
            require(it is String) { "Agent Card iconUrl must be text." }
            requireHttpsUri(it, "Agent Card icon URL")
        }

        val signaturePresent = root.optJSONArray("signatures")?.length()?.let { it > 0 } ?: false

        return AgentCardProfile(
            name = name,
            description = description,
            version = version,
            providerOrganization = providerOrganization,
            selectedInterface = selected,
            skills = skills,
            defaultInputModes = defaultInputModes,
            defaultOutputModes = defaultOutputModes,
            supportsStreaming = supportsStreaming,
            supportsPushNotifications = supportsPushNotifications,
            requiresAuthentication = securityRequirements.isNotEmpty(),
            advertisedSecuritySchemeTypes = securitySchemeTypes,
            signaturePresentButUnverified = signaturePresent,
            cardSha256 = sha256(bytes)
        )
    }

    private fun readInterfaces(array: JSONArray?, cardUri: URI): List<AgentCardInterface> {
        require(array != null && array.length() in 1..MAX_INTERFACES) {
            "Agent Card must advertise between 1 and $MAX_INTERFACES supported interfaces."
        }
        val result = mutableListOf<AgentCardInterface>()
        val seen = mutableSetOf<Triple<String, String, String>>()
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
            val identity = Triple(uri.toASCIIString(), binding, version)
            require(seen.add(identity)) { "Agent Card contains duplicate interfaces." }
            result += AgentCardInterface(uri.toASCIIString(), binding, version)
        }
        return result
    }

    private fun readSkills(array: JSONArray?): List<AgentCardSkill> {
        require(array != null && array.length() in 1..MAX_SKILLS) {
            "Agent Card must declare between 1 and $MAX_SKILLS skills."
        }
        val seenIds = mutableSetOf<String>()
        val result = mutableListOf<AgentCardSkill>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("Agent Card contains an invalid skill.")
            val id = readRequiredString(item, "id", 96)
            require(SKILL_ID.matches(id)) { "Agent Card skill ID has an invalid format." }
            require(seenIds.add(id)) { "Agent Card contains duplicate skill IDs." }
            val name = readRequiredString(item, "name", 96)
            val description = readRequiredString(item, "description", 512)
            val tags = readStringArray(
                item.optJSONArray("tags"), 16, 48, required = true, field = "skill tags"
            )
            val inputModes = readStringArray(
                item.optJSONArray("inputModes"), 16, 128, required = false, field = "skill inputModes"
            )
            val outputModes = readStringArray(
                item.optJSONArray("outputModes"), 16, 128, required = false, field = "skill outputModes"
            )
            val examples = readStringArray(
                item.optJSONArray("examples"), 8, 256, required = false, field = "skill examples"
            )
            require((inputModes + outputModes).all(::isMediaType)) {
                "Agent Card skill input/output modes must be valid media types."
            }
            result += AgentCardSkill(id, name, description, tags, inputModes, outputModes)
            // Examples are validated and bounded even though the first NOUS profile does not expose them.
            examples.size
        }
        return result
    }

    private fun readSecuritySchemes(root: JSONObject?): Map<String, String> {
        if (root == null) return emptyMap()
        require(root.length() <= MAX_SECURITY_SCHEMES) {
            "Agent Card advertises too many security schemes."
        }
        val allowed = listOf(
            "apiKeySecurityScheme",
            "httpAuthSecurityScheme",
            "oauth2SecurityScheme",
            "openIdConnectSecurityScheme",
            "mtlsSecurityScheme"
        )
        val result = linkedMapOf<String, String>()
        val keys = root.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            require(SECURITY_SCHEME_ID.matches(id)) {
                "Agent Card security scheme ID has an invalid format."
            }
            val scheme = root.optJSONObject(id)
                ?: throw IllegalArgumentException("Agent Card security scheme must be an object.")
            val present = allowed.filter { scheme.has(it) && !scheme.isNull(it) }
            require(present.size == 1) {
                "Each Agent Card security scheme must contain exactly one supported scheme definition."
            }
            require(scheme.optJSONObject(present.single()) != null) {
                "Agent Card security scheme definition must be an object."
            }
            result[id] = present.single()
        }
        return result
    }

    private fun readSecurityRequirements(
        requirements: JSONArray?,
        declaredSchemeIds: Set<String>
    ): Set<String> {
        if (requirements == null) return emptySet()
        require(requirements.length() <= MAX_SECURITY_SCHEMES) {
            "Agent Card declares too many security requirements."
        }
        val required = linkedSetOf<String>()
        for (index in 0 until requirements.length()) {
            val entry = requirements.optJSONObject(index)
                ?: throw IllegalArgumentException("Agent Card contains an invalid security requirement.")
            val schemes = entry.optJSONObject("schemes")
                ?: throw IllegalArgumentException("Agent Card security requirement must declare schemes.")
            val keys = schemes.keys()
            var count = 0
            while (keys.hasNext()) {
                val id = keys.next()
                require(id in declaredSchemeIds) {
                    "Agent Card security requirement references an undeclared scheme."
                }
                count++
                required += id
            }
            require(count > 0) { "Agent Card security requirement cannot be empty." }
        }
        return required
    }

    private fun readStringArray(
        array: JSONArray?,
        maxItems: Int,
        maxLength: Int,
        required: Boolean,
        field: String
    ): List<String> {
        if (array == null) {
            require(!required) { "Agent Card is missing required array '$field'." }
            return emptyList()
        }
        require(array.length() <= maxItems && (!required || array.length() > 0)) {
            "Agent Card array '$field' is empty or exceeds its item limit."
        }
        return (0 until array.length()).map { index ->
            val value = array.opt(index)
            require(value is String) { "Agent Card array '$field' entries must be strings." }
            value.trim().also {
                require(it.isNotEmpty() && it.length <= maxLength && it.none(Char::isISOControl)) {
                    "Agent Card array '$field' contains an invalid value."
                }
            }
        }
    }

    private fun readRequiredString(root: JSONObject, key: String, maxLength: Int): String =
        readOptionalString(root, key, maxLength).also {
            require(it.isNotBlank()) { "Agent Card field '$key' is required." }
        }

    private fun readOptionalString(root: JSONObject, key: String, maxLength: Int): String {
        if (!root.has(key)) return ""
        val value = root.opt(key)
        require(value is String) { "Agent Card field '$key' must be text." }
        return value.trim().also {
            require(it.length <= maxLength && it.none(Char::isISOControl)) {
                "Agent Card field '$key' exceeds the supported length or contains control characters."
            }
        }
    }

    private fun readOptionalBoolean(root: JSONObject, key: String): Boolean {
        if (!root.has(key) || root.isNull(key)) return false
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
        val host = uri.host
        require(!host.contains(':') && !host.matches(Regex("[0-9.]+")) &&
            !host.matches(Regex("[0-9]+"))) {
            "$field must use a DNS hostname, not an IP literal."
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

    private fun isMediaType(value: String): Boolean = MEDIA_TYPE.matches(value)

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") {
            (it.toInt() and 0xff).toString(16).padStart(2, '0')
        }

    private val SKILL_ID = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,95}")
    private val SECURITY_SCHEME_ID = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")
    private val MEDIA_TYPE = Regex("[A-Za-z0-9!#$&^_.+-]+/[A-Za-z0-9!#$&^_.+-]+")
    private const val JSON_RPC_BINDING = "JSONRPC"
    private const val A2A_VERSION = "1.0"
}
