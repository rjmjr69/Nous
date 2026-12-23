# awesome-free-ai integration research for NOUS — 2026-12-21

## Executive conclusion

**Recommended: adopt as an optional upstream discovery feed, not as NOUS's authority for routing, billing, privacy, provider trust, or capability claims.** It can accelerate NOUS's free-first Jarvis strategy by surfacing new providers and models, provider-specific quota disclosures, no-card requirements, OpenAI-compatible endpoints, search/scraping services, media APIs, embeddings and local tooling. NOUS must retain its own allowlist, policy checks, provider adapters, quota ledger, consent gates, and health/verification logic.

Upstream: https://github.com/KhairallahA/awesome-free-ai  
License reported by GitHub: MIT. Preserve its license/attribution if data is copied or transformed. The upstream project says each provider free claim links to provider-owned proof and its build scripts regenerate provider/model lists.

## What was inspected

- GitHub repository metadata and root/data/scripts layout.
- `data/providers.json`, `data/models.json`, README, LLM provider table, CONTRIBUTING guide.
- NOUS branch `fix/keyless-first-run-model-setup-20261221` provider code: `ProviderCatalog.kt`, `OpenRouterEndpointCatalog.kt`, `OpenRouterModelCatalog.kt`, `OpenAiCompatibleProvider.kt`, and `ProviderExecutionOutcomePolicy.kt`.
- The source provider list's latest checked date is 2026-12-15. On 2026-12-21 this is six days old, so treat every offer as needing revalidation.

## Data inventory observed

| Dataset | Observed count | Interpretation |
|---|---:|---|
| Provider rows | 142 | 7 categories |
| LLM/chat rows | 94 | Broad discovery list, not all immediately usable by NOUS |
| Coding agents/IDEs | 11 | Mostly desktop/CLI tooling; not drop-in Android libraries |
| Media APIs | 8 | Speech/image/video capabilities |
| Embeddings/rerank | 3 | Search/RAG enhancement |
| Search/scraping | 9 | Useful to Jarvis web research |
| GPU/notebook services | 4 | Mostly external development/compute resources |
| Local tools | 13 | Mostly desktop/server; useful for future interoperability, not automatically Android-compatible |
| `openai_compatible=true` | 80 | Candidate generic adapter rows; still require protocol and feature tests |
| `openai_compatible=null` | 62 | Provider-specific adapter or manual review required |
| Missing evidence/check metadata | 0 observed | Presence of a URL/date is not proof the claim is still true |
| Model records | 851 | Do not equate this raw file count with README's headline 110 $0 endpoints |

All 142 provider rows currently have `checked=2026-12-15`. 71 rows say no card, 7 say card required, and 64 are unspecified. 63 rows are permanent, 38 renewable and 41 one-time trial/credit. The README distinguishes 110 endpoints said to be directly $0 from a further 542 callable via free-credit balances. The raw models file has 851 records, including large provider-specific/credit-covered inventories; import logic must preserve the exact `how`/billing classification and never label every record permanently free.

## Existing NOUS capabilities — avoid duplicating working systems

The inspected NOUS branch already has:
- A provider catalog with Gemini, OpenRouter, Groq, Pollinations, plus additional adapters.
- A generic `OpenAiCompatibleProvider` with strict HTTPS endpoint validation, DNS/private-address protection, no proxy, no redirects, bounded timeouts, and existing chat/stream support.
- OpenRouter live model and endpoint catalogs that retrieve actual model billing metadata and per-provider endpoint pricing/health.
- A Free Only policy, BYOK restrictions/confirmation, quota tracking, privacy routing, capability-aware model selection and provider diagnostics.

Therefore the upstream directory should **not** replace OpenRouter's live pricing endpoint catalog or duplicate the current provider registry wholesale. Its strongest incremental value is discovery beyond the current built-ins and service categories outside text chat.

## High-value NOUS opportunities

### 1. Free provider discovery and curated registry expansion — highest value

