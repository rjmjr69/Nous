# Build296 — Welcome Workspace and Signal Loom integration

Target: version 1.10.283 / versionCode 296.

## Added
- Adaptive empty-chat Welcome Workspace replacing the text-only idle greeting with Research, Plan, Create and Tools cards.
- Prompt cards prefill the existing composer only; they do not submit messages or execute tools.
- Tools card opens existing shortcut UI.
- FREE-FIRST / OWNER CONTROLLED status cue.
- Responsive compact layout: one-column cards below 360 dp, two-column cards at wider widths.
- Accessible action-card semantics and descriptive labels.
- Integrated Signal Loom Work Center into the owner Tasks destination.
- Work Center shows actual provider/model attribution, routing mode, Free Only, ZDR-requested status, task/approval/note counts and recent task checkpoints from host state.
- Work Center quick actions navigate to Chat, Tasks, Research and Settings/Model Manager.
- Task history and approval/notes UI now include a route back to Work Center overview.
- Guest sessions do not see owner-only Work Center or its private counts/notes.

## Preserved
- Assistant-response-only pinch zoom from Build287/294; user messages and app chrome remain unaffected.
- Owner approvals, encrypted private notes and explicit action authorization from Build294.
- OpenRouter strict-privacy request constraints and account-level ZDR-only caveat.
- Free Only default and no automatic paid fallback.
- Penpot read-only bridge and Build285 navigation/model/image work.

## Validation
- Full/Lite tests, Android Lint, APK assembly and artifact checks pending.
- Phone acceptance pending: empty-chat first launch, first-message dismissal, 320/360/393 dp widths, split-screen, text scaling, TalkBack, Work Center navigation, guest-mode isolation and response-only pinch zoom.

## Integration notes
- Build296 combines the Build295 Work Center foundation with the selective Build296 Welcome Workspace from PR #28.
- The PR #28 branch is not merged as-is because it regresses response-only zoom to whole-chat zoom. Only the welcome composables are ported, with adaptive layout and accessibility improvements.
