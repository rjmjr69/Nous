#!/usr/bin/env python3
"""Build245: deterministic, bounded OpenRouter reset-header handling."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
gradle=root/"app/build.gradle.kts"
manager=root/"app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt"
tests=root/"app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt"
for p in (gradle,manager,tests):
    if not p.is_file(): raise SystemExit(f"Build245 required source missing: {p}")
v=gradle.read_text()
if 'versionCode = 245' in v and 'versionName = "1.10.199"' in v: raise SystemExit(0)
if 'versionCode = 244' not in v or 'versionName = "1.10.198"' not in v:
    raise SystemExit("Expected Build244 baseline (1.10.198 / 244); refusing unknown source.")
s=manager.read_text()
old='''    fun recordPlatformRateLimit(resetAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()) {
        synchronized(lock) {
            val proposed = resetAtMillis?.takeIf { it > nowMillis } ?: (nowMillis + WINDOW_MILLIS)
            blockedUntilMillis = proposed.coerceAtMost(nowMillis + 24L * 60L * 60L * 1000L)
            persistLocked()
        }
    }'''
new='''    /**
     * OpenRouter documents X-RateLimit-Reset as Unix epoch milliseconds.
     * Missing, malformed (parsed as null by the caller), or expired values use a
     * conservative one-minute cooldown. Never persist a cooldown beyond 24 hours.
     */
    fun normalizedResetAtMillis(resetAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()): Long {
        val fallback = nowMillis + WINDOW_MILLIS
        val proposed = resetAtMillis?.takeIf { it > nowMillis } ?: fallback
        return proposed.coerceAtMost(nowMillis + 24L * 60L * 60L * 1000L)
    }

    fun recordPlatformRateLimit(resetAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()) {
        synchronized(lock) {
            blockedUntilMillis = normalizedResetAtMillis(resetAtMillis, nowMillis)
            persistLocked()
        }
    }'''
if old not in s: raise SystemExit("Build245 reset handling anchor missing.")
s=s.replace(old,new,1)
manager.write_text(s)
t=tests.read_text()
marker='    @Test fun differentApiKeyInvalidatesCachedQuotaBeforeRequest() {'
addition='''    @Test fun resetHeaderUsesMillisecondsAndPreservesValidFutureReset() {
        val now = 1_000_000L
        assertEquals(now + 5_000L, OpenRouterFreeQuotaManager.normalizedResetAtMillis(now + 5_000L, now))
    }

    @Test fun missingOrExpiredResetHeaderUsesOneMinuteCooldown() {
        val now = 1_000_000L
        assertEquals(now + OpenRouterFreeQuotaManager.WINDOW_MILLIS,
            OpenRouterFreeQuotaManager.normalizedResetAtMillis(null, now))
        assertEquals(now + OpenRouterFreeQuotaManager.WINDOW_MILLIS,
            OpenRouterFreeQuotaManager.normalizedResetAtMillis(now - 1L, now))
    }

    @Test fun resetHeaderCooldownIsCappedAtTwentyFourHours() {
        val now = 1_000_000L
        val max = now + 24L * 60L * 60L * 1000L
        assertEquals(max, OpenRouterFreeQuotaManager.normalizedResetAtMillis(now + 48L * 60L * 60L * 1000L, now))
    }

'''
if "resetHeaderUsesMillisecondsAndPreservesValidFutureReset" not in t:
    if marker not in t: raise SystemExit("Build245 test insertion anchor missing.")
    t=t.replace(marker,addition+marker,1)
tests.write_text(t)
v=v.replace("versionCode = 244","versionCode = 245",1).replace('versionName = "1.10.198"','versionName = "1.10.199"',1)
gradle.write_text(v)
print("Build245 bounded reset-header handling and regression tests applied.")
