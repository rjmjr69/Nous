#!/usr/bin/env python3
"""Validate Build227 action provenance, exact approval binding and task cleanup."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
paths = {
    "envelope": root / "app/src/main/java/com/aetherai/app/agent/AgentActionAuthorizationEnvelope.kt",
    "manager": root / "app/src/main/java/com/aetherai/app/agent/AgentApprovalGrantManager.kt",
    "registry": root / "app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt",
    "executor": root / "app/src/main/java/com/aetherai/app/agent/AgentTaskExecutor.kt",
    "plan": root / "app/src/main/java/com/aetherai/app/agent/AgentTaskPlan.kt",
    "runtime": root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt",
    "envelope_tests": root / "app/src/test/java/com/aetherai/app/agent/AgentActionAuthorizationEnvelopeTest.kt",
    "manager_tests": root / "app/src/test/java/com/aetherai/app/agent/AgentApprovalGrantManagerTest.kt",
    "registry_tests": root / "app/src/test/java/com/aetherai/app/agent/AgentToolRegistryTest.kt",
    "executor_tests": root / "app/src/test/java/com/aetherai/app/agent/AgentTaskExecutorTest.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in paths.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build227 {label}: {path}")

envelope = paths["envelope"].read_text()
for marker in ("AgentDataOrigin", "AgentDataSensitivity", "AgentActionAuthorizationEnvelopeFactory",
               "intentSha256", "argumentsSha256", "destination", "provenanceSha256",
               "estimatedCostMicros", "AgentActionAuthorizationDecision", "REQUIRE_OWNER_APPROVAL",
               "AgentProvenanceLedger", "recordVerifiedOutputs", "resolveArguments"):
    if marker not in envelope:
        raise SystemExit(f"Missing authorization-envelope invariant: {marker}")

manager = paths["manager"].read_text()
for marker in ("authorizationEnvelopeSha256", "intentSha256", "sameAction", "destination",
               "provenance == other.provenance", "pending.remove(grant.nonce)"):
    if marker not in manager:
        raise SystemExit(f"Missing exact-approval binding: {marker}")

registry = paths["registry"].read_text()
for marker in ("targetArgument", "destinationArgument", "estimatedCostMicros",
               "hasValidApprovalMetadata", "createEnvelope", "authorizationPolicy.evaluate",
               "recordVerifiedOutputProvenance", "clearTaskProvenance"):
    if marker not in registry:
        raise SystemExit(f"Missing registry authorization integration: {marker}")

executor = paths["executor"].read_text()
for marker in ("plan.goal", "recordVerifiedOutputProvenance", "finally", "clearTaskProvenance"):
    if marker not in executor:
        raise SystemExit(f"Missing task provenance lifecycle control: {marker}")
if executor.index("if (!verified)") > executor.index("recordVerifiedOutputProvenance"):
    raise SystemExit("Tool output provenance must only be recorded after result verification.")

runtime = paths["runtime"].read_text()
if "AgentDataProvenanceDescriptor" not in runtime or "EXTERNAL_CONTENT" not in runtime:
    raise SystemExit("External research/source outputs are not tagged with provenance.")

tests = {
    "envelope_tests": ("envelopeBindsIntentArgumentsTargetDestinationAndProvenance",
                       "externalWriteRequiresApprovalAndCannotRunWithoutOwnerOrDuringGuestSession",
                       "unknownProvenanceToExternalDestinationIsApprovalGated",
                       "paidFinancialActionFailsClosedWithoutExplicitAuthorization",
                       "provenanceIsRecordedOnlyForVerifiedTaskOutputsAndClearedAtTaskEnd"),
    "manager_tests": ("grantExpiresAndCannotBeReplayed", "grantIsBoundToOwnerSessionAndExactRiskAndTool",
                      "cannotIssueForReadOnlyOrInactiveOwner"),
    "registry_tests": ("consequentialActionRequiresExactSingleUseOwnerGrant",
                       "changedArgumentsOrTaskCannotReuseGrant", "ownerSessionMustRemainActiveAtDispatch"),
    "executor_tests": ("exactApprovalGrantIsRequestedAndConsumedForExternalAction", "deniedApprovalBlocksBeforeExternalHandler"),
}
for label, markers in tests.items():
    content = paths[label].read_text()
    for marker in markers:
        if marker not in content:
            raise SystemExit(f"Missing Build227 regression test: {marker}")

version = paths["gradle"].read_text()
if "versionCode = 227" not in version or 'versionName = "1.10.181"' not in version:
    raise SystemExit("Build227 version mismatch")
print("Build227 action envelope, provenance lifecycle, exact approval binding, regression tests and version validated.")
