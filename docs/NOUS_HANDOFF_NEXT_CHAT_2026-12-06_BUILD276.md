# NOUS Build276 handoff — December 6, 2026

## Current position
This handoff continues from Build270–Build275 work. The last verified integrated baseline is Build272 (1.10.226 / code272), not a combined Build271–275 release candidate.

## Latest build status at handoff
- Build271 (1.10.225/code271): CI green on its isolated branch; semantic duplicate tool-call loop guard.
- Build272 (1.10.226/code272): CI green on its isolated branch; encrypted owner Task Inbox, wake-only worker, process-death recovery and explicit review-in-chat.
- Build273 (1.10.227/code273): current run #1064 failed in the patch script because the exact package declaration anchor for ImageGeneratorService was not found. The source file is present in the Build270 source archive; patcher should use a package-line regex/BOM-tolerant insertion, then rerun full CI. Do not report complete.
- Build274: CI-only Full/Lite dependency graph audit. Run #1066 was still running at the last poll, with CodeQL complete and Android Lint active. Recheck before claiming green.
- Build275 (1.10.228/code275): approval-grant lifetime patch/validator passed, but run #1068 was cancelled before full Android build/tests completed. The patcher was corrected to preserve the 1s–120s grant TTL bounds; re-trigger CI and inspect.
- Build276 (1.10.230/code276): new branch `feature/build276-adaptive-signal-loom`, based on Build272. Source patch, validator and workflow integration are committed. Recheck CI run before claiming validation.

## New GUI milestone — Signal Loom
Existing Figma concept file key: `hTohsme2uru1kP5M3vDXxP`.
- New editable frame `9:48`, “08 — Signal Loom / Expanded Workspace”, 1440x960.
- New responsive behavior notes frame `9:121`.
- Visual direction: permanent navigation drawer, focused conversation, contextual route/task inspector, owner controls always visible.
- The screenshot was reviewed and navigation contrast/text wrapping corrected.
- Design proposal only; not a production build. Do not claim Android implementation complete until Build276 CI passes and device testing occurs.

## Build276 implementation
- Pure `NousAdaptiveWindowLayoutPolicy`: compact bottom bar; medium navigation rail; expanded permanent drawer; large-window context inspector.
- Uses current app-window width/height and responds to configuration changes.
- Inspector separates last actual serving provider/model from selected primary provider/model.
- Shows route mode, planned order, eligible count, failover, Free Only and automatic fallback.
- Owner task inbox shortcut; copy diagnostics contains only route metadata and selected settings.
- Reuses existing Compose Material 3; no new dependency.
- Guest mode remains restricted; inspector is read-only.
- Tests cover 599/600, 839/840, 1199/1200, compact height and inspector height.

## Next actions
1. Poll Build274 run #1066; capture its dependency comparison and APK Analyzer report.
2. Fix Build273 package import insertion robustly, then run end-to-end CI.
3. Re-run Build275 after confirming its TTL upper-bound validator.
4. Poll Build276 CI; fix compile/test issues on its feature branch only.
5. Continue parallel Build277 research: route transparency and actual-model metadata audit across every provider/fallback path; ensure no stale selected model is reported as the actual serving model.
6. Prepare integration candidate only after the separate branch results are green; do not merge to main without explicit approval.
7. Keep app size first: no new runtime libraries, use Android APIs and existing Compose components, compare Full/Lite and optimized unsigned release-like outputs.
8. Continue phone-friendly owner testing instructions. No signing-key or secret changes without explicit request.

## Safety and project boundaries
- Paid providers remain opt-in only.
- No consequential action is enabled by owner approval UX spec alone.
- Dropbox backup uses the connected Dropbox integration, then a fresh listing and exact file-size verification.
- Do not download executable code dynamically.
- Do not release-sign, merge to main, or claim a feature is shipped based only on source patch validation.
