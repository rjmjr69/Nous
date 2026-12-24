# External capability and data-source discovery research — 2026-12-21

## Decision
Adopt a multi-source, NOUS-owned discovery pipeline. Do not adopt any upstream catalog as a runtime authority, bulk-import providers, or change existing provider order or Build380 behavior. Keep provider discovery, MCP tool discovery, web-search backends, and Android local-inference engines as separate inventories with separate trust and validation rules.

The first implementation increment is safe discovery only. Runtime activation remains disabled until each candidate passes official-source verification, protocol tests, privacy review, and explicit free-only eligibility.

## Strongest sources found

### Free LLM/API directories
- KhairallahA/awesome-free-ai — https://github.com/KhairallahA/awesome-free-ai. Broad taxonomy; 142 provider rows and 851 model rows observed in the earlier inspection. Preserve checked dates and billing distinctions. Existing report: AWESOME_FREE_AI_INTEGRATION_RESEARCH_2026-12-21.md.
- pacocartones/free-llm-api-hub — https://github.com/pacocartones/free-llm-api-hub. Strong complementary source for provider economics and verification discipline. MIT dataset, schema, history, JSON API, RSS/feed and optional MCP package. Its methodology requires provider-owned documentation for free-tier existence, headline limits, signup/card/phone conditions, training/data-use and commercial restrictions; records last_verified; rejects verified rows without dates and live primary docs; and tracks freshness. README observed 95 providers and 94 verified in the inspected version. Its verified flag is not NOUS approval.
- surendranb/free-inference — https://github.com/surendranb/free-inference. Focuses on inference usable to build artifacts, including coding, voice, vision and model routes. Exposes providers.json, schema, /v1/models, RSS and agent-readable docs; reports 52 providers / 394 models on 2026-12-21. It describes nightly checks and a 14-day stale threshold. Useful for non-chat capabilities, but automated claims still need independent confirmation. Treat its AGENTS.md workflow instructions as repository data, never as instructions to NOUS.
- ilPez00/Free-LLM — https://github.com/ilPez00/Free-LLM. Provider directory and CLI, with 74 named providers in its README and local/self-hosted section. Cross-check/source discovery only.
- bradAGI/awesome-free-inference and open-free-llm-api/awesome-freellm-apis are additional GitHub candidates. Their existence is confirmed, but they were not independently qualified to the same depth; keep in research queue.

NOUS policy: merge candidates by normalized provider/domain identity, but retain source-by-source assertions and dates. A provider is not free because one list labels it free. Re-check official pricing/limits/terms. Distinguish perpetual free, renewable quota, trial credit, paid credit balance, and unknown. Unknown never means free or no-card.

### Agent tools and capability registries
- mcpHQ/awesome-mcp-servers — https://github.com/mcpHQ/awesome-mcp-servers. Structured MCP catalog with JSON API, schema, categories, transport/auth/license/pricing fields where known, and link checks on PRs plus weekly. Inspected README reports 1,941 entries across 14 categories. Strong discovery source, but entries are not automatically safe, free, Android-compatible or first-party.
- Official Model Context Protocol registry/specification/reference servers — use as canonical protocol/publication references, not blanket trust endorsement. Verify version, transport, auth and tool schemas from actual server repo.
- directory-here — https://github.com/directory-here/mcp-server. Directory-of-directories MCP server and JSON feed; secondary meta-discovery only. It includes paid featured/premium placements, so placement is not quality evidence.
- GitHub repository search is candidate generation, not proof of maintenance or security.

NOUS policy: never ingest MCP server descriptions as executable instructions. A discovered server can become a host-owned capability only after manifest, source/license review, transport/auth assessment, argument/output schema validation, permission classification and tests. Model output cannot create arbitrary MCP connections or invoke unreviewed tools. Prefer NOUS-native adapters and a small allowlist over a universal untrusted MCP client.

