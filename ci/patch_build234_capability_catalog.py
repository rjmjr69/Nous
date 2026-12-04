#!/usr/bin/env python3
"""Integrate the existing Build206 capability catalog after Build229 patches."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
source_dir = Path(__file__).resolve().parent / "build206"
catalog_test_source = source_dir / "CapabilityCatalogIntegrationTest.kt"
catalog_test_target = root / "app/src/test/java/com/aetherai/app/agent/CapabilityCatalogIntegrationTest.kt"
registry_path = root / "app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt"
runtime_path = root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
plan_path = root / "app/src/main/java/com/aetherai/app/agent/AgentTaskPlan.kt"

for path in (catalog_test_source, registry_path, plan_path, runtime_path):
    if not path.is_file():
        raise SystemExit(f"Required capability integration input is missing: {path}")

test_content = catalog_test_source.read_text()
catalog_test_target.parent.mkdir(parents=True, exist_ok=True)
if catalog_test_target.exists() and catalog_test_target.read_text() != test_content:
    raise SystemExit("Refusing to overwrite a different capability catalog integration test.")
catalog_test_target.write_text(test_content)

registry_text = registry_path.read_text()
old_spec = """    val capabilityTags: Set<String> = emptySet(),
    val targetArgument: String? = null,
    val destinationArgument: String? = null,
    val estimatedCostMicros: Long? = null
) {"""
new_spec = """    val capabilityTags: Set<String> = emptySet(),
    val cost: CapabilityCost = CapabilityCost.UNKNOWN,
    val requiredConnections: Set<String> = emptySet(),
    val requiredPermissions: Set<String> = emptySet(),
    val targetArgument: String? = null,
    val destinationArgument: String? = null,
    val estimatedCostMicros: Long? = null
) {"""
if old_spec in registry_text:
    registry_text = registry_text.replace(old_spec, new_spec, 1)
elif new_spec not in registry_text:
    raise SystemExit("Unexpected AgentToolSpec shape; refusing to guess.")

catalog_methods = """    @Synchronized
    fun capabilityCatalog(): List<CapabilityDescriptor> = registrations.values.map { registration ->
        val spec = registration.spec
        val state = when {
            spec.cost == CapabilityCost.PAID || spec.cost == CapabilityCost.UNKNOWN -> CapabilityState.NEEDS_OWNER_DECISION
            spec.availability == AgentToolAvailability.AVAILABLE && registration.handler != null -> CapabilityState.READY
            spec.availability == AgentToolAvailability.AVAILABLE -> CapabilityState.NEEDS_IMPLEMENTATION
            spec.availability == AgentToolAvailability.NEEDS_CONNECTION -> CapabilityState.NEEDS_CONNECTION
            spec.availability == AgentToolAvailability.NEEDS_PERMISSION -> CapabilityState.NEEDS_PERMISSION
            spec.availability == AgentToolAvailability.NEEDS_IMPLEMENTATION -> CapabilityState.NEEDS_IMPLEMENTATION
            spec.availability == AgentToolAvailability.BLOCKED -> CapabilityState.BLOCKED_BY_POLICY_OR_LAW
            else -> CapabilityState.NEEDS_IMPLEMENTATION
        }
        CapabilityDescriptor(
            id = spec.name,
            title = spec.name,
            description = spec.description,
            tags = spec.capabilityTags.ifEmpty { setOf("tool") },
            state = state,
            risk = when (spec.risk) {
                AgentActionRisk.READ_ONLY -> CapabilityRisk.READ_ONLY
                AgentActionRisk.LOCAL_WRITE -> CapabilityRisk.LOCAL_WRITE
                AgentActionRisk.EXTERNAL_WRITE -> CapabilityRisk.EXTERNAL_WRITE
                AgentActionRisk.DESTRUCTIVE -> CapabilityRisk.DESTRUCTIVE
                AgentActionRisk.FINANCIAL -> CapabilityRisk.FINANCIAL
            },
            cost = spec.cost,
            requiredConnections = spec.requiredConnections,
            requiredPermissions = spec.requiredPermissions
        )
    }

    fun resolveCapability(requirement: CapabilityRequirement): CapabilityResolution =
        CapabilityGapAnalyzer().analyze(requirement, capabilityCatalog())

    fun resolveToolCapability(spec: AgentToolSpec): CapabilityResolution =
        resolveCapability(CapabilityRequirement(
            id = "tool.${spec.name}",
            goal = spec.description,
            tags = spec.capabilityTags.ifEmpty { setOf("tool") },
            paidUseAuthorized = false
        ))

"""
if "fun capabilityCatalog():" not in registry_text:
    insertion = "    fun validateArgumentsFor(name: String, arguments: Map<String, Any?>): List<String> {"
    if registry_text.count(insertion) != 1:
        raise SystemExit("Could not safely locate AgentToolRegistry capability catalog insertion point.")
    registry_text = registry_text.replace(insertion, catalog_methods + insertion, 1)
registry_path.write_text(registry_text)

runtime_text = runtime_path.read_text()
known_free_tool = 'capabilityTags = setOf("web", "research", "read_only")'
known_preview_tool = 'capabilityTags = setOf("web", "research", "source_preview", "read_only")'
classified_free_tool = 'capabilityTags = setOf("web", "research", "read_only"),\\n                    cost = CapabilityCost.FREE_TIER_LIMITED,\\n                    requiredPermissions = setOf("android.permission.INTERNET")'
classified_preview_tool = 'capabilityTags = setOf("web", "research", "source_preview", "read_only"),\\n                    cost = CapabilityCost.FREE_TIER_LIMITED,\\n                    requiredPermissions = setOf("android.permission.INTERNET")'
if known_free_tool in runtime_text:
    runtime_text = runtime_text.replace(known_free_tool, classified_free_tool, 1)
elif classified_free_tool not in runtime_text:
    raise SystemExit("Could not classify the public web search tool's cost.")
if known_preview_tool in runtime_text:
    runtime_text = runtime_text.replace(known_preview_tool, classified_preview_tool, 1)
elif classified_preview_tool not in runtime_text:
    raise SystemExit("Could not classify the public source-preview tool's cost.")
if runtime_text.count("cost = CapabilityCost.FREE_TIER_LIMITED") < 2:
    raise SystemExit("Both public research tools must be explicitly free-tier-limited.")
runtime_path.write_text(runtime_text)

plan_text = plan_path.read_text()
old_unavailable = """                if (!registry.isExecutable(step.toolName)) errors += "Tool '${step.toolName}' is not currently available with a trusted handler." """
new_unavailable = """                if (!registry.isExecutable(step.toolName)) {
                    val resolution = registry.resolveToolCapability(spec)
                    errors += "Tool '${step.toolName}' is not ready (${resolution.kind.name.lowercase()}): ${resolution.explanation}"
                }"""
if old_unavailable in plan_text:
    plan_text = plan_text.replace(old_unavailable, new_unavailable, 1)
elif "registry.resolveToolCapability(spec)" not in plan_text:
    line = next((line for line in plan_text.splitlines() if "registry.isExecutable(step.toolName)" in line), None)
    if line is None:
        raise SystemExit("Could not locate unavailable-tool validation point.")
    plan_text = plan_text.replace(line, new_unavailable.strip("\n"), 1)
plan_path.write_text(plan_text)

print("Build234 integrated Build206 capability catalog with task-plan gap explanations.")
