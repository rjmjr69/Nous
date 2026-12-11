# Build346 — Ktor 3.6.2 isolated update

Current Ktor client is 3.5.2. Upstream release page lists 3.6.2 (Nov 25, 2026) with fixes across connection handling, WebSockets, HTTP response processing, rate limiting and engine networking.

Only the Ktor client dependency changes. Keep OkHttp version and MCP SDK unchanged in this branch so transitive effects are attributable.

Validation: Full/Lite tests, lint, APK build, streaming provider tests, request cancellation, SSE/HTTP streaming, tool-call transcripts, retry/backoff, TLS and offline behavior. Compare resolved dependency graph and Lite APK size.