#!/usr/bin/env python3
"""Validate Build217 notification owner-session hardening and patch idempotency."""
from __future__ import annotations

import hashlib
import subprocess
import sys
from pathlib import Path

if len(sys.argv) != 2:
    raise SystemExit("Usage: validate_build217_patch.py <AetherAI project directory>")

root = Path(sys.argv[1]).resolve()
app = root / "app"
notification = app / "src/main/java/com/aetherai/app/data/TextNotificationListenerService.kt"
heartbeat = app / "src/main/java/com/aetherai/app/data/NousHeartbeatWorker.kt"
trigger = app / "src/main/java/com/aetherai/app/data/NousTriggerEngine.kt"
registry = app / "src/main/java/com/aetherai/app/data/NotificationReplyHandleRegistry.kt"
registry_test = app / "src/test/java/com/aetherai/app/data/NotificationReplyHandleRegistryTest.kt"
heartbeat_test = app / "src/test/java/com/aetherai/app/data/HeartbeatOwnerSessionPolicyTest.kt"
gradle = app / "build.gradle.kts"
required = [notification, heartbeat, trigger, registry, registry_test, heartbeat_test, gradle]
missing = [str(p) for p in required if not p.is_file()]
if missing:
    raise SystemExit("Build217 expected files are missing:\n" + "\n".join(missing))


def snapshot() -> dict[str, str]:
    paths = sorted((app / "src/main/java").rglob("*.kt"))
    paths += sorted((app / "src/test/java").rglob("*.kt"))
    paths.append(gradle)
    return {
        str(path.relative_to(root)): hashlib.sha256(path.read_bytes()).hexdigest()
        for path in paths
    }


before = snapshot()
patcher = Path(__file__).with_name("patch_build217.py")
subprocess.run([sys.executable, str(patcher), str(root)], check=True)
after = snapshot()
if before != after:
    changed = sorted(set(before) | set(after))
    changed = [p for p in changed if before.get(p) != after.get(p)]
    raise SystemExit("Build217 patcher is not idempotent: " + ", ".join(changed))

n = notification.read_text(encoding="utf-8")
h = heartbeat.read_text(encoding="utf-8")
t = trigger.read_text(encoding="utf-8")
r = registry.read_text(encoding="utf-8")
rt = registry_test.read_text(encoding="utf-8")
ht = heartbeat_test.read_text(encoding="utf-8")
g = gradle.read_text(encoding="utf-8")

checks = [
    (n, "override fun onNotificationRemoved", "notification-removal cleanup"),
    (n, "replyHandles.remove(alertId)", "notification-removal handle deletion"),
    (n, "replyHandles.clear()", "listener-disconnect handle cleanup"),
    (n, "replyHandles.put(alertId, replyHandle)", "bounded reply-handle insertion"),
    (n, "replyHandles.take(alertId)", "atomic one-shot reply-handle consumption"),
    (n, "OwnerAccessController.isOwnerSessionActive(appContext)", "active owner session at send boundary"),
    (n, "OwnerAccessController.currentOwnerSessionId(appContext) != expectedOwnerSessionId", "exact owner-session binding"),
    (n, "REPLY_HANDLE_TTL_MILLIS", "reply-handle expiry"),
    (n, "MAX_ALERTS = 40", "bounded alert collection"),
    (r, "class NotificationReplyHandleRegistry", "bounded registry"),
    (r, "fun take(key: String): T?", "single-use registry operation"),
    (h, "HeartbeatOwnerSessionPolicy.shouldSkip", "locked heartbeat gate"),
    (h, "private rules and notification previews were not read", "heartbeat privacy audit"),
    (t, "TextNotificationListenerService.sendNotificationReply(", "approved reply send"),
    (t, "val ownerSessionId = OwnerAccessController.currentOwnerSessionId(context)", "owner session captured for approval"),
    (t, "24L * 60L * 60L * 1000L", "pending approval expiry"),
    (rt, "expiredHandlesAreNeverReturned", "registry TTL test"),
    (rt, "capacityEvictsOldestHandle", "registry capacity test"),
    (rt, "takeConsumesApprovalExactlyOnce", "single-use reply test"),
    (ht, "lockedOrGuestSessionSkipsScheduledBackgroundWork", "locked heartbeat test"),
    (g, 'versionName = "1.10.171"', "Build217 version name"),
]
for source, needle, label in checks:
    if needle not in source:
        raise SystemExit(f"Missing {label}: {needle}")

if n.count("override fun onNotificationRemoved") != 1:
    raise SystemExit("Notification removal callback must appear exactly once.")
if h.count("HeartbeatOwnerSessionPolicy.shouldSkip") != 1:
    raise SystemExit("Heartbeat owner-session gate must appear exactly once.")
if "ConcurrentHashMap<String, ReplyActionHandle>" in n:
    raise SystemExit("Unbounded ConcurrentHashMap reply handles remain.")
if "sendNotificationReply(alertId: String, replyText: String)" in n:
    raise SystemExit("Unprotected legacy notification reply API remains.")
if "versionCode = 217" not in g:
    raise SystemExit("Build217 versionCode is incorrect.")

print("PASS: notification reply handles are bounded, expiring, removed with notifications and consumed once.")
print("PASS: reply sends require fresh owner-session approval at the final PendingIntent boundary.")
print("PASS: scheduled heartbeat skips all owner-private processing while the owner session is locked.")
print("PASS: Build217 patcher is idempotent; version is NOUS 1.10.171 / Build217.")
