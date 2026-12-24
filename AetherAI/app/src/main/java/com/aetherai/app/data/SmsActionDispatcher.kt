package com.aetherai.app.data

import java.util.concurrent.CancellationException

data class SmsActionRequest(
    val notificationAlertId: String?,
    val phoneNumber: String?,
    val messageBody: String
)

enum class SmsActionDispatchStatus {
    NOTIFICATION_REPLY_SENT,
    SMS_COMPOSER_OPENED,
    FAILED
}

data class SmsActionDispatchResult(
    val status: SmsActionDispatchStatus,
    val message: String
)

/**
 * Executes an explicitly confirmed SMS action.
 *
 * A live notification reply is attempted first when available. Otherwise the user is handed
 * to the system SMS composer; NOUS never sends an SMS through SmsManager.
 */
object SmsActionDispatcher {
    const val MAX_MESSAGE_LENGTH = 700

    /**
     * Prefer the reviewed notification sender, but only when it is a valid phone number.
     * Notification titles often contain display names, which must not mask a valid inbox address.
     */
    fun fallbackRecipient(liveNotificationSender: String?, inboxAddress: String?, target: String): String =
        listOfNotNull(liveNotificationSender, inboxAddress, target)
            .firstOrNull { normalizePhoneNumber(it).isNotBlank() }
            .orEmpty()

    fun normalizePhoneNumber(raw: String?): String {
        val value = raw.orEmpty().trim()
        val allowed = "0123456789+()- ."
        if (value.any { it !in allowed }) return ""
        val cleaned = value.filter { it.isDigit() || it == '+' }
        if (cleaned.isBlank()) return ""
        if (cleaned.count { it == '+' } > 1 || (cleaned.contains('+') && !cleaned.startsWith('+'))) return ""
        if (cleaned.count { it.isDigit() } < 3) return ""
        return cleaned
    }

    fun dispatch(
        request: SmsActionRequest,
        expectedOwnerSessionId: String,
        isOwnerSessionActive: () -> Boolean,
        currentOwnerSessionId: () -> String,
        sendNotificationReply: (alertId: String, body: String, ownerSessionId: String) -> Result<String>,
        openSmsComposer: (phoneNumber: String, body: String) -> Boolean
    ): SmsActionDispatchResult {
        val body = request.messageBody.trim()
        if (body.isBlank()) {
            return SmsActionDispatchResult(SmsActionDispatchStatus.FAILED, "Message text cannot be empty.")
        }
        if (body.length > MAX_MESSAGE_LENGTH) {
            return SmsActionDispatchResult(SmsActionDispatchStatus.FAILED, "Message exceeds the 700-character safety limit.")
        }
        if (body.any { it.isISOControl() && it != '\n' && it != '\t' }) {
            return SmsActionDispatchResult(SmsActionDispatchStatus.FAILED, "Message contains unsupported control characters.")
        }

        fun ownerSessionMatches(): Boolean = try {
            expectedOwnerSessionId.isNotBlank() &&
                isOwnerSessionActive() &&
                currentOwnerSessionId() == expectedOwnerSessionId
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }

        if (!ownerSessionMatches()) {
            return SmsActionDispatchResult(
                SmsActionDispatchStatus.FAILED,
                "The NOUS owner session changed. Unlock NOUS and review the message again."
            )
        }

        val alertId = request.notificationAlertId?.takeIf { it.isNotBlank() }
        if (alertId != null) {
            val reply = try {
                sendNotificationReply(alertId, body, expectedOwnerSessionId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Result.failure(failure)
            }
            (reply.exceptionOrNull() as? CancellationException)?.let { throw it }
            if (reply.isSuccess) {
                return SmsActionDispatchResult(
                    SmsActionDispatchStatus.NOTIFICATION_REPLY_SENT,
                    reply.getOrNull() ?: "Reply sent through the original app."
                )
            }

            val number = normalizePhoneNumber(request.phoneNumber)
            if (number.isBlank()) {
                return SmsActionDispatchResult(
                    SmsActionDispatchStatus.FAILED,
                    "The original app's reply action is no longer available, and no verified phone number is available."
                )
            }
            if (!ownerSessionMatches()) {
                return SmsActionDispatchResult(
                    SmsActionDispatchStatus.FAILED,
                    "The NOUS owner session changed before Messages could be opened."
                )
            }
            val opened = try {
                openSmsComposer(number, body)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            }
            return if (opened) {
                SmsActionDispatchResult(
                    SmsActionDispatchStatus.SMS_COMPOSER_OPENED,
                    "Opened Messages with the draft. It has not been sent; review it and tap Send there."
                )
            } else {
                SmsActionDispatchResult(SmsActionDispatchStatus.FAILED, "Could not open the SMS composer.")
            }
        }

        val number = normalizePhoneNumber(request.phoneNumber)
        if (number.isBlank()) {
            return SmsActionDispatchResult(
                SmsActionDispatchStatus.FAILED,
                "A verified phone number is required before opening Messages."
            )
        }
        if (!ownerSessionMatches()) {
            return SmsActionDispatchResult(
                SmsActionDispatchStatus.FAILED,
                "The NOUS owner session changed before Messages could be opened."
            )
        }
        val opened = try {
            openSmsComposer(number, body)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
        return if (opened) {
            SmsActionDispatchResult(
                SmsActionDispatchStatus.SMS_COMPOSER_OPENED,
                "Opened Messages with the draft. It has not been sent; review it and tap Send there."
            )
        } else {
            SmsActionDispatchResult(SmsActionDispatchStatus.FAILED, "Could not open the SMS composer.")
        }
    }
}
