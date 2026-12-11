# NOUS Universal Assistant Roadmap — December 10, 2026

## Current baseline
Main is Build305 / 1.10.292 / code305. Merged PRs #46, #47, #49, #50, #52 and #54. No Build306–326 feature candidate has been merged.

## Immediate priorities

### 1. Prove safe agent execution
- Finish Build321 actual Android process-death test. Android CI #2220 passed; host emulator #30 failed before app execution due missing TCG opt-in. Fix c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4 is under host push #38.
- Preserve unknown outcomes as owner-review-only.
- No automatic retry/resume. Do not claim at-most-once remote side effects without receiver support and verified crash tests.
- Continue provenance and owner acknowledgement through #69/#70/#72.

### 2. Complete provider intelligence
- Build325 #78 uses soft preferred_max_latency p90=3.0 for Fastest rather than explicit sort=latency. Preserve adaptive router, warm-cache affinity, Free Only allowlist, zero-price caps and strict privacy.
- Finish #2260/#2261. Validate actual response attribution and cache usage before claiming improvements.
- Keep endpoint health informational unless a separate policy is approved.

### 3. Close Pollinations diagnostics security gap
- Build326 #79 adds sk_ redaction and sanitizes provider-controlled image error bodies and headers.
- Finish PR CI #2264.
- Do not request or expose secret tokens. Keep pk_ app identifiers distinct from sk_ access credentials.
- Real Quest-only image generation still needs physical-device acceptance.

### 4. Finish GUI accessibility and device acceptance
- Build322 #75 and Build323 #76 code-bearing CI passed.
- Build324 #77 automated accessibility tests passed exact-head PR CI #2254.
- Owner-device tests still needed: TalkBack, 48dp targets, large font, keyboard resize, compact/medium/expanded layouts, split-screen, orientation and owner/guest transitions.
- Preserve chat-first interaction, visible navigation and adaptive Work Center; avoid template-like UI.

### 5. Complete Penpot read-only MCP acceptance
- The official remote MCP OAuth flow, encrypted token storage, explicit session verification/selection, five bounded read-only operations and raw model execute_code block are already present in main.
- The setup guide was corrected to use built-in OAuth first; the standalone plugin/key path is an optional fallback only.
- Complete owner-device OAuth consent, design-tab connect, session verification, explicit selection, five read-only inspections, attempted-write rejection and revoke/local-token removal checks.
- Do not revive or merge historical #256–269 branches; they are superseded development streams.
- No broad write scope, arbitrary remote execution or persistent credential logging.

## Parallel branch topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75 and #76 sibling candidates from #69; #77 stacked on #76.
- Routing/Pollinations: #78 and #79 siblings from #72.
- Earlier #55–68 branches remain traceable feature history/intermediate ports; do not merge independently.

## Medium-term priorities
- Backup/restore encrypted round-trip with exact destination verification and guest/secret exclusions.
- Local-first Android capabilities and free provider fallbacks with bounded quota/cost.
- Provider/session continuity and cache-aware routing validated with live metadata.
- Penpot read-only inspection and safe owner-approved design handoff.
- GUI responsiveness, accessibility, text scaling and owner/guest isolation.
- Build artifact retention, diagnostics and documentation synchronization.

## Invariants
Free-first; no automatic paid spend; owner-controlled actions; exact-action approval; no model self-authorization; no autonomous external writes; no secret exposure; no release signing without approval; Full/Lite parity; no merge into main without explicit authorization.
