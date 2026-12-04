#!/usr/bin/env python3
"""Validate Build229 trusted intent, observation lineage and production no-shell boundary."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve()
main = root / "app/src/main/java/com/aetherai/app"
tests = root / "app/src/test/java/com/aetherai/app"
required = {
    "intent": main / "agent/AgentTrustedIntent.kt",
    "executor": main / "agent/AgentTaskExecutor.kt",
    "runtime": main / "agent/NousAgentToolRuntime.kt",
    "coordinator": main / "data/OpenRouterChatToolLoopCoordinator.kt",
    "activity": main / "MainActivity.kt",
    "tests": tests / "agent/AgentTrustedIntentTest.kt",
    "executor_tests": tests / "agent/AgentTrustedIntentExecutorTest.kt",
    "coordinator_tests": tests / "data/OpenRouterChatToolLoopCoordinatorTest.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in required.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build229 {label}: {path}")

intent = required["intent"].read_text()
for marker in (
    "class AgentTrustedTaskIntent",
    "ownerSessionSha256",
    "fun matches(candidateTaskId: String, proposedIntent: String, ownerSessionId: String)",
    "enum class AgentObservationSource",
    "enum class AgentObservationTrust",
    "class AgentObservationLedger",
    "fun deriveModelSummary",
    "parentObservationIds",
    "contentSha256",
    "toProvenanceDescriptor",
):
    if marker not in intent:
        raise SystemExit(f"Missing trusted-intent/observation invariant: {marker}")

executor = required["executor"].read_text()
for marker in (
    "trustedIntent: AgentTrustedTaskIntent? = null",
    "trustedIntent.matches(plan.taskId, plan.goal, ownerSessionId)",
    "trustedIntent?.originalIntent ?: plan.goal",
    "observationLedger.capture",
    "observationLedger.clear",
):
    if marker not in executor:
        raise SystemExit(f"Missing executor intent binding: {marker}")

runtime = required["runtime"].read_text()
for marker in (
    "trustedUserIntent: String",
    "AgentTrustedTaskIntent.create(taskId, trustedUserIntent, expectedOwnerSessionId)",
    "trustedIntent = intentLock",
):
    if marker not in runtime:
        raise SystemExit(f"Missing runtime intent lock: {marker}")

coordinator = required["coordinator"].read_text()
for marker in (
    "initialHistory.lastOrNull { it.fromUser }",
    "trustedUserIntent.orEmpty()",
    "suspend (ProviderToolCall, String, String) -> AgentToolResult",
):
    if marker not in coordinator:
        raise SystemExit(f"Missing chat intent propagation: {marker}")

activity = required["activity"].read_text()
if "executeReadOnlyCall(call, ownerSession, trustedUserIntent)" not in activity:
    raise SystemExit("MainActivity does not pass the user-authored intent to the trusted runtime.")

test_content = required["tests"].read_text()
for marker in (
    "trustedIntentMatchesOriginalAndRejectsGoalDrift",
    "accessibilityAndWebObservationsDefaultToUntrusted",
    "modelSummaryCannotUpgradeUntrustedSource",
    "unknownObservationRemainsUnknownThroughSummary",
):
    if marker not in test_content:
        raise SystemExit(f"Missing Build229 regression test: {marker}")

executor_test_content = required["executor_tests"].read_text()
if "plannerGoalDriftIsBlockedBeforeAnyToolRuns" not in executor_test_content:
    raise SystemExit("Missing Build229 no-side-effect intent-drift regression test.")

version = required["gradle"].read_text()
if "versionCode = 229" not in version or 'versionName = "1.10.183"' not in version:
    raise SystemExit("Build229 version mismatch.")

# Production Kotlin must not expose general-purpose shell/process execution to agent-facing code.
sinks = (
    re.compile(r"\bProcessBuilder\s*\("),
    re.compile(r"Runtime\s*\.\s*getRuntime\s*\(\s*\)\s*\.\s*exec\s*\("),
    re.compile(r"\bRuntime\s*\.\s*exec\s*\("),
    re.compile(r"\badb\s+shell\b", re.IGNORECASE),
    re.compile(r"\bsh\s+-c\b"),
)
violations = []
for path in (main).rglob("*.kt"):
    source = path.read_text(errors="replace")
    for pattern in sinks:
        if pattern.search(source):
            violations.append(f"{path.relative_to(root)}: {pattern.pattern}")
if violations:
    raise SystemExit("Production shell/process execution sink(s) found:\n" + "\n".join(violations))

print("Build229 trusted intent, observation lineage, runtime binding, regression tests, version and no-shell source audit validated.")
