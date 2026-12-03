#!/usr/bin/env python3
"""Validate Build215 coordinator wiring and prove its patcher is idempotent."""
from __future__ import annotations

import hashlib
import re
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
ai_provider = app / "src/main/java/com/aetherai/app/data/AiProvider.kt"
chat_message = app / "src/main/java/com/aetherai/app/data/ChatMessage.kt"
tool_calling = app / "src/main/java/com/aetherai/app/data/OpenRouterToolCalling.kt"
compatible_provider = app / "src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
transcript_test = app / "src/test/java/com/aetherai/app/data/OpenRouterToolTranscriptTest.kt"
calling_test = app / "src/test/java/com/aetherai/app/OpenRouterToolCallingTest.kt"
gradle = app / "build.gradle.kts"
settings = root / "settings.gradle.kts"
required = [main, coordinator, test, builder, runtime, builder_test, canvas, social, canvas_test, social_test, backup_rules, data_extraction_rules, ai_provider, chat_message, tool_calling, compatible_provider, transcript_test, calling_test, gradle]
missing = [str(path) for path in required if not path.is_file()]
if missing:
    raise SystemExit("Build215 expected files are missing:\n" + "\n".join(missing))


def snapshot() -> dict[str, str]:
    paths = sorted((app / "src/main/java").rglob("*.kt"))
    paths += sorted((app / "src/test/java").rglob("*.kt"))
    paths.extend([backup_rules, data_extraction_rules, gradle, settings])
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

main_text = main.read_text(encoding="utf-8")
settings_text = settings.read_text(encoding="utf-8")
coordinator_text = coordinator.read_text(encoding="utf-8")
test_text = test.read_text(encoding="utf-8")
builder_text = builder.read_text(encoding="utf-8")
runtime_text = runtime.read_text(encoding="utf-8")
builder_test_text = builder_test.read_text(encoding="utf-8")
canvas_text = canvas.read_text(encoding="utf-8")
social_text = social.read_text(encoding="utf-8")
canvas_test_text = canvas_test.read_text(encoding="utf-8")
social_test_text = social_test.read_text(encoding="utf-8")
ai_provider_text = ai_provider.read_text(encoding="utf-8")
chat_message_text = chat_message.read_text(encoding="utf-8")
tool_calling_text = tool_calling.read_text(encoding="utf-8")
compatible_provider_text = compatible_provider.read_text(encoding="utf-8")
transcript_test_text = transcript_test.read_text(encoding="utf-8")
calling_test_text = calling_test.read_text(encoding="utf-8")
gradle_text = gradle.read_text(encoding="utf-8")
backup_text = backup_rules.read_text(encoding="utf-8")

def has_balanced_kotlin_braces(source: str) -> bool:
    cleaned = re.sub(r'""".*?"""', '""', source, flags=re.DOTALL)
    cleaned = re.sub(r'"(?:\\.|[^"\\])*"', '""', cleaned)
    cleaned = re.sub(r"//.*", "", cleaned)
    depth = 0
    for char in cleaned:
        if char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth < 0:
                return False
    return depth == 0

for path, source in ((calling_test, calling_test_text), (transcript_test, transcript_test_text)):
    if not has_balanced_kotlin_braces(source):
        raise SystemExit(f"Build215 generated malformed Kotlin test class: {path}")
    if any(line.strip() == r"\n" for line in source.splitlines()):
        raise SystemExit(f"Build215 generated a literal \\n line in Kotlin test source: {path}")
