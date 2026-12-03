#!/usr/bin/env python3
"""Build219: short-lived owner-approved notification replies with fail-closed expiry."""
from pathlib import Path
import sys
if len(sys.argv)!=2: raise SystemExit("Usage: patch_build219.py <AetherAI project directory>")
app=Path(sys.argv[1]).resolve()/"app"
nfile=app/"src/main/java/com/aetherai/app/data/TextNotificationListenerService.kt"
tfile=app/"src/main/java/com/aetherai/app/data/NousTriggerEngine.kt"
rfile=app/"src/main/java/com/aetherai/app/data/NotificationReplyHandleRegistry.kt"
rtfile=app/"src/test/java/com/aetherai/app/data/NotificationReplyHandleRegistryTest.kt"
gfile=app/"build.gradle.kts"
pfile=app/"src/main/java/com/aetherai/app/data/NotificationReplyExpiryPolicy.kt"
testfile=app/"src/test/java/com/aetherai/app/data/NotificationReplyExpiryPolicyTest.kt"
for f in (nfile,tfile,rfile,rtfile,gfile):
    if not f.is_file(): raise SystemExit(f"Missing Build219 input: {f}")
def once(s,old,new,label):
    if new in s: return s
    if old not in s: raise SystemExit("Missing "+label+"; refusing to guess.")
    return s.replace(old,new,1)
policy='''package com.aetherai.app.data

/** Shared fail-closed expiry rules for owner-approved notification reply actions. */
internal object NotificationReplyExpiryPolicy {
    const val REPLY_HANDLE_TTL_MILLIS: Long = 15L * 60L * 1000L
    const val PENDING_REPLY_APPROVAL_TTL_MILLIS: Long = 15L * 60L * 1000L
    /** Expire at the exact TTL boundary and fail closed if the wall clock moves backwards. */
    fun isExpired(createdAtMillis: Long, nowMillis: Long, ttlMillis: Long): Boolean {
        require(ttlMillis > 0L)
        return nowMillis < createdAtMillis || nowMillis - createdAtMillis >= ttlMillis
    }
}
'''
if pfile.exists() and pfile.read_text()!=policy: raise SystemExit("Unexpected existing expiry policy.")
pfile.write_text(policy)
n=nfile.read_text()
n=once(n,'        private const val REPLY_HANDLE_TTL_MILLIS = 24L * 60L * 60L * 1000L\n','        // TTL is centralized in NotificationReplyExpiryPolicy.\n',"legacy reply TTL")
n=once(n,'            ttlMillis = REPLY_HANDLE_TTL_MILLIS\n','            ttlMillis = NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS\n',"registry TTL")
n=once(n,'            val cutoff = System.currentTimeMillis() - REPLY_HANDLE_TTL_MILLIS\n            val expired = alerts.filter { it.postedAtMillis < cutoff }\n','''            val now = System.currentTimeMillis()
            val expired = alerts.filter {
                NotificationReplyExpiryPolicy.isExpired(
                    it.postedAtMillis, now, NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS
                )
            }
''',"captured alert expiry")
nfile.write_text(n)
t=tfile.read_text()
t=once(t,'        if (now - match.createdAtMillis > 24L * 60L * 60L * 1000L) {\n','''        if (NotificationReplyExpiryPolicy.isExpired(
                match.createdAtMillis, now, NotificationReplyExpiryPolicy.PENDING_REPLY_APPROVAL_TTL_MILLIS
            )
        ) {
''',"pending approval expiry")
tfile.write_text(t)
r=rfile.read_text()
r=once(r,'            if (now - entry.createdAtMillis >= ttlMillis) iterator.remove()\n','            if (NotificationReplyExpiryPolicy.isExpired(entry.createdAtMillis, now, ttlMillis)) iterator.remove()\n',"registry clock-rollback-safe expiry")
rfile.write_text(r)
rt=rtfile.read_text()
if "clockRollbackExpiresHandleImmediately" not in rt:
    idx=rt.rfind("\n}")
    if idx<0: raise SystemExit("Could not find registry test class terminator.")
    rt=rt[:idx]+'''

    @Test fun clockRollbackExpiresHandleImmediately() {
        var now = 2_000L
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 900_000L) { now }
        registry.put("alert", "reply-action")
        now = 1_999L
        assertNull(registry.get("alert"))
    }
'''+rt[idx:]
rtfile.write_text(rt)
test='''package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationReplyExpiryPolicyTest {
    @Test fun replyHandlesExpireAfterFifteenMinutes() {
        assertEquals(15L * 60L * 1000L, NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS)
    }
    @Test fun pendingApprovalsExpireAfterFifteenMinutes() {
        assertEquals(15L * 60L * 1000L, NotificationReplyExpiryPolicy.PENDING_REPLY_APPROVAL_TTL_MILLIS)
    }
    @Test fun approvalRemainsValidBeforeExactExpiryBoundary() {
        assertFalse(NotificationReplyExpiryPolicy.isExpired(1_000L, 1_000L + 899_999L, 900_000L))
    }
    @Test fun approvalExpiresAtExactBoundary() {
        assertTrue(NotificationReplyExpiryPolicy.isExpired(1_000L, 1_000L + 900_000L, 900_000L))
    }
    @Test fun clockRollbackFailsClosed() {
        assertTrue(NotificationReplyExpiryPolicy.isExpired(2_000L, 1_999L, 900_000L))
    }
}
'''
if testfile.exists() and testfile.read_text()!=test: raise SystemExit("Unexpected existing expiry test.")
testfile.write_text(test)
g=gfile.read_text()
g=once(g,'versionName = "1.10.172"','versionName = "1.10.173"',"Build218 versionName")
g=once(g,'versionCode = 218','versionCode = 219',"Build218 versionCode")
if 'versionName = "1.10.173"' not in g or 'versionCode = 219' not in g: raise SystemExit("Incorrect Build219 version metadata.")
gfile.write_text(g)
print("Build219: 15-minute reply/approval expiry and clock-rollback-safe registry applied.")
