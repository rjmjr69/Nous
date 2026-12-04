# NOUS Phone-Only Acceptance Checklist — December 4, 2026

**Purpose:** Prepare owner acceptance on the target Android phone after CI artifacts are available. This is a checklist, not a release declaration.

## Safety before installing

- [ ] Keep the currently installed NOUS app and its data until you have exported or otherwise verified a backup.
- [ ] Download the Build238 APK artifact from [run #816](https://github.com/rjmjr69/Nous/actions/runs/47432246321), artifact `15895765539`, and extract the ZIP on the phone.
- [ ] Verify the Full APK SHA-256 is `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`.
- [ ] Verify the Lite APK SHA-256 is `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`.
- [ ] Both are debug builds. Do not treat them as production release packages.
- [ ] If Android reports a signature conflict when installing Full over an existing NOUS app, stop. Do not uninstall the existing app or clear its data to force installation.

## Install Lite first (separate package)

Lite uses application ID `com.aetherai.app.lite`; Full retains `com.aetherai.app`.

- [ ] Install `NOUS-v1.10.192-lite-debug.apk` first. Android may ask the selected browser/file manager to allow this one-time install.
- [ ] Confirm Lite opens and reports that the full local runtime is required for on-device inference.
- [ ] Confirm the app can use an eligible cloud provider when network access is available.
- [ ] Keep Free Only enabled and paid API authorization disabled.
- [ ] Create a clearly identifiable test conversation in Lite.

## Install Full and verify isolation

- [ ] Install `NOUS-v1.10.192-full-debug.apk` only after the existing app's data and signing compatibility are understood.
- [ ] Confirm Full opens with the existing application identity `com.aetherai.app`.
- [ ] Create a different test conversation in Full.
- [ ] Confirm the Full-only conversation does not appear in Lite and the Lite-only conversation does not appear in Full.
- [ ] Confirm both apps can remain installed side-by-side.
- [ ] Uninstall Lite only after testing and confirm Full remains installed with its data intact. Do not uninstall Full during this test.

## Full local inference

- [ ] Ensure a compatible local model is already downloaded while network access is available.
- [ ] Enable airplane mode.
- [ ] Start a new conversation in Full and select the local on-device provider.
- [ ] Confirm a response is produced without network access.
- [ ] Confirm the UI reports the actual active backend (NPU/GPU/CPU) rather than a guessed provider label.
- [ ] Re-enable network access afterward.

If local inference fails, record the visible error and diagnostics; do not delete model files or app data to troubleshoot.

## Backup and restore safety (Build236)

Use only disposable test data for initial acceptance.

- [ ] Export a portable backup and retain the original copy outside the app.
- [ ] Confirm the backup is authenticated and import rejects a modified/tampered copy.
- [ ] Restore a backup containing a small test conversation and test preferences.
- [ ] Confirm the expected conversations and preferences are present after restore.
- [ ] Do not deliberately kill the app during a restore on the only copy of important data. The interruption-recovery and Keystore-invalidation tests need a disposable profile or a separate backup copy.
- [ ] Record any restore warning or recovery message exactly as shown.

## OpenRouter Free Only and BYOK

- [ ] Keep paid API authorization disabled.
- [ ] Verify in the OpenRouter workspace that every active BYOK credential excludes the NOUS API-key SHA-256 hash through `allowed_api_key_hashes`, or leave the NOUS BYOK confirmation disabled.
- [ ] The app's confirmation expires after 15 minutes and is not remote proof of workspace configuration.
- [ ] Confirm OpenRouter is excluded from Free Only routing when the attestation is absent or expired.
- [ ] Confirm changing the NOUS API key invalidates the attestation and quota cache.

## Build239 quota behavior (after its CI run passes)

- [ ] Open OpenRouter settings and confirm the daily free-model quota is shown only after a fresh key-status check.
- [ ] Confirm stale or unavailable quota status blocks `:free` variants rather than guessing.
- [ ] Confirm account-level quota exhaustion does not rotate through other OpenRouter models.
- [ ] Confirm fallback may use another independently eligible free provider, never a paid provider.
- [ ] Do not deliberately exhaust a real account quota just to test the limit; CI tests cover that behavior.

## What to send back

A short report is enough:

- Android version and phone model
- Which APK installed successfully (Full, Lite, or both)
- Any exact install error
- Whether Lite and Full data stayed separate
- Whether Full local inference worked offline
- Any backup/restore warning
- Any OpenRouter quota or routing message

Do not send API keys, passwords, keystore files, recovery phrases, or other secrets.
