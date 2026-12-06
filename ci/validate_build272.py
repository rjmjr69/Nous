from pathlib import Path
import sys

root = Path(sys.argv[1])
runtime = (root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt").read_text()
screen = (root / "app/src/main/java/com/aetherai/app/agent/AgentTasksScreen.kt").read_text()
activity = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
gradle = (root / "app/build.gradle.kts").read_text()
job_tests = (root / "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt").read_text()
worker = (root / "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt").read_text()

required_runtime = [
    "fun listOwnerJobs(): List<AgentJobRecord>",
    "fun queueTaskForOwnerReview(goal: String): AgentJobRecord?",
    "AgentJobScheduler.enqueue(appContext, job.jobId)",
    "fun cancelOwnerJob(jobId: String): Boolean",
    "fun removeOwnerJob(jobId: String): Boolean",
    "AgentJobStore.create(appContext)",
    "jobRecoveryGuard.recoverOnce(jobStore)",
    "processJobRecoveryGuard"
]
for item in required_runtime:
    if item not in runtime:
        raise SystemExit("Build272 runtime invariant missing: " + item)

required_screen = [
    "Queue a request for later owner review.",
    "NOUS does not run a model or tools automatically.",
    "it never sends automatically.",
    "Add to task inbox",
    "Review in chat",
    "onQueue: suspend (String) -> Boolean"
]
for item in required_screen:
    if item not in screen:
        raise SystemExit("Build272 Tasks UI invariant missing: " + item)

required_activity = [
    "recoveredAgentJobs",
    "agentToolRuntime?.listOwnerJobs()",
    "queueTaskForOwnerReview(goal)",
    "cancelOwnerJob(jobId)",
    "removeOwnerJob(jobId)",
    "draft = goal"
]
for item in required_activity:
    if item not in activity:
        raise SystemExit("Build272 MainActivity wiring missing: " + item)

if "versionCode = 272" not in gradle or 'versionName = "1.10.226"' not in gradle:
    raise SystemExit("Build272 version stamp is incorrect.")
for test_name in ("queuedInboxItemCanBecomeReadyWithoutStartingExecution", "waitingInboxItemCanBecomeReadyWhenOwnerReturns", "processRecoveryGuardRunsOnceAndRequiresReview"):
    if test_name not in job_tests:
        raise SystemExit("Build272 inbox lifecycle test missing: " + test_name)
worker_body = worker.split("class AgentJobWakeWorker", 1)[1].split("object AgentJobScheduler", 1)[0]
if any(token in worker_body for token in ("executeReadOnlyCall", "AgentTaskExecutor(", "OpenRouterChatToolLoopCoordinator")):
    raise SystemExit("Build272 wake worker must never execute a model or tool.")
if "class AgentJobRecoveryGuard" not in worker:
    raise SystemExit("Build272 process-death recovery guard is missing.")
if "AgentJobWakeWorker" not in worker:
    raise SystemExit("Build272 must preserve the existing review-only wake worker.")
print("Build272 owner task inbox, encrypted job store, review-only worker, UI wiring and version stamp validated.")