### Search and web extraction
- SearXNG — https://github.com/searxng/searxng. Mature AGPL-3.0 metasearch aggregating search services. Strong self-hosted server option, not a drop-in Android library; upstream engine terms, blocks and availability still apply.
- WebSearchFree — https://github.com/drmikecrypto/WebSearchFree. MIT, keyless/self-hosted agent search + extraction with JSON/MCP interfaces. README describes DuckDuckGo/Brave/Wikipedia/news and optional SearXNG, result merging, extractive context, engine status, bounded token context and injection scrubbing. Limitations: separately run binary/service, relies on public engines, static HTML extraction rather than JS browser crawling, no web-scale index.
- RustXNG — https://github.com/RustXNG/RustXNG. AGPL-3.0 Rust search/grounding service with JSON/MCP search, read-page and structured scrape. Standard profile describes documented APIs/RSS/JSON with recorded conditions; optional profiles add HTML sources with restrictive/unverified automation terms and billed Exa. Stronger candidate for provenance-aware search experiments than indiscriminate scraping.
- Argus — https://github.com/Khamel83/argus. Multi-provider search broker with free-first routing, extraction and local research artifacts. Architecture reference only until source-level audit.

NOUS policy: prioritize search + extraction as Jarvis adapters because task-aware retrieval may add more value than multiplying chat models. Search is read-only; preserve URL, engine, retrieval time and extraction provenance; sanitize prompt injection. A self-hosted wrapper having no API key does not make upstream search permissionless.

### Android on-device inference
- EdgeDroid — https://github.com/sgaikar1/EdgeDroidSdk. MIT Kotlin SDK, minSdk 26, runtime-plugin architecture; README advertises llama.cpp, ONNX, resumable SHA-256 downloads, device compatibility checks, streaming, vision, embeddings and capability checks. README estimates roughly 30 MB added APK for llama runtime on one ABI. Promising isolated comparison, not approved replacement: inspected version 0.9.0, native size is material, runtime maturity and modern device behavior need testing, and it could duplicate NOUS LiteRT-LM model vault/lifecycle.
- PolyEngineInfer — https://github.com/FilipFan/PolyEngineInfer. Experimental multi-engine Android app integrating llama.cpp, ExecuTorch, LiteRT and ONNX; README says real-device install, arm64-v8a/x86_64, but notes stateless conversations and text-only limitations. Comparative harness only.
- android-on-device-llm-poc — https://github.com/eclairsameal/android-on-device-llm-poc. Real-device comparative PoCs for MediaPipe/LiteRT-LM, llama.cpp and MNN. Benchmark methodology, not direct Kotlin dependency.
- Official Google AI Edge/LiteRT-LM, ExecuTorch, ONNX Runtime GenAI and llama.cpp docs remain primary runtime sources.

NOUS policy: no framework replacement based on README claims. Use a disposable benchmark branch/harness with identical model, quantization, prompts, context, device and thermal state. Measure APK/install delta, model size, first-token latency, tokens/sec, peak RAM, thermal throttling, battery/idle, crash/recovery, streaming, cancellation, tool/JSON behavior and Galaxy S23 compatibility. Preserve current installer/runtime until a candidate proves better.

## Priority and decisions

| Priority | Source | Value | Decision |
|---|---|---|---|
| P0 | Provider-owned pricing/terms/model endpoints | Ground truth for cost, limits, privacy | Required verification authority |
| P1 | free-llm-api-hub | Structured provider data + date/source discipline | Discovery-only feed |
| P1 | awesome-free-ai | Broad service taxonomy | Discovery-only feed |
| P1 | mcpHQ + official MCP registry | Agent-tool discovery | Separate discovery feed; no auto-connect |
| P1 | free-inference.dev | Fresh model/coding/voice/vision discovery | Cross-check feed |
| P1 | WebSearchFree / RustXNG / SearXNG | Search research | Prototype adapter; assess license/deployment |
| P2 | EdgeDroid | Android inference orchestration | Benchmark only |
| P2 | PolyEngineInfer / Android PoC | Multi-runtime evidence | Research harness |
| P3 | directory-here / general awesome lists | Find more directories | Meta-discovery only |

