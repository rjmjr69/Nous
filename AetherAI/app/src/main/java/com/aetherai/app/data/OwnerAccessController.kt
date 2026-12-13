package com.aetherai.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

object OwnerAccessPolicy {
    fun isValidPin(pin: String): Boolean = pin.matches(Regex("^[0-9]{6,12}$"))
    fun lockoutMillis(failedAttempts: Int): Long = when {
        failedAttempts >= 12 -> 30L * 60L * 1000L
        failedAttempts >= 8 -> 5L * 60L * 1000L
        failedAttempts >= 5 -> 30L * 1000L
        else -> 0L
    }
    fun isSessionActive(expiresAt: Long, now: Long): Boolean = expiresAt > now
    fun remainingSessionMillis(expiresAt: Long, now: Long): Long = (expiresAt - now).coerceAtLeast(0L)
}

/** Owner PIN and recovery verification use a non-exportable Android Keystore HMAC key. */
object OwnerAccessController {
    private const val PREFS = "nous_owner_access"
    private const val KEY_ALIAS = "nous_owner_access_hmac_v1"
    private const val PIN_SALT = "pin_salt"
    private const val PIN_HASH = "pin_hash"
    private const val PIN_LENGTH = "pin_length"
    private const val RECOVERY_SALT = "recovery_salt"
    private const val RECOVERY_HASH = "recovery_hash"
    private const val FAILURES = "failed_attempts"
    private const val LOCKED_UNTIL = "locked_until"
    private const val SESSION_MODE = "session_mode"
    private const val SESSION_ID = "session_id"
    private const val SESSION_EXPIRY = "session_expiry"
    private val random = SecureRandom()

    fun isConfigured(context: Context): Boolean = prefs(context).contains(PIN_HASH) && prefs(context).contains(PIN_SALT)

    fun register(context: Context, pin: String): String? {
        if (!OwnerAccessPolicy.isValidPin(pin) || isConfigured(context)) return null
        val key = getOrCreateKey() ?: return null
        val pinSalt = ByteArray(32).also(random::nextBytes)
        val recovery = generateRecoveryCode()
        val recoverySalt = ByteArray(32).also(random::nextBytes)
        val pinHash = calculate(key, pinSalt, pin) ?: return null
        val recoveryHash = calculate(key, recoverySalt, recovery) ?: return null
        val p = prefs(context)
        val saved = p.edit()
            .putString(PIN_SALT, encode(pinSalt)).putString(PIN_HASH, encode(pinHash))
            .putInt(PIN_LENGTH, pin.length)
            .putString(RECOVERY_SALT, encode(recoverySalt)).putString(RECOVERY_HASH, encode(recoveryHash))
            .putInt(FAILURES, 0).remove(LOCKED_UNTIL).commit()
        if (!saved) {
            // Do not leave an in-memory registration that was never durably committed.
            p.edit().remove(PIN_SALT).remove(PIN_HASH).remove(PIN_LENGTH)
                .remove(RECOVERY_SALT).remove(RECOVERY_HASH).remove(FAILURES).remove(LOCKED_UNTIL).commit()
            return null
        }
        return recovery
    }

    /** Stored length is non-secret metadata used only to submit a complete PIN without guessing. */
    fun expectedPinLength(context: Context): Int = prefs(context).getInt(PIN_LENGTH, 0).takeIf { it in 6..12 } ?: 0

    /** Returns null on success, otherwise a safe user-facing error. */
    fun verifyPin(context: Context, pin: String): String? {
        val p = prefs(context)
        val lockout = lockoutMessage(p)
        if (lockout != null) return lockout
        if (!OwnerAccessPolicy.isValidPin(pin)) return "Enter your 6–12 digit owner PIN."
        val key = getExistingKey() ?: return "The secure owner key is unavailable. Your data has not been changed."
        val salt = decode(p.getString(PIN_SALT, "").orEmpty()) ?: return "Owner security data is incomplete. Use your recovery code."
        val expected = decode(p.getString(PIN_HASH, "").orEmpty()) ?: return "Owner security data is incomplete. Use your recovery code."
        val actual = calculate(key, salt, pin) ?: return "Secure verification is unavailable on this device."
        return if (MessageDigest.isEqual(expected, actual)) {
            check(p.edit().putInt(PIN_LENGTH, pin.length).commit()) { "Could not persist owner PIN length metadata." }
            clearFailures(p); null
        } else {
            recordFailure(p)
            lockoutMessage(p) ?: "That owner PIN is incorrect."
        }
    }

