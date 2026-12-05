package com.aetherai.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.nio.charset.StandardCharsets

/** Owner-invoked public manifest check; it never uses OAuth credentials or a Penpot MCP key. */
object PenpotBridgeManifestChecker {
    const val PINNED_PLUGIN_COMMIT = "b743058ca4bb4d470ac3265687bac614a3337c37"
    const val MANIFEST_URL = "https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json"
    const val MAX_MANIFEST_BYTES = 64 * 1024
    const val CONNECT_TIMEOUT_MILLIS = 8_000
    const val READ_TIMEOUT_MILLIS = 8_000

    private const val PENPOT_ORIGIN = "https://design.penpot.app"
    private const val EXPECTED_NAME = "NOUS Penpot Read-Only Bridge"
    private const val EXPECTED_SCOPE = "workspace"
    private const val EXPECTED_VERSION = 2
    private val expectedPermissions = setOf("user:read", "content:read", "library:read")

    enum class State { AVAILABLE, NOT_PUBLISHED, ASSET_MISSING, CORS_BLOCKED, INVALID_MANIFEST, NETWORK_ERROR }

    data class CheckResult(val state: State, val message: String)

    data class ManifestInfo(
        val name: String,
        val codeAsset: String,
        val iconAsset: String,
        val permissions: Set<String>
    )

    fun isAllowedManifestUrl(candidate: String): Boolean = try {
        val uri = URI(candidate)
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals("raw.githubusercontent.com", ignoreCase = true) &&
            uri.port == -1 && uri.rawUserInfo == null &&
            uri.rawQuery == null && uri.rawFragment == null &&
            uri.path == "/rjmjr69/Nous/" + PINNED_PLUGIN_COMMIT + "/penpot-readonly-plugin/dist/manifest.json"
    } catch (_: Exception) { false }

    fun isAllowedAssetUrl(candidate: String): Boolean = try {
        val uri = URI(candidate)
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals("raw.githubusercontent.com", ignoreCase = true) &&
            uri.port == -1 && uri.rawUserInfo == null &&
            uri.rawQuery == null && uri.rawFragment == null &&
            uri.path in setOf(
                "/rjmjr69/Nous/" + PINNED_PLUGIN_COMMIT + "/penpot-readonly-plugin/dist/plugin.js",
                "/rjmjr69/Nous/" + PINNED_PLUGIN_COMMIT + "/penpot-readonly-plugin/dist/icon.svg"
            )
    } catch (_: Exception) { false }

    fun hasAllowedCorsHeader(value: String?): Boolean =
        value == "*" || value == PENPOT_ORIGIN

    fun parseManifest(body: String): ManifestInfo {
        require(body.toByteArray(StandardCharsets.UTF_8).size in 1..MAX_MANIFEST_BYTES) {
            "Penpot bridge manifest is empty or exceeds the size limit."
        }
        val json = JSONObject(body)
        require(json.optString("name") == EXPECTED_NAME) {
            "The published manifest is not the NOUS Read-Only Bridge."
        }
        require(json.optString("scope") == EXPECTED_SCOPE) {
            "The published bridge manifest does not use workspace scope."
        }
        require(json.optInt("version", -1) == EXPECTED_VERSION) {
            "The published bridge manifest version is not supported."
        }
        val code = json.optString("code")
        val icon = json.optString("icon")
        require(code == "plugin.js" && icon == "icon.svg") {
            "The published bridge manifest contains an unapproved asset path."
        }
        val permissionsJson: JSONArray = json.optJSONArray("permissions")
            ?: throw IllegalArgumentException("The bridge manifest permission list is missing.")
        val permissions = (0 until permissionsJson.length()).map { permissionsJson.getString(it) }
        require(permissions.size == permissions.toSet().size && permissions.toSet() == expectedPermissions) {
            "The published bridge does not have the exact NOUS read-only permission set."
        }
        return ManifestInfo(EXPECTED_NAME, code, icon, permissions.toSet())
    }

    fun resolveAssetUrl(manifestUrl: String, assetName: String): String {
        require(isAllowedManifestUrl(manifestUrl)) { "Manifest URL is not on the pinned raw GitHub commit." }
        require(assetName == "plugin.js" || assetName == "icon.svg") {
            "Bridge asset path is not approved."
        }
        val resolved = URI(manifestUrl).resolve(assetName).toString()
        require(isAllowedAssetUrl(resolved)) { "Resolved bridge asset URL is not approved." }
        return resolved
    }

