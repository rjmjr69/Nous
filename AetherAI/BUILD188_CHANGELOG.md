# Build188 / NOUS 1.10.142

## Main chat experience redesign
- Dedicated NOUS chat navigation with conversation history, new chat, full-screen, copy, export, and settings.
- Reworked empty state with NOUS identity, greeting, purpose line, and adaptive task shortcuts.
- Tested welcome rule: appears only for a zero-message conversation and disappears after the first message.
- Centered readable message widths, distinct user/assistant styling, assistant identity, and local response feedback controls.
- Retained Markdown, code actions, images, routing diagnostics, copy diagnostics, pinch zoom, voice, tools, attachments, Tips, and history.
- Composer remains pinned in the conversation layout with existing attachment, tools, voice, send, and stop behavior.
- No new runtime dependencies. Existing Compose stack retained pending compatibility-qualified dependency upgrade.

## Verification
- Automated tests cover empty-state transitions.
- Full CI build and full unit-test suite required before delivery.
- Device acceptance remains required for keyboard, scrolling, full-screen mode, and navigation.
