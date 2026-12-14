package com.aetherai.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri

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

    internal fun createComposerIntent(recipient: String, messageBody: String): Intent? {
        val cleanedRecipient = normalizedRecipient(recipient) ?: return null
        if (messageBody.isBlank() || messageBody.length > 10_000) return null
        return Intent(
            Intent.ACTION_SENDTO,
            Uri.fromParts("smsto", cleanedRecipient, null)
        ).putExtra("sms_body", messageBody)
    }

    fun openSystemComposer(context: Context, recipient: String, messageBody: String): Result<String> {
        val intent = createComposerIntent(recipient, messageBody)
            ?: return Result.failure(
                IllegalArgumentException("A valid phone number and non-empty message of at most 10,000 characters are required.")
            )
        return runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Opened the system SMS composer with the recipient and draft prefilled. Review and send it in your messaging app."
        }
    }
}
