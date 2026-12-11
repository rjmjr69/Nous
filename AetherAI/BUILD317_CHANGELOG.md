# Build317 mainline port of Build307 — Tasks to Work Center navigation shortcut

**Version:** 1.10.304  
**Version code:** 307  
**Base:** Build306 agent dispatch enforcement

## GUI change

- Adds an optional Work Center overview shortcut at the top of the Tasks screen.
- The shortcut is shown only when the host supplies an onOpenWorkCenter callback.
- MainActivity wires the callback through the existing navigateToTab("Work Center") navigation policy.
- Existing task history, owner approvals, private notes, task inbox and cancellation behavior remain unchanged.
- No automatic task execution, auto-send, approval grant, provider selection or external-write behavior is introduced.

## Accessibility and layout

- Uses the existing full-width Material 3 OutlinedButton, preserving native semantics and touch target behavior.
- The action remains optional for previews/other hosts that do not provide a Work Center route.

## Validation

- Fresh Build317 mainline port of Build307 Full/Lite tests, Android Lint and debug APK assembly pending.
- Physical phone acceptance pending.

## Safety

No new permissions, provider access, paid API behavior, background execution, automatic retry, auto-resume or release signing.