Add a NOUS-owned normalized catalog fed from upstream `providers.json`, with:
- provider ID/name/category, tier (permanent/renewable/trial), evidence URL, last checked date, base URL, compatibility, card requirement, human-readable limits, and upstream commit/version;
- explicit eligibility states: `DISCOVERED`, `NEEDS_CREDENTIAL`, `NEEDS_POLICY_REVIEW`, `VERIFIED_FREE`, `TEMPORARILY_UNAVAILABLE`, `EXPIRED`;
- provider adapters only for entries that pass URL, protocol, privacy, licensing and free-tier validation;
- provider-level user-facing disclosure before adding credentials or sending prompts.

Start with a small candidate set not already adequately represented in NOUS, prioritizing permanent/renewing no-card offers, stable documented APIs, clear OpenAI-compatible protocol, explicit quotas, and privacy terms that are compatible with NOUS's privacy policy. Do not onboard trial-only/credit-backed rows into the default Free Only route.

### 2. Task-aware Jarvis capability routing

Use categories as discovery metadata:
- `llm`: reasoning, summarization, classification, code, planning.
- `search`: web discovery and extraction (Jina Reader, SearXNG self-hosted, Firecrawl, Tavily, Exa, etc.); useful to NOUS's research/task execution layer.
- `media`: speech-to-text, text-to-speech, image generation/processing.
- `embed`: semantic retrieval and reranking for local notes/files/agent memory.
- `local`: candidate engines and protocols to study; many are desktop/server processes and are not Android-native.
- `coding` and `gpu`: development-time delegation/CI resources rather than app runtime dependencies.

Jarvis should select a capability first, then a provider. Do not choose a provider merely because it is listed as free.

### 3. Provider diversity and controlled failover

The directory can widen the candidate pool after current configured routes fail or are quota-limited. Preserve the user's current provider order and existing working route. Never silently add a provider, create an account, install a key, change privacy policy, or send data to a new vendor. Use only already configured credentials or explicitly keyless endpoints. Fail over only to a provider whose billing tier, capabilities, privacy class, and request constraints pass the current request's policy. Keep a no-paid-spend hard gate.

### 4. Better search, voice and retrieval

Search/scraping, embeddings, and media APIs may provide more immediate Jarvis value than adding dozens of LLM providers. These should be separate capability adapters with individual permissions, quota accounting, output provenance, and user approval for external data egress.

## Risks and quality observations

1. **Freshness:** every provider row was marked checked 2026-12-15; quotas and policies change. Refresh proof links before enabling an entry.
2. **Privacy:** the upstream table itself explicitly notes some free providers log prompts or use them for training. Example rows include research-only/logged services and ad-funded/aggregator routes. NOUS must classify data handling before routing; private chat, files, credentials, contacts, location and owner data must not be sent to unknown/new providers by default.
3. **Tier ambiguity:** permanent, renewable and one-time credit are different economic states. One-time credits are not sustainable free inference. Do not mix them in the Free Only allowlist.
4. **Card ambiguity:** 64/142 rows have unknown card requirements. Unknown is not equivalent to no-card.
5. **Protocol mismatch:** 62 rows do not declare OpenAI compatibility; some compatible rows still require special account IDs, region/workspace URL substitutions, custom headers, OAuth, signatures, or provider-specific request semantics.
6. **URL safety:** never trust a feed-provided base URL for arbitrary requests. Validate HTTPS, host allowlists/approved domains, DNS results, no private/reserved destinations, no redirects, no proxy bypass, bounded body sizes/timeouts, and endpoint path policy. Do not allow arbitrary URL/model injection from remote catalog data.
7. **Model inventory discrepancy:** the README explains 110 direct-$0 endpoints and 542 credit-covered endpoints, while the inspected `models.json` contains 851 records. This is not necessarily a contradiction, but NOUS must parse each record's provider and `how` classification and reconcile against provider pricing before claiming zero cost.
8. **Quality/maintenance:** this is a newly created, single-maintainer curated directory. Its MIT license makes reuse feasible, but the catalog is not an SLA, guarantee, or trusted security authority. Keep upstream provenance and a local last-known-good snapshot.
9. **No automatic install:** directory entries for coding tools, GPUs or local servers do not mean those tools can run inside Android. Treat them as optional integration targets, not app dependencies.

