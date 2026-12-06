# Build295 GUI Design — Signal Loom Work Center

## Goal

Create a clear, modern landing surface for work in progress without displacing Chat as the primary interaction. The Work Center is an overview and launchpad, not a second chat screen.

## Layout behavior

- Compact local width (<600 dp): one vertical column, comfortable touch targets and short descriptions.
- Wide local width (>=600 dp): overview and live route cards side by side; quick access in a compact row.
- Decisions use the component's available width, not the physical device display. This supports split-screen and nested panes.
- All content is vertically scrollable; no fixed-height dashboard that clips on small phones.

## Information hierarchy

1. Workspace title and purpose.
2. Today at a glance: active tasks, pending approvals, private notes.
3. Live model route: actual provider, actual model ID, routing mode, Free Only and strict privacy.
4. Quick access: New chat, Tasks, Research, Models.
5. Owner control: pending approvals first, explicit review action, no bulk approval.
6. Recent activity with a meaningful empty state.

## Trust and data rules

- All counts, route labels and recent activity are supplied by app state.
- Missing provider/model attribution remains “Not reported yet”; never infer it from requested settings.
- No approval action is triggered by a card tap other than opening the review center.
- Private notes are identified as encrypted and owner-only.
- This screen does not create, edit or delete notes; it is navigation and status only.
- Guest mode must not display owner-only counts or note titles. The host must supply a guest-safe snapshot or hide the owner-control section.

## Next integration step

Wire the screen into the existing Tasks/Work Center destination after Build295 CI passes. The existing navigation is still defined in MainActivity; avoid a large rewrite. Keep Chat as the default and preserve the empty-chat welcome behavior. Do not add a new permanent top-level tab until navigation review confirms the destination is not redundant.

## Acceptance

- Compact phone: no horizontal overflow, all quick actions reachable, owner approvals easy to spot.
- Wide/split-screen: overview and live route remain balanced; content does not stretch into unreadable line lengths.
- Accessibility: screen-reader labels, logical traversal, scalable text, minimum touch target and high contrast.
- State: zero counts and missing route information render honestly; no fake activity.
- Security: guest snapshot contains no owner private data.
