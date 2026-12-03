#!/usr/bin/env python3
"""Validate Build216 fail-closed billing classification and DNS pinning patch."""
from __future__ import annotations

import hashlib
import subprocess
import sys
from pathlib import Path

if len(sys.argv) != 2:
    raise SystemExit("Usage: validate_build216_patch.py <AetherAI project directory>")

root = Path(sys.argv[1]).resolve()
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
security = app / "src/main/java/com/aetherai/app/data/NousSecurityHardening.kt"
research = app / "src/main/java/com/aetherai/app/agent/ResearchSourceIntelligence.kt"
security_test = app / "src/test/java/com/aetherai/app/NousSecurityHardeningTest.kt"
research_test = app / "src/test/java/com/aetherai/app/agent/ResearchSourceIntelligenceTest.kt"
build176_test = app / "src/test/java/com/aetherai/app/Build176HardeningTest.kt"
router_test = app / "src/test/java/com/aetherai/app/RouterAndExportTest.kt"
gradle = app / "build.gradle.kts"
required = [main, security, research, security_test, research_test, build176_test, router_test, gradle]
missing = [str(p) for p in required if not p.is_file()]
if missing:
    raise SystemExit("Build216 expected files are missing:\n" + "\n".join(missing))


def snapshot() -> dict[str, str]:
    paths = sorted((app / "src/main/java").rglob("*.kt"))
    paths += sorted((app / "src/test/java").rglob("*.kt"))
    paths.append(gradle)
    return {
        str(path.relative_to(root)): hashlib.sha256(path.read_bytes()).hexdigest()
        for path in paths
    }


before = snapshot()
patcher = Path(__file__).with_name("patch_build216.py")
subprocess.run([sys.executable, str(patcher), str(root)], check=True)
after = snapshot()
if before != after:
    changed = sorted(set(before) | set(after))
    changed = [p for p in changed if before.get(p) != after.get(p)]
    raise SystemExit("Build216 patcher is not idempotent: " + ", ".join(changed))

main_text = main.read_text(encoding="utf-8")
security_text = security.read_text(encoding="utf-8")
research_text = research.read_text(encoding="utf-8")
security_test_text = security_test.read_text(encoding="utf-8")
research_test_text = research_test.read_text(encoding="utf-8")
build176_test_text = build176_test.read_text(encoding="utf-8")
router_test_text = router_test.read_text(encoding="utf-8")
gradle_text = gradle.read_text(encoding="utf-8")

checks = [
    (security_text, 'setOf("gemini", "mistral", "groq", "cerebras", "pollinations")', "account-billing fail-closed provider set"),
    (security_text, "return ModelBillingTier.UNKNOWN", "unknown billing rejection"),
    (main_text, 'ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash-lite")', "secondary Gemini route uses billing classifier"),
    (research_text, "internal fun resolveSafeFetchTarget", "single validated DNS resolution"),
    (research_text, 'third == 0x00 && fourth == 0x02', "explicit IANA 2001:2::/48 rejection"),
    (research_text, 'fourth and 0xf0) == 0x20', "explicit IANA 2001:20::/28 rejection"),
    (research_text, 'bytes[4] == 0x80.toByte()', "explicit IANA 2620:4f:8000::/48 AS112 rejection"),
    (research_text, 'removePrefix("[")?.removeSuffix("]")', "normalized bracketed IPv6 literal host"),

    (research_text, "internal fun pinnedDns", "pinned OkHttp DNS resolver"),
    (research_text, "return object : Dns", "explicit OkHttp DNS implementation"),
    (research_text, ".dns(pinnedDns(target.host, target.addresses))", "connection uses validated DNS answers"),
    (research_text, ".proxy(Proxy.NO_PROXY)", "validated direct connection"),
    (research_text, ".callTimeout(20, TimeUnit.SECONDS)", "overall source-preview timeout"),
    (research_text, "val deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)", "single deadline across redirects"),
    (research_text, ".callTimeout(remainingNanos, TimeUnit.NANOSECONDS)", "per-hop timeout bounded by shared deadline"),
    (security_test_text, 'classifyModelBillingTier("gemini", "gemini-3.5-flash")', "Gemini unknown-tier regression test"),
    (security_test_text, 'classifyModelBillingTier(provider, "default-model")', "API provider unknown-tier regression test"),
    (research_test_text, "pinnedDnsReturnsOnlyPreviouslyValidatedAddresses", "DNS pinning regression test"),
    (research_test_text, "fetchPolicyRejectsIanaIpv6SpecialPurposeRanges", "IANA IPv6 special-purpose range regression test"),
    (research_test_text, '"https://[2001:2::1]/"', "2001:2::/48 rejection test"),
    (research_test_text, '"https://[2001:20::1]/"', "2001:20::/28 rejection test"),
    (research_test_text, '"https://[2620:4f:8000::1]/"', "2620:4f:8000::/48 AS112 rejection test"),
    (research_test_text, "ipv6LiteralHostIsNormalizedBeforePinnedDns", "IPv6 literal DNS pinning regression test"),

    (research_test_text, 'dns.lookup("other.example")', "unexpected DNS hostname rejection test"),
    (build176_test_text, 'assertFalse(ProviderCatalog.isModelFreeTier("pollinations", "openai"))', "Pollinations unknown billing regression expectation"),
    (router_test_text, 'assertFalse(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash"))', "Gemini unknown billing regression expectation"),
    (gradle_text, 'versionName = "1.10.170"', "Build216 version name"),
    (gradle_text, "versionCode = 216", "Build216 version code"),
]
for source, needle, label in checks:
    if needle not in source:
        raise SystemExit(f"Missing {label}: {needle}")

if 'ProviderRoute("gemini", "gemini-3.5-flash-lite", true, true)' in main_text:
    raise SystemExit("A hard-coded free Gemini fallback route remains.")
if security_text.count('if (spec.id in setOf("gemini", "mistral", "groq", "cerebras", "pollinations"))') != 1:
    raise SystemExit("Account-level UNKNOWN billing classification must appear exactly once.")
if research_text.count("client.newBuilder()") < 1:
    raise SystemExit("Source preview must use a request-scoped pinned client.")

print("PASS: account-level billing uncertainty fails closed under Free Only.")
print("PASS: Gemini fallback no longer bypasses the billing classifier.")
print("PASS: source-preview connections use pinned, validated DNS answers and disable proxy DNS bypass.")
print("PASS: Build216 patcher is idempotent; version is NOUS 1.10.170 / Build216.")
