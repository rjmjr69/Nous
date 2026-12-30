package com.aetherai.app.data

import android.content.Context
import com.aetherai.app.OwnerDataAccessGate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class A2aAgentPairingStoreTest {
    private fun profile(cardVersion: String = "1.0"): A2aAgentCardPolicy.AgentCardProfile {
        val card = """
            {
              "name":"Research Agent",
              "description":"A test agent",
              "version":"$cardVersion",
              "supportedInterfaces":[{"url":"https://agent.example.com/a2a/v1","protocolBinding":"JSONRPC","protocolVersion":"1.0"}],
              "defaultInputModes":["text/plain"],
              "defaultOutputModes":["text/plain"],
              "capabilities":{"streaming":false},
              "skills":[{"id":"research","name":"Research","description":"Research public sources","tags":["research"]}]
            }
        """.trimIndent()
        return A2aAgentCardPolicy.parsePublicAgentCard(card, "https://agent.example.com/.well-known/agent-card.json")
    }

    private fun store(name: String, gate: OwnerDataAccessGate): A2aAgentPairingStore {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        return A2aAgentPairingStore(context, gate, prefs)
    }

    @Test
    fun pairingRequiresOwnerConfirmationAndUnlockedOwner() {
        val gate = OwnerDataAccessGate()
        val profile = profile()
        val store = store("a2a_pairing_owner_gate", gate)
        assertFalse(store.approve(profile, ownerConfirmed = true))
        gate.ownerUnlocked = true
        assertFalse(store.approve(profile, ownerConfirmed = false))
        assertTrue(store.approve(profile, ownerConfirmed = true))
        assertTrue(store.isApproved(profile))
        gate.ownerUnlocked = false
        assertFalse(store.isApproved(profile))
        assertFalse(store.revoke(profile))
    }

    @Test
    fun pairingIsBoundToExactCardFingerprintAndEndpoint() {
        val gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
        val store = store("a2a_pairing_fingerprint", gate)
        val original = profile()
        assertTrue(store.approve(original, ownerConfirmed = true))
        assertTrue(store.isApproved(original))
        assertFalse(store.isApproved(profile(cardVersion = "1.1")))
        val changedPath = original.copy(
            selectedInterface = original.selectedInterface.copy(url = "https://agent.example.com/a2a/v2")
        )
        assertFalse("Same-origin path substitution must not inherit the pairing", store.isApproved(changedPath))
        assertTrue(store.revoke(original))
        assertFalse(store.isApproved(original))
    }

    @Test
    fun revokeRequiresOwnerAndOnlyRemovesExactProfile() {
        val gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
        val store = store("a2a_pairing_revoke", gate)
        val original = profile()
        assertTrue(store.approve(original, ownerConfirmed = true))
        gate.ownerUnlocked = false
        assertFalse(store.revoke(original))
        gate.ownerUnlocked = true
        assertTrue(store.revoke(original))
        assertFalse(store.isApproved(original))
    }
    @Test
    fun corruptEncryptedRegistryFailsClosedWithoutReplacingCiphertext() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("a2a_pairing_corrupt", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val original = "corrupt-a2a-pairing-ciphertext"
        prefs.edit().putString("encrypted_pairing_registry", original).commit()
        val gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
        val store = A2aAgentPairingStore(context, gate, prefs)

        assertFalse(store.approve(profile(), ownerConfirmed = true))
        assertFalse(store.isApproved(profile()))
        assertFalse(store.revoke(profile()))
        assertTrue(prefs.getString("encrypted_pairing_registry", null) == original)
    }

}
