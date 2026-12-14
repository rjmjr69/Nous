package com.aetherai.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

/**
 * Narrow SMS-send capability. Reading inbox data remains in DeviceCapabilities and uses READ_SMS;
 * this gateway requires SEND_SMS and is called only after the owner confirmation boundary.
 */
internal object SmsSendGateway {
    fun hasSendPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

    fun normalizedRecipient(recipient: String): String? {
        val candidate = recipient.trim()
        // SmsManager expects ASCII digits. Canonicalize Unicode decimal digits rather than
        // passing locale-specific digit code points through as if they were E.164 digits.
        val digits = buildString(candidate.length) {
            candidate.forEach { char ->
                val digit = Character.digit(char, 10)
                if (digit >= 0) append(('0'.code + digit).toChar())
            }
        }
        val plusCount = candidate.count { it == '+' }
        val plusIsLeading = plusCount == 0 || candidate.firstOrNull() == '+'
        val charactersAreValid = candidate.all {
            Character.digit(it, 10) >= 0 || it in "+ ()-."
        }
        if (!charactersAreValid || plusCount > 1 || !plusIsLeading || digits.length !in 3..15) {
            return null
        }
        return (if (plusCount == 1) "+" else "") + digits
    }

    @SuppressLint("MissingPermission")
    fun sendDirectSms(context: Context, recipient: String, messageBody: String): Result<String> {
        val cleanedRecipient = normalizedRecipient(recipient)
            ?: return Result.failure(IllegalArgumentException("A valid phone number is required."))
        if (messageBody.isBlank() || messageBody.length > 10_000) {
            return Result.failure(IllegalArgumentException("A non-empty message of at most 10,000 characters is required."))
        }
        if (!hasSendPermission(context)) {
            return Result.failure(SecurityException("SEND_SMS permission is not granted."))
        }
        return runCatching {
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java) ?: SmsManager.getDefault()
            } else {
                SmsManager.getDefault()
            }
            val parts = smsManager.divideMessage(messageBody)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(cleanedRecipient, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(
                    cleanedRecipient,
                    null,
                    parts.firstOrNull() ?: messageBody,
                    null,
                    null
                )
            }
            "SMS request submitted to Android's SMS service. Delivery is not yet confirmed."
        }
    }
}
