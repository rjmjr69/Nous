
## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# Build293 Integration Plan — OpenRouter Privacy + Response-only Zoom

**Date:** December 6, 2026  
**Implementation branch:** feature/build293-openrouter-privacy-response-zoom  
**Draft PR:** https://github.com/rjmjr69/Nous/pull/18  
**Base:** feature/build292-openrouter-privacy-routing  
**Version:** 1.10.280 / versionCode 293

## Goal

Combine the Build292 OpenRouter strict-privacy provider baseline with the already-developed Build287 response-only pinch zoom behavior, without changing provider policy or widening zoom to the entire chat/app.

## Scope

- Preserve Build292 Smart/Fastest routing, Free Only endpoint restrictions, ZDR/data-collection-deny request constraints, attribution and diagnostics.
- Add independent saveable pinch-zoom state to each assistant response.
- Clamp response zoom to 0.8x–2.4x; double-tap resets only the selected assistant response to 1.0x.
- Keep user messages, composer, controls, navigation and app chrome unaffected by pinch zoom.
- Preserve image-preview gesture handling, one-finger scrolling and text selection.
- Keep the existing appearance text scale as a baseline multiplier.
- Add unit tests for zoom bounds, invalid inputs and safe defaults.

## Explicit non-goals

- Does not merge Build289/291 encrypted private-note capabilities.
- Does not add new external tools, permissions, network endpoints or background execution.
- Does not change paid-provider authorization, budget checks, Free Only defaults or fallback behavior.
- Does not authorize release signing or merge.

## Implementation sequence

1. Add tests for bounded response scale and invalid values.
2. Implement pure ChatScreenPolicy scaling function.
3. Add assistant-only gesture handling to MessageBubble, keyed by message ID.
4. Bump version to 1.10.280 / 293 and record changelog.
5. Run exact-head CI: Full/Lite unit tests, Lint, debug APK assembly, source archive, diagnostics.
6. Review diff and CI artifacts; then request phone acceptance for pinch, reset, text selection and scrolling.

## Acceptance / stop conditions

- No gesture scaling on user message, composer or app chrome.
- One-finger scroll and text selection remain available.
- Image preview zoom remains intact.
- Every zoom result is finite and clamped to 0.8x–2.4x.
- Full/Lite CI passes on the exact PR head.
- Any conflict with existing Build292 provider/privacy behavior blocks integration until resolved.

## Current state

The tests, policy function, Compose gesture handler, Build293 version bump and changelog have been committed to the Build293 branch. CI run #1438 is queued/in progress; no pass is claimed yet. Phone acceptance remains outstanding.
