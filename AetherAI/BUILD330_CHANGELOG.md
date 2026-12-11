# Build330 changelog — 1.10.317 (versionCode 330)

## Penpot read-only bridge pin consistency and setup clarity

- The NOUS app's "Copy read-only plugin install URL" now uses the exact same pinned manifest URL as PenpotBridgeManifestChecker.
- Aligns the copied manifest URL with the validated bundle at commit `743f56289283a3e0dadabc788e14465c44936512`, which contains the current five-template allowlist.
- Adds a regression test that fails if the copied URL drifts from the readiness-checker pin or falls outside its URL allowlist.
- Removes the inaccurate instruction that GitHub Pages must be enabled for first-time setup.
- Clarifies that the current readiness checker validates the pinned raw-GitHub route and CORS; an alternate static host requires a reviewed pin/allowlist update.
- Documents the separate native NOUS OAuth path versus the optional manual-key standalone plugin path.
- No new permissions, dependencies, OAuth scopes, write actions or provider capabilities.
