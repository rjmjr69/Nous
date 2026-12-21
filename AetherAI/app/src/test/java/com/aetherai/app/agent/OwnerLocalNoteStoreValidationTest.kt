package com.aetherai.app.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnerLocalNoteStoreValidationTest {
    @Test
    fun acceptsBoundedNonBlankNoteContent() {
        assertTrue(OwnerLocalNoteStore.isValidContent("Car service", "Due Friday."))
        assertTrue(
            OwnerLocalNoteStore.isValidContent(
                "T".repeat(OwnerLocalNoteStore.MAX_TITLE_CHARS),
                "B".repeat(OwnerLocalNoteStore.MAX_BODY_CHARS)
            )
        )
    }

    @Test
    fun rejectsNulCharactersBeforeApprovalOrStorage() {
        assertFalse(OwnerLocalNoteStore.isValidContent("Car\u0000service", "Due Friday."))
        assertFalse(OwnerLocalNoteStore.isValidContent("Car service", "Due\u0000Friday."))
    }

    @Test
    fun rejectsBlankAndOversizedContent() {
        assertFalse(OwnerLocalNoteStore.isValidContent(" ", "Body"))
        assertFalse(OwnerLocalNoteStore.isValidContent("Title", " "))
        assertFalse(OwnerLocalNoteStore.isValidContent("T".repeat(OwnerLocalNoteStore.MAX_TITLE_CHARS + 1), "Body"))
        assertFalse(OwnerLocalNoteStore.isValidContent("Title", "B".repeat(OwnerLocalNoteStore.MAX_BODY_CHARS + 1)))
    }
}
