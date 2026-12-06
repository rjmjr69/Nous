from pathlib import Path
import sys

root = Path(sys.argv[1])
manager_path = root / "app/src/main/java/com/aetherai/app/agent/AgentApprovalGrantManager.kt"
tests_path = root / "app/src/test/java/com/aetherai/app/agent/AgentApprovalGrantManagerTest.kt"
gradle_path = root / "app/build.gradle.kts"
manager, tests, gradle = manager_path.read_text(), tests_path.read_text(), gradle_path.read_text()

if "versionCode = 270" in gradle and 'versionName = "1.10.224"' in gradle:
    gradle = gradle.replace("versionCode = 270", "versionCode = 275", 1)
    gradle = gradle.replace('versionName = "1.10.224"', 'versionName = "1.10.228"', 1)
elif "versionCode = 275" not in gradle or 'versionName = "1.10.228"' not in gradle:
    raise SystemExit("Unexpected Build275 version stamp; refusing to patch.")

old = """        require(request.createdAtMillis <= clock() && request.expiresAtMillis > clock()) { "The authorization envelope is expired or from the future." }
        require(ttlMillis <= request.expiresAtMillis - clock()) { "Approval cannot outlive its authorization envelope." }"""
new = """        val now = clock()
        require(request.createdAtMillis <= now && request.expiresAtMillis > now) { "The authorization envelope is expired or from the future." }
        require(ttlMillis in 1_000L..DEFAULT_TTL_MILLIS) { "Approval lifetime must be between 1 second and 2 minutes." }
        val remainingEnvelopeMillis = request.expiresAtMillis - now
        val effectiveTtlMillis = minOf(ttlMillis, remainingEnvelopeMillis)
        require(effectiveTtlMillis >= 1_000L) { "Less than one second remains on the authorization envelope; request a fresh owner approval." }"""
if old in manager:
    manager = manager.replace(old, new, 1)
elif "val effectiveTtlMillis = minOf(ttlMillis, remainingEnvelopeMillis)" not in manager:
    raise SystemExit("Unexpected approval TTL implementation; refusing to guess.")

old_ttl = """        require(ttlMillis in 1_000L..DEFAULT_TTL_MILLIS) { "Approval lifetime must be between 1 second and 2 minutes." }
"""
first_ttl = manager.find(old_ttl)
second_ttl = manager.find(old_ttl, first_ttl + len(old_ttl)) if first_ttl >= 0 else -1
if second_ttl >= 0:
    manager = manager[:second_ttl] + manager[second_ttl + len(old_ttl):]
old_grant = "val grant = AgentApprovalGrant(UUID.randomUUID().toString(), request, ownerSessionId, clock() + ttlMillis)"
new_grant = "val grant = AgentApprovalGrant(UUID.randomUUID().toString(), request, ownerSessionId, now + effectiveTtlMillis)"
if old_grant in manager:
    manager = manager.replace(old_grant, new_grant, 1)
elif new_grant not in manager:
    raise SystemExit("Could not locate approval grant expiry construction.")

test_anchor = "    @Test fun cannotIssueForReadOnlyOrInactiveOwner()"
test_source = """    @Test fun delayedOwnerConfirmationClampsGrantToRemainingEnvelopeLifetime() {
        var now = 10_000L
        val manager = AgentApprovalGrantManager({ it == "owner" }) { now }
        val request = request(
            "task-delayed", "step", "gmail.send", mapOf("to" to "a@example.com"),
            AgentActionRisk.EXTERNAL_WRITE, { now }, "to", "to"
        )
        val envelopeExpiry = request.expiresAtMillis
        now += 80_000L
        val grant = manager.issueAfterOwnerConfirmation(request, "owner")
        assertEquals(envelopeExpiry, grant.expiresAtMillis)
        assertTrue(grant.expiresAtMillis <= request.expiresAtMillis)
    }

    @Test fun delayedConfirmationWithLessThanOneSecondRemainingIsRejected() {
        var now = 10_000L
        val manager = AgentApprovalGrantManager({ it == "owner" }) { now }
        val request = request(
            "task-near-expiry", "step", "gmail.send", mapOf("to" to "a@example.com"),
            AgentActionRisk.EXTERNAL_WRITE, { now }, "to", "to"
        )
        now = request.expiresAtMillis - 999L
        assertThrows(IllegalArgumentException::class.java) {
            manager.issueAfterOwnerConfirmation(request, "owner")
        }
        assertEquals(0, manager.pendingCount())
    }

"""
if "delayedOwnerConfirmationClampsGrantToRemainingEnvelopeLifetime" not in tests:
    if test_anchor not in tests:
        raise SystemExit("Could not find approval manager test insertion anchor.")
    tests = tests.replace(test_anchor, test_source + test_anchor, 1)

manager_path.write_text(manager)
tests_path.write_text(tests)
gradle_path.write_text(gradle)
print("Build275 approval grant TTL now clamps to remaining authorization-envelope lifetime.")
