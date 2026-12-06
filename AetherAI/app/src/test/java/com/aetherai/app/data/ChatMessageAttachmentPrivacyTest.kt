package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ChatMessageAttachmentPrivacyTest {
    @Test fun previewDefaultsToEmptyInsteadOfCopyingFullPayload() {
        val payload = "full-original-image-base64"
        val attachment = ImageAttachment(payload, "image/png")
        assertEquals(payload, attachment.dataBase64)
        assertEquals("", attachment.previewBase64)
    }

    @Test fun explicitThumbnailRemainsAvailableForChatHistory() {
        val attachment = ImageAttachment("full-payload", "image/png", "small-thumbnail")
        assertEquals("small-thumbnail", attachment.previewBase64)
    }
}
