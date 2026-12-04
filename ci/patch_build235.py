#!/usr/bin/env python3
"""Integrate Build206 capability-gap resolution with the Build229 trusted-intent runtime."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
repo_root = Path(__file__).resolve().parents[1]
assets = repo_root / "ci/build206"
main_source = assets / "CapabilityManager.kt"
test_source = assets / "CapabilityGapAnalyzerTest.kt"
catalog_test_source = assets / "CapabilityCatalogIntegrationTest.kt"
gradle = root / "app/build.gradle.kts"
registry = root / "app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt"
plan = root / "app/src/main/java/com/aetherai/app/agent/AgentTaskPlan.kt"
for path in (main_source, test_source, catalog_test_source, gradle, registry, plan):
    if not path.is_file():
        raise SystemExit(f"Required Build235 source is missing: {path}")

version = gradle.read_text()
# Robolectric fetches android-all-instrumented outside Gradle dependency resolution.
# Maven Central returned repeated HTTP 429s in parallel CI jobs; use the public GCS mirror.
repo_old = 'it.systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")'
repo_new = 'it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")'
if repo_old in version:
    version = version.replace(repo_old, repo_new, 1)
    gradle.write_text(version)
elif repo_new not in version:
    raise SystemExit("Unexpected Robolectric runtime repository configuration; refusing to guess.")
if "versionCode = 235" in version and 'versionName = "1.10.189"' in version:
    if "fun capabilityCatalog():" in registry.read_text():
        print("Build235 capability-aware task planning is already applied.")
        raise SystemExit(0)
if "versionCode = 229" not in version or 'versionName = "1.10.183"' not in version:
    raise SystemExit("Expected verified Build229 source (1.10.183 / 229); refusing unknown baseline.")

targets = [
    (main_source, root / "app/src/main/java/com/aetherai/app/agent/CapabilityManager.kt"),
    (test_source, root / "app/src/test/java/com/aetherai/app/agent/CapabilityGapAnalyzerTest.kt"),
    (catalog_test_source, root / "app/src/test/java/com/aetherai/app/agent/CapabilityCatalogIntegrationTest.kt"),
]
for src, dst in targets:
    dst.parent.mkdir(parents=True, exist_ok=True)
    content = src.read_text()
    if dst.exists() and dst.read_text() != content:
        raise SystemExit(f"Refusing to overwrite different existing source: {dst}")
    dst.write_text(content)

runtime = root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
if not runtime.is_file():
    raise SystemExit(f"Required Build235 runtime source is missing: {runtime}")
runtime_text = runtime.read_text()
for tag in (
    'capabilityTags = setOf("web", "research", "read_only")',
    'capabilityTags = setOf("web", "research", "source_preview", "read_only")'
):
    if tag in runtime_text and tag + ",\n                    cost = CapabilityCost.FREE" not in runtime_text:
        runtime_text = runtime_text.replace(tag, tag + ",\n                    cost = CapabilityCost.FREE", 1)
if runtime_text.count("cost = CapabilityCost.FREE") < 2:
    raise SystemExit("Built-in NOUS research tools must be explicitly marked free.")
runtime_text = runtime_text.replace(
    "val validator = AgentTaskPlanValidator(registry)",
    "val validator = AgentTaskPlanValidator(registry, ownerSessionIdProvider = ownerSessionId)",
    1
)
if "ownerSessionIdProvider = ownerSessionId" not in runtime_text:
    raise SystemExit("Could not bind Build235 plan validation to the current owner session.")
runtime.write_text(runtime_text)

registry_text = registry.read_text()
old_spec = """    val estimatedCostMicros: Long? = null
) {"""
new_spec = """    val estimatedCostMicros: Long? = null,
    val cost: CapabilityCost = when {
        estimatedCostMicros == null -> CapabilityCost.UNKNOWN
        estimatedCostMicros > 0L -> CapabilityCost.PAID
        else -> CapabilityCost.FREE
    },
    val requiredConnections: Set<String> = emptySet(),
    val requiredPermissions: Set<String> = emptySet()
) {"""
if old_spec in registry_text:
    registry_text = registry_text.replace(old_spec, new_spec, 1)
elif new_spec not in registry_text:
    raise SystemExit("Unexpected Build229 AgentToolSpec shape; refusing to guess.")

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

    fun resolveToolCapability(spec: AgentToolSpec, ownerSessionId: String? = null): CapabilityResolution =
        resolveCapability(CapabilityRequirement(
            id = "tool.${spec.name}",
            goal = spec.description,
            tags = spec.capabilityTags.ifEmpty { setOf("tool") },
            paidUseAuthorized = ownerSessionId?.takeIf { it.isNotBlank() }?.let(isPaidUseAuthorized) ?: false
        ))

"""
if "fun capabilityCatalog():" not in registry_text:
    anchor = "    fun validateArgumentsFor(name: String, arguments: Map<String, Any?>): List<String> {"
    if anchor not in registry_text:
        raise SystemExit("Could not locate AgentToolRegistry capability insertion point.")
    registry_text = registry_text.replace(anchor, catalog_methods + anchor, 1)
execution_guard = """        if (spec.cost in setOf(CapabilityCost.PAID, CapabilityCost.UNKNOWN) && !isPaidUseAuthorized(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Paid or unpriced tool use requires explicit owner authorization.")
        }
"""
if "spec.cost in setOf(CapabilityCost.PAID, CapabilityCost.UNKNOWN)" not in registry_text:
    execution_anchor = "        val errors = validateArguments(spec, arguments)"
    if execution_anchor not in registry_text:
        raise SystemExit("Could not locate AgentToolRegistry execution authorization point.")
    registry_text = registry_text.replace(execution_anchor, execution_guard + execution_anchor, 1)
registry.write_text(registry_text)

plan_text = plan.read_text()
if "ownerSessionIdProvider: () -> String" not in plan_text:
    anchor = "private val maxSteps: Int = 12"
    replacement = 'private val maxSteps: Int = 12,\n    private val ownerSessionIdProvider: () -> String = { "" }'
    if anchor not in plan_text:
        raise SystemExit("Could not locate Build229 plan validator constructor.")
    plan_text = plan_text.replace(anchor, replacement, 1)
old = '''                if (!registry.isExecutable(step.toolName)) errors += "Tool '${step.toolName}' is not currently available with a trusted handler."'''
new = """                val resolution = registry.resolveToolCapability(spec, ownerSessionIdProvider())
                if (resolution.kind != CapabilityResolutionKind.READY) {
                    errors += "Tool '${step.toolName}' is not ready (${resolution.kind.name.lowercase()}): ${resolution.explanation}"
                }"""
if old in plan_text:
    plan_text = plan_text.replace(old, new, 1)
elif "registry.resolveToolCapability(spec, ownerSessionIdProvider())" not in plan_text:
    raise SystemExit("Could not locate Build229 unavailable-tool validation statement.")
plan.write_text(plan_text)

updated = version.replace("versionCode = 229", "versionCode = 235", 1).replace('versionName = "1.10.183"', 'versionName = "1.10.189"', 1)
if updated == version:
    raise SystemExit("Build235 version bump failed.")
gradle.write_text(updated)

# Existing executor/registry tests predate the fail-closed cost field. Explicitly label
# their fake test handlers FREE; never weaken the production default (UNKNOWN).
test_free_rules = {
    "AgentTaskCheckpointStoreTest.kt": [
        ("availability = AgentToolAvailability.AVAILABLE)", "availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE)")
    ],
    "AgentTaskExecutorTest.kt": [
        ("availability = AgentToolAvailability.AVAILABLE)", "availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE)"),
        ('destinationArgument = "to")', 'destinationArgument = "to", cost = CapabilityCost.FREE)')
    ],
    "AgentTaskPlanValidatorTest.kt": [
        ("availability = availability)", "availability = availability, cost = CapabilityCost.FREE)")
    ],
    "AgentToolRegistryTest.kt": [
        ('destinationArgument = "to"\n            )', 'destinationArgument = "to", cost = CapabilityCost.FREE\n            )'),
        ('destinationArgument = "recipient")', 'destinationArgument = "recipient", cost = CapabilityCost.FREE)'),
        ('destinationArgument = "calendarId")', 'destinationArgument = "calendarId", cost = CapabilityCost.FREE)'),
        ("availability = AgentToolAvailability.AVAILABLE)", "availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE)"),
        ("availability = AgentToolAvailability.NEEDS_CONNECTION)", "availability = AgentToolAvailability.NEEDS_CONNECTION, cost = CapabilityCost.FREE)")
    ]
}
for filename, replacements in test_free_rules.items():
    test_path = root / "app/src/test/java/com/aetherai/app/agent" / filename
    if not test_path.is_file():
        raise SystemExit(f"Required Build235 regression test is missing: {test_path}")
    test_text = test_path.read_text()
    for old, new in replacements:
        if old in test_text:
            test_text = test_text.replace(old, new)
    test_path.write_text(test_text)
    calls = test_text.count("AgentToolSpec(")
    explicit_free = test_text.count("cost = CapabilityCost.FREE")
    if calls != explicit_free:
        raise SystemExit(f"{filename}: all {calls} fake tool specs must explicitly declare FREE; found {explicit_free}.")

print("Build235 capability catalog integrated into Build229 trusted-intent baseline.")
