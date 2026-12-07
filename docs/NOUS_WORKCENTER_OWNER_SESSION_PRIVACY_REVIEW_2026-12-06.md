> **Combined validation checkpoint — December 6, 2026, 9:44 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; previous #1779/#1780 validated the Work Center-only head and are not final combined validation. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 added safe image-error diagnostics; latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874. Earlier #1813 passed redirect and prompt-path tests but does not validate the new diagnostic test. PR #46 #1776, PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined Build304 validation — December 6, 2026, 9:42 PM EST:** PR #52 now includes both Work Center owner-session privacy and PR #53's verified-step checkpoint fix. Combined head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0`, 8 ahead / 0 behind PR #46, Build 1.10.291 / code304. Exact-head push run #1861 is in progress. Earlier #1779/#1780 validated the Work Center-only head, not this combined head. Standalone PR #53 passed #1828/#1829; it remains open until the combined Build304 run passes, then it can be closed as included in #52.
> PR #46 current head passed #1776; PR #50 current head passed #1813; PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no feature merge or release signing.

---

> **Final CI checkpoint — December 6, 2026, 9:36 PM EST:** PR #53 final head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` passed both push #1828 and PR #1829. The verified-step checkpoint regression now passes; Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifacts succeeded. It is Build303 (1.10.290 / code303), stacked on PR #46—not Build304.
> PR #52 Build304 passed both #1779/#1780; PR #50 passed PR #1813; PR #46 passed #1776. Main remains Build285; no feature merge or release signing. All active PRs remain draft.

---

# Work Center owner-session privacy review — December 6, 2026

## Finding

The Work Center screen receives a host-owned snapshot containing task counts, pending approval counts, private-note counts, provider/model attribution, route mode and recent task titles/summaries. MainActivity clears cached owner state in a LaunchedEffect when owner lock or guest mode changes. Guest navigation is blocked by navigateToTab, and the effect clears state, but the screen's render input was not independently gated.

This creates an avoidable transition window in which previously cached owner information could remain present in the Work Center composition while asynchronous cleanup is pending. The correct boundary is synchronous and data-oriented: do not pass owner-scoped data to the screen unless the owner is unlocked and guest mode is false.

## Build304 correction

SignalLoomWorkCenterPolicy.forOwnerSession(snapshot, ownerUnlocked, guestMode) now returns the original snapshot only when ownerUnlocked && !guestMode; otherwise it returns a default empty SignalLoomWorkCenterSnapshot. MainActivity applies this policy at the call site. The helper is pure and independently testable.

The guard hides every field in the snapshot, not just notes and approval counts. That includes recent activity content and actual provider/model attribution. This is intentional: a Work Center frame displayed during a session transition should not reveal owner-specific work or the last route used by a private conversation.

## Defense in depth

- Navigation policy blocks guest navigation to tabs other than Chat.
- Existing LaunchedEffect cancels pending approvals and clears cached task/job/note lists on lock or guest activation.
- Build304 adds the synchronous rendering-boundary policy.
- Task execution and approval authority remain in the existing trusted app-owned runtime; the snapshot helper grants no execution capability.
- The model cannot grant itself approval or change owner/guest session state.

## Regression tests

- Guest mode with owner unlocked returns an empty snapshot.
- Owner locked with guest mode false returns an empty snapshot.
- Unlocked, non-guest owner retains the complete snapshot.

## Remaining device acceptance

Test with the Work Center already selected while locking the owner, switching to guest mode, and returning to the owner session. Populate recent activity, approvals and private notes before transition. Verify that no previous values flash, remain in accessibility focus, or return before owner authentication completes.

## Related official guidance

- Android adaptive layouts should respond to available app-window size, including split-screen and resized windows: https://developer.android.com/develop/adaptive-apps/guides/support-different-display-sizes
- Android recommends window-size-aware layout decisions and avoiding stretched controls on wide windows: https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts
- Compose accessibility semantics and headings: https://developer.android.com/develop/ui/compose/accessibility/semantics

## Status

PR #52 (Build304) is draft and stacked on PR #46. PR run #1780 and push run #1779 both passed on the exact head. No merge, release signing or physical-device acceptance is claimed.
