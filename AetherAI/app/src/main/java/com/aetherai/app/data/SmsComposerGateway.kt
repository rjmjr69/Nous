package com.aetherai.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Telephony

/**
 * Hands an owner-confirmed SMS draft to the user's installed messaging app.
 * NOUS never sends SMS directly and does not request SEND_SMS permission.
 */
internal object SmsComposerGateway {
    fun normalizedRecipient(recipient: String): String? {
        val candidate = recipient.trim()
        // Messaging apps expect ASCII digits. Canonicalize Unicode decimal digits before
        // constructing the smsto: URI, while rejecting names and malformed punctuation.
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

    internal fun createComposerIntent(recipient: String, messageBody: String, trustedPackage: String?): Intent? {
        val cleanedRecipient = normalizedRecipient(recipient) ?: return null
        val packageName = trustedPackage?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (messageBody.isBlank() || messageBody.length > 10_000) return null
        // Bind the recipient and body to Android's user-selected default SMS app before
        // attaching private draft data. An arbitrary ACTION_SENDTO handler never receives it.
        return Intent(
            Intent.ACTION_SENDTO,
            Uri.fromParts("smsto", cleanedRecipient, null)
        ).setPackage(packageName)
            .putExtra("sms_body", messageBody)
    }

    fun openSystemComposer(context: Context, recipient: String, messageBody: String): Result<String> {
        val trustedPackage = Telephony.Sms.getDefaultSmsPackage(context)
            ?.takeIf { it.isNotBlank() }
            ?: return Result.failure(
                IllegalStateException("No default SMS app is configured. Set a trusted messaging app in Android Settings before opening a private draft.")
            )
        val intent = createComposerIntent(recipient, messageBody, trustedPackage)
            ?: return Result.failure(
                IllegalArgumentException("A valid phone number and non-empty message of at most 10,000 characters are required.")
            )
        return runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Opened the system SMS composer with the recipient and draft prefilled. Review and send it in your messaging app."
        }
    }
}
