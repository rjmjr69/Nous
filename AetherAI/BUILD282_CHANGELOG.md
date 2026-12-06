# Build282 — Signal Loom compact navigation

Target: versionCode 282 / versionName 1.10.239.

## Changes
- Four primary compact-navigation destinations: Chat, Tasks, Research and Tools.
- Explore and History remain reachable through a More overflow menu.
- Adaptive rail and drawer continue to expose all six destinations.
- Added a host-independent navigation policy so the visible destinations and overflow selection can be regression-tested without rendering the full activity.
- No permission, provider-routing, billing or task-execution behavior is changed.

## Acceptance
- Full/Lite unit tests, Android Lint and APK assembly: pending workflow #1198.
- Manual checks still required: small phone width, landscape, keyboard-open state, adaptive rail/drawer, TalkBack labels, and Explore/History navigation from More.
