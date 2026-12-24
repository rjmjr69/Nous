# Copy Chat and Diagnostic Provenance Policy

**Status:** owner-directed requirement, adopted 2026-12-17.
**Implementation candidate:** PR #230 — Build381 Adaptive Flow.
**Purpose:** make copied conversations useful for testing and failure analysis without turning the everyday NOUS interface into a research console.

## Product behavior

1. **Normal chat is clean by default.** Provider internals, agent traces, source-context dumps, retry histories, tool proposals and diagnostic payloads are not rendered inline in ordinary conversation messages.
2. **Copy Chat is an explicit diagnostic export.** When the owner selects the copy-with-source-trace action, the clipboard may contain the readable conversation plus the provenance required to reproduce and investigate the answer.
3. **Hidden means not presented in the ordinary UI, not silently discarded.** Retained diagnostics may be used by an owner-authorized testing/research workflow. Do not add a permanent diagnostics panel or expose raw trace data in the normal transcript.
4. **Do not invent missing evidence.** Mark missing provider, model, source, route, agent or execution fields as not recorded. A model proposal is not proof of execution; only app-recorded outcomes can establish execution.
5. **Keep the distinction between configured and actual upstream identity.** Preserve requested/configured provider and model separately from the serving provider/model reported by the upstream response. If the upstream does not report an identity, say not reported.
6. **Preserve source explanation.** Include the bounded source/context material actually supplied to the model, or an accurate bounded source manifest (title, URL, excerpt/summary and sensitivity where available). Preserve public citations. Do not claim that a source was used if it was merely discovered and not included in the model context.
7. **Bound the export.** Keep source context, tool proposals, execution outcomes and public source references within explicit per-field and total-export limits. Truncation must be marked, not silent.
8. **Privacy and secret safety.** Before persistence or export, redact API keys, bearer tokens, passwords, cookies, private keys, authorization headers and equivalent credentials. Never include tool arguments by default. Do not export private connector payloads or private document contents as raw text; use a safe source label/reference and bounded non-sensitive summary. User-initiated copy is not consent to disclose secrets.
9. **No background exfiltration.** Copy Chat must remain local and user initiated. Diagnostic data is not automatically uploaded, sent to a provider, or shared with a third party.
10. **Testing scope.** Treat the diagnostic section as a test/research artifact. It is not part of the assistant's user-facing answer and must not alter routing, tool authorization, model prompts or execution behavior.

## Required export sections

- Conversation messages with clear speaker attribution.
- Configured/requested provider and model.
- Actual serving provider/model only when reported upstream.
- Request/correlation ID when available.
- Routing mode, eligible route count, planned route order and actual attempts.
- Fallback/retry status and recorded reason.
- Token/cost metadata only when actually reported.
- Source/context explanation supplied to the model, with source titles/URLs/citations and safe bounded excerpts where permitted.
- Model-proposed tool names/call IDs, explicitly labeled as proposals.
- App-recorded tool execution outcomes, status and safe result summary.
- Explicit "not recorded" or "not reported" markers for missing evidence.

## UI rules

- Ordinary chat shows the answer, not the diagnostic payload.
- The overflow action is explicitly labeled **Copy conversation + source trace** (or equivalent clear wording).
- Do not add persistent provider chips, route timelines, agent cards or diagnostic blocks to the conversation surface.
- Research/diagnostic visibility is opt-in and owner/tester controlled. Any future in-app diagnostic viewer must be behind a testing/debug affordance and default off.
- Keep safety-critical approval, cost warnings, failures and user-relevant provenance visible when they affect a decision; this policy does not hide those notices.

## Required regression tests and acceptance

- Legacy conversations without provenance still copy successfully and label missing data accurately.
- Provenance survives conversation serialization/reload without changing ordinary transcript rendering.
- Copy export contains source context actually supplied to the model and preserves public citations.
- A proposed tool call is distinguishable from an executed tool call; failed, denied and skipped outcomes remain distinct.
- Configured provider/model and actual serving provider/model cannot be conflated.
- Redaction tests cover bearer/API tokens, passwords, cookies, authorization headers and private-key material in every exported field.
- Private connector/document content is not emitted as raw export text; public-source metadata is retained.
- Per-field and total export bounds are enforced and truncation is disclosed.
- Copy is user initiated, local-only and does not trigger network activity.
- Normal conversation screenshots/accessibility tree contain no diagnostic dump or hidden research panel.
- Full and Lite builds both pass applicable tests; process-death/no-replay and continuity gates pass on the exact candidate SHA.

## Current implementation note

PR #230 records bounded source context, provider/model/request/routing metadata, tool proposal names/call IDs and app-recorded execution traces on the conversation model, then adds them to the explicit copy export. Tool arguments are excluded. Public web-search/source-preview details are gated by public sensitivity metadata. The remaining implementation review must verify comprehensive secret redaction, private-source handling, total export limits, and that the trace is absent from normal rendering. Do not claim these remaining checks are complete until code and exact-head tests prove them.

## Release rule

This feature is branch-only until PR #230 passes exact-head Full/Lite CI, process-death/no-replay, docs hygiene, continuity, review and visual/accessibility acceptance; after merge, exact-main CI and APK provenance checks are required. Physical Galaxy S23 acceptance is separate.
