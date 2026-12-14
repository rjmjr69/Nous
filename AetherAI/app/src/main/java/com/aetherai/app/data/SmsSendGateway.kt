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

    @SuppressLint("MissingPermission")
    fun sendDirectSms(context: Context, recipient: String, messageBody: String): Result<String> {
        val cleanedRecipient = recipient.filter { it.isDigit() || it == '+' }
        if (cleanedRecipient.length < 3 || messageBody.isBlank()) {
            return Result.failure(
                IllegalArgumentException("A valid recipient and non-empty message are required.")
            )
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
