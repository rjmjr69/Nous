# Build213 — Owner-Bound Trusted Tool Runtime Foundations

Date: 2026-12-03
Target: NOUS 1.10.167 / versionCode 213

## Scope

Build213 begins connecting the existing agent security foundation to a concrete app-owned runtime. It does not yet enable model-driven tool execution in the chat loop.

### Implemented in this milestone
- Owner sessions receive a random opaque UUID stored with the existing owner-session expiry. The ID is rotated when a new owner session starts, removed when the session is cleared, and lazily generated for an already-authenticated legacy session without extending its expiry.
- The session identifier is not derived from PIN material, API keys, email or account identity.
- Added AgentToolSchemaBuilder to generate strict OpenAI-compatible function schemas from app-owned AgentToolSpec definitions. Schemas use an object root and additionalProperties=false.
- Only tools with registered trusted handlers are eligible for schema advertisement.
- Added NousAgentToolRuntime as an app-owned composition root for AgentToolRegistry, AgentApprovalGrantManager, AgentTaskPlanValidator and AgentTaskExecutor.
- Registered two fixed read-only handlers: bounded public web search via existing WebSearchHelper, and text-only source preview via ResearchSourceIntelligence.
- Tool definitions are withheld unless an active owner session exists and there is no active guest session.
- MainActivity creates the runtime using its process-local GuestSessionManager. Model output cannot register handlers or modify tool availability.

## Explicit limitations

- MainActivity does not yet pass tool definitions to OpenRouter or consume tool calls returned by the provider.
- ChatMessage still needs explicit assistant tool-call and tool-result transcript representation.
- No external write, destructive, financial, messaging, file-sharing, or Android device action is registered.
- The initial web tools are read-only; source retrieval is provenance, not independent fact verification.
- No OpenRouter server-hosted web search/browser/subagent service is used.
- Paid providers/routes remain excluded by Free Only and require explicit owner authorization.

## Build/test status

- Branch: feature/build213-trusted-tool-runtime.
- Current validation attempt: GitHub Actions run #455 — https://github.com/rjmjr69/Nous/actions/runs/47012186423.
- Target APK: NOUS 1.10.167 / code 213.
- Do not mark Build213 verified until the latest run completes and APK/test artifacts are independently checked.

## Next milestone

Build214 should implement the bounded OpenRouter chat tool-call transcript loop: assistant tool_calls history, structured tool-result messages, per-round/call/result limits, cancellation, visible progress and strict routing to models advertising client tool support. It must invoke only the app-owned runtime and re-check owner-session and guest gates immediately before each execution. Consequential writes remain unavailable until an exact-action owner approval UI exists.

## CI correction and retry — 2026-12-03

Run #455 completed with a single test failure in AgentToolSchemaBuilderTest: the schema builder intentionally sorts required field names alphabetically, but the test asserted the original insertion order. The production schema output was deterministic; this was an incorrect test expectation. The assertion now expects `limit` then `query`. No Kotlin compilation error was reported, and the remaining tests in the diagnostic XML passed. Run #456 was cancelled by the branch's cancel-in-progress concurrency policy while a follow-up workflow edit was pushed. Run #457 is the active full validation attempt using source commit 5817f74951f0dda903dd913857fe62989e09de6d. Do not call Build213 verified until #457 completes successfully and the APK is checked.

## Verified CI and APK — 2026-12-03

- **Status:** SUCCESS, GitHub Actions run #457 — https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- **Source commit tested:** `5817f74951f0dda903dd913857fe62989e09de6d`.
- **Version:** NOUS 1.10.167 / versionCode 213.
- **Tests:** 47 suites / 190 tests; zero failures, errors or skipped tests.
- **APK:** 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact ID 15675078572.
- **Diagnostics:** artifact 15674618839. **Source archive:** artifact 15674264394.
- Build213 is CI verified. Phone-side validation of the app's owner/guest restrictions and read-only research tools is still pending.
