# Build191 / NOUS 1.10.145

## Chat interface correction
- Retains the Build188 top navigation, scrollable conversation, contextual message actions, Markdown/code/image rendering, and pinned composer.
- Replaces the crowded welcome shortcut grid with a clean centered empty-chat greeting.
- Keeps the welcome greeting visible only for an idle conversation with zero messages; the existing ChatScreenPolicy remains the single source of truth.
- Keeps the composer consistent before and after the first message.
- Adds a dedicated attachment menu for photos/images and documents/files.
- Hides the old bottom navigation row while in Chat; Explore and Phone Tools remain accessible from the chat top-bar menu, while non-chat screens retain bottom navigation.
- Preserves the Build186 conversation-only pinch zoom and Build187 quota-aware Gemini diagnostics/copy behavior.
- Defers owner PIN and temporary guest-access changes until the core chat experience is accepted.
- No new runtime dependencies.

## Verification
- Full CI compilation and unit tests required before delivery.
- Device acceptance remains required for composer/keyboard behavior, attachment selection, navigation, and first-message transition.
