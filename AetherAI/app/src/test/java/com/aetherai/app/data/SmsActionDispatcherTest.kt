package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertSame
import java.util.concurrent.CancellationException
import org.junit.Test

class SmsActionDispatcherTest {
    private fun dispatch(
        request: SmsActionRequest,
        ownerActive: Boolean = true,
        currentOwner: String = "owner",
        reply: (String, String, String) -> Result<String> = { _, _, _ -> Result.failure(IllegalStateException("Reply unavailable")) },
        composer: (String, String) -> Boolean = { _, _ -> true }
    ) = SmsActionDispatcher.dispatch(
        request = request,
        expectedOwnerSessionId = "owner",
        isOwnerSessionActive = { ownerActive },
        currentOwnerSessionId = { currentOwner },
        sendNotificationReply = reply,
        openSmsComposer = composer
    )

    @Test
    fun reviewedNotificationSenderTakesPriorityOverIndependentInboxMatch() {
        assertEquals(
            "352-555-0101",
            SmsActionDispatcher.fallbackRecipient(
                liveNotificationSender = "352-555-0101",
                inboxAddress = "904-555-0199",
                target = "latest text"
            )
        )
    }

    @Test
    fun inboxSenderIsUsedOnlyWhenNoNotificationSenderWasReviewed() {
        assertEquals(
            "904-555-0199",
            SmsActionDispatcher.fallbackRecipient(
                liveNotificationSender = null,
                inboxAddress = "904-555-0199",
                target = "latest text"
            )
        )
    }

    @Test
    fun notificationDisplayNameDoesNotMaskValidInboxPhoneNumber() {
        assertEquals(
            "+1 352 555 0101",
            SmsActionDispatcher.fallbackRecipient(
                liveNotificationSender = "Mom",
                inboxAddress = "+1 352 555 0101",
                target = "latest text"
            )
        )
    }

    @Test
    fun invalidNotificationAndInboxValuesAllowValidExplicitTarget() {
        assertEquals(
            "352-555-0101",
            SmsActionDispatcher.fallbackRecipient(
                liveNotificationSender = "Jane Doe",
                inboxAddress = "not a number",
                target = "352-555-0101"
            )
        )
    }

    @Test
    fun fallbackRecipientIsBlankWhenNoCandidateIsAValidPhoneNumber() {
        assertEquals(
            "",
            SmsActionDispatcher.fallbackRecipient(
                liveNotificationSender = "Mom",
                inboxAddress = "latest text",
                target = "unknown contact"
            )
        )
    }

    @Test
    fun validNotificationReplyUsesOriginalAppAndReportsSent() {
        var composerCalls = 0
        val result = dispatch(
            SmsActionRequest("alert-1", null, " Thanks! "),
            reply = { id, body, owner ->
                assertEquals("alert-1", id)
                assertEquals("Thanks!", body)
                assertEquals("owner", owner)
                Result.success("Reply sent.")
            },
            composer = { _, _ -> composerCalls++; true }
        )
        assertEquals(SmsActionDispatchStatus.NOTIFICATION_REPLY_SENT, result.status)
        assertEquals(0, composerCalls)
    }

    @Test
    fun expiredNotificationReplyFallsBackToMessagesComposerOnlyWithVerifiedNumber() {
        var openedNumber = ""
        val result = dispatch(
            SmsActionRequest("alert-1", "+1 (352) 555-0199", "On my way"),
            composer = { number, body -> openedNumber = "$number|$body"; true }
        )
        assertEquals(SmsActionDispatchStatus.SMS_COMPOSER_OPENED, result.status)
        assertEquals("+13525550199|On my way", openedNumber)
        assertTrue(result.message.contains("has not been sent"))
    }

    @Test
    fun noReplyHandleAndNoVerifiedNumberFailsWithoutOpeningComposer() {
        var composerCalls = 0
        val result = dispatch(
            SmsActionRequest("alert-1", "not a number", "Thanks"),
            composer = { _, _ -> composerCalls++; true }
        )
        assertEquals(SmsActionDispatchStatus.FAILED, result.status)
        assertEquals(0, composerCalls)
    }

    @Test
    fun plainSmsDraftOpensComposerButNeverClaimsItWasSent() {
        val result = dispatch(SmsActionRequest(null, "352-555-0199", "Hello"))
        assertEquals(SmsActionDispatchStatus.SMS_COMPOSER_OPENED, result.status)
        assertTrue(result.message.contains("tap Send"))
    }

