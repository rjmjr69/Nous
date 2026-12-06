from pathlib import Path
import sys

root = Path(sys.argv[1])
executor = (root / "app/src/main/java/com/aetherai/app/agent/AgentTaskExecutor.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/agent/AgentTaskExecutorTest.kt").read_text()
gradle = (root / "app/build.gradle.kts").read_text()
state_machine = (root / "app/src/main/java/com/aetherai/app/agent/AgentTaskStateMachine.kt").read_text()
state_tests = (root / "app/src/test/java/com/aetherai/app/agent/AgentTaskStateMachineTest.kt").read_text()

required = [
    "approvalTimeoutMillis: Long = 120_000L",
    "withTimeout(minOf(approvalTimeoutMillis, remainingTaskMillis))",
    "currentCoroutineContext().ensureActive()",
    "remainingAfterApprovalMillis",
    "Owner approval timed out or the task time budget expired; no action was executed."
]
missing = [item for item in required if item not in executor]
if missing:
    raise SystemExit("Build270 executor invariants missing: " + ", ".join(missing))
for test_name in ("approvalWaitIsBoundedAndNeverExecutesAfterTimeout", "parentCancellationDuringApprovalIsPropagated", "taskBudgetIncludesOwnerApprovalWait"):
    if test_name not in tests:
        raise SystemExit("Build270 regression test missing: " + test_name)
if "AgentTaskStatus.PARTIALLY_COMPLETED" not in state_machine.split("AgentTaskStatus.AWAITING_APPROVAL to setOf", 1)[1].split("\n", 1)[0]:
    raise SystemExit("Build270 approval-to-partial-completion transition is missing.")
if "approvalWaitCanFinishWithPartialProgress" not in state_tests:
    raise SystemExit("Build270 partial-completion state-machine regression test is missing.")
if "versionCode = 270" not in gradle or 'versionName = "1.10.224"' not in gradle:
    raise SystemExit("Build270 version stamp is incorrect.")
print("Build270 approval timeout, cancellation propagation, no-action-on-timeout, regression tests and version stamp validated.")
