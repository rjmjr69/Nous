> **Mainline checkpoint — December 7, 2026:** PR #46, #47, #49, #50, #52 and #54 are merged to main; current main is Build305, version 1.10.292 / code 305. Draft PR #55 is Build306 at version 1.10.293 / code 306. Its initial test compilation issue was corrected in 4b9ef813a857f82d60941af5f926b86060719c03; fresh push #1953 and PR #1954 are running. PR #48's previous exact-head CI #1950 passed, but this last documentation update needs a fresh run.

> **Combined validation checkpoint — December 6, 2026, 9:44 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; previous #1779/#1780 validated the Work Center-only head and are not final combined validation. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 added safe image-error diagnostics; latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874. Earlier #1813 passed redirect and prompt-path tests but does not validate the new diagnostic test. PR #46 #1776, PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined Build304 validation — December 6, 2026, 9:42 PM EST:** PR #52 now includes both Work Center owner-session privacy and PR #53's verified-step checkpoint fix. Combined head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0`, 8 ahead / 0 behind PR #46, Build 1.10.291 / code304. Exact-head push run #1861 is in progress. Earlier #1779/#1780 validated the Work Center-only head, not this combined head. Standalone PR #53 passed #1828/#1829; it remains open until the combined Build304 run passes, then it can be closed as included in #52.
> PR #46 current head passed #1776; PR #50 current head passed #1813; PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no feature merge or release signing.

---

> **Final CI checkpoint — December 6, 2026, 9:36 PM EST:** PR #53 final head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` passed both push #1828 and PR #1829. The verified-step checkpoint regression now passes; Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifacts succeeded. It is Build303 (1.10.290 / code303), stacked on PR #46—not Build304.
> PR #52 Build304 passed both #1779/#1780; PR #50 passed PR #1813; PR #46 passed #1776. Main remains Build285; no feature merge or release signing. All active PRs remain draft.

---

> **PR #46 current head:** `cd281ce1923e9dec46abe01514592a742b4f985b`. This follow-up adds the pull-request workflow filter needed to validate stacked Build304 work; exact-head PR run #1776 passed on the exact current head. Earlier source head `451c5864c60984330c3cf6781daaeeef58032ddc` passed push/PR runs #1726/#1727, but those runs do not validate the updated head.
> **Build304 / PR #52:** cleanly stacked on the latest PR #46 head; version 1.10.291 / versionCode 304. It adds a synchronous Work Center owner-session snapshot gate and tests for guest, locked-owner and unlocked-owner behavior. PR run #1780 and push run #1779 both passed on the exact head. PR #51 is closed/superseded; its run #1774 was cancelled during branch replacement.
> **Independent hardening:** PR #47 Fastest routing run #1725, PR #49 selected-provider attribution run #1731 and PR #50 credential-safe HTTP client run #1732 passed their exact-head PR workflows. PR #48 docs workflow #1773 passed its prior head; this follow-up is documentation-only and does not claim a new Android build.
> **Superseded:** PR #44 v2 is stale; PR #45 GUI-only work is included in #46; PR #29 is unsafe and replaced by #50. Keep all active PRs draft/open until review. No release signing, paid-provider authorization or merge approval has occurred.
> **Owner/device gates:** Work Center/GUI acceptance, real OpenRouter provider metadata, actual Pollinations image bytes/MIME/model on phone, backup/restore and guest-to-owner transitions still require physical-device testing. CI is not device acceptance.
> **Invariants:** Free Only default; no automatic paid providers/fallbacks/purchases; exact-action owner approval; owner/guest isolation; no model self-authorization; no unapproved permissions/background execution; truthful provider/model/cost attribution; accurate ZDR caveats; endpoint health remains informational; response-only zoom.

---

# NOUS Provider, Privacy, GUI and Integration Research — December 6, 2026

## 1. OpenRouter provider routing

Official routing documentation describes a request-level `provider` object for Chat Completions, Responses and Messages. Documented controls include `order`, `allow_fallbacks`, `only`, `ignore`, `sort` (price/throughput/latency), `max_price`, `require_parameters`, `data_collection` and `zdr`.

Sources:
- https://github.com/OpenRouterTeam/docs/blob/main/guides/routing/provider-selection.mdx
- https://openrouter.ai/blog/insights/model-routing/

