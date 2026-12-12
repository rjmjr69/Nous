package com.aetherai.app.data

import android.content.Context
import com.aetherai.app.OwnerDataAccessGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
        RuntimeEnvironment.getApplication<android.app.Application>()
            .getSharedPreferences(name, Context.MODE_PRIVATE)
            .also { it.edit().clear().commit() }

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
}
