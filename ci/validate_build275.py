from pathlib import Path
import sys

root = Path(sys.argv[1])
manager = (root / "app/src/main/java/com/aetherai/app/agent/AgentApprovalGrantManager.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/agent/AgentApprovalGrantManagerTest.kt").read_text()
gradle = (root / "app/build.gradle.kts").read_text()

for token in (
    "val now = clock()",
    "val remainingEnvelopeMillis = request.expiresAtMillis - now",
    "val effectiveTtlMillis = minOf(ttlMillis, remainingEnvelopeMillis)",
    "require(effectiveTtlMillis >= 1_000L)",
    "require(ttlMillis in 1_000L..DEFAULT_TTL_MILLIS)",
    "now + effectiveTtlMillis"
):
    if token not in manager:
        raise SystemExit("Build275 TTL invariant missing: " + token)
if "ttlMillis <= request.expiresAtMillis - clock()" in manager:
    raise SystemExit("Build275 must not reject safe delayed confirmation instead of clamping.")
for test_name in (
    "delayedOwnerConfirmationClampsGrantToRemainingEnvelopeLifetime",
    "delayedConfirmationWithLessThanOneSecondRemainingIsRejected"
):
    if test_name not in tests:
        raise SystemExit("Build275 regression test missing: " + test_name)
if "versionCode = 275" not in gradle or 'versionName = "1.10.228"' not in gradle:
    raise SystemExit("Build275 version stamp is incorrect.")
print("Build275 approval TTL clamp, one-second floor, regression tests and version stamp validated.")
