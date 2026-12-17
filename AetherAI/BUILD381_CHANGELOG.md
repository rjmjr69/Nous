# Build381 — GUI redesign first implementation pass
**Date:** 2026-12-17  
**Base:** main at `6f70a8c2a7ccaeb24b012d4a715aa7434e0065fa`  
**Branch:** `feature/gui-redesign-20261217`  
**Status:** Implementation committed; CI and device visual acceptance pending.

## Owner-reported delivery failure

The owner confirmed Build380 showed no meaningful GUI difference beyond the assistant identity mark. Build380's small welcome/header and animation changes did not satisfy the approved Adaptive Flow redesign. This build is a separate, clean GUI-only branch from current main; it does not merge the divergent Build380 PR.

## Visible source changes in this pass

- Reworked the Chat top bar into a flatter, lighter hierarchy: NOUS eyebrow, current conversation title, one compact options control, and a subtle gradient separator. Removed the large framed/gradient logo block and decorative glints from this header.
- Rebuilt the empty-state welcome composition with a larger focal identity treatment, clearer headline hierarchy, and a more useful one-line explanation. The composer remains the primary action; no suggestion-card grid was added.
- Consolidated attachment and tools entry into one contextual plus menu in the composer. Photo, document and tools actions remain available; the composer no longer dedicates separate persistent controls to both attachment and tools.
- Collapsed provider route/attempt telemetry behind a deliberate “Route details” disclosure. Fallback status remains visible; detailed route/provider/token/cost/attempt information is retained when expanded.
- Preserved existing callbacks for new chat, history, Explore, phone tools, full-screen, copy/export, settings, guest access and lock.
- Bumped app version to `1.10.327`, versionCode `381`.

## Validation still required

- Exact-head Full/Lite compile, unit tests, lint, R8, APK assembly and size gates.
- Process-death/no-replay, docs hygiene and continuity gates.
- Verify composer menu paths, message route disclosure, long answers, TalkBack, font scale, dark/light and reduced-motion.
- Capture actual before/after app screenshots at identical viewport sizes; no screenshots are claimed by this source commit.
- Verify artifact commit, APK package/version/size/SHA-256 and owner Galaxy S23 installation.
- Owner visual acceptance is separate from CI success. Do not merge or claim the redesign complete before acceptance.

## Parallel work packages

Master GUI delivery: https://github.com/rjmjr69/Nous/issues/225

- Conversation surface: https://github.com/rjmjr69/Nous/issues/226
- Composer/voice/input: https://github.com/rjmjr69/Nous/issues/227
- Navigation/adaptive flow: https://github.com/rjmjr69/Nous/issues/228
- Motion/accessibility/visual QA: https://github.com/rjmjr69/Nous/issues/229

This pass starts the composer and conversation-surface implementation. Navigation, state-aware motion, adaptive layouts and full accessibility QA remain separate work packages.
