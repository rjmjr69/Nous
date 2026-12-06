# NOUS parallel development handoff — December 6, 2026

## Current verified checkpoint
- Build275 (feature/build275-approval-ttl-coordination): full CI success, run #1070.
- Build276 (feature/build276-adaptive-signal-loom): full CI success, run #1071. Adaptive Signal Loom shell, responsive navigation and read-only route/context inspector. No new runtime dependency.
- Build273 follow-up hardening: run #1075 success. Pollinations Quest-only image key guard.
- Build274 dependency graph correction: run #1073 must be checked for final conclusion/artifact output before marking fully complete.
- Latest repository CI activity shows Build273 run #1075 completed successfully. Build276 run #1071 is complete and successful.

## Parallel workstreams started
1. Build277 — owner approval review UI (feature/build277-owner-approval-review-ui). Presentation-only; read-only tool runtime remains unchanged.
2. Build278 — route optimizer and tool registry hardening (security/build278-route-and-tool-registry-hardening). Current ci/ copies audited; canonical production source trace is a required gate.
3. Build279 — Living Interface prototype (design/build279-living-interface-prototype). Design-only, editable Figma frames and component mapping; no production UI changes.
4. Existing Build273/274 branches remain independent. Do not abandon them or merge them prematurely.

## Source-of-truth risk
The root README and Blueprint are not aligned: README contains a December 6 current engineering snapshot; NOUS_PROJECT_BLUEPRINT.md still starts with a December 3 Build222 snapshot. Treat README + latest build reports + current handoff as current; update Blueprint in a dedicated docs pass. The app's canonical source is still the Build178 ZIP plus overlays and scripts. The ci/ Kotlin files are review copies unless a source-to-overlay mapping proves otherwise.

## Required verification gates
- Inspect complete workflow jobs/artifacts, not only the top-level run conclusion.
- Keep Full/Lite build/test, CodeQL, lint, APK metadata and artifact upload evidence separate.
- Debug APKs are not release-signed builds and do not imply phone acceptance.
- Do not merge to main, release-sign, enable paid inference, or register consequential tools without separate explicit owner approval.
- Dropbox backups: GitHub Actions artifacts remain canonical until upload through the connected Dropbox integration is followed by fresh folder-list verification.

## Immediate parallel execution order
- Build277: implement safe presentation projection and owner-only review dialog, retaining fail-closed runtime.
- Build278: trace route/registry copies to canonical source, add pure policy/test changes, then integrate only via verified source patcher.
- Build279: create editable Figma phone/expanded/work screens and accessibility/reflow notes.
- Build273/274: verify remaining final run evidence and close only their own branch issues.
- Integration: create a branch matrix and source-path comparison; no main merge without owner approval.