## Recommended architecture

```
Pinned upstream feed / manual refresh
        |
        v
Strict schema + provenance + age validation
        |
        v
NOUS Provider Discovery Catalog (local cache)
        |
        v
Policy gate: tier, privacy, card, capability, quota, region, protocol
        |
        v
Existing ProviderCatalog / adapter registry
        |
        v
Existing Free Only router + quota ledger + diagnostics
        |
        v
Owner-approved execution + source/provider trace
```

Keep the upstream JSON as **untrusted discovery data**. A feed update must never directly alter active routing. Convert eligible entries into NOUS-owned records only after review. Store a pinned upstream commit SHA, source evidence URL, check date and local verification timestamp. Keep a last-known-good cache and fail closed when the feed is malformed or stale.

## Proposed phased implementation

### Phase A — safe discovery only (low risk)
- Add a catalog parser and schema tests for `providers.json` and `models.json`.
- Pin the upstream revision and preserve MIT attribution.
- Import LLM rows only initially; mark everything discovered/unverified.
- Filter out trials, credit-only, card-required/unknown, privacy-incompatible and non-OpenAI-compatible rows from the default automatic route.
- Display source, checked date, free-tier class, limits, card requirement and privacy disclosure.
- No provider calls and no credential setup from this phase.

### Phase B — verify a small candidate set
- Test official proof URLs, account requirements, exact API paths, model listing, auth, request/response/stream compatibility, quota errors and cancellation.
- Verify no-cost billing using official provider pricing/usage data where available; do not rely on the upstream string field alone.
- Verify privacy and data retention terms.
- Add unit/MockWebServer tests plus controlled live smoke tests with non-sensitive prompts.
- Add only candidates that pass all gates to a NOUS adapter/registry.

### Phase C — Jarvis capability expansion
- Add search and scraping adapters separately from chat providers.
- Add speech/media and embeddings only when their user-facing workflows exist.
- Integrate capability discovery with host-authored task planning and owner egress approvals.
- Record provider/model/route, quota decision, cost state, source URL, timestamps and fallback reason in the execution trace.

### Phase D — maintenance
- Refresh on demand or on a conservative schedule, not continuously in the background.
- Diff feed versions and show additions/removals/changed terms.
- Revalidate evidence and endpoint health before promoting records.
- Keep a kill switch and local last-known-good catalog; no background spend.

## Acceptance criteria before any automatic routing

- No entry with unknown billing state can be selected in Free Only.
- No trial/credit-backed endpoint can be presented as permanently free.
- No provider with unknown/unsafe privacy terms receives sensitive conversation or file content.
- No feed-provided host is called until it passes endpoint validation and user/owner policy.
- No silent signup, key creation, card entry, paid fallback, or change of selected provider.
- Provider failures and quota exhaustion are attributed to the actual provider and do not cause unbounded retries.
- Tests cover stale/malformed feed, duplicate IDs, invalid URL, template URL, unsupported protocol, missing evidence, unknown tier, credit-only tier, owner approval, and no paid spend.
- Existing Gemini/OpenRouter/Groq/Pollinations routes and known-good Full/Lite setup remain unchanged unless separately verified.

## Recommendation

Proceed with **Phase A as a small isolated discovery module**. Do not bulk-add 94 providers or 851 model records to the active provider catalog. First make the directory useful as a verified discovery feed; then promote a handful of additional providers and non-chat capabilities only after tests prove their value and safety. This can strengthen Jarvis without destabilizing existing NOUS provider routing or increasing idle power, app size, or automatic network traffic.
