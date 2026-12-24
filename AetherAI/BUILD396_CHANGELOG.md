# Build396 — SMS recipient fallback and owner-safe dispatch

**Date:** 2026-12-23  
**Version:** 1.10.342  
**Version code:** 396  
**Integration base:** Build395 candidate from PR #310, with the recipient fallback correction from PR #317.

## SMS behavior

- SMS inbox access remains gated by the selected Android assistant role and the runtime READ_SMS grant.
- No SEND_SMS or RECEIVE_SMS permission is added; no SmsManager/direct-send path is introduced.
- When a user confirms an SMS reply, NOUS first attempts the original notification's RemoteInput reply action.
- If direct reply is unavailable or expired, NOUS may open the Android system SMS composer only with a verified normalized phone number. Opening a draft is never reported as sending a message.
- Recipient selection now evaluates notification sender, inbox address, then explicit target, selecting the first candidate accepted by normalizePhoneNumber. A contact/display name such as "Mom" can no longer mask a valid inbox phone number.
- The display name remains available for the confirmation label; it is never treated as a phone number.

## Regression coverage

- A valid numeric notification sender retains priority.
- A display-name notification sender falls back to a valid inbox address.
- An invalid inbox address falls back to a valid explicit target.
- If no candidate normalizes to a valid number, the result remains blank and the composer is not opened.

## Exact-head validation evidence — observed 2026-12-24T15:32:59.000Z

- Source head: `65ee39f4c9bb3e16374e7ca44bfecd7ff3aa4d54`.
- Android Full/Lite unit tests, lint and APK assembly: run `51492375430` — passed.
- Docs Hygiene: run `51492375318` — passed.
- Agent Continuity: run `51492375289` — passed.
- Exact-head process-death/no-replay run: not found.
- Exact-head release workflow validation / supply-chain evidence: not found.
- Independent review submission: none found.
- Debug artifact: `17731618290`; archive SHA-256 `2b6ac9f4c273dbdf5980c8613c81335020793eec24d6c41408cd38b50b76faa9`. Full APK SHA-256 `d7b550d9e670a46cac06bc2067406c12b0ec08ced2e1ffdb5b76657b8243c813`; Lite APK SHA-256 `9553cb63ddf858247f11ba23c88c72d41f67b1eeb8c8e7889ff5d6819422efd8`.
- Artifact inspection verified archive contents and per-APK hashes. Debug package suffix and version identity are from Gradle configuration; signing certificate fingerprint and Build380 update compatibility were not verified. Do not install over Build380.

## Remaining validation requirements

- Exact-head Full/Lite unit tests, lint and APK assembly.
- Process-death/no-replay validation.
- Docs hygiene and Agent Continuity.
- Release workflow validation and supply-chain checks.
- Independent review and Galaxy S23 acceptance remain separate gates.

## Release and installation safety

- CI debug artifacts are test variants, not production releases; releaseSigned=false unless an owner-approved signing workflow explicitly supplies the production keystore.
- Debug variants use the .test application ID suffix so they can be installed alongside the owner-tested Build380 package. Do not uninstall or replace Build380.
- No production signing, release publication, secrets, repository settings, or device installation changes were performed by this change.
