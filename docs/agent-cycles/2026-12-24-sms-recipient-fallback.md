# SMS recipient fallback validation — 2026-12-24

## Problem
The SMS reply preparation flow prefers the live notification sender over the inbox address. Notification sender fields are often display names (for example, "Mom") rather than phone numbers. The previous fallback selected the first nonblank string, then normalized it; an invalid display name became an empty number and masked a valid numeric inbox address.

## Change
- Keep the reviewed live notification sender as the first-choice candidate when it is a valid phone number.
- Select the first candidate that passes `SmsActionDispatcher.normalizePhoneNumber`, in order: notification sender, inbox address, explicit target.
- Return an empty fallback when no candidate is a valid number, preserving the existing fail-closed behavior.

## Regression coverage
- Display name "Mom" falls through to a valid inbox number.
- Invalid notification and inbox values fall through to a valid explicit target.
- No valid candidate returns blank.

## Validation
- Branch: fix/sms-recipient-valid-fallback-20261224.
- Parent: PR #310 exact head 822d63012384ce1ed88b5c4440c3013b564b37a1.
- Exact-head Android Full/Lite, process-death, Docs and Agent Continuity checks are pending.
- This change does not alter notification-reply preference, SMS permission boundaries, or the system-composer-only send policy.

## Safety
NOUS still never sends SMS through SmsManager. It either uses an owner-confirmed notification reply action or opens the Android system composer with a validated number; opening the composer is not reported as sending.