NOUS implications:
- The app's Free Only policy remains authoritative; never infer free eligibility from a model name or stale cached catalog.
- Verify current model AND endpoint pricing before each request. Reject unknown/malformed prices in Free Only mode.
- Use explicit provider constraints only when the owner selected/authorized them. Never silently widen an allowlist or enable fallbacks.
- Use request-level price ceilings as defense in depth where supported, not as a replacement for local price verification.
- Keep endpoint health informational until a separately reviewed routing policy has freshness limits, hysteresis and regression tests.
- Record requested model, response model, provider identity only when actually returned, usage/cost, request/generation ID where available, selected routing mode and actual fallback provider. Missing attribution remains “Not reported,” never guessed.
- Tool support is capability-gated from current catalog metadata. `require_parameters` helps filter endpoints but does not replace NOUS-side tool protocol validation.

## 2A. OpenRouter selected-provider attribution (new API documentation finding)

The current Chat Completions reference documents the `X-OpenRouter-Metadata: enabled` request header. This opts in to an `openrouter_metadata` response object. Its example includes `endpoints.available[]` with `provider` and `selected`, along with requested model, strategy, attempt and region.

Source: https://openrouter.ai/docs/api/api-reference/chat/create-a-chat-completion

NOUS implications:
- Send the opt-in header only for OpenRouter requests.
- Parse only the endpoint explicitly marked `selected=true`; do not infer the serving provider from the requested provider, model ID or catalog order.
- Prefer selected endpoint provider over any legacy top-level provider field.
- Treat the top-level response `model` as actual model metadata; use selected endpoint model only if the response model is absent.
- Preserve response ID, token usage and reported cost.
- If metadata is absent, display “Not reported,” not a guessed provider.
- Merge metadata that arrives in terminal streaming/usage chunks.
- Bound metadata arrays and field lengths.
- This is observability only; it must not alter provider selection or Free Only policy.

PR #49 implements the metadata opt-in and selected endpoint parsing with regression tests. Exact-head PR CI #47728781818 passed Full/Lite tests, Lint, APK assembly, metadata, source archive and diagnostics.

## 2. OpenRouter privacy

Official documentation distinguishes:
- `data_collection: "deny"`: filters providers that may collect user data non-transiently.
- `zdr: true`: requests ZDR-eligible endpoints, but Safety Retention endpoints may still qualify unless the account is configured ZDR-only or an applicable guardrail excludes them.
- External tools are not necessarily covered by inference ZDR routing.
- Request metadata such as token counts and latency may still be retained even where prompt/response content is not.

Sources:
- https://github.com/OpenRouterTeam/docs/blob/main/guides/routing/provider-selection.mdx
- https://github.com/OpenRouterTeam/docs/blob/main/guides/privacy/data-collection.mdx
- https://openrouter.ai/privacy (updated December 2, 2026)

NOUS implications:
- UI wording must say “ZDR requested,” not “zero retention guaranteed.”
- Distinguish inference routing from external tool execution and provider-side data handling.
- Do not claim NOUS can inspect or change account-level privacy settings.
- Keep privacy controls visible before sensitive content is sent.

## 3. Credential and catalog security

Build301 adds redirect rejection for authenticated OpenRouter model/endpoint catalog clients. Maintain fail-closed behavior:
- Never forward Bearer credentials across redirects.
- Treat unexpected 3xx as errors.
- Validate model IDs and endpoint slugs before constructing requests.
- Bound response sizes and collection counts.
- Treat catalog text and raw status values as untrusted data.
- Never infer “healthy” from an undocumented status code.

## 4. Pollinations image generation

Revalidate the current official docs before modifying authentication:
- https://docs.pollinations.ai/
- https://gen.pollinations.ai/

Required acceptance:
- Confirm owner-authorized key type and scope; distinguish public App Key/client ID from secret API credential.
- Confirm Quest-only restriction and budget from server policy, not a local guess.
- Use live image-model catalog metadata and exclude paid-only models.
- Fail closed if key policy, price, balance, model eligibility, response bytes or content type are unavailable.
- Disable redirects for all credential-bearing auth/catalog/generation requests.
- Verify actual image bytes and MIME type on a physical phone; placeholder or HTTP 200 alone is not success.
- Record the actual returned model from authoritative response metadata.

## Credential-bearing HTTP redirect policy audit

