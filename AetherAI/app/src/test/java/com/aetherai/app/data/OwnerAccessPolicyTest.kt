package com.aetherai.app.data
import org.junit.Assert.*
import org.junit.Test
class OwnerAccessPolicyTest {
 @Test fun ownerPinMustBeSixToTwelveDigits(){assertFalse(OwnerAccessPolicy.isValidPin("12345"));assertTrue(OwnerAccessPolicy.isValidPin("123456"));assertTrue(OwnerAccessPolicy.isValidPin("123456789012"));assertFalse(OwnerAccessPolicy.isValidPin("12345a"));assertFalse(OwnerAccessPolicy.isValidPin("1234567890123"))}
 @Test fun repeatedFailuresTriggerIncreasingLockouts(){assertEquals(0L,OwnerAccessPolicy.lockoutMillis(4));assertEquals(30000L,OwnerAccessPolicy.lockoutMillis(5));assertEquals(300000L,OwnerAccessPolicy.lockoutMillis(8));assertEquals(1800000L,OwnerAccessPolicy.lockoutMillis(12))}
 @Test fun ownerSessionMustNotBeExpired(){assertTrue(OwnerAccessPolicy.isSessionActive(2000L,1000L));assertFalse(OwnerAccessPolicy.isSessionActive(1000L,1000L));assertFalse(OwnerAccessPolicy.isSessionActive(0L,1000L))}
 @Test fun remainingSessionTimeNeverBecomesNegative(){assertEquals(1000L,OwnerAccessPolicy.remainingSessionMillis(2000L,1000L));assertEquals(0L,OwnerAccessPolicy.remainingSessionMillis(1000L,1000L));assertEquals(0L,OwnerAccessPolicy.remainingSessionMillis(0L,1000L))}
 @Test fun renewedSessionRemainsActiveAfterPreviousExpiryDeadline(){assertFalse(OwnerAccessPolicy.isSessionActive(2000L,2500L));assertTrue(OwnerAccessPolicy.isSessionActive(4000L,2500L));assertEquals(1500L,OwnerAccessPolicy.remainingSessionMillis(4000L,2500L))}
}
