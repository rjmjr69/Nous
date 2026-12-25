package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.OwnerDataAccessGate
import com.aetherai.app.SecureKeyVault
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.security.MessageDigest

/**
 * Encrypted owner pairing for A2A Agent Cards.
 *
 * Pairing pins the exact card fingerprint and selected endpoint origin. It does not grant
 * blanket data-egress approval: every task send/status/cancel operation still requires a
 * fresh explicit approval and an unlocked owner session.
 */
class A2aAgentPairingStore(
    context: Context,
    private val ownerDataGate: OwnerDataAccessGate,
    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
) {
    private val appContext = context.applicationContext

    fun approve(profile: A2aAgentCardPolicy.AgentCardProfile, ownerConfirmed: Boolean): Boolean =
        synchronized(REGISTRY_LOCK) {
            if (!ownerConfirmed || !ownerDataGate.canAccessOwnerData()) return@synchronized false
            val entry = profile.toPairingEntry() ?: return@synchronized false
            val existing = readRegistry() ?: return@synchronized false
            if (existing.size >= MAX_PAIRINGS && entry.key !in existing) return@synchronized false
            val updated = existing.toMutableMap()
            updated[entry.key] = entry
            persist(updated)
        }

    fun isApproved(profile: A2aAgentCardPolicy.AgentCardProfile): Boolean =
        synchronized(REGISTRY_LOCK) {
            if (!ownerDataGate.canAccessOwnerData()) return@synchronized false
            val candidate = profile.toPairingEntry() ?: return@synchronized false
            val approved = readRegistry()?.get(candidate.key) ?: return@synchronized false
            val now = System.currentTimeMillis()
            approved.approvedAtMillis in (now - MAX_APPROVAL_AGE_MILLIS)..now &&
                approved.origin == candidate.origin &&
                approved.cardSha256 == candidate.cardSha256 &&
                MessageDigest.isEqual(
                    approved.cardSha256.toByteArray(Charsets.US_ASCII),
                    candidate.cardSha256.toByteArray(Charsets.US_ASCII)
                )
        }

    fun revoke(profile: A2aAgentCardPolicy.AgentCardProfile): Boolean =
        synchronized(REGISTRY_LOCK) {
            if (!ownerDataGate.canAccessOwnerData()) return@synchronized false
            val candidate = profile.toPairingEntry() ?: return@synchronized false
            val existing = readRegistry() ?: return@synchronized false
            if (candidate.key !in existing) return@synchronized true
            persist(existing - candidate.key)
        }

    private fun A2aAgentCardPolicy.AgentCardProfile.toPairingEntry(): Pairing? {
        val fingerprint = cardSha256.takeIf { it.matches(Regex("[a-f0-9]{64}")) } ?: return null
        val endpoint = runCatching { URI(selectedInterface.url) }.getOrNull() ?: return null
        if (!endpoint.scheme.equals("https", true) || endpoint.host.isNullOrBlank() ||
            endpoint.rawUserInfo != null || endpoint.rawQuery != null || endpoint.rawFragment != null
        ) return null
        val port = if (endpoint.port == -1) 443 else endpoint.port
        val origin = "https://${endpoint.host.lowercase()}:$port"
        val key = sha256("$origin\n$fingerprint")
        return Pairing(key, origin, fingerprint, System.currentTimeMillis())
    }

    private fun readRegistry(): Map<String, Pairing>? {
        if (UNVERIFIED_PREFERENCES[preferences] == true) return null
        val encrypted = preferences.getString(KEY, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(SecureKeyVault.decryptLocalData(appContext, PURPOSE, encrypted))
            require(root.optInt("version") == 1)
            val rows = root.optJSONArray("pairings") ?: JSONArray()
            require(rows.length() <= MAX_PAIRINGS)
            buildMap {
                for (index in 0 until rows.length()) {
                    val row = rows.getJSONObject(index)
                    val pairing = Pairing(
                        key = row.getString("key"),
                        origin = row.getString("origin"),
                        cardSha256 = row.getString("cardSha256"),
                        approvedAtMillis = row.getLong("approvedAtMillis")
                    )
                    require(pairing.key.matches(Regex("[a-f0-9]{64}")))
                    require(pairing.cardSha256.matches(Regex("[a-f0-9]{64}")))
                    require(pairing.origin.startsWith("https://") && pairing.origin.length <= 512)
                    require(pairing.approvedAtMillis > 0)
                    require(put(pairing.key, pairing) == null)
                }
            }
        }.getOrNull()
    }

    private fun persist(pairings: Map<String, Pairing>): Boolean {
        val payload = JSONObject()
            .put("version", 1)
            .put("pairings", JSONArray().also { array ->
                pairings.values.forEach { pairing ->
                    array.put(JSONObject()
                        .put("key", pairing.key)
                        .put("origin", pairing.origin)
                        .put("cardSha256", pairing.cardSha256)
                        .put("approvedAtMillis", pairing.approvedAtMillis))
                }
            }).toString()
        val encrypted = runCatching {
            SecureKeyVault.encryptLocalData(appContext, PURPOSE, payload)
        }.getOrNull() ?: return false
        val committed = runCatching { preferences.edit().putString(KEY, encrypted).commit() }.getOrDefault(false)
        if (!committed) {
            UNVERIFIED_PREFERENCES[preferences] = true
            return false
        }
        val verified = runCatching {
            val readBack = preferences.getString(KEY, null) ?: return@runCatching false
            val rows = JSONObject(SecureKeyVault.decryptLocalData(appContext, PURPOSE, readBack))
                .optJSONArray("pairings") ?: return@runCatching false
            if (rows.length() != pairings.size) return@runCatching false
            pairings.all { (key, expected) ->
                val actual = (0 until rows.length())
                    .map { rows.getJSONObject(it) }
                    .singleOrNull { it.optString("key") == key }
                    ?: return@all false
                actual.optString("origin") == expected.origin &&
                    actual.optString("cardSha256") == expected.cardSha256 &&
                    actual.optLong("approvedAtMillis") == expected.approvedAtMillis
            }
        }.getOrDefault(false)
        if (!verified) {
            UNVERIFIED_PREFERENCES[preferences] = true
            return false
        }
        UNVERIFIED_PREFERENCES.remove(preferences)
        return true
    }

    private data class Pairing(
        val key: String,
        val origin: String,
        val cardSha256: String,
        val approvedAtMillis: Long
    )

    companion object {
        private const val PREFS_NAME = "nous_a2a_agent_pairings"
        private const val KEY = "encrypted_pairing_registry"
        private const val PURPOSE = "a2a_agent_pairing_v1"
        private const val MAX_PAIRINGS = 64
        private const val MAX_APPROVAL_AGE_MILLIS = 90L * 24 * 60 * 60 * 1000
        private val REGISTRY_LOCK = Any()
        private val UNVERIFIED_PREFERENCES = java.util.WeakHashMap<SharedPreferences, Boolean>()

        private fun sha256(value: String): String =
            MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
    }
}
