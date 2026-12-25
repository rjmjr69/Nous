# SMS recipient fallback validation — 2026-12-23

**Last reconciled:** 2026-12-24T15:32:59.000Z (UTC). **PR:** #317. **Branch:** `fix/sms-recipient-valid-fallback-20261224`. **Exact source head at reconciliation:** `65ee39f4c9bb3e16374e7ca44bfecd7ff3aa4d54`.

## Problem
The SMS reply preparation flow preferred the live notification sender over the inbox address. Notification sender fields can be display names (for example, "Mom") rather than phone numbers. The previous fallback selected the first nonblank string, then normalized it; an invalid display name became an empty number and masked a valid numeric inbox address.

## Change
- Keep the reviewed live notification sender as the first-choice candidate when it is a valid phone number.
- Select the first candidate that passes `SmsActionDispatcher.normalizePhoneNumber`, in order: notification sender, inbox address, explicit target.
- Return an empty fallback when no candidate is a valid number, preserving fail-closed behavior.

## Regression coverage
- Display name "Mom" falls through to a valid inbox number.
- Invalid notification and inbox values fall through to a valid explicit target.
- No valid candidate returns blank.

## Parent and branch synchronization
- PR #317 targets PR #310; its exact base SHA is `4a803cf1bdcb2651cacb5bb100fa7385678e6d35`, matching the current #310 head observed at reconciliation.
- PR #310 itself targets #210 from base SHA `bf58ac5eff380c2da5412e2352d3ba150400f8b5`; current #210 head is `21bc8767218881974f54a7e0cded1f83f88cdfd3`. The #310 parent branch still requires synchronization with current #210 before integration. This is not a reason to merge #210 or #310 without review.

## Exact-head validation
- Android Full/Lite unit tests, lint and APK assembly: `51492375430` — passed.
- Docs Hygiene: `51492375318` — passed.
- Agent Continuity: `51492375289` — passed.
- Process-death/no-replay: no exact-head run found.
- Release workflow validation / supply-chain: no exact-head run found.
- Independent review: none found.
- Debug artifact `17731618290` was downloaded and inspected. ZIP SHA-256: `2b6ac9f4c273dbdf5980c8613c81335020793eec24d6c41408cd38b50b76faa9`. Full APK SHA-256: `d7b550d9e670a46cac06bc2067406c12b0ec08ced2e1ffdb5b76657b8243c813`. Lite APK SHA-256: `9553cb63ddf858247f11ba23c88c72d41f67b1eeb8c8e7889ff5d6819422efd8`. Signing fingerprint and Build380 update compatibility are not verified.

## Safety
NOUS does not send SMS through SmsManager. It either uses an owner-confirmed notification reply action or opens the Android system composer with a validated number; opening the composer is not reported as sending. Debug APKs are not production releases. Do not uninstall or replace Build380.

## Next
1. Synchronize #310 with current #210 and rerun exact-head checks.
2. Obtain process-death/no-replay evidence and independent review for #317.
3. Keep physical-device acceptance separate; do not call CI a device test.