    suspend fun check(): CheckResult = withContext(Dispatchers.IO) {
        try {
            val manifestResponse = request(MANIFEST_URL, "GET", MAX_MANIFEST_BYTES)
            if (manifestResponse.status == HttpURLConnection.HTTP_NOT_FOUND ||
                manifestResponse.status == HttpURLConnection.HTTP_FORBIDDEN
            ) {
                return@withContext CheckResult(
                    State.NOT_PUBLISHED,
                    "The pinned NOUS bridge manifest was not found on raw.githubusercontent.com (HTTP " + manifestResponse.status +
                        "). Verify the pinned commit and dist/manifest.json file in the public repository."
                )
            }
            if (manifestResponse.status != HttpURLConnection.HTTP_OK) {
                return@withContext CheckResult(
                    State.NETWORK_ERROR,
                    "The pinned raw GitHub host returned HTTP " + manifestResponse.status +
                        ". The bridge install status could not be verified."
                )
            }
            if (!isAllowedManifestUrl(manifestResponse.finalUrl.toString())) {
                return@withContext CheckResult(
                    State.INVALID_MANIFEST,
                    "The bridge manifest redirected outside the pinned raw GitHub commit URL. No Penpot connection was attempted."
                )
            }
            if (!hasAllowedCorsHeader(manifestResponse.accessControlAllowOrigin)) {
                return@withContext CheckResult(
                    State.CORS_BLOCKED,
                    "The bridge manifest does not allow browser requests from Penpot. Use a static host that serves Access-Control-Allow-Origin: * or https://design.penpot.app, such as Cloudflare Pages or Netlify."
                )
            }

            val manifest = try {
                parseManifest(manifestResponse.body.orEmpty())
            } catch (_: Exception) {
                return@withContext CheckResult(
                    State.INVALID_MANIFEST,
                    "The published manifest is missing required NOUS identity, workspace scope, exact read-only permissions, or approved asset paths."
                )
            }

            val codeUrl = resolveAssetUrl(MANIFEST_URL, manifest.codeAsset)
            val iconUrl = resolveAssetUrl(MANIFEST_URL, manifest.iconAsset)
            val codeResponse = request(codeUrl, "GET", 0)
            val iconResponse = request(iconUrl, "GET", 0)
            if (codeResponse.status != HttpURLConnection.HTTP_OK ||
                iconResponse.status != HttpURLConnection.HTTP_OK ||
                !isAllowedAssetUrl(codeResponse.finalUrl.toString()) ||
                !isAllowedAssetUrl(iconResponse.finalUrl.toString())
            ) {
                return@withContext CheckResult(
                    State.ASSET_MISSING,
                    "The read-only manifest is published, but its plugin.js or icon.svg asset is missing or redirected. Re-run the Penpot bridge publishing workflow."
                )
            }

            if (!hasAllowedCorsHeader(codeResponse.accessControlAllowOrigin) ||
                !hasAllowedCorsHeader(iconResponse.accessControlAllowOrigin)
            ) {
                return@withContext CheckResult(
                    State.CORS_BLOCKED,
                    "The bridge assets do not allow browser requests from Penpot. Use a static host that serves Access-Control-Allow-Origin: * or https://design.penpot.app."
                )
            }

            CheckResult(
                State.AVAILABLE,
                "The pinned raw GitHub manifest and both static assets are reachable with browser CORS access, and the manifest has the exact read-only permission set. This verifies installation availability only; it does not connect a Penpot tab or read design data."
            )
        } catch (_: Exception) {
            CheckResult(
                State.NETWORK_ERROR,
                "Could not reach the pinned public raw GitHub bridge manifest. Check the network connection and try again. No Penpot key or OAuth credential was used."
            )
        }
    }

    private data class HttpResponse(
        val status: Int,
        val finalUrl: URI,
        val body: String?,
        val accessControlAllowOrigin: String?
    )

    private fun request(url: String, method: String, maxBodyBytes: Int): HttpResponse {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MILLIS
            readTimeout = READ_TIMEOUT_MILLIS
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json, */*")
            setRequestProperty("Origin", PENPOT_ORIGIN)
            setRequestProperty("Cache-Control", "no-cache")
        }
        try {
            val status = connection.responseCode
            val finalUrl = URI(connection.url.toString())
            val body = if (method == "GET" && status == HttpURLConnection.HTTP_OK && maxBodyBytes > 0) {
                val length = connection.contentLengthLong
                require(length < 0 || length <= maxBodyBytes) {
                    "Penpot bridge manifest exceeds the size limit."
                }
                val output = ByteArrayOutputStream()
                connection.inputStream.use { input ->
                    val buffer = ByteArray(4096)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(output.size() + count <= maxBodyBytes) {
                            "Penpot bridge manifest exceeds the size limit."
                        }
                        output.write(buffer, 0, count)
                    }
                }
                String(output.toByteArray(), StandardCharsets.UTF_8)
            } else null
            return HttpResponse(
                status,
                finalUrl,
                body,
                connection.getHeaderField("Access-Control-Allow-Origin")
            )
        } finally {
            connection.disconnect()
        }
    }
}
