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

## Validation requirements

- Exact-head Full/Lite unit tests, lint and APK assembly.
- Process-death/no-replay validation.
- Docs hygiene and Agent Continuity.
- Release workflow validation and supply-chain checks.
- Independent review and Galaxy S23 acceptance remain separate gates.

## Release and installation safety

- CI debug artifacts are test variants, not production releases; releaseSigned=false unless an owner-approved signing workflow explicitly supplies the production keystore.
- Debug variants use the .test application ID suffix so they can be installed alongside the owner-tested Build380 package. Do not uninstall or replace Build380.
- No production signing, release publication, secrets, repository settings, or device installation changes were performed by this change.
