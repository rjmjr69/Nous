#!/usr/bin/env python3
"""Validate Build218 expiry hardening and patch idempotency."""
from pathlib import Path
import hashlib,subprocess,sys
if len(sys.argv)!=2: raise SystemExit("Usage: validate_build218.py <AetherAI project directory>")
root=Path(sys.argv[1]).resolve(); app=root/"app"
files=[app/"src/main/java/com/aetherai/app/data/TextNotificationListenerService.kt",app/"src/main/java/com/aetherai/app/data/NousTriggerEngine.kt",app/"src/main/java/com/aetherai/app/data/NotificationReplyExpiryPolicy.kt",app/"src/test/java/com/aetherai/app/data/NotificationReplyExpiryPolicyTest.kt",app/"build.gradle.kts"]
if any(not p.is_file() for p in files): raise SystemExit("Build218 expected source or test file missing.")
def snap():
    ps=list((app/"src/main/java").rglob("*.kt"))+list((app/"src/test/java").rglob("*.kt"))+[files[-1]]
    return {str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in ps}
before=snap(); subprocess.run([sys.executable,str(Path(__file__).with_name("patch_build218.py")),str(root)],check=True); after=snap()
if before!=after: raise SystemExit("Build218 patcher is not idempotent.")
n,t,p,ts,g=[f.read_text() for f in files]
checks=[(p,"REPLY_HANDLE_TTL_MILLIS: Long = 15L * 60L * 1000L"),(p,"PENDING_REPLY_APPROVAL_TTL_MILLIS: Long = 15L * 60L * 1000L"),(p,"nowMillis < createdAtMillis || nowMillis - createdAtMillis >= ttlMillis"),(n,"NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS"),(n,"NotificationReplyExpiryPolicy.isExpired("),(t,"NotificationReplyExpiryPolicy.PENDING_REPLY_APPROVAL_TTL_MILLIS"),(ts,"approvalExpiresAtExactBoundary"),(ts,"clockRollbackFailsClosed"),(g,'versionName = "1.10.172"'),(g,"versionCode = 218")]
if any(needle not in source for source,needle in checks): raise SystemExit("Build218 expiry or version validation failed.")
if "24L * 60L * 60L * 1000L" in n or "24L * 60L * 60L * 1000L" in t: raise SystemExit("Legacy 24-hour expiry remains.")
print("PASS: both reply handles and pending approvals expire after 15 minutes.")
print("PASS: exact-boundary and clock-rollback tests are present; patcher is idempotent.")
print("PASS: NOUS 1.10.172 / Build218 metadata.")
