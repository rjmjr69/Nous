#!/usr/bin/env python3
"""Validate Build219 notification expiry and preserved Build218 OpenRouter hardening."""
from pathlib import Path
import hashlib,subprocess,sys
if len(sys.argv)!=2: raise SystemExit("Usage: validate_build219.py <AetherAI project directory>")
root=Path(sys.argv[1]).resolve(); app=root/"app"
files=[
 app/"src/main/java/com/aetherai/app/data/TextNotificationListenerService.kt",
 app/"src/main/java/com/aetherai/app/data/NousTriggerEngine.kt",
 app/"src/main/java/com/aetherai/app/data/NotificationReplyExpiryPolicy.kt",
 app/"src/test/java/com/aetherai/app/data/NotificationReplyExpiryPolicyTest.kt",
 app/"src/main/java/com/aetherai/app/data/OpenRouterToolCalling.kt",
 app/"src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt",
 app/"src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt",
 app/"src/test/java/com/aetherai/app/OpenRouterToolCallingTest.kt",
 app/"src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt",
 app/"build.gradle.kts"]
if any(not p.is_file() for p in files): raise SystemExit("Build219 expected source or test file missing.")
def snap():
 ps=list((app/"src/main/java").rglob("*.kt"))+list((app/"src/test/java").rglob("*.kt"))+[files[-1]]
 return {str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in ps}
before=snap(); subprocess.run([sys.executable,str(Path(__file__).with_name("patch_build219.py")),str(root)],check=True); after=snap()
if before!=after: raise SystemExit("Build219 patcher is not idempotent.")
n,t,p,ts,tool,coord,provider,tooltests,coordtests,g=[f.read_text() for f in files]
checks=[
 (p,"REPLY_HANDLE_TTL_MILLIS: Long = 15L * 60L * 1000L"),
 (p,"PENDING_REPLY_APPROVAL_TTL_MILLIS: Long = 15L * 60L * 1000L"),
 (p,"nowMillis < createdAtMillis || nowMillis - createdAtMillis >= ttlMillis"),
 (n,"NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS"),
 (n,"NotificationReplyExpiryPolicy.isExpired("),
 (t,"NotificationReplyExpiryPolicy.PENDING_REPLY_APPROVAL_TTL_MILLIS"),
 (ts,"approvalExpiresAtExactBoundary"),
 (ts,"clockRollbackFailsClosed"),
 (tool,"OpenRouter returned more than $MAX_TOOL_CALLS tool calls"),
 (tool,"indexesInChunk.add(index)"),
 (coord,"The provider requested a tool that was not advertised"),
 (provider,"OpenRouter streamed malformed JSON during a tool-enabled response."),
 (tooltests,"rejectsOverLimitMessageBatchInsteadOfTruncating"),
 (coordtests,"overLimitToolCallBatchStopsBeforeAnyHandlerRuns"),
 (g,'versionName = "1.10.173"'),
 (g,"versionCode = 219")]
if any(needle not in source for source,needle in checks): raise SystemExit("Build219 source or combined-feature validation failed.")
if "24L * 60L * 60L * 1000L" in n or "24L * 60L * 60L * 1000L" in t: raise SystemExit("Legacy 24-hour expiry remains.")
print("PASS: 15-minute reply/approval expiry, exact-boundary expiry and clock-rollback fail-closed tests.")
print("PASS: Build218 strict OpenRouter batch validation and coordinator tests remain present.")
print("PASS: Build219 patcher is idempotent; NOUS 1.10.173 / Build219.")