    /** Verify recovery and rotate both the owner PIN and one-time recovery code. */
    fun resetPinWithRecovery(context: Context, recoveryCode: String, newPin: String): String? {
        val p = prefs(context)
        if (lockoutMessage(p) != null || !OwnerAccessPolicy.isValidPin(newPin)) return null
        val key = getExistingKey() ?: return null
        val salt = decode(p.getString(RECOVERY_SALT, "").orEmpty()) ?: return null
        val expected = decode(p.getString(RECOVERY_HASH, "").orEmpty()) ?: return null
        val actual = calculate(key, salt, recoveryCode.trim().uppercase()) ?: return null
        if (!MessageDigest.isEqual(expected, actual)) { recordFailure(p); return null }
        val nextRecovery = generateRecoveryCode()
        val pinSalt = ByteArray(32).also(random::nextBytes)
        val recoverySalt = ByteArray(32).also(random::nextBytes)
        val pinHash = calculate(key, pinSalt, newPin) ?: return null
        val recoveryHash = calculate(key, recoverySalt, nextRecovery) ?: return null
        val previousPinSalt = p.getString(PIN_SALT, null)
        val previousPinHash = p.getString(PIN_HASH, null)
        val previousPinLength = p.getInt(PIN_LENGTH, 0)
        val previousRecoverySalt = p.getString(RECOVERY_SALT, null)
        val previousRecoveryHash = p.getString(RECOVERY_HASH, null)
        val previousFailures = p.getInt(FAILURES, 0)
        val previousLockedUntil = p.getLong(LOCKED_UNTIL, 0L)
        val saved = p.edit().putString(PIN_SALT, encode(pinSalt)).putString(PIN_HASH, encode(pinHash))
            .putString(RECOVERY_SALT, encode(recoverySalt)).putString(RECOVERY_HASH, encode(recoveryHash))
            .putInt(PIN_LENGTH, newPin.length)
            .putInt(FAILURES, 0).remove(LOCKED_UNTIL).commit()
        if (!saved) {
            // Restore the previous credential set in memory/disk when rotation was not durable.
            val rollback = p.edit()
            if (previousPinSalt == null) rollback.remove(PIN_SALT) else rollback.putString(PIN_SALT, previousPinSalt)
            if (previousPinHash == null) rollback.remove(PIN_HASH) else rollback.putString(PIN_HASH, previousPinHash)
            if (previousRecoverySalt == null) rollback.remove(RECOVERY_SALT) else rollback.putString(RECOVERY_SALT, previousRecoverySalt)
            if (previousRecoveryHash == null) rollback.remove(RECOVERY_HASH) else rollback.putString(RECOVERY_HASH, previousRecoveryHash)
            if (previousPinLength in 6..12) rollback.putInt(PIN_LENGTH, previousPinLength) else rollback.remove(PIN_LENGTH)
            rollback.putInt(FAILURES, previousFailures)
            if (previousLockedUntil > 0L) rollback.putLong(LOCKED_UNTIL, previousLockedUntil) else rollback.remove(LOCKED_UNTIL)
            rollback.commit()
            return null
        }
        return nextRecovery
    }

    fun startOwnerSession(context: Context) {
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

    fun ownerSessionExpiryMillis(context: Context): Long =
        prefs(context).getLong(SESSION_EXPIRY, 0L)

    fun clearSession(context: Context) {
        prefs(context).edit().remove(SESSION_MODE).remove(SESSION_EXPIRY).remove(SESSION_ID).commit()
    }

    fun isOwnerSessionActive(context: Context, now: Long = System.currentTimeMillis()): Boolean {
        val p = prefs(context)
        return p.getString(SESSION_MODE, "") == "owner" &&
            OwnerAccessPolicy.isSessionActive(p.getLong(SESSION_EXPIRY, 0L), now)
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun getExistingKey(): SecretKey? = runCatching {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        store.getKey(KEY_ALIAS, null) as? SecretKey
    }.getOrNull()

    private fun getOrCreateKey(): SecretKey? = runCatching {
        getExistingKey()?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_SIGN)
            .setDigests(KeyProperties.DIGEST_SHA256).setKeySize(256).build())
        generator.generateKey()
    }.getOrNull()

    private fun calculate(key: SecretKey, salt: ByteArray, value: String): ByteArray? = runCatching {
        Mac.getInstance("HmacSHA256").apply { init(key); update(salt) }.doFinal(value.toByteArray(Charsets.UTF_8))
    }.getOrNull()

    private fun generateRecoveryCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val chars = CharArray(16) { alphabet[random.nextInt(alphabet.length)] }
        return chars.concatToString().chunked(4).joinToString("-")
    }

    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(value: String): ByteArray? = runCatching { Base64.decode(value, Base64.NO_WRAP) }.getOrNull()

    private fun lockoutMessage(p: android.content.SharedPreferences): String? {
        val until = p.getLong(LOCKED_UNTIL, 0L)
        val remaining = until - System.currentTimeMillis()
        if (remaining <= 0L) { if (until != 0L) p.edit().remove(LOCKED_UNTIL).apply(); return null }
        return "Too many failed attempts. Try again in ${((remaining + 999L) / 1000L)} seconds."
    }

    private fun recordFailure(p: android.content.SharedPreferences) {
        val count = p.getInt(FAILURES, 0) + 1
        val duration = OwnerAccessPolicy.lockoutMillis(count)
        val editor = p.edit().putInt(FAILURES, count)
        if (duration > 0L) editor.putLong(LOCKED_UNTIL, System.currentTimeMillis() + duration)
        editor.apply()
    }

    private fun clearFailures(p: android.content.SharedPreferences) {
        p.edit().putInt(FAILURES, 0).remove(LOCKED_UNTIL).apply()
    }
}
