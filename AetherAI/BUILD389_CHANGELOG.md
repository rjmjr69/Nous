# Build389 — Conversation-bound reply updates

**Version:** 1.10.335  
**Version code:** 389  
**Date:** 2026-12-18  
**Workstream:** PR #230 — feature/gui-redesign-20261217

## Change

Prevent asynchronous model response callbacks from writing into the wrong conversation after the owner navigates away.

- Bind streaming text, progress updates and tool-outcome updates to the conversation ID captured when the request starts.
- Discard callbacks whose request conversation is no longer the active conversation.
- Recheck the conversation identity after the tool coordinator returns, before applying any remaining result state.
- Add a small pure policy helper and regression tests for matching, switched and blank conversation IDs.

## Scope and invariants

- No provider routing, model selection, paid/free policy, permissions, tool authorization or storage format changes.
- No changes to Build380's protected known-good fallback.
- This is a correctness fix for the existing conversation UI, not a new autonomy or background capability.

## Validation

- Source and tests committed; exact-head Android Full/Lite, lint, R8, APK size and process-death/no-replay validation are pending.
- No Build389 APK, SHA-256, signature or device acceptance is claimed until the corresponding exact-head artifact is retrieved and verified.


## 2026-12-19 — Assistant identity research

- Completed a cited research brief on avatar realism, attention guidance, reduced motion, accessible status/progress, Compose drawing performance and low-power animation.
- Recommendation: use an original geometric mark, static at idle, with a restrained state cue only during real work; provide a reduced-motion equivalent and truthful accessible status text.
- Research separates peer-reviewed avatar findings, conference evidence, platform standards and design inference; it does not prescribe a scientifically proven final shape.
- See [GUI_AVATAR_ACCESSIBILITY_RESEARCH.md](../../docs/GUI_AVATAR_ACCESSIBILITY_RESEARCH.md) for sources, confidence, limitations and Android acceptance criteria.
- This is design research only; no Android Compose implementation or APK inclusion is claimed by this research update.