data_extraction_text = data_extraction_rules.read_text(encoding="utf-8")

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
    (coordinator_text, 'activeOptions = activeOptions.copy(toolChoice = "none")', "tool schema preservation with tool_choice=none"),
    (coordinator_text, "reasoningDetailsComplete", "reasoning integrity gate"),
    (coordinator_text, "pinnedToolRoute", "exact responding model pinning"),
    (coordinator_text, "reservedFailureChars", "aggregate tool-output failure-envelope reservation"),
    (test_text, "failureEnvelopesRemainInsideAggregateOutputBudget", "aggregate tool-output budget regression test"),
    (test_text, "automaticModelAliasWithoutExactResolvedRouteStopsBeforeExecution", "auto-model transcript pinning regression test"),
    (test_text, "finalContinuationFromDifferentResolvedModelIsRejected", "final model identity regression test"),
    (ai_provider_text, "val toolChoice: String? = null", "OpenRouter tool-choice option"),
    (ai_provider_text, "reasoningDetailsJson: String? = null", "provider reasoning metadata"),
    (chat_message_text, "reasoningDetailsJson: String? = null", "chat reasoning transcript storage"),
    (tool_calling_text, "ReasoningDetailsDeltaAccumulator", "streaming reasoning block accumulator"),
    (compatible_provider_text, "OpenRouterToolCalling.addToolConfiguration(payload, options)", "tool_choice request serialization"),
    (compatible_provider_text, "reasoningDetailsAccumulator.add", "streaming reasoning parser"),
    (transcript_test_text, "assistantToolCallMessagePreservesReasoningBlocks", "reasoning transcript regression test"),
    (calling_test_text, "reasoningDetailsAccumulatorMergesFragmentsInOrder", "reasoning delta merge regression test"),
    (calling_test_text, "encryptedReasoningDataFragmentsAreConcatenatedWithoutLoss", "encrypted reasoning fragment regression test"),
    (calling_test_text, "toolChoiceNoneKeepsFunctionDefinitionsInRequest", "tool-choice serialization regression test"),
    (test_text, "UNTRUSTED_EXTERNAL_CONTENT", "untrusted tool-output regression assertion"),
    (coordinator_text, "MAX_TOTAL_RESULT_CHARS", "aggregate tool-output limit"),
    (test_text, "fakeProviderToolCallExecutesTrustedHandlerAndReturnsToolTranscript", "fake-provider end-to-end test"),
    (test_text, "duplicateToolCallIdsStopBeforeAnyHandlerRuns", "duplicate call-ID regression test"),
    (test_text, "unadvertisedRegisteredToolCallIsRejectedBeforeAnyHandlerRuns", "unadvertised-tool regression test"),
    (test_text, "guestSessionBeginningAfterProviderResponseBlocksExecution", "guest-session regression test"),
    (test_text, "fourCallsExhaustBudgetThenRequestFinalAnswerWithToolChoiceNone", "per-turn budget finalization regression test"),
    (test_text, "incompleteOrRedactedReasoningBlocksToolExecution", "incomplete reasoning safety regression test"),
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

coordinator_text = target_coordinator.read_text(encoding="utf-8")
social_text = social.read_text(encoding="utf-8")
social_test_text = social_test.read_text(encoding="utf-8")
for source, needle, label in (
    (coordinator_text, 'toolChoice = "none", toolDefinitions = emptyList()', "ordinary-provider fallback without tool schemas"),
    (coordinator_text, "Owner session changed or guest mode began.", "owner-session stop reason"),
    (social_text, "java.net.URI(rawUrl)", "JVM-safe social URL parser"),
    (social_text, "uri.rawUserInfo != null || uri.rawFragment != null", "social URL credential/fragment rejection"),
    (social_text, "uri.port != -1 && uri.port != 443", "social URL port restriction"),
    (social_test_text, 'https://user@x.com/', "social URL credential regression test"),
    (social_test_text, 'https://x.com:8443/', "social URL nonstandard-port regression test"),
):
    if needle not in source:
        raise SystemExit(f"Missing {label}: {needle}")

if "val loopHistory = effectiveHistory.toMutableList()" in main_text:
    raise SystemExit("The inline MainActivity tool loop was not replaced by the coordinator.")
if main_text.count('text = latestAccumulated.ifBlank { "Request cancelled." }') != 1:
    raise SystemExit("MainActivity cancellation cleanup must appear exactly once.")
if "settings.javaScriptEnabled = true" in main_text:
    raise SystemExit("MainActivity must use the hardened WebView configuration helpers.")
if "SocialHubHelper.configureSecureSocialWebView(webView, socialBrowserUrl)" not in main_text:
    raise SystemExit("MainActivity social login must use the HTTPS-restricted WebView helper.")
if "CodeCanvasExporter.configurePreviewWebView(this)" not in main_text:
    raise SystemExit("MainActivity Canvas must use the offline WebView helper.")
if settings_text.count("maven-central.storage-download.googleapis.com/maven2/") != 2:
    raise SystemExit("Maven Central mirror must be configured for plugins and dependencies exactly once.")
if "reasoningDetailsJson = event.reasoningDetailsJson" not in main_text:
    raise SystemExit("MainActivity must persist OpenRouter reasoning metadata in the transcript.")
if compatible_provider_text.count('else if (!item.fromUser && id == "openrouter")') != 1:
    raise SystemExit("OpenRouter assistant message serializer must be applied exactly once.")
if 'if (!OpenRouterToolTranscript.canContinue(rounds, callsExecuted)) {\n                activeOptions = activeOptions.copy(toolDefinitions = emptyList())' in coordinator_text:
    raise SystemExit("Budget exhaustion must retain tool schemas and use tool_choice=none.")

print("PASS: Build215 coordinator, owner/guest gates, cancellation and integration tests are present.")
print("PASS: Build215 patcher is idempotent on the generated Kotlin source and version metadata.")
print("PASS: generated project version is NOUS 1.10.169 / Build215.")
