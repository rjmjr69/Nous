# Build295 — Signal Loom Work Center foundation

Target: versionCode 295 / versionName 1.10.282 (prototype branch; not yet integrated into the release candidate).

## Added
- New stateless, reusable `SignalLoomWorkCenter` Compose surface.
- Host-supplied snapshot for active tasks, pending owner approvals, encrypted private notes, actual provider/model attribution, routing mode, Free Only and strict-privacy state, and recent activity.
- Adaptive local-width layout: compact one-column composition below 600 dp; two-column overview/route composition at 600 dp and above.
- Quick-access actions for New Chat, Tasks, Research and Model Manager.
- Owner-control section highlights pending approvals and provides a clear review action; empty state explains that approval-gated work waits for the owner.
- Private-note count and recent activity use only host-supplied data; no invented or fabricated status.
- Accessibility semantics on the approval summary and quick-access cards.

## Scope and integration
- This is a reviewable UI foundation, not yet wired into the existing MainActivity tab navigation.
- It is based on the Build285 integration branch and intentionally does not alter the large MainActivity file.
- Integration into the Tasks/Work Center navigation requires a separate, small host wiring change after CI review.

## Validation
- Source branch synchronized with the validated Build285/mainline base after PR #22's Penpot preservation update.
- Unit tests cover compact/wide width breakpoints at 393, 599 and 600+ dp.
- Full/Lite CI, Android Lint and APK assembly pending.
- Physical phone and split-screen acceptance pending.

## Design research
- Uses local component width rather than physical device width so split-screen and supporting panes can adapt independently.
- Keeps data state hoisted and passes a complete snapshot into a stateless composable.
- Reference: Android Developers, Adaptive do's and don'ts: https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts?hl=en
- Reference: Android Developers, Support different display sizes: https://developer.android.com/develop/adaptive-apps/guides/support-different-display-sizes?authuser=0

## Version alignment
The mainline Gradle version is now aligned to this milestone: versionName `1.10.282`, versionCode `295`. Earlier feature-branch validation used the same version, while the mainline baseline still carried the Build285 version; this follow-up corrects that metadata without changing runtime behavior.
