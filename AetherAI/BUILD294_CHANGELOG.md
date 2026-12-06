# Build294 — Unified OpenRouter, response zoom and approved private notes

**Version:** 1.10.281 / versionCode 294

## Integrated
- Build293 OpenRouter Smart/Fastest/Free Only routing and strict-privacy request constraints.
- Build293 actual provider/model attribution and diagnostics.
- Assistant-response-only pinch zoom with per-message state, 80%–240% bounds and double-tap reset.
- Build289 encrypted app-private owner note storage and fixed local-write tool.
- Build291 explicit-intent chat tool exposure for one owner-approved note.
- Exact title/body/destination preview, single-use approval grant, owner/guest rechecks and no retry after denial or timeout.
- Saved-note refresh after a successful verified write.

## Safety boundaries
No external writes, arbitrary paths, shell, background execution, paid-provider authorization or automatic paid fallback. Owner approval remains mandatory; guest sessions cannot create notes. Free Only and strict-privacy routing constraints are preserved.

## Validation
Build293 and Build289/291 passed independently. Build294 is a new integration candidate and requires fresh Full/Lite tests, Android Lint, debug APK assembly, source archive, diagnostics and review. Physical-device acceptance is still required.