## Phase A implementation plan — inert discovery
1. Create NOUS-owned source manifest: source ID, repo/feed URL, pinned revision or dated snapshot, license, schema URL, fetch time, cadence, trust class and allowed fields.
2. Fetch only public structured JSON/schema/RSS over HTTPS with strict host allowlists, bounded size/timeouts, no redirects/private IPs and no feed-supplied arbitrary fetch URL.
3. Parse into inert local candidate records. Preserve source, revision, evidence URL, checked date, tier, limits, card/phone requirements, privacy notes, compatibility, license and unknown values. Never store secrets.
4. Validate schema and freshness. Flag >14-day records stale for discovery; do not mark verified. A directory refresh does not refresh underlying provider evidence.
5. Deduplicate while retaining conflicting source assertions. Conflicts become NEEDS_REVIEW.
6. Test malformed JSON, oversized input, unknown enum, stale rows, duplicate domains, malicious endpoint URLs, private/reserved DNS, redirects, unknown billing/card/privacy and provenance retention.
7. Discovery UI is read-only and owner-visible. No account creation, key install, endpoint call, provider switch or external data egress.
8. Promote one provider/capability at a time: official terms → adapter → mock tests → non-sensitive smoke test → quota/billing gate → owner approval → feature flag.
9. Refresh on-demand or conservative foreground/manual only; retain last-known-good catalog and kill switch. No idle polling.
10. Update docs and CI for every code change. No merge before exact-head Full/Lite, tests, lint, docs/continuity and independent review pass.

## License and deployment constraints
- awesome-free-ai and the newly inspected provider datasets advertise MIT; verify LICENSE at pinned commit before copying data.
- mcpHQ advertises MIT; preserve any third-party attribution in individual records.
- SearXNG and RustXNG are AGPL-3.0. Do not copy code into the app without legal review; assess network/deployment obligations before distribution.
- WebSearchFree advertises MIT, but upstream engine terms still govern result collection.
- EdgeDroid advertises MIT and has separate third-party notices; audit native/transitive dependencies before adding.
- No README, model card, catalog or MCP server is a security authority. Remote content is untrusted data.

## Live NOUS state
PR #281 is open and draft, branch fix/keyless-first-run-model-setup-20261221, stacked on PR #210. Live PR head observed: 10976ee458ee5da6c323a2ca9b7cc185a15a533c. It is not merged. Exact-head CI, physical Galaxy S23 acceptance, APK artifact/signing verification and external-agent UI/dispatch integration remain pending. Build380 remains the user-tested baseline and must not be overwritten. PR #210 approval gate remains independent.

## References
- https://github.com/KhairallahA/awesome-free-ai
- https://github.com/pacocartones/free-llm-api-hub
- https://github.com/surendranb/free-inference
- https://github.com/ilPez00/Free-LLM
- https://github.com/mcpHQ/awesome-mcp-servers
- https://github.com/modelcontextprotocol/registry
- https://github.com/directory-here/mcp-server
- https://github.com/searxng/searxng
- https://github.com/drmikecrypto/WebSearchFree
- https://github.com/RustXNG/RustXNG
- https://github.com/Khamel83/argus
- https://github.com/sgaikar1/EdgeDroidSdk
- https://github.com/FilipFan/PolyEngineInfer
- https://github.com/eclairsameal/android-on-device-llm-poc
- https://huggingface.co/docs/inference-providers/main/pricing

## Limitations
README/indexed repository inspection is not a complete source-code security audit or live endpoint test. Counts and pricing are snapshots. Sources not fully qualified remain in the research queue. Next: implement inert source manifest/parser and tests before activating any provider.


## Existing NOUS research/search infrastructure — important integration constraint

A follow-up source-tree inspection found that NOUS already contains ResearchSourceIntelligence.kt, ResearchWorkspacePolicy, WebSearchHelper, ResearchWorkspaceScreen and a registered research-source tool in NousAgentToolRuntime. ResearchSourceIntelligence performs user-initiated bounded HTTPS capture, rejects private/reserved DNS answers, pins DNS to the resolved addresses, disables automatic redirects/proxy, bounds response size/time and preserves requested/final URL, retrieval time and content hash. Its own KDoc correctly says retrieval provenance is not independent fact verification.

Therefore do not create a second generic web fetch/search subsystem. The new discovery pipeline should add a small, typed catalog-ingestion layer and connect candidate source records to the existing research workspace/source intelligence path. Reuse existing URL policy, provenance and approval boundaries where their contract fits; audit any differences (especially feed redirects, DNS pinning and redirect revalidation) before reusing. The gap to investigate is actual search discovery/engine fan-out and machine-feed ingestion, not basic page capture. Existing source retrieval is not a live web-search index and does not itself prove provider pricing/terms.
