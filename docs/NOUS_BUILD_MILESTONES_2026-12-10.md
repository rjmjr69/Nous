# NOUS build milestones — December 10, 2026

## Mainline
- Build305 / 1.10.292 / code305 is the latest merged baseline.
- PR #54 added encrypted DataStore action idempotency journal and is merged.

## Agent/security chain
- Build318 PR #69: integration of agent dispatch, Tasks shortcut and owner outcome review; exact-head PR CI #2116 passed.
- Build319 PR #70: owner acknowledgement for external/derived provenance; PR CI #2171 passed.
- Build320 PR #72: actual OpenRouter strict privacy request wiring; code-bearing PR CI #2173 passed.
- Build321 PR #74: actual Android process-death replay test harness. Android CI #2220 passed. Host workflow #30 failed before app execution due TCG environment propagation; fix c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4. Host push #38 in progress; no process-death pass yet.

## GUI
- Build322 PR #75: compact-phone Tasks history scrolling; push #2226 and PR #2227 passed on code-bearing head.
- Build323 PR #76: adaptive Work Center breakpoints; push #2234 and PR #2235 passed on code-bearing head.
- Build324 PR #77: screen-reader semantics, grouped metrics and 48dp quick-access actions; exact-head PR CI #2254 passed Full/Lite, Lint, debug APKs and source archive.

## Routing and credential security
- Build325 PR #78: cache-aware Fastest uses soft preferred_max_latency p90=3.0 instead of explicit sort; push #2260 pending, PR #2261 in progress.
- Build326 PR #79: Pollinations sk_ redaction and provider-error sanitization; PR #2264 in progress.

## Delivery boundary
All Build306–326 candidates remain draft/open. Main stays Build305. No feature merge, signing or distribution is authorized.


## Penpot mainline integration
- Main Build305 contains Penpot remote MCP OAuth/PKCE, encrypted token storage, explicit tab-session verification/selection, bounded file/page, layer, hierarchy, token and library inspection, and host-side blocking of model-supplied raw execute_code.
- December 10 documentation correction makes built-in OAuth the preferred path; standalone plugin/key flow is optional fallback only.
- Remaining gate: owner-device OAuth consent, real design tab connection, explicit session selection, five read-only commands, write/raw-code rejection and token removal/revocation.
- Historical branches #256–269 are superseded; do not merge.
