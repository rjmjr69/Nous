# NOUS Status — December 6, 2026 (Build294)

## Current candidate

**Build294 — 1.10.281 / versionCode 294**  
Branch: `feature/build294-notes-openrouter-zoom-integration`  
PR: https://github.com/rjmjr69/Nous/pull/20  
Head: `8897bcd671173524acbff82090e3ccacf6f4c7af`

### Exact-head validation

**Push CI passed — run #1456**

- Committed-source verification passed.
- Full and Lite unit tests passed.
- Android Lint passed.
- Full and Lite debug APK assembly passed.
- APK metadata, source archive, diagnostics and test/lint reports were generated.
- GitHub Actions uploaded the source archive (about 2.1 MB), Full/Lite APK package (about 62.1 MB), and diagnostics (about 547 KB).
- PR-triggered run #1457 also passed. PR #20 is squash-merged into the Build293 feature branch as `5810701`. Updated Build293 branch runs #1471 (push) and #1472 (PR) are now the merge gate for PR #18.

Build294 integrates:
- Build293 OpenRouter strict-privacy request routing, Free Only safeguards, provider/model attribution and response-only pinch zoom.
- Build289 encrypted app-private owner-note storage.
- Build291 explicit-intent chat tool integration and owner approval.
- Tasks/Work Center display of pending approvals and saved notes.
- Original explicit user wording preserved in the trusted approval intent; the Tasks-screen direct note action uses a separate owner-initiated intent.

Phone acceptance remains outstanding: install, launch, pinch/zoom/double-tap reset, one-finger scroll, text selection, image preview, note approval and saved-note visibility.

## Source migration security checkpoint

PR #7: https://github.com/rjmjr69/Nous/pull/7  
Branch head: `36df907d7d1b9fc65bfd946ec47d69a367703d2b`

New fixes on this branch:
- Prevent backup restore from changing `owner_app_lock_enabled`.
- Require synchronous durable commits for PIN registration and recovery rotation; do not return recovery codes after failed persistence.
- Hide pending owner-trigger approval UI from guest mode and recheck live owner access in callbacks.
- Disable redirects in MCP, Gemini diagnostics and Anthropic clients to protect bearer/API credentials.
- Recheck owner access and selected Penpot session after tool discovery and immediately before dispatch.
- The public page retrieval path uses a DNS-pinned public-read flow without WebView session cookies.

Latest exact-head CI run #1467 is in progress. The previous run #1465/#1466 failed because MainActivity contained a duplicate Social Hub dialog state declaration; the duplicate was removed in commit `36df907`. Do not call the latest source migration validated until #1467 passes.

Remaining review gates include the independent v4 AAD fixture, KDF-specific error assertion, production restore-report tests, trusted-intent positive controls, active-owner handler filtering, OAuth redirect negative tests, Penpot hierarchy negative fixtures, HTTPS connector validation, Free Only/BYOK controls and credential-token round-trip.

## Merge posture

- PR #9 docs synchronization: merged to main, squash commit `c66d236ac68924981f679d6ba1600b21e93ba74b`.
- PR #20 Build294: ready for review; push CI passed, PR run pending.
- PR #7 source migration: remains draft; exact-head CI and remaining security-review reconciliation are required.
- PRs #10–#18 remain a stacked feature chain; do not merge out of dependency order.
- No production signing, keystore mutation, paid-provider authorization or release publication occurred.
