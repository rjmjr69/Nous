# Build356 — clean-mainline Tink R8 keep-rule narrowing

**Branch:** `security/build356-tink-r8-narrowing-clean-mainline`
**Base:** main at `e42fa507a889a438902f1f105ff852694cd16be8`
**Scope:** remove only the app-added package-wide Tink keep rule.

- Retains Tink's consumer rules and existing NOUS data-model, coroutine and annotation rules.
- No crypto algorithm, key purpose, encrypted storage format or permission behavior changes.
- Selectively ported onto current main; no older ancestry retained.

Hard acceptance gate: minified Lite preview on a physical device must initialize AES-GCM, encrypt/decrypt purpose-bound data, survive process restart, and read/write encrypted capability grants. If reflection/provider initialization fails, add the narrowest required rule and repeat. Do not merge from R8 success alone.