A source audit found that redirect restrictions were scattered across Pollinations device auth, key policy, model catalog and image generation clients. One older branch (PR #29) added followRedirects(false) and later called followRedirects(true) in the same ImageGeneratorService builder, so the final setting re-enabled redirects. The main-based PR #50 centralizes client creation and applies followRedirects(false) and followSslRedirects(false) after caller timeout configuration. This prevents future builder calls from accidentally overriding the security setting. Exact-head PR CI #47728996265 passed Full/Lite tests, Lint, APK assembly, metadata, source archive and diagnostics.

Covered clients:
- Pollinations device-code/token flow.
- Secret-key policy inspection.
- Live image-model catalog.
- Image generation requests carrying the Pollinations secret key.

Tests prove the resulting OkHttp client rejects HTTP and HTTPS redirects even when the caller attempts to enable them. Unexpected 3xx responses therefore remain failures instead of automatically forwarding authorization headers.

PR #29 is marked “do not merge as-is”; PR #50 is the replacement. Exact-head PR CI #47728996265 passed.

## 5. Jetpack Compose GUI and accessibility

Official Android guidance recommends:
- At least 48dp interactive touch targets.
- Meaningful semantics and click labels for custom controls.
- Heading semantics for section navigation.
- Polite live-region announcements for meaningful asynchronous updates; avoid frequent/noisy announcements.
- Window-size-aware adaptive layouts based on the app window, not device model or physical screen assumptions.
- Multi-pane layouts only when available width supports them; avoid stretching phone-style controls across large windows.
- Reflow scalable content rather than forcing horizontal panning.

Sources:
- https://developer.android.com/develop/ui/compose/accessibility/semantics
- https://developer.android.com/develop/ui/compose/accessibility/api-defaults
- https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts
- https://developer.android.com/develop/ui/compose/accessibility/scalable-content

NOUS GUI implications:
- Keep chat-first behavior; hide Welcome Workspace after the first conversation message.
- Keep assistant-response-only pinch zoom; do not scale the entire chat list or composer.
- Preserve compact 320/360/393dp behavior and split-screen.
- Add semantic headings, descriptive action labels, minimum touch bounds, keyboard focus and TalkBack tests.
- Work Center remains owner-only/read-only; counts, statuses, timestamps, provider and model must come from host state.
- “Not reported yet” is preferable to fabricated route metadata.

## Verified repository state

- Current main: `cd8c5cbef80cf54dd0a249710c083f1c7d581856`.
- Main Gradle metadata: 1.10.251 / versionCode 285.
- Build303 feature head: `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`; push #47715399345 and PR #47715405341 passed; 602 Full/Lite tests each, 103 suites, Lint and APK assembly.
- Build302 feature head: `4b3f30a7156a48d32413677baee5394ad4064262`; push #47714720766 and PR #47714725780 passed; 598 Full/Lite tests each, 101 suites, Lint and APK assembly.
- PR #44 head: `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; PR run #47716339061 passed. Current comparison: 24 commits ahead / 31 behind main. It must be reconciled and revalidated before merge.
- PR #44 has 24 changed files, including selected MainActivity, Work Center, OpenRouter endpoint health/cache, privacy disclosure, redirect policy and regression tests.
- No physical-device acceptance or release signing is claimed.

## Development priorities

1. Reconcile PR #44 with current main and rerun exact-head Full/Lite, Lint, APK, metadata and source artifact workflow.
2. Develop a fresh main-based GUI accessibility/responsive branch, not dependent on stale PR #44.
3. Continue OpenRouter actual provider attribution, free-price enforcement, model capability catalog and request diagnostics.
4. Continue agent recovery, provenance, cancellation, owner approval and guest isolation.
5. Reproduce Pollinations image generation end-to-end on phone.
6. Verify encrypted backup/restore round-trip and Dropbox archive recovery.
7. Continue Penpot/MCP least-privilege and session diagnostics.

## Owner gates

Do not merge integration branches, use paid providers, enable paid fallbacks, add permissions, enable external writes/background execution, configure signing secrets or publish a release without explicit owner authorization.


## 6. OpenRouter routing behavior — refreshed official documentation review (December 6, 2026)

The current OpenRouter routing guide says explicit provider.sort values override the default router selection rule. latency sorts by lowest time to first token; throughput sorts by tokens per second; price sorts by effective price. This is a preference/order policy, not a latency SLA or a guarantee that the first provider will always answer.

OpenRouter's newer routing design also documents conversation affinity: only the first request in a conversation is algorithmically selected, and subsequent requests are pinned to the original provider to preserve prompt-cache warmth. If that provider becomes unavailable, OpenRouter may fail over to another provider; a failed attempt can also retry with the next ranked provider.

NOUS implications:
- Build304/PR #47's sort=latency wiring means low time-to-first-token preference, not measured end-to-end response time or guaranteed fastest completion.
- Keep actual serving-provider attribution separate from requested provider/model and planned route order. PR #49's selected endpoint metadata is necessary because conversation affinity and fallback can make the actual provider differ from the initial selection.
- Preserve allowlists, verified-zero-price checks, explicit no-fallback settings and require_parameters. Never let a soft latency preference widen the eligible provider set.
- If a conversation changes providers after a provider outage, report the provider actually returned for that response; do not infer it from the first turn.
- The provider sort should be described in UI as a preference (for example, “Prioritize lower time to first token”), not as a hard guarantee.

Sources:
- https://learn.openrouter.ai/courses/control-routing/provider-selection (last updated November 17, 2026)
- https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/

## 7. Android adaptive layout review — current guidance

Current Android guidance emphasizes the app window, not the physical device model, as the basis for responsive behavior. Window dimensions can change in split-screen, foldable posture changes, desktop windowing and orientation changes. Android recommends window size classes and identifies currentWindowAdaptiveInfoV2() as the current Compose Material 3 Adaptive entry point, replacing the deprecated currentWindowAdaptiveInfo().

The current Work Center component uses BoxWithConstraints and a 600dp local-width breakpoint to switch from one to two columns. This local measurement is useful inside resizable panes and split-screen because it responds to the component's actual available width. It should not be mistaken for a complete app-wide window-size policy; navigation and multi-pane decisions should continue to be based on the app window size.

NOUS implications:
- Keep the Work Center local-width layout test at 599/600dp; add compact phone coverage at 320dp and 360dp when extending GUI tests.
- Test 393dp phone width, 599/600dp transition, expanded windows, split-screen, landscape and large font scaling.
- Evaluate the Compose Material 3 Adaptive APIs before broad navigation refactoring; do not add dependencies or replace navigation solely for API fashion.
- Preserve semantic headings, accessible action labels, keyboard/mouse focus and at least 48dp touch targets.
- Avoid stretching long text or action controls across wide windows; use supplemental panes only where available width supports them.

Sources:
- https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts
- https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- https://developer.android.com/develop/ui/compose/build-adaptive-apps




## 8. Pollinations Pay and image generation — official API contract refresh

The current Pollinations API docs confirm the device flow used by NOUS:
- POST /api/device/code can accept an optional App Key (pk_) as client_id; the device flow remains supported without one.
- POST /api/device/token returns an access_token beginning with sk_ after user approval.
- A pk_ App Key identifies the app and is not an API credential. Sending pk_ as the bearer credential returns 401.
- GET /account/key returns server-attested key type, expiry, model permissions, remaining key budget and questPollenOnly. This endpoint is suitable for preflight without spending a generation request.
- GET /image/{prompt} is a documented image-generation endpoint. It accepts a comma-separated model list of up to four compatible models; the x-model-used response header identifies the model that actually generated the image.
- The API documents JPEG, PNG or SVG responses depending on model. NOUS intentionally accepts JPEG/PNG/WebP raster output and rejects SVG/HTML rather than passing unsupported vector or error payloads into the bitmap decoder.

Current NOUS source alignment:
- PollinationsDeviceAuth requests the documented device code and token endpoints, extracts the returned sk_ key, and does not attempt to use a pk_ App Key as a bearer token.
- PollinationsKeyPolicyClient checks /account/key; PollinationsKeyPolicy requires a valid secret key, server-attested questPollenOnly=true, an allowed image model, non-expired key and non-exhausted key budget before generation.
- PollinationsImageModelCatalog uses the official image catalog, requires healthy and non-paid models, and currently allows a conservative two-model chain: black-forest-labs/flux.1-schnell then tongyi-mai/z-image-turbo.
- ImageGeneratorService uses Authorization: Bearer, the documented GET /image/{prompt} route, reads Content-Type, x-model-used and x-request-id, and rejects empty/unsupported output. Failures surface as errors; the synthetic placeholder-card fallback was removed in earlier work.

Remaining diagnostic gap:
- A user-authorized sk_ key does not by itself prove that it is Quest-only or permitted for the selected models. If questPollenOnly is false, NOUS blocks before the image request; this is the intended Free Only safeguard, not a reason to silently retry with paid balance.
- Real image generation still needs a phone test using the actual connected key and server responses. Do not request, copy, log or expose the user's secret key in GitHub, Dropbox, logs or chat.
- If the preflight succeeds but generation fails, capture only the HTTP status, sanitized error code/message, x-request-id, content type, and x-model-used. Never capture the Authorization header or full credential.

Official sources:
- https://gen.pollinations.ai/docs (device flow, image endpoint, key types, model lists and image response behavior)
- https://gen.pollinations.ai/openapi.json (GET /account/key schema, including questPollenOnly, key type, model permissions and budget)
- https://github.com/pollinations/pollinations/blob/main/BRING_YOUR_OWN_POLLEN.md (Pollinations Pay user authorization model)
- https://github.com/pollinations/pollinations/blob/main/enter.pollinations.ai/POLLEN_FAQ.md (Quest-only balance behavior)


### Pollinations request-construction correction (PR #50)

A source audit found that ImageGeneratorService used Java URLEncoder for the prompt path segment. URLEncoder is form/query encoding: it represents spaces as '+'. In a URL path segment, '+' is a literal plus rather than the standard percent-encoded space. PR #50 now uses a dedicated path-segment encoder that emits %20 and preserves correct escaping for literal plus and slash characters. Regression tests cover both cases.

This is a request-construction correction; it is not yet proven to be the cause of the earlier image placeholder report. Exact-head PR run #1813 passed. The actual user-key generation flow remains unverified until physical-device testing.


### Pollinations fallback and spend-safety details (official docs review)

The current Pollinations docs state that a model list can contain up to four models of the same category, tried in order. The response's `x-model-used` header identifies the model that actually generated the image. Earlier failed attempts are free; only the last model tried can be charged. A Quest-only key can spend only Quest balance, and the key's remaining budget must also cover the request estimate.

NOUS currently uses a deliberately narrow two-model chain, and checks the user-authorized key's allowed models, `paid_only` flag, health status and server-attested `questPollenOnly` flag before requesting an image. This avoids automatically broadening to unknown or paid models, but it is less resilient than the API's four-model limit. A future dynamic chain should only add catalog entries whose raster output formats, supported parameters, health and user-key permissions are explicitly verified; do not simply append every model in the catalog.

The current docs also confirm that `GET /account/key` returns the key's validity, type, expiry, permissions, remaining pollen budget and `questPollenOnly` flag. It is a key-preflight endpoint; NOUS does not need broad `account:usage` or `account:keys` scopes to validate the key.

Sources:
- https://gen.pollinations.ai/docs?format=json
- https://github.com/pollinations/pollinations/blob/main/BRING_YOUR_OWN_POLLEN.md
- https://github.com/pollinations/pollinations/blob/main/enter.pollinations.ai/POLLEN_FAQ.md
- https://skmtc.dev/pollinations/apis/pollinations-api/docs/account/key/get



## OpenRouter routing precedence correction — December 6, 2026

A fresh review of OpenRouter's November 2026 provider-routing documentation exposed an important precedence issue in the first Fastest implementation: the request was sending both `provider.order` and `provider.sort`. OpenRouter documents that explicit `order` bypasses its adaptive routing; this can shadow the intended latency sort, and it also prevents Smart mode from using the adaptive default router.

PR #47 has been corrected:
- Always retain `provider.only` as the host-generated allowlist.
- Retain zero-valued `max_price` for prompt, completion, request and image as a second hard billing guard.
- Do not send `order` in Smart or Fastest mode.
- Smart leaves `sort` unset so OpenRouter's adaptive router can select among the allowlisted free providers.
- Fastest sends `sort:"latency"` so the lowest time-to-first-token preference is applied.
- Keep `allow_fallbacks:true` so OpenRouter can fail over within the `only` allowlist; unlisted providers remain ineligible and the zero-price cap remains hard.
- Keep `require_parameters:true` for tool calls.

Regression tests now assert that neither Smart nor Fastest emits `order`, both retain the allowlist and allowlist-constrained failover, and Fastest alone sends `sort:"latency"`.

Current PR #47 head: 08dad6762df5a1cca85be49ff0385a28a809c04b. Prior run #1725 passed before this correction; exact-head PR run #1885 is in progress.

Official sources:
- https://learn.openrouter.ai/courses/control-routing/provider-selection (updated November 17, 2026)
- https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- https://openrouter.ai/blog/insights/reliability-failover/

