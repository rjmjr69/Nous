#!/usr/bin/env python3
"""Validate Build234 Capability Explorer and owner-only read-only boundary."""
# Paid and unknown cost metadata must remain non-ready until an owner decision.
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
registry = root / "app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt"
policy = root / "app/src/main/java/com/aetherai/app/agent/CapabilityExplorerPolicy.kt"
tests = root / "app/src/test/java/com/aetherai/app/agent/CapabilityExplorerPolicyTest.kt"
catalog_tests = root / "app/src/test/java/com/aetherai/app/agent/CapabilityCatalogIntegrationTest.kt"
gradle = root / "app/build.gradle.kts"

for label, path in (("MainActivity", main), ("registry", registry), ("policy", policy), ("tests", tests), ("catalog tests", catalog_tests), ("Gradle", gradle)):
    if not path.is_file():
        raise SystemExit(f"Missing Build234 {label}: {path}")

version = gradle.read_text()
if "versionCode = 234" not in version or 'versionName = "1.10.188"' not in version:
    raise SystemExit("Build234 version mismatch.")

registry_text = registry.read_text()
for marker in ("fun capabilityCatalog(): List<CapabilityDescriptor>", "fun resolveCapability(", "fun resolveToolCapability(", "val cost: CapabilityCost = CapabilityCost.UNKNOWN"):
    if marker not in registry_text:
        raise SystemExit(f"Missing Build206 capability integration: {marker}")

if registry_text.index("val estimatedCostMicros: Long? = null") > registry_text.index("val cost: CapabilityCost = CapabilityCost.UNKNOWN"):
    raise SystemExit("Capability metadata must be appended to AgentToolSpec to preserve positional constructor compatibility.")

runtime = (root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt").read_text()
if runtime.count("cost = CapabilityCost.FREE_TIER_LIMITED") < 2:
    raise SystemExit("Public web research tools must declare their known free-tier-limited cost explicitly.")
if "spec.cost == CapabilityCost.PAID || spec.cost == CapabilityCost.UNKNOWN -> CapabilityState.NEEDS_OWNER_DECISION" not in registry_text:
    raise SystemExit("Paid/unknown-cost tools must never be presented as ready.")
source = main.read_text()
for marker in (
    "var showCapabilityExplorer by remember",
    "onOpenCapabilityExplorer",
    "CapabilityExplorerScreen(",
    "ownerUnlocked && !guestMode",
    "agentToolRuntime?.registry?.capabilityCatalog()",
    "CapabilityExplorerPolicy.visibleCatalog",
    "Research this gap",
):
    if marker not in source:
        raise SystemExit(f"Missing Capability Explorer UI invariant: {marker}")

screen = source[source.index("private fun CapabilityExplorerScreen"):source.index("private fun HistoryScreen")]
for forbidden in ("updateAvailability(", "createApprovalRequest(", "execute(", "requestPermissions(", "startActivity("):
    if forbidden in screen:
        raise SystemExit(f"Capability Explorer must remain read-only; found {forbidden}")
if "CapabilityExplorerPolicy.canOfferResearch" not in screen:
    raise SystemExit("Research shortcut is not gated by the presentation policy.")

policy_text = policy.read_text()
for marker in ("if (!ownerUnlocked || guestMode) return emptyList()", "fun canOfferResearch", "Do not install, enable, grant permissions"):
    if marker not in policy_text:
        raise SystemExit(f"Missing owner-only/research-only policy: {marker}")

test_text = tests.read_text()
for marker in (
    "guestAndLockedSessionsNeverReceiveCapabilityInventory",
    "ownerCatalogIsStableAndReadyCapabilitiesAppearFirst",
    "blockedAndNotFeasibleCapabilitiesCannotOfferResearchShortcut",
    "ownerDecisionCanResearchPricingAndFreeAlternativesWithoutAuthorization",
    "researchShortcutCreatesProposalPromptNotExecutionOrInstallation",
):
    if marker not in test_text:
        raise SystemExit(f"Missing Build234 regression test: {marker}")

catalog_test_text = catalog_tests.read_text()
if "unknownCostDefaultsToOwnerDecisionAndNeverReady" not in catalog_test_text or "CapabilityState.NEEDS_OWNER_DECISION" not in catalog_test_text:
    raise SystemExit("Missing unknown/paid-cost owner-decision regression test in the capability catalog integration suite.")

print("Build234 owner-only Capability Explorer, research-only action boundary and tests validated.")
