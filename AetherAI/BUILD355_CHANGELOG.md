# Build355 — clean-mainline Ktor 3.6.2 update

**Branch:** `deps/build355-ktor-362-clean-mainline`
**Base:** main at `e42fa507a889a438902f1f105ff852694cd16be8`
**Scope:** Ktor client dependency only.

- Updates `io.ktor:ktor-client-okhttp` 3.5.2 → 3.6.2.
- Leaves OkHttp, MCP SDK, Kotlin, Compose, Lifecycle and Tink unchanged.
- Selectively re-applied onto current main; no older ancestry retained.

Acceptance: Full/Lite tests, lint, R8, APK size budget, and physical ARM64 validation of streaming, SSE, tool-call transcripts, cancellation, TLS and offline behavior.
