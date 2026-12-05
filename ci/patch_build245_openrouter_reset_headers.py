#!/usr/bin/env python3
"""Build245: robustly interpret OpenRouter reset and Retry-After headers."""
from pathlib import Path
import sys

root=Path(sys.argv[1]).resolve()
gradle=root/"app/build.gradle.kts"
manager=root/"app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt"
tests=root/"app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt"
provider=root/"app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
for p in (gradle,manager,tests,provider):
    if not p.is_file(): raise SystemExit(f"Build245 required source missing: {p}")
v=gradle.read_text()
if 'versionCode = 245' in v and 'versionName = "1.10.199"' in v:
    print("Build245 already applied."); raise SystemExit(0)
if 'versionCode = 244' not in v or 'versionName = "1.10.198"' not in v:
    raise SystemExit("Build245 requires Build244 baseline (1.10.198 / 244).")

s=manager.read_text()
marker="    fun recordPlatformRateLimit(resetAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()) {"
addition='''    /**
     * OpenRouter X-RateLimit-Reset is a Unix timestamp in milliseconds.
     * Accept seconds timestamps defensively, and use Retry-After seconds or HTTP-date
     * only when the primary reset header is absent/invalid.
     */
    fun parsePlatformResetAtMillis(
        resetHeader: String?,
        retryAfterHeader: String?,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val reset = resetHeader?.trim()?.toLongOrNull()
        val fromReset = when {
            reset == null || reset <= 0L -> null
            reset >= 10_000_000_000L -> reset
            reset <= Long.MAX_VALUE / 1000L -> reset * 1000L
            else -> null
        }?.takeIf { it > nowMillis }
        if (fromReset != null) return fromReset

        val retry = retryAfterHeader?.trim().orEmpty()
        val seconds = retry.toLongOrNull()
        if (seconds != null && seconds >= 0L && seconds <= 86_400L) {
            val target = nowMillis + seconds * 1000L
            if (target > nowMillis) return target
        }
        if (retry.isNotBlank()) {
            val httpDate = runCatching {
                java.time.ZonedDateTime.parse(
                    retry, java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                ).toInstant().toEpochMilli()
            }.getOrNull()
            if (httpDate != null && httpDate > nowMillis) return httpDate
        }
        return null
    }

'''
if "fun parsePlatformResetAtMillis(" not in s:
    if marker not in s: raise SystemExit("Build245 manager insertion anchor missing.")
    s=s.replace(marker,addition+marker,1)
manager.write_text(s)

p=provider.read_text()
old='''            response.header("X-RateLimit-Reset")?.toLongOrNull()
        )'''
new='''            OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
                response.header("X-RateLimit-Reset"),
                response.header("Retry-After")
            )
        )'''
if "parsePlatformResetAtMillis(" not in p:
    if old not in p: raise SystemExit("Build245 provider reset-header anchor missing.")
    p=p.replace(old,new,1)
provider.write_text(p)

t=tests.read_text()
marker='    @Test fun explicitLimitSourceOverridesLegacyProviderCode() {'
addition='''    @Test fun resetHeaderAcceptsMillisecondsAndSecondsEpochs() {
        val now = 1_700_000_000_000L
        assertEquals(now + 60_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            (now + 60_000L).toString(), null, now
        ))
        assertEquals(now + 60_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            ((now + 60_000L) / 1000L).toString(), null, now
        ))
    }

    @Test fun retryAfterSecondsAndHttpDateAreFallbacks() {
        val now = 1_700_000_000_000L
        assertEquals(now + 30_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            null, "30", now
        ))
        assertEquals(now + 60_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            "invalid", "Tue, 14 Nov 2023 22:14:20 GMT", now
        ))
    }

    @Test fun invalidOrPastResetHeadersDoNotCreateFutureBlock() {
        val now = 1_700_000_000_000L
        assertNull(OpenRouterFreeQuotaManager.parsePlatformResetAtMillis("invalid", "invalid", now))
        assertNull(OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            (now - 1_000L).toString(), null, now
        ))
    }

'''
if "resetHeaderAcceptsMillisecondsAndSecondsEpochs" not in t:
    if marker not in t: raise SystemExit("Build245 test insertion anchor missing.")
    t=t.replace(marker,addition+marker,1)
tests.write_text(t)
v=v.replace("versionCode = 244","versionCode = 245",1).replace('versionName = "1.10.198"','versionName = "1.10.199"',1)
gradle.write_text(v)
print("Build245 reset header parser, Retry-After fallback and regression tests applied.")
