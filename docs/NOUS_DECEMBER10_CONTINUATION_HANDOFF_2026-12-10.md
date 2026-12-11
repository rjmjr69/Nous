# NOUS continuation handoff — December 10, 2026

## Read first
1. `NOUS_CURRENT_STATUS_2026-12-10.md`
2. `NOUS_BRANCH_INVENTORY_2026-12-10.md`
3. `NOUS_PROJECT_MAP.md`
4. `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`
5. `NOUS_AGENT_EXECUTION_DESIGN.md`
6. Build321–Build326 status and research notes.

## Mainline truth
Main remains Build305 / 1.10.292 / code305. PR #54 is merged. No Build306–326 feature PR has been merged.

## Validated
- Build318 PR #69: exact-head PR CI #2116 passed.
- Build319 PR #70: exact-head PR CI #2171 passed.
- Build320 PR #72: code-bearing exact-head PR CI #2173 passed; later docs-only #2175 cancelled.
- Build321 PR #74: Android CI #2220 passed. Host emulator #30 failed before app execution because the TCG opt-in was not present in the emulator action environment. Corrected in c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4. Host push #38 is in progress; host PR #39 and Android PR #2250 were cancelled after docs-only commits. No actual process-death pass yet.
- Build322 PR #75: code-bearing push #2226 and PR #2227 passed; later docs-only #2244 cancelled.
- Build323 PR #76: code-bearing push #2234 and PR #2235 passed; later docs-only #2245 cancelled.
- Build324 PR #77: exact-head PR CI #2254 passed Full/Lite tests, Lint, debug APK assembly, source archive and diagnostics.

## Active validation
- Build325 PR #78: push #2260 pending; PR #2261 in progress. It changes Fastest from explicit sort to a soft latency preference to preserve OpenRouter adaptive routing/cache affinity.
- Build326 PR #79: PR #2264 in progress. It redacts Pollinations `sk_` secrets from provider-controlled diagnostics and headers.

## Branch topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75 and #76 are siblings based on #69; #77 is stacked on #76.
- Routing/Pollinations: #78 and #79 are siblings based on #72.
- Older #55–68 branches are historical feature development and/or intermediate ports represented in the later cumulative candidates. Do not merge or close them blindly.

## Next steps
1. Inspect Build321 host run #38; if it passes, rerun the host PR workflow for the current PR head and record exact code commit.
2. Complete Build325 #2260/#2261; verify allowlist, zero-price caps and privacy flags.
3. Complete Build326 #2264; inspect failure paths and secret redaction.
4. Keep GUI work focused on real accessibility acceptance after Build324's automated pass.
5. Complete Penpot OAuth-first owner-device acceptance; main already contains the read-only remote MCP client, encrypted OAuth token store, explicit session selection and five bounded inspection operations. Historical #256–269 branches are superseded. Continue Pollinations Quest-only image acceptance only on the owner device.
6. Update this handoff, project map, roadmap, branch inventory and Dropbox Paper after every meaningful milestone.

## Non-negotiable boundaries
- No merge into main without explicit approval.
- No release signing or distribution without owner keystore recovery/approval.
- No automatic paid provider fallback.
- No automatic retry or resume for unknown external side-effect outcomes.
- No exposure or request for secret tokens.
- No physical-device acceptance claim without owner-device testing.
