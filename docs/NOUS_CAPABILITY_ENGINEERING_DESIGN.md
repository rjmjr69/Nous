

## Build207 implementation record — 2026-12-02

Build207 begins the Research & Engineering Workspace with persistent owner-local projects, bounded research tasks, source-evidence metadata, explicit review states and a prompt handoff into Chat. It reuses the app's existing SharedPreferences/JSON persistence convention and existing encrypted System Backup preference allowlist rather than adding a database/runtime dependency. The new preference file is included in the encrypted backup export and the established assistant-data restore path.

The existing LocalCodeSandbox was inspected and is limited to math expressions, JSON formatting, hashes/encoding and basic statistics. It is not an arbitrary code runner. The existing task executor and typed tool registry remain distinct app-owned foundations. Build207 does not claim autonomous web retrieval, independent source verification, general-purpose code execution, package installation or module activation. Those remain gated by the research connector and isolated engineering/supply-chain work in subsequent milestones.


## Google Workspace capability discovery — 2026-12-02

The current app has no Gmail/Drive API adapter. The generic HTTPS connector, encrypted token store and approval-gated POST path are reusable infrastructure, not a complete Google integration. The recommended native Android approach is Google's AuthorizationClient with incremental, user-action-triggered scopes. Start with Gmail read-only and Drive `drive.file`; treat Gmail send and broader Drive access as separate scope/verification milestones. See [Google Workspace Integration Research](NOUS_GOOGLE_INTEGRATION_RESEARCH.md).


## Build207 verification status — 2026-12-02

The Research Workspace foundation is CI-verified on Build207 run #425 (41 suites / 172 tests, no failures/errors/skips). The APK is available as a debug artifact; owner phone acceptance remains pending. The next research-engineering increment should integrate source discovery and document extraction while recording provenance, retrieval time and verification state.


## Build208 — Research Source Intelligence

Build208 adds an owner-triggered source preview to saved Research evidence. It reuses existing WebSearchHelper HTML-to-readable-text extraction and existing OkHttp/coroutines dependencies. A capture records requested URL, final redirected URL, retrieval timestamp, bounded excerpt, excerpt SHA-256 and retrieval state. The user must initiate each fetch; there is no polling/background worker. Redirects are manually followed at most four hops and every hop is revalidated against local/private destinations. Response size is capped at 1 MiB. Retrieval does not set owner review status and does not prove factual accuracy. Build207 schema-v1 records remain readable with NOT_FETCHED defaults.

The next capability-engineering layers remain: compare source versions/conflicts, parse owner-selected documents with DocumentExtractor, create evidence-backed engineering proposals, then implement through isolated CI and owner approval. Arbitrary generated code must not be run in the production app or promoted without dependency, license, secret, static-analysis and test gates.

## Dots benchmark

OpenAI's December 2 Dots announcement is a useful benchmark for durable delegated work, proactive monitoring, visible task status, connected apps and subagent delegation. NOUS should implement the durable job state, activity timeline and app-owned approval ledger first, retaining free-first/local-first execution and owner-configured monitors. Do not rely on paid Dots access, a permanent cloud computer or unapproved always-on access.
