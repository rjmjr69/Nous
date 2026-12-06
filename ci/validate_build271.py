from pathlib import Path
import sys

root = Path(sys.argv[1])
source = (root / "app/src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt").read_text()
gradle = (root / "app/build.gradle.kts").read_text()

required = [
    "private object OpenRouterToolCallFingerprint",
    "MessageDigest.getInstance(\"SHA-256\")",
    "BigDecimal(value.toString()).stripTrailingZeros().toPlainString()",
    "val usedCallFingerprints = mutableSetOf<String>()",
    "callFingerprints.any { it in usedCallFingerprints }",
    "The provider repeated a semantically identical tool call."
]
missing = [item for item in required if item not in source]
if missing:
    raise SystemExit("Build271 source invariants missing: " + ", ".join(missing))
for test_name in (
    "semanticallyDuplicateCallsInSameBatchAreBlockedBeforeAnyHandlerRuns",
    "semanticallyDuplicateCallAcrossRoundsIsBlockedBeforeSecondExecution"
):
    if test_name not in tests:
        raise SystemExit("Build271 regression test missing: " + test_name)
if "callFingerprints" not in source.split("if (calls.map { it.id }", 1)[1]:
    raise SystemExit("Build271 semantic duplicate guard is not placed after ID validation.")
if "versionCode = 271" not in gradle or 'versionName = "1.10.225"' not in gradle:
    raise SystemExit("Build271 version stamp is incorrect.")
print("Build271 semantic duplicate-call guard, regression tests and version stamp validated.")
