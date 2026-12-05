#!/usr/bin/env python3
"""Build250: count provider health only for a provider that emitted a terminal/incomplete event."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
policy = root / "app/src/main/java/com/aetherai/app/data/ProviderExecutionOutcomePolicy.kt"
test = root / "app/src/test/java/com/aetherai/app/data/ProviderExecutionOutcomePolicyTest.kt"
for path in (gradle, main):
    if not path.is_file():
        raise SystemExit(f"Build250 required source missing: {path}")

g = gradle.read_text()
if 'versionCode = 250' in g and 'versionName = "1.10.204"' in g:
    print("Build250 already applied.")
    raise SystemExit(0)
if 'versionCode = 245' not in g or 'versionName = "1.10.199"' not in g:
    raise SystemExit("Build250 requires the verified Build245 source baseline.")

policy.parent.mkdir(parents=True, exist_ok=True)
policy.write_text("""package com.aetherai.app.data

/** Provider-health outcome for an observed provider stream. */
enum class ProviderExecutionOutcome { COMPLETED, INCOMPLETE }

data class ProviderExecutionHealthEvent(
    val providerId: String,
    val outcome: ProviderExecutionOutcome
)

object ProviderExecutionOutcomePolicy {
    /** Unknown provider attribution must not be charged to the user-selected/default provider. */
    fun classify(providerId: String, lastEventIsDone: Boolean): ProviderExecutionHealthEvent? {
        val observedProvider = providerId.trim()
        if (observedProvider.isBlank()) return null
        val outcome = if (lastEventIsDone) ProviderExecutionOutcome.COMPLETED else ProviderExecutionOutcome.INCOMPLETE
        return ProviderExecutionHealthEvent(observedProvider, outcome)
    }
}
""")

test.parent.mkdir(parents=True, exist_ok=True)
test.write_text("""package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProviderExecutionOutcomePolicyTest {
    @Test fun terminalProviderEventCountsAsCompleted() {
        assertEquals(
            ProviderExecutionHealthEvent("openrouter", ProviderExecutionOutcome.COMPLETED),
            ProviderExecutionOutcomePolicy.classify("openrouter", true)
        )
    }

    @Test fun partialStreamWithKnownProviderCountsAsIncomplete() {
        assertEquals(
            ProviderExecutionHealthEvent("openrouter", ProviderExecutionOutcome.INCOMPLETE),
            ProviderExecutionOutcomePolicy.classify("openrouter", false)
        )
    }

    @Test fun unknownProviderAttributionDoesNotChangeHealthCounters() {
        assertNull(ProviderExecutionOutcomePolicy.classify("", false))
        assertNull(ProviderExecutionOutcomePolicy.classify("   ", true))
    }
}
""")

s = main.read_text()
old = """                providerLiveLatencyMs[lastAnsweredProviderId] = elapsedMs
                providerLiveSuccesses[lastAnsweredProviderId] = (providerLiveSuccesses[lastAnsweredProviderId] ?: 0) + 1
                pausedThoughtDraft = null"""
new = """                com.aetherai.app.data.ProviderExecutionOutcomePolicy.classify(
                    loopResult.lastProviderId,
                    loopResult.lastEvent?.isDone == true
                )?.let { outcome ->
                    providerLiveLatencyMs[outcome.providerId] = elapsedMs
                    when (outcome.outcome) {
                        com.aetherai.app.data.ProviderExecutionOutcome.COMPLETED ->
                            providerLiveSuccesses[outcome.providerId] = (providerLiveSuccesses[outcome.providerId] ?: 0) + 1
                        com.aetherai.app.data.ProviderExecutionOutcome.INCOMPLETE ->
                            providerLiveErrors[outcome.providerId] = (providerLiveErrors[outcome.providerId] ?: 0) + 1
                    }
                }
                pausedThoughtDraft = null"""
if old in s:
    s = s.replace(old, new, 1)
elif new not in s:
    raise SystemExit("Build250 could not locate provider health success accounting; refusing to guess.")
main.write_text(s)

g = g.replace("versionCode = 245", "versionCode = 250", 1)
g = g.replace('versionName = "1.10.199"', 'versionName = "1.10.204"', 1)
gradle.write_text(g)
print("Build250 provider health counters now require observed provider attribution and a terminal event; version 1.10.204 / 250.")
