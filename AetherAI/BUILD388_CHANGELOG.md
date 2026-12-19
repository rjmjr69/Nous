# NOUS Build388 — compact composer and voice/input refinement

- Version: `1.10.334`
- Version code: `388`
- Branch: `feature/gui-redesign-20261217`
- Parent: Build387 / `1.10.333`

## GUI changes

- Consolidated the composer primary action: an empty composer presents Voice as the primary trailing action; a typed message or attachment presents Send; an active response presents Stop.
- Kept voice input available from the attachments/tools menu while text is being drafted.
- Kept Photos and images, Files and documents, Voice input, and Tools and shortcuts in the same contextual menu.
- Added explicit accessibility names for Send message, Voice input and Stop response.
- Added unit coverage for empty, text-only, attachment-only and combined composer states.
- No new dependencies, permissions, providers, routing behavior, or model-download behavior were introduced.
- The existing NOUS mark and welcome presentation remain in place; no assistant-face concept was selected or preempted.

## Required validation

- Exact-head Full/Lite unit tests, lint, R8, APK assembly and size gates.
- Process-death/no-replay, docs hygiene and continuity.
- Before/after captures for idle chat, active conversation, keyboard-open composer, attachment selection, voice entry, response-in-progress and More navigation.
- TalkBack labels/order, 48dp touch targets, font scaling, contrast and reduced-motion checks.
- Verify package IDs, version, file sizes, SHA-256, signing identity and provenance before distribution.
- Physical Galaxy S23 acceptance remains separate and mandatory.

No Build388 APK is claimed available or visually accepted until the exact-head workflows and owner-device checks complete.

- Follow-up guard: keep the contextual action menu visible in guest chat while the composer is enabled, so Voice input remains available even when Photos, Files and Tools are restricted. Added guest/disabled-state regression tests.
