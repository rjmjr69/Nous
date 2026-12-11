# NOUS current status — December 10, 2026

## Mainline truth
- Main remains Build305 / 1.10.292 / versionCode 305.
- Merged PRs: #46 (Build303 integration/GUI), #47 (OpenRouter routing), #49 (actual provider attribution), #50 (credential-safe Pollinations HTTP), #52 (Build304 owner-session privacy), #54 (Build305 encrypted idempotency journal).
- No Build306–326 feature candidate has been merged.
- No release signing, distribution or physical-device acceptance is claimed.

## Verified clean-mainline chain
| Build | PR | Purpose | Verified code validation |
|---|---:|---|---|
| 318 | #69 | Agent dispatch, Tasks shortcut and owner outcome review integration | PR CI #2116 passed |
| 319 | #70 | Owner acknowledgement for external/derived provenance | PR CI #2171 passed |
| 320 | #72 | OpenRouter strict privacy on actual requests | Code-bearing head PR CI #2173 passed; later docs-only run #2175 cancelled |
| 321 | #74 | Actual Android process-death replay test | Android CI #2220 passed; host emulator test #30 failed before app execution; TCG env fix in c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4; host push #38 in progress; host PR #39 and Android PR #2250 cancelled after docs-only updates |

Build321's host failure was environmental, not a test assertion: Android Emulator 37.3.10.0 launched with `-accel off` and did not receive `ANDROID_I_WANT_MY_TCG=yes`. The fix sets the opt-in on the emulator action step and asserts it in a pre-launch script. No process-death pass is claimed until the host test completes successfully.

## GUI and accessibility
| Build | PR | Feature | Verified code validation |
|---|---:|---|---|
| 322 | #75 | Compact-phone Tasks history scrolling | Push #2226 and PR #2227 passed on code head bdae1edd6b52ea8fb295e51a4011d7de55b8822b; later docs-only run #2244 cancelled |
| 323 | #76 | Compact/medium/expanded adaptive Work Center | Push #2234 and PR #2235 passed on code head 1eb5bc03219c7f6c61738bad841446d53c6dffce; later docs-only run #2245 cancelled |
| 324 | #77 | Work Center accessibility semantics | Exact-head PR CI #2254 passed Full/Lite tests, Lint, APK assembly, source archive and diagnostics |

Build324 PR CI #2254 completed successfully in 7m 40s. Physical TalkBack, large-font, keyboard-open, split-screen and owner/guest transition testing remain separate device gates.

## New research/security candidates
| Build | PR | Feature | Current validation |
|---|---:|---|---|
| 325 | #78 | Cache-aware OpenRouter Fastest routing | Push #2260 pending; PR #2261 in progress |
| 326 | #79 | Pollinations `sk_` credential redaction in diagnostics | PR #2264 in progress |

Build325 replaces explicit `provider.sort=latency` with a soft `preferred_max_latency.p90=3.0` preference. It preserves the adaptive router and warm-cache affinity while retaining the Free Only hard provider allowlist, zero-price caps, allowlisted fallback, tool parameter checks and strict privacy flags. No live cache/latency gain is claimed.

Build326 closes a credential-redaction gap: Pollinations secret tokens use `sk_`, while the existing redactor only recognized `sk-`. It sanitizes provider-controlled error bodies and request/model headers; public `pk_` app identifiers remain visible. No secret key was requested or exposed.

## Branch topology and integration discipline
- Security/agent chain: #69 → #70 → #72 → #74.
- GUI candidates: #75 and #76 are siblings based on #69; #77 is stacked on #76.
- Routing and Pollinations candidates: #78 and #79 are siblings based on #72.
- Earlier PRs #55–68 contain validated features and/or clean-mainline ports represented in the later #69/#70/#72 candidates. Do not independently merge duplicates or stale stacks; compare ancestry and unique diffs first.
- Keep PRs draft/open. Do not merge, sign, distribute, or change main without explicit owner authorization.

## Next work
1. Finish Build321 host process-death workflow #38 and rerun the cancelled PR host workflow against the current head if needed.
2. Complete Build325 #2260/#2261; inspect any test failures and verify strict privacy fields survive request assembly.
3. Complete Build326 #2264; ensure no `sk_` token leaks through any diagnostic path.
4. Continue GUI work after Build324 CI pass: physical accessibility and layout acceptance, not another speculative redesign.
5. Keep Pollinations real image generation as a device acceptance item; never spend paid balance or ask the owner to share the `sk_` token.
6. Complete Penpot OAuth-first owner-device acceptance. The remote MCP client, encrypted token store, explicit tab selection and five read-only operations are already in main; historical #256–269 branches are superseded.
7. Reconcile the older #55–68 branch family with #69/#70/#72 without blind merges.

## Penpot integration
Main Build305 already includes official remote MCP OAuth/PKCE, encrypted bearer-token storage, explicit tab-session verification and owner selection, bounded file/layer/hierarchy/token/library inspection, and host-side raw model execute_code blocking. The December 10 setup guide now documents OAuth-first setup. Remaining work is a real owner-device connection and read-only inspection acceptance; see docs/NOUS_PENPOT_SETUP_GUIDE.md and docs/NOUS_PENPOT_STATUS_2026-12-10.md. Historical Penpot branches #256–269 are superseded and should not be merged.
