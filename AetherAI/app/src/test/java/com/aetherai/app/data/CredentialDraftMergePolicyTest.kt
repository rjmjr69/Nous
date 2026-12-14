package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CredentialDraftMergePolicyTest {
    @Test fun pendingFactoryTokenDraftIsIncludedInSettingsSave() {
        val saved = CredentialDraftMergePolicy.includePendingFactoryTokenDraft(
            currentProviderKeys = mapOf("github_factory" to "recovered-token", "openrouter" to "key"),
            verifiedProviderKeys = mapOf("github_factory" to "previous-token", "openrouter" to "key"),
            factoryTokenDraft = "owner-pasted-token"
        )
        assertEquals(
            mapOf("github_factory" to "owner-pasted-token", "openrouter" to "key"),
            saved
        )
    }

    @Test fun explicitlyClearedFactoryTokenDraftRemovesSavedValue() {
        val saved = CredentialDraftMergePolicy.includePendingFactoryTokenDraft(
            currentProviderKeys = mapOf("github_factory" to "recovered-token", "openrouter" to "key"),
            verifiedProviderKeys = mapOf("github_factory" to "previous-token", "openrouter" to "key"),
            factoryTokenDraft = ""
        )
        assertEquals(mapOf("openrouter" to "key"), saved)
    }

    @Test fun unchangedFactoryDraftDoesNotOverwriteRecoveredToken() {
        val recovered = mapOf("github_factory" to "recovered-token")
        val saved = CredentialDraftMergePolicy.includePendingFactoryTokenDraft(
            currentProviderKeys = recovered,
            verifiedProviderKeys = mapOf("github_factory" to "previous-token"),
            factoryTokenDraft = "previous-token"
        )
        assertEquals(recovered, saved)
    }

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
