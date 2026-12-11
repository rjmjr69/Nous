# NOUS Master Handoff — December 10, 2026

## Read order
1. [Current status](NOUS_CURRENT_STATUS_2026-12-10.md)
2. [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-10.md)
3. [Project Map](NOUS_PROJECT_MAP.md)
4. [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
5. [Agent Execution Design](NOUS_AGENT_EXECUTION_DESIGN.md)
6. Build321–Build326 status and research documents.

## Mainline
Main is Build305 / 1.10.292 / code305. Merged PRs #46, #47, #49, #50, #52 and #54. Build305 contains the encrypted idempotency journal, but actual registry-level dispatch enforcement is still a feature candidate. No Build306–326 PR is merged.

## Verified candidates
- Build318 #69: PR CI #2116 passed.
- Build319 #70: PR CI #2171 passed.
- Build320 #72: code-bearing PR CI #2173 passed.
- Build321 #74: Android CI #2220 passed. Host process-death workflow #30 failed before app execution due the Android Emulator 37 TCG opt-in not reaching the emulator action. Fixed in c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4; host push #38 in progress. No process-death pass yet.
- Build322 #75: code-bearing push #2226 and PR #2227 passed.
- Build323 #76: code-bearing push #2234 and PR #2235 passed.
- Build324 #77: exact-head PR CI #2254 passed Full/Lite tests, Android Lint, debug APK assembly, source archive and diagnostics.

## Active validation
- Build325 #78: push #2260 pending, PR #2261 in progress. Soft preferred_max_latency p90=3.0 preserves OpenRouter adaptive routing and warm-cache affinity.
- Build326 #79: PR #2264 in progress. Pollinations sk_ secret redaction and provider error/header sanitization.

## Branch topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75 and #76 are siblings based on #69; #77 is stacked on #76.
- Routing/Pollinations: #78 and #79 are siblings based on #72.
- Earlier #55–68 branches contain validated development and/or intermediate ports represented by later candidates. Compare unique diffs and ancestry before any integration.

## Next steps
1. Finish Build321 host process-death test and rerun the PR host workflow against the current head if required.
2. Complete Build325 push/PR CI; verify zero-price caps, provider allowlist, strict privacy and absence of sort/order.
3. Complete Build326 PR CI; ensure no sk_ token leaks from body or headers.
4. Complete the Penpot OAuth-first owner-device acceptance using docs/NOUS_PENPOT_SETUP_GUIDE.md; the read-only MCP code is already on main. Do not revive historical #256–269 branches.
5. Keep GUI device acceptance outstanding until TalkBack, large fonts, keyboard, compact widths and split-screen are tested.
6. Continue Pollinations real Quest-only image testing only with owner device access; never use paid balance.

## Owner constraints
- No feature merge or main modification without explicit authorization.
- No release signing/distribution without owner keystore approval.
- No automatic paid provider or paid fallback.
- Exact owner approval for consequential external actions; unknown outcomes remain owner-review-only.
- Never request or expose Pollinations sk_ secrets.
