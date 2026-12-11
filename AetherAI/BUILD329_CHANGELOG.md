# Build329 changelog — 1.10.316 (versionCode 329)

## Signal Loom Work Center compact-height owner-attention priority

- Uses the app window's available height, not device model or physical screen size.
- Treats compact height as less than 480dp, aligned with Android's compact-height window-size breakpoint.
- When unresolved consequential outcomes or pending owner approvals exist, moves the existing Owner Control section directly below the Work Center heading on compact-height windows.
- Keeps the normal section order when the window is at least 480dp high or no owner attention is pending.
- Reuses the existing owner-session-redacted snapshot and exact navigation callbacks; no new data source or action is introduced.
- Adds policy boundary tests and Compose/Robolectric tests for priority order and the no-attention default order.
- No new dependencies, permissions, provider behavior, network access, background work or agent execution behavior.
