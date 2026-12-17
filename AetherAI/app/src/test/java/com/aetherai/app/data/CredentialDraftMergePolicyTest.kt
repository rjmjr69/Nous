package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CredentialDraftMergePolicyTest {
    @Test fun unchangedDraftUsesRecoveredValue() {
        val merged = CredentialDraftMergePolicy.merge(
            verifiedBase = mapOf("provider" to "old"),
            currentDraft = mapOf("provider" to "old"),
            recovered = mapOf("provider" to "rolled-back")
        )
        assertEquals(mapOf("provider" to "rolled-back"), merged)
    }

    @Test fun explicitDraftReplacementAndAdditionOverrideRecovery() {
        val merged = CredentialDraftMergePolicy.merge(
            verifiedBase = mapOf("existing" to "old"),
            currentDraft = mapOf("existing" to "owner-edit", "new" to "owner-add"),
            recovered = mapOf("existing" to "recovered")
        )
        assertEquals(
            mapOf("existing" to "owner-edit", "new" to "owner-add"),
            merged
        )
    }

    @Test fun explicitDraftRemovalRemainsRemovedAfterRecovery() {
        val merged = CredentialDraftMergePolicy.merge(
            verifiedBase = mapOf("remove-me" to "old", "keep" to "same"),
            currentDraft = mapOf("keep" to "same"),
            recovered = mapOf("remove-me" to "restored-old", "keep" to "recovered")
        )
        assertEquals(mapOf("keep" to "recovered"), merged)
    }
}
