#!/usr/bin/env python3
"""Validate Build215 coordinator wiring and prove its patcher is idempotent."""
from __future__ import annotations

import hashlib
import subprocess
import sys
from pathlib import Path

if len(sys.argv) != 2:
    raise SystemExit("Usage: validate_build215_patch.py <AetherAI project directory>")

root = Path(sys.argv[1]).resolve()
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
coordinator = app / "src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt"
test = app / "src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt"
builder = app / "src/main/java/com/aetherai/app/agent/AgentToolSchemaBuilder.kt"
runtime = app / "src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
builder_test = app / "src/test/java/com/aetherai/app/agent/AgentToolSchemaBuilderTest.kt"
canvas = app / "src/main/java/com/aetherai/app/data/CodeCanvasExporter.kt"
social = app / "src/main/java/com/aetherai/app/data/SocialHubHelper.kt"
canvas_test = app / "src/test/java/com/aetherai/app/CodeCanvasExporterTest.kt"
social_test = app / "src/test/java/com/aetherai/app/SocialHubHelperTest.kt"
backup_rules = app / "src/main/res/xml/backup_rules.xml"
data_extraction_rules = app / "src/main/res/xml/data_extraction_rules.xml"
gradle = app / "build.gradle.kts"
required = [main, coordinator, test, builder, runtime, builder_test, canvas, social, canvas_test, social_test, backup_rules, data_extraction_rules, gradle]
missing = [str(path) for path in required if not path.is_file()]
if missing:
    raise SystemExit("Build215 expected files are missing:\n" + "\n".join(missing))


def snapshot() -> dict[str, str]:
    paths = sorted((app / "src/main/java").rglob("*.kt"))
    paths += sorted((app / "src/test/java").rglob("*.kt"))
    paths.extend([backup_rules, data_extraction_rules, gradle])
    return {
        str(path.relative_to(root)): hashlib.sha256(path.read_bytes()).hexdigest()
        for path in paths
    }


before = snapshot()
patcher = Path(__file__).with_name("patch_build215.py")
subprocess.run([sys.executable, str(patcher), str(root)], check=True)
after = snapshot()
if before != after:
    changed = sorted(set(before) | set(after))
    changed = [path for path in changed if before.get(path) != after.get(path)]
    raise SystemExit("Build215 patcher is not idempotent: " + ", ".join(changed))

main_text = main.read_text()
coordinator_text = coordinator.read_text()
test_text = test.read_text()
builder_text = builder.read_text()
runtime_text = runtime.read_text()
builder_test_text = builder_test.read_text()
canvas_text = canvas.read_text()
social_text = social.read_text()
canvas_test_text = canvas_test.read_text()
social_test_text = social_test.read_text()
gradle_text = gradle.read_text()
backup_text = backup_rules.read_text()
data_extraction_text = data_extraction_rules.read_text()

for path, source in ((backup_rules, backup_text), (data_extraction_rules, data_extraction_text)):
    if "aether_tink_keyset_prefs.xml" in source:
        raise SystemExit(f"Tink keyset must remain outside Android backup allowlists: {path}")
    if '<include domain="sharedpref" path="aether_settings.xml" />' not in source:
        raise SystemExit(f"Expected explicit settings-only shared-preferences backup allowlist is missing: {path}")

checks = [
    (main_text, "val loopResult = coordinator.execute(", "MainActivity coordinator wiring"),
    (main_text, 'text = latestAccumulated.ifBlank { "Request cancelled." }', "explicit cancellation cleanup"),
    (coordinator_text, "currentOwnerSessionId", "owner-session binding"),
    (coordinator_text, "isGuestSession", "guest-session gate"),
    (coordinator_text, "usedCallIds", "duplicate/reused call-ID protection"),
    (coordinator_text, "advertisedToolNames", "per-request advertised-tool allowlist"),
    (coordinator_text, "UNTRUSTED_EXTERNAL_CONTENT", "untrusted retrieved-content label"),
    (test_text, "UNTRUSTED_EXTERNAL_CONTENT", "untrusted tool-output regression assertion"),
    (coordinator_text, "MAX_TOTAL_RESULT_CHARS", "aggregate tool-output limit"),
    (test_text, "fakeProviderToolCallExecutesTrustedHandlerAndReturnsToolTranscript", "fake-provider end-to-end test"),
    (test_text, "duplicateToolCallIdsStopBeforeAnyHandlerRuns", "duplicate call-ID regression test"),
    (test_text, "unadvertisedRegisteredToolCallIsRejectedBeforeAnyHandlerRuns", "unadvertised-tool regression test"),
    (test_text, "guestSessionBeginningAfterProviderResponseBlocksExecution", "guest-session regression test"),
    (test_text, "fourCallsExhaustBudgetThenRequestFinalAnswerWithoutTools", "per-turn budget regression test"),
    (builder_text, "fun executableReadOnlyDefinitions", "read-only-only tool advertisement filter"),
    (runtime_text, "AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)", "runtime read-only advertisement wiring"),
    (builder_test_text, "chatAdvertisementIncludesOnlyExecutableReadOnlyTools", "approval-gated tool advertisement regression test"),
    (canvas_text, "blockNetworkLoads = true", "Canvas network isolation"),
    (canvas_text, "connect-src 'none'", "Canvas CSP network restriction"),
    (social_text, "isAllowedBrowserNavigation", "social browser HTTPS host allowlist"),
    (social_text, "MIXED_CONTENT_NEVER_ALLOW", "social browser mixed-content restriction"),
    (canvas_test_text, "canvasDocumentsBlockExternalResources", "Canvas CSP regression test"),
    (social_test_text, "socialBrowserNavigationRequiresHttpsAndKnownHosts", "social navigation allowlist regression test"),
    (gradle_text, 'versionName = "1.10.169"', "Build215 version name"),
    (gradle_text, "versionCode = 215", "Build215 version code"),
]
for source, needle, label in checks:
    if needle not in source:
        raise SystemExit(f"Missing {label}: {needle}")

if "val loopHistory = effectiveHistory.toMutableList()" in main_text:
    raise SystemExit("The inline MainActivity tool loop was not replaced by the coordinator.")
if main_text.count('text = latestAccumulated.ifBlank { "Request cancelled." }') != 1:
    raise SystemExit("MainActivity cancellation cleanup must appear exactly once.")
if "settings.javaScriptEnabled = true" in main_text:
    raise SystemExit("MainActivity must use the hardened WebView configuration helpers.")

print("PASS: Build215 coordinator, owner/guest gates, cancellation and integration tests are present.")
print("PASS: Build215 patcher is idempotent on the generated Kotlin source and version metadata.")
print("PASS: generated project version is NOUS 1.10.169 / Build215.")