    @Test
    fun ownerSessionChangeBlocksBothNotificationReplyAndComposer() {
        var replyCalls = 0
        var composerCalls = 0
        val result = dispatch(
            SmsActionRequest("alert-1", "3525550199", "Hello"),
            currentOwner = "different-owner",
            reply = { _, _, _ -> replyCalls++; Result.success("sent") },
            composer = { _, _ -> composerCalls++; true }
        )
        assertEquals(SmsActionDispatchStatus.FAILED, result.status)
        assertEquals(0, replyCalls)
        assertEquals(0, composerCalls)
    }

    @Test
    fun blankBodyAndMalformedNumbersAreRejected() {
        assertEquals(SmsActionDispatchStatus.FAILED, dispatch(SmsActionRequest(null, "3525550199", " ")).status)
        assertEquals("", SmsActionDispatcher.normalizePhoneNumber("352+5550199"))
        assertEquals("", SmsActionDispatcher.normalizePhoneNumber("1-800-FLOWERS"))
        assertFalse(SmsActionDispatcher.normalizePhoneNumber("3525550199").isBlank())
    }

    @Test
    fun oversizedAndControlCharacterMessagesAreRejected() {
        val oversized = dispatch(SmsActionRequest(null, "3525550199", "x".repeat(SmsActionDispatcher.MAX_MESSAGE_LENGTH + 1)))
        val control = dispatch(SmsActionRequest(null, "3525550199", "hello" + 0.toChar() + "world"))
        assertEquals(SmsActionDispatchStatus.FAILED, oversized.status)
        assertEquals(SmsActionDispatchStatus.FAILED, control.status)
    }

    @Test
    fun inactiveOwnerSessionBlocksExternalAction() {
        val result = dispatch(SmsActionRequest(null, "3525550199", "Hello"), ownerActive = false)
        assertEquals(SmsActionDispatchStatus.FAILED, result.status)
    }
 
    @Test
    fun cancellationFromNotificationReplyPropagatesWithoutOpeningComposer() {
        val cancellation = CancellationException("owner task cancelled")
        var composerCalls = 0
        val thrown = runCatching {
            dispatch(
                SmsActionRequest("alert-1", "3525550199", "Hello"),
                reply = { _, _, _ -> throw cancellation },
                composer = { _, _ -> composerCalls++; true }
            )
        }.exceptionOrNull()
        assertSame(cancellation, thrown)
        assertEquals(0, composerCalls)
    }

    @Test
    fun cancellationReturnedAsNotificationFailurePropagatesWithoutFallback() {
        val cancellation = CancellationException("notification action cancelled")
        var composerCalls = 0
        val thrown = runCatching {
            dispatch(
                SmsActionRequest("alert-1", "3525550199", "Hello"),
                reply = { _, _, _ -> Result.failure(cancellation) },
                composer = { _, _ -> composerCalls++; true }
            )
        }.exceptionOrNull()
        assertSame(cancellation, thrown)
        assertEquals(0, composerCalls)
    }

    @Test
    fun cancellationFromOwnerSessionProbePropagates() {
        val cancellation = CancellationException("session probe cancelled")
        var composerCalls = 0
        val thrown = runCatching {
            SmsActionDispatcher.dispatch(
                request = SmsActionRequest(null, "3525550199", "Hello"),
                expectedOwnerSessionId = "owner",
                isOwnerSessionActive = { throw cancellation },
                currentOwnerSessionId = { "owner" },
                sendNotificationReply = { _, _, _ -> Result.failure(IllegalStateException()) },
                openSmsComposer = { _, _ -> composerCalls++; true }
            )
        }.exceptionOrNull()
        assertSame(cancellation, thrown)
        assertEquals(0, composerCalls)
    }

    @Test
    fun cancellationFromComposerPropagatesInsteadOfBeingReportedAsOrdinaryFailure() {
        val cancellation = CancellationException("composer cancelled")
        val thrown = runCatching {
            dispatch(
                SmsActionRequest(null, "3525550199", "Hello"),
                composer = { _, _ -> throw cancellation }
            )
        }.exceptionOrNull()
        assertSame(cancellation, thrown)
    }

}
