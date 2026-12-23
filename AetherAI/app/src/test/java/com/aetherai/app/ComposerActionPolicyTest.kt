package com.aetherai.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComposerActionPolicyTest {
    @Test
    fun emptyComposerKeepsVoiceAsPrimaryAction() {
        assertFalse(shouldShowComposerSendAction(hasText = false, hasAttachments = false))
    }

    @Test
    fun typedMessagePromotesSendAsPrimaryAction() {
        assertTrue(shouldShowComposerSendAction(hasText = true, hasAttachments = false))
    }

    @Test
    fun attachmentOnlyMessageCanBeSent() {
        assertTrue(shouldShowComposerSendAction(hasText = false, hasAttachments = true))
    }

    @Test
    fun textAndAttachmentsKeepSendAsPrimaryAction() {
        assertTrue(shouldShowComposerSendAction(hasText = true, hasAttachments = true))
    }

    @Test
    fun voiceMenuRemainsAvailableWhenGuestCannotUseAttachmentsOrTools() {
        assertTrue(
            shouldShowComposerActionMenu(
                allowAttachments = false,
                allowTools = false,
                enabled = true
            )
        )
    }

    @Test
    fun disabledComposerWithoutOtherActionsHidesActionMenu() {
        assertFalse(
            shouldShowComposerActionMenu(
                allowAttachments = false,
                allowTools = false,
                enabled = false
            )
        )
    }
}
