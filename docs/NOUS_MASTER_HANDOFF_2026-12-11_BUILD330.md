# NOUS master handoff — December 11, 2026 (Build330)

## Current mainline

Main is Build305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. Build305 is a journal foundation; registry dispatch enforcement is a separate Build306 workstream. Do not merge open feature stacks blindly.

## Build330 — Penpot pin consistency

Branch: `feature/build330-penpot-pin-consistency`.
Base: main Build305.
Version: 1.10.317 / versionCode 330.

The app previously copied a Penpot standalone plugin URL pinned to commit b743058 while the readiness checker and plugin README pinned 743f562. The manifest files match, but compiled plugin.js differs: older bundle has four allowlisted template hashes while current bundle has five. The app's built-in read-only inspection policy exposes five operations, so the copy URL could deliver an out-of-date bundle. Build330 makes the copy URL alias the readiness checker constant and adds a parity regression test.

The app UI also incorrectly said GitHub Pages was required. The current checker only accepts the pinned raw GitHub host and verifies CORS. If CORS is blocked, a new static host needs an explicit reviewed pin/allowlist update; enabling Pages alone does not change the accepted URL. The guide now distinguishes native NOUS OAuth from the optional manual-key standalone plugin.

## Parallel active work

- Build321 process-death host test: API30 x86 emulator failed to install arm64-v8a-only app; API35 x86_64 ARM64 translation workflow is pending exact host evidence.
- Build328 encrypted journal corruption handling: exact-head push/PR CI passed 668 Full/Lite tests, Lint and APK builds.
- Build329 Work Center compact-height owner attention: separate draft PR #82; latest exact-head tests are under correction/validation. Do not treat as green until latest push/PR run passes.
- Build325 OpenRouter cache-aware Fastest: push #2278 and PR #2279 passed; rerun #2291 passed.
- Build326 Pollinations secret redaction: PR #2264 passed on code-bearing head; later commits are documentation-only.
- Build320 OpenRouter strict privacy: code-bearing PR CI #2173 passed.

## Next gates

1. Verify Build330 exact-head Full/Lite tests, Android Lint and debug APK assembly.
2. Keep Build321 host process-death validation moving; require different process ID, durable unresolved state and no second side effect.
3. Fix Build329 test failures until exact-head push and PR CI pass.
4. Continue provider and GUI branches independently; update PR bodies and Dropbox Paper only with verified status.
5. Obtain owner-device acceptance for Penpot OAuth, tab selection, read-only plugin install and process-death behavior.

## Safety boundary

No merge, release signing, distribution, paid provider, new external-write permission, automatic retry or owner-device acceptance is implied by this handoff.
