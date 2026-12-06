# Build295 — Welcome Workspace Dashboard

**Version:** 1.10.282 / versionCode 295  
**Base:** Build294 provider-intelligence branch

## User-facing changes
- Replaces the empty chat's text-only welcome with a compact workspace landing panel.
- Adds four direct actions: Research, Plan, Create and Tools.
- Research/Plan/Create seed useful prompts into the existing composer; they do not run tasks automatically.
- Adds a visible FREE-FIRST / OWNER CONTROLLED status cue.
- Keeps the welcome panel governed by the existing empty-idle-chat policy; it disappears once a conversation starts.
- Uses the existing adaptive theme colors, responsive column width, and scroll behavior.

## Preserved behavior and safety
- Existing chat composer, attachment, voice and tool handlers remain the action owners.
- Quick actions only prepare prompts; they do not send messages, execute tools, grant permissions, or authorize paid provider use.
- No guest privilege changes, external writes, background execution, or new Android permissions.
- Build294 strict-privacy/provider routing and response-only pinch zoom remain in the base.

## Validation
Fresh Full/Lite unit tests, Android Lint, debug APK assembly, metadata, source archive and diagnostics are required for this candidate. Physical-device review is still required for compact phone layout, accessibility, touch targets, and welcome-state transitions.
