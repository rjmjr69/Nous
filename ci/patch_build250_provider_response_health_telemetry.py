#!/usr/bin/env python3
"""Build250: count provider health only when a terminal response event was received."""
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

/** Classifies whether the provider delivered a terminal response event for this attempt. */
enum class ProviderExecutionOutcome { COMPLETED, INCOMPLETE }

object ProviderExecutionOutcomePolicy {
    fun classify(lastEventIsDone: Boolean): ProviderExecutionOutcome =
        if (lastEventIsDone) ProviderExecutionOutcome.COMPLETED else ProviderExecutionOutcome.INCOMPLETE
}
""")

test.parent.mkdir(parents=True, exist_ok=True)
test.write_text("""package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ProviderExecutionOutcomePolicyTest {
    @Test fun terminalProviderEventCountsAsCompleted() {
        assertEquals(ProviderExecutionOutcome.COMPLETED, ProviderExecutionOutcomePolicy.classify(true))
    }

    @Test fun partialStreamWithoutTerminalEventCountsAsIncomplete() {
        assertEquals(ProviderExecutionOutcome.INCOMPLETE, ProviderExecutionOutcomePolicy.classify(false))
    }
}
""")

s = main.read_text()
old = """                providerLiveLatencyMs[lastAnsweredProviderId] = elapsedMs
                providerLiveSuccesses[lastAnsweredProviderId] = (providerLiveSuccesses[lastAnsweredProviderId] ?: 0) + 1
                pausedThoughtDraft = null"""
new = """                providerLiveLatencyMs[lastAnsweredProviderId] = elapsedMs
                when (com.aetherai.app.data.ProviderExecutionOutcomePolicy.classify(loopResult.lastEvent?.isDone == true)) {
                    com.aetherai.app.data.ProviderExecutionOutcome.COMPLETED ->
                        providerLiveSuccesses[lastAnsweredProviderId] = (providerLiveSuccesses[lastAnsweredProviderId] ?: 0) + 1
                    com.aetherai.app.data.ProviderExecutionOutcome.INCOMPLETE ->
                        if (lastAnsweredProviderId.isNotBlank()) {
                            providerLiveErrors[lastAnsweredProviderId] = (providerLiveErrors[lastAnsweredProviderId] ?: 0) + 1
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
print("Build250 provider health telemetry now requires a terminal response event; version 1.10.204 / 250.")
