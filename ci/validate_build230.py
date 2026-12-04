#!/usr/bin/env python3
"""Validate Build230 least-privilege capability declarations and host enforcement."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
main = root / "app/src/main/java/com/aetherai/app"
tests = root / "app/src/test/java/com/aetherai/app"
required = {
    "policy": main / "agent/AgentCapabilityPolicy.kt",
    "registry": main / "agent/AgentToolRegistry.kt",
    "schema": main / "agent/AgentToolSchemaBuilder.kt",
    "runtime": main / "agent/NousAgentToolRuntime.kt",
    "tests": tests / "agent/AgentCapabilityPolicyTest.kt",
    "gradle": root / "app/build.gradle.kts",
}
for label, path in required.items():
    if not path.is_file():
        raise SystemExit(f"Missing Build230 {label}: {path}")

policy = required["policy"].read_text()
for marker in (
    "data class AgentCapabilityRequirement",
    "enum class AgentCapabilityDecision",
    "MAX_REQUIREMENTS = 16",
    "forbiddenBroadScopes",
    "fun validate(requirements:",
    "fun evaluate(",
):
    if marker not in policy:
        raise SystemExit(f"Missing capability policy invariant: {marker}")

registry = required["registry"].read_text()
for marker in (
    "capabilityRequirements: List<AgentCapabilityRequirement>",
    "hasCapabilityGrant: (String, String) -> Boolean",
    "fun isExecutableForOwner(name: String, ownerSessionId: String)",
    "AgentCapabilityPolicy.evaluate(spec.capabilityRequirements)",
    "Owner permission required:",
):
    if marker not in registry:
        raise SystemExit(f"Missing registry capability enforcement: {marker}")

schema = required["schema"].read_text()
for marker in (
    "executableReadOnlyDefinitions(registry: AgentToolRegistry, ownerSessionId: String = \"\")",
    "registry.isExecutableForOwner",
):
    if marker not in schema:
        raise SystemExit(f"Missing model-tool advertisement filtering: {marker}")

runtime = required["runtime"].read_text()
for marker in (
    "isExecutableForOwner(call.name, expectedOwnerSessionId)",
    "executableReadOnlyDefinitions(registry, currentOwnerSessionId())",
):
    if marker not in runtime:
        raise SystemExit(f"Missing runtime owner-grant enforcement: {marker}")

tests = required["tests"].read_text()
for marker in (
    "exactGrantedScopesAreAccepted",
    "missingScopeRequiresOwnerPermission",
    "wildcardAndBroadScopesFailClosed",
    "missingRationaleAndDuplicateScopesFailClosed",
    "requirementCountIsBounded",
):
    if marker not in tests:
        raise SystemExit(f"Missing capability regression test: {marker}")

version = required["gradle"].read_text()
if "versionCode = 230" not in version or 'versionName = "1.10.184"' not in version:
    raise SystemExit("Build230 version mismatch.")
print("Build230 exact-scope capability policy, runtime enforcement, model advertisement filtering, tests and version validated.")
