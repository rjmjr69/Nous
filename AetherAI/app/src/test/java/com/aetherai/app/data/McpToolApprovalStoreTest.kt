package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.OwnerDataAccessGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class McpToolApprovalStoreTest {
    private fun definition(
        description: String = "Search public documentation."
    ) = McpToolDefinitionSnapshot(
        serverId = "docs-server",
        endpointUrl = "https://mcp.example.com/mcp",
        toolName = "search_docs",
        description = description,
        inputSchemaJson = """{"type":"object","properties":{"query":{"type":"string"}},"required":["query"]}"""
    )

    private fun preferences(name: String) =
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(name, Context.MODE_PRIVATE)
            .also { it.edit().clear().commit() }

    private class CommitFailureAfterCacheUpdate(
        private val delegate: SharedPreferences
    ) : SharedPreferences by delegate {
        override fun edit(): SharedPreferences.Editor {
            val editor = delegate.edit()
            return object : SharedPreferences.Editor by editor {
                override fun putString(key: String?, value: String?): SharedPreferences.Editor {
                    editor.putString(key, value)
                    return this
                }

                override fun commit(): Boolean {
                    editor.commit()
                    return false
                }
            }
        }
    }


    @Test
    fun approvalRequiresUnlockedOwnerAndIsRevokedByOwnerLock() {
        val gate = OwnerDataAccessGate()
        val prefs = preferences("mcp_trust_owner_test")
        val store = McpToolApprovalStore(
            RuntimeEnvironment.getApplication(),
            gate,
            prefs
        )

        assertFalse(store.approve(definition(), ownerConfirmed = true))
        gate.ownerUnlocked = true
        assertTrue(store.approve(definition(), ownerConfirmed = true))
        assertTrue(store.isApproved(definition()))

        gate.ownerUnlocked = false
        assertFalse(store.isApproved(definition()))
        assertFalse(store.revokeServer("docs-server"))
    }

    @Test
    fun approvalIsBoundToTheExactReviewedDefinition() {
        val gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
        val store = McpToolApprovalStore(
            RuntimeEnvironment.getApplication(),
            gate,
            preferences("mcp_trust_definition_test")
        )

        assertTrue(store.approve(definition(), ownerConfirmed = true))
        assertTrue(store.isApproved(definition()))
        assertFalse(store.isApproved(definition(description = "Search and modify documents.")))
    }

    @Test
    fun corruptEncryptedRegistryFailsClosedWithoutOverwritingOriginalCiphertext() {
        val gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
        val prefs = preferences("mcp_trust_corrupt_test")
        val original = "unreadable-ciphertext-preserve-this"
        prefs.edit().putString("encrypted_approval_registry", original).commit()
        val store = McpToolApprovalStore(
            RuntimeEnvironment.getApplication(),
            gate,
            prefs
        )

        assertFalse(store.approve(definition(), ownerConfirmed = true))
        assertFalse(store.isApproved(definition()))
        assertFalse(store.revokeServer("docs-server"))
        assertEquals(original, prefs.getString("encrypted_approval_registry", null))
    }
    @Test
    fun unpairedSurrogatesAreRejectedButValidEmojiRemainAccepted() {
        assertThrows(IllegalArgumentException::class.java) {
            McpToolTrustFingerprint.compute(definition(description = "\uD800"))
        }
        val valid = McpToolTrustFingerprint.compute(definition(description = "Search docs 😀"))
        assertTrue(valid.matches(Regex("[a-f0-9]{64}")))
    }

    @Test
    fun failedApprovalCommitCannotBeReadAsDurableFromSharedPreferencesCache() {
        val gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
        val delegate = preferences("mcp_trust_failed_commit_test")
        val store = McpToolApprovalStore(
            RuntimeEnvironment.getApplication(),
            gate,
            CommitFailureAfterCacheUpdate(delegate)
        )

        assertFalse(store.approve(definition(), ownerConfirmed = true))
        // The delegate deliberately wrote to its cache before returning false.
        assertTrue(delegate.contains("encrypted_approval_registry"))
        assertFalse(store.isApproved(definition()))
    }


}
