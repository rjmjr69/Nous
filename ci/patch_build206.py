#!/usr/bin/env python3
"""Stage the first Build206 capability catalog into the Android project."""
from pathlib import Path
import re
import sys

project = Path(sys.argv[1]).resolve()
repo_root = Path(__file__).resolve().parents[1]
source_dir = repo_root / "ci" / "build206"
main_source = source_dir / "CapabilityManager.kt"
test_source = source_dir / "CapabilityGapAnalyzerTest.kt"
catalog_test_source = source_dir / "CapabilityCatalogIntegrationTest.kt"
if not project.is_dir() or not main_source.is_file() or not test_source.is_file() or not catalog_test_source.is_file():
    raise SystemExit("Build206 source inputs or Android project directory are missing.")

main_target = project / "app/src/main/java/com/aetherai/app/agent/CapabilityManager.kt"
test_target = project / "app/src/test/java/com/aetherai/app/agent/CapabilityGapAnalyzerTest.kt"
catalog_test_target = project / "app/src/test/java/com/aetherai/app/agent/CapabilityCatalogIntegrationTest.kt"
for source, target in ((main_source, main_target), (test_source, test_target), (catalog_test_source, catalog_test_target)):
    target.parent.mkdir(parents=True, exist_ok=True)
    content = source.read_text()
    if target.exists() and target.read_text() != content:
        raise SystemExit(f"Refusing to overwrite different existing source: {target}")
    target.write_text(content)

gradle_candidates = []
for path in project.rglob("build.gradle*"):
    if path.is_file() and "versionCode" in path.read_text(errors="ignore"):
        gradle_candidates.append(path)
if len(gradle_candidates) != 1:
    raise SystemExit(f"Expected one app Gradle file with versionCode; found {len(gradle_candidates)}.")

gradle = gradle_candidates[0]
text = gradle.read_text()
code_pattern = re.compile(r"(versionCode\s*=?\s*)205\b")
name_pattern = re.compile(r'(versionName\s*=?\s*)"1\.10\.159"')
if code_pattern.search(text):
    text = code_pattern.sub(r"\g<1>206", text, count=1)
elif not re.search(r"versionCode\s*=?\s*206\b", text):
    raise SystemExit("Unexpected versionCode; refusing to guess.")
if name_pattern.search(text):
    text = name_pattern.sub(r'\g<1>"1.10.160"', text, count=1)
elif '"1.10.160"' not in text:
    raise SystemExit("Unexpected versionName; refusing to guess.")
gradle.write_text(text)

# Connect the capability catalog to the actual trusted tool registry.
registry_path = project / "app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt"
registry_text = registry_path.read_text()
old_spec = """    val capabilityTags: Set<String> = emptySet()
) {"""
new_spec = """    val capabilityTags: Set<String> = emptySet(),
    val cost: CapabilityCost = CapabilityCost.FREE,
    val requiredConnections: Set<String> = emptySet(),
    val requiredPermissions: Set<String> = emptySet()
) {"""
if old_spec in registry_text:
    registry_text = registry_text.replace(old_spec, new_spec, 1)
elif new_spec not in registry_text:
    raise SystemExit("Unexpected AgentToolSpec shape; refusing to guess.")

catalog_methods = """    @Synchronized
    fun capabilityCatalog(): List<CapabilityDescriptor> = registrations.values.map { registration ->
        val spec = registration.spec
        val state = when {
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
    if insertion not in registry_text:
        raise SystemExit("Could not locate AgentToolRegistry capability catalog insertion point.")
    registry_text = registry_text.replace(insertion, catalog_methods + insertion, 1)
registry_path.write_text(registry_text)

# Use the capability resolver for unavailable tools so the task engine reports the actual gap.
plan_path = project / "app/src/main/java/com/aetherai/app/agent/AgentTaskPlan.kt"
plan_text = plan_path.read_text()
old_unavailable = """                if (!registry.isExecutable(step.toolName)) errors += "Tool '${step.toolName}' is not currently available with a trusted handler." """
new_unavailable = """                if (!registry.isExecutable(step.toolName)) {
                    val resolution = registry.resolveToolCapability(spec)
                    errors += "Tool '${step.toolName}' is not ready (${resolution.kind.name.lowercase()}): ${resolution.explanation}"
                }"""
if old_unavailable in plan_text:
    plan_text = plan_text.replace(old_unavailable, new_unavailable, 1)
elif "registry.resolveToolCapability(spec)" not in plan_text:
    # tolerate source indentation differences but only replace the exact semantic line
    line = next((line for line in plan_text.splitlines() if "registry.isExecutable(step.toolName)" in line), None)
    if line is None:
        raise SystemExit("Could not locate unavailable-tool validation point.")
    plan_text = plan_text.replace(line, new_unavailable.strip("\n"), 1)
plan_path.write_text(plan_text)

print(f"Staged Build206 capability catalog integration and tests. Version file: {gradle}")
