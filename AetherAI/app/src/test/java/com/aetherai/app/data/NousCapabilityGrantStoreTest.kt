package com.aetherai.app.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class NousCapabilityGrantStoreTest {
    private val now = 50_000L

    private class TestCipher : NousCapabilityGrantCipher {
        override fun encrypt(plaintext: String) = "sealed:$plaintext"
        override fun decrypt(ciphertext: String): String {
            require(ciphertext.startsWith("sealed:"))
            return ciphertext.removePrefix("sealed:")
        }
    }

    private class MemoryDataStore<T>(initial: T) : DataStore<T> {
        private val state = MutableStateFlow(initial)
        private val mutex = Mutex()
        override val data: Flow<T> = state

        override suspend fun updateData(transform: suspend (t: T) -> T): T =
            mutex.withLock {
                transform(state.value).also { state.value = it }
            }
    }

    private fun store() = DataStoreNousCapabilityGrantStore(
        MemoryDataStore(NousCapabilityGrantSnapshot()),
        clock = { now }
    )

    @Test fun serializerRoundTripsTypedTemporaryAndPersistentGrants() = runBlocking {
        val serializer = NousCapabilityGrantSerializer(TestCipher())
        val snapshot = NousCapabilityGrantSnapshot(
            listOf(
                NousCapabilityGrantRecord(
                    capabilityId = NousCapabilityId.CAMERA_CAPTURE.name,
                    mode = OwnerCapabilityGrantMode.ALLOW_PERSISTENT.name,
                    updatedAtMillis = now
                ),
                NousCapabilityGrantRecord(
                    capabilityId = NousCapabilityId.LOCATION_COARSE.name,
                    mode = OwnerCapabilityGrantMode.DENY_UNTIL.name,
                    expiresAtMillis = now + 5_000L,
                    updatedAtMillis = now
                )
            )
        )
        val output = ByteArrayOutputStream()
        serializer.writeTo(snapshot, output)
        val decoded = serializer.readFrom(ByteArrayInputStream(output.toByteArray()))
        assertEquals(snapshot, decoded)
    }

    @Test fun emptyExistingStoreIsCorruptionNotAnEmptyGrantSet() = runBlocking {
        val serializer = NousCapabilityGrantSerializer(TestCipher())
        try {
            serializer.readFrom(ByteArrayInputStream(byteArrayOf()))
            throw AssertionError("Expected CorruptionException")
        } catch (_: CorruptionException) {
            // Expected: an existing empty file must not silently erase owner policy.
        }
    }

    @Test fun malformedAndUnsupportedGrantPayloadsFailClosed() = runBlocking {
        val serializer = NousCapabilityGrantSerializer(TestCipher())
        val malformed = "sealed:not-json".toByteArray()
        try {
            serializer.readFrom(ByteArrayInputStream(malformed))
            throw AssertionError("Expected CorruptionException for malformed payload")
        } catch (_: CorruptionException) {
            // Expected.
        }

        val unsupported = """sealed:{"schema":999,"grants":[]}""".toByteArray()
        try {
            serializer.readFrom(ByteArrayInputStream(unsupported))
            throw AssertionError("Expected CorruptionException for unsupported schema")
        } catch (_: CorruptionException) {
            // Expected.
        }
    }

    @Test fun noGrantMeansDefaultDeny() = runBlocking {
        val store = store()
        assertNull(store.getGrant(NousCapabilityId.CAMERA_CAPTURE))
        val decision = store.authorizeAndConsume(
            NousCapabilityId.CAMERA_CAPTURE,
            androidAccessGranted = true,
            taskId = "task-a"
        )
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.OWNER_POLICY_DEFAULT_DENY, decision.denialReason)
    }

    @Test fun persistentSensitiveGrantStillNeedsPerActionApproval() = runBlocking {
        val store = store()
        store.setGrant(
            NousCapabilityId.CAMERA_CAPTURE,
            OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_PERSISTENT),
            now
        )
        val withoutActionApproval = store.authorizeAndConsume(
            NousCapabilityId.CAMERA_CAPTURE,
            androidAccessGranted = true,
            taskId = "task-a",
            ownerApprovedForAction = false
        )
        assertFalse(withoutActionApproval.allowed)
        assertEquals(CapabilityDenialReason.OWNER_ACTION_APPROVAL_REQUIRED, withoutActionApproval.denialReason)

        val approved = store.authorizeAndConsume(
            NousCapabilityId.CAMERA_CAPTURE,
            androidAccessGranted = true,
            taskId = "task-a",
            ownerApprovedForAction = true
        )
        assertTrue(approved.allowed)
    }

    @Test fun oneTimeGrantIsAtomicallyConsumedBeforeSuccessReturns() = runBlocking {
        val store = store()
        store.setGrant(
            NousCapabilityId.CAMERA_CAPTURE,
            OwnerCapabilityGrant(
                OwnerCapabilityGrantMode.ALLOW_ONCE,
                boundTaskId = "task-a"
            ),
            now
        )
        val first = store.authorizeAndConsume(
            NousCapabilityId.CAMERA_CAPTURE,
            androidAccessGranted = true,
            taskId = "task-a"
        )
        assertTrue(first.allowed)
        assertFalse(first.requiresAtomicOneTimeConsumption)

        val persisted = store.getGrant(NousCapabilityId.CAMERA_CAPTURE)
        assertTrue(persisted?.oneTimeConsumed == true)

        val second = store.authorizeAndConsume(
            NousCapabilityId.CAMERA_CAPTURE,
            androidAccessGranted = true,
            taskId = "task-a"
        )
        assertFalse(second.allowed)
        assertEquals(CapabilityDenialReason.OWNER_ONE_TIME_GRANT_ALREADY_CONSUMED, second.denialReason)
    }

    @Test fun oneTimeGrantCannotBeUsedByAnotherTask() = runBlocking {
        val store = store()
        store.setGrant(
            NousCapabilityId.CAMERA_CAPTURE,
            OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_ONCE, boundTaskId = "task-a"),
            now
        )
        val decision = store.authorizeAndConsume(
            NousCapabilityId.CAMERA_CAPTURE,
            androidAccessGranted = true,
            taskId = "task-b"
        )
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.OWNER_GRANT_BOUND_TO_DIFFERENT_TASK, decision.denialReason)
    }

    @Test fun temporaryAllowExpiresAndTemporaryDenyStaysDeniedAfterExpiry() = runBlocking {
        val store = store()
        store.setGrant(
            NousCapabilityId.LOCATION_COARSE,
            OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_UNTIL, expiresAtMillis = now + 10),
            now
        )
        val expiredAllow = store.authorizeAndConsume(
            NousCapabilityId.LOCATION_COARSE,
            androidAccessGranted = true,
            taskId = "task-a",
            nowMillis = now + 10
        )
        assertFalse(expiredAllow.allowed)
        assertEquals(CapabilityDenialReason.OWNER_GRANT_EXPIRED, expiredAllow.denialReason)

        store.setGrant(
            NousCapabilityId.LOCATION_COARSE,
            OwnerCapabilityGrant(OwnerCapabilityGrantMode.DENY_UNTIL, expiresAtMillis = now + 10),
            now
        )
        val expiredDeny = store.authorizeAndConsume(
            NousCapabilityId.LOCATION_COARSE,
            androidAccessGranted = true,
            taskId = "task-a",
            nowMillis = now + 10
        )
        assertFalse(expiredDeny.allowed)
        assertEquals(
            CapabilityDenialReason.OWNER_TEMPORARY_DENIAL_EXPIRED_DEFAULT_DENY,
            expiredDeny.denialReason
        )
    }

    @Test fun androidPermissionRevocationOverridesPersistentOwnerGrant() = runBlocking {
        val store = store()
        store.setGrant(
            NousCapabilityId.LOCATION_COARSE,
            OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_PERSISTENT),
            now
        )
        val decision = store.authorizeAndConsume(
            NousCapabilityId.LOCATION_COARSE,
            androidAccessGranted = false,
            taskId = "task-a"
        )
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.ANDROID_ACCESS_NOT_GRANTED, decision.denialReason)
    }

    @Test fun setGrantRejectsUnknownAndInvalidTemporaryGrants() = runBlocking {
        val store = store()
        try {
            store.setGrant(
                NousCapabilityId.LOCATION_FINE,
                OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_UNTIL, expiresAtMillis = now),
                now
            )
            throw AssertionError("Expected invalid expiry to be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
        assertNull(store.getGrant(NousCapabilityId.LOCATION_FINE))
    }

    @Test fun removalReturnsCapabilityToDefaultDeny() = runBlocking {
        val store = store()
        store.setGrant(
            NousCapabilityId.LOCATION_COARSE,
            OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_PERSISTENT),
            now
        )
        store.removeGrant(NousCapabilityId.LOCATION_COARSE)
        assertNull(store.getGrant(NousCapabilityId.LOCATION_COARSE))
        val denied = store.authorizeAndConsume(
            NousCapabilityId.LOCATION_COARSE,
            androidAccessGranted = true,
            taskId = "task-a"
        )
        assertFalse(denied.allowed)
        assertEquals(CapabilityDenialReason.OWNER_POLICY_DEFAULT_DENY, denied.denialReason)
    }
}
