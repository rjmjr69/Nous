# Build220 — Restore prompt lifecycle and main navigation

## Owner-approved behavior

1. The automatic restore prompt may appear only on the first launch after a fresh installation or app-version update, and only when a locked backup has actually been discovered.
2. The prompt is marked handled when the owner dismisses it, completes restore, or chooses Done. It must not reappear on ordinary launches of the same app version.
3. The encrypted backup payload remains available in memory for the Settings restore flow after the automatic prompt has been suppressed. Manual Restore remains owner-invoked and is not gated by the automatic-prompt marker.
4. A new app version can prompt once again when a locked backup is available.
5. The primary Chat, Research, Explore, History and Tools bottom navigation remains visible on the main Chat screen by default. It may be hidden while the keyboard is open, during guest sessions, or when the owner explicitly enables chat-focus mode.

## Source findings

- The startup Compose state previously initialized the full backup dialog directly from `initialLockedVaultJson != null`. The Activity attempts auto-restore whenever provider keys are empty or the app is considered fresh. A locked encrypted backup can therefore be rediscovered after a process restart and trigger the dialog again.
- The chat bottom bar previously required `selectedTab != "Chat"`, so it disappeared on the main screen by design.

## Implementation

- `RestorePromptPolicy` gates the automatic dialog by presence of a locked backup and a persisted handled-version marker.
- The marker is written on dialog dismissal/Done and after successful restore. A missing marker naturally handles both new installs and the first update launch after this behavior is introduced.
- The restore payload is not deleted merely because the automatic prompt was already shown; Settings can still open the manual restore dialog.
- Navigation visibility is no longer tied to leaving Chat; explicit focus mode, keyboard visibility and guest mode remain respected.

## Verification

- Unit tests cover fresh-install prompt, first launch after upgrade, suppression for the same version, re-prompt after the next update, no prompt without a locked backup and invalid version fail-closed behavior.
- Build220 CI must verify patch idempotency, Kotlin compilation, all unit tests, CodeQL, Android Lint and APK metadata.
- Physical-device acceptance remains required: first install, update, dismiss/restore, fully exit and relaunch repeatedly, open manual Restore from Settings, and navigate Chat/Research/Explore/History/Tools.
undefined