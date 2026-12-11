# Build324 — Signal Loom Work Center accessibility semantics

Version: 1.10.311 / versionCode 324

## Changes
- Marks the primary Work Center headline as a semantic heading for screen readers.
- Merges quick-access card descendants into one labeled actionable control while retaining button role and click action.
- Exposes overview metrics as one meaningful label/value announcement (for example, “Active tasks: 2”).
- Adds Compose/Robolectric tests for heading semantics, all four quick-access actions, 48dp minimum touch targets, metric announcements and unresolved-outcome review access.

## Scope
Accessibility and test coverage only. No navigation destinations, permissions, provider behavior, network calls, agent execution, owner authorization, background work, or paid behavior changed.

## Validation
Exact-head PR CI #2254 passed Full/Lite tests, Android Lint, debug APK assembly and source archive. Physical TalkBack, font scaling, keyboard and split-screen acceptance remains separate. Physical TalkBack, font scaling, keyboard and split-screen acceptance remains a separate owner-device test.
