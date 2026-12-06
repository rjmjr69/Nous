# NOUS Build 179

- Refactored the Chat tab into a separate Compose function to reduce the oversized generated lambda in NousApp().
- Preserved the existing chat UI, message actions, attachments, voice controls, shortcut panels, and composer behavior.
- Kept application ID com.aetherai.app unchanged.
- This is an initial structural refactor; the CI build and unit tests must pass before the APK is considered ready.
