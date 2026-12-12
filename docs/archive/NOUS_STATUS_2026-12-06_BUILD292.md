
## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# NOUS Status — December 6, 2026 (Build292)

**Repository:** https://github.com/rjmjr69/Nous  
**Latest documented build:** 1.10.279 / versionCode 292  
**Coordination:** main remains documentation-only; PR #9 carries the canonical documentation synchronization.

## Verified milestones

| Work | PR | Exact-head evidence | State |
|---|---:|---|---|
| Build280 committed source migration | #7 | Run #1429 succeeded on current head fd2a80e29edd0bd6b1ac41f73e4e63c58fd78c79 | Draft; review gates remain |
| Build286 approval review/security | #10 | Run #1345 succeeded on current head 75c4e534097307dc849b3237daa44b3bdc905f3e | Draft; device acceptance required |
| Build287 response-only zoom | #11 | Run #1352 succeeded on current head 14359c58520975159155817e57e1044da5fb5744 | Draft; phone acceptance required |
| Build288 approval inbox | #12 | Run #1353 succeeded on current head 5d596a75efc8296155da4ba3da399546daa53ef0 | Draft; device acceptance required |
| Build289 encrypted private notes | #13 | Run #1364; 574 Full + 574 Lite tests | Draft; phone acceptance required |
| Build290 OpenRouter routing | #14 | Run #1382; Full/Lite, lint, debug APKs, source, diagnostics | Draft; live request/device test required |
| Build291 chat-approved notes | #16 | Run #1381; Full/Lite, lint, debug APKs, source, diagnostics | Draft; phone acceptance required |
| Build292 strict privacy routing | #17 | Run #1410; Full/Lite, lint, debug APKs, source, diagnostics | Draft; live request/device test required |
| Penpot hardening | #15 | Run #43 passed build, plugin tests, bundle validation and guarded publication | Draft; Pages skipped (not enabled); current head needs recheck |

PR #7 follow-up review work: run #1411 passed backup/restore, v4 discovery, GCM size, loopback policy and source-verifier changes. Later review fixes are documented in PR #9; current PR head #1429 is successful. Remaining CodeRabbit findings still require explicit reconciliation before merge.

## Branch dependency graph

- Build286 is the security/approval integration base.
- Build287 (PR #11) continues Build286 with response-only pinch zoom.
- Build288 (PR #12) continues Build286 with the bounded approval inbox.
- Build289 (PR #13) continues Build288 with encrypted local notes.
- Build291 (PR #16) continues Build289 with chat-requested approved notes.
- Build290 (PR #14) is a sibling of Build289, continuing Build288 with OpenRouter adaptive routing and attribution.
- Build292 (PR #17) continues Build290 with opt-in strict privacy routing.
- Build289/290 and Build291/292 are not one combined source line. A combined baseline needs deliberate reconciliation and a fresh full CI run.

## Current gates

1. Finish PR #7 CodeRabbit review reconciliation and verify all exact-head checks; do not merge without owner approval.
2. Reconcile Build287 zoom with Build292 routing without losing either feature; current integration work is isolated in Build293.
3. Keep Build289/291 encrypted note behavior separately reviewable; do not assume it exists in Build292.
4. Run real OpenRouter requests to verify actual provider/model attribution, Smart/Fastest behavior, Free Only allowlists and strict-privacy no-relaxation.
5. Physical-device acceptance for zoom and encrypted notes.
6. Recheck PR #15 head and Pages deployment conditions.
7. Copy verified APK/source/diagnostics artifacts into Dropbox and verify checksums. Dropbox currently contains Build280 and older archives, not a complete Build289–292 artifact set.

## Non-negotiable safety rules

- Free Only remains the default; paid APIs require explicit owner authorization and fresh budget preflight.
- No automatic paid fallback, no credential exposure in chat/CI, and no secrets committed to Git.
- Model output is untrusted and cannot approve or authorize an action.
- Consequential writes require exact owner approval; guest sessions cannot execute owner actions.
- Strict privacy is an opt-in routing request, not a legal compliance guarantee.
- No merge, production signing, release or permission expansion without explicit owner approval.

## Next build

Build293 is an isolated integration candidate based on Build292. It ports Build287's assistant-response-only pinch zoom into the OpenRouter strict-privacy baseline, preserving user-message sizing, image preview gestures, one-finger scrolling and text selection. It must add regression tests before production changes and pass Full/Lite tests, lint and debug APK assembly. This does not yet integrate Build289/291 private notes.


## Build293 active development — PR #18

**Branch:** feature/build293-openrouter-privacy-response-zoom  
**Base:** feature/build292-openrouter-privacy-routing  
**Version:** 1.10.280 / versionCode 293  
**CI:** Run #1438 is currently in progress; no passing result is claimed.

Build293 carries Build292's OpenRouter strict-privacy routing into a candidate that also includes Build287's assistant-response-only pinch zoom. The implementation uses independent saveable state per assistant response, clamps zoom to 80%–240%, and double-tap resets the selected response. User-message size, composer, app chrome, one-finger scrolling, text selection and image-preview gestures are intended to remain unaffected. Regression tests cover zoom bounds and invalid inputs.

Build289/291 encrypted private-note functionality is not included in Build293 and remains on its own branch. This PR is draft only; no merge, release signing or paid-provider authorization has occurred. Physical-device acceptance remains required.
