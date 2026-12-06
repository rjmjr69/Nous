# Build189 / NOUS 1.10.143

## Owner security foundation
- Added first-run owner PIN registration (6–12 digits) and mandatory owner verification on every app launch.
- PIN and recovery-code verifiers use HMAC-SHA256 with a non-exportable Android Keystore key; plaintext PINs are never stored or sent to providers.
- Added a one-time recovery code, recovery-based PIN rotation, constant-time verifier comparison, and escalating failed-attempt lockouts.
- Locks the app when the activity leaves the foreground and offers a manual Lock NOUS action from chat and other top-level tabs.
- Applies Android FLAG_SECURE while locked to protect the owner gate from screenshots and recents previews.
- Phone command execution now requires an active owner session, including calls that originate outside the visible chat UI.
- No new runtime dependencies.

## Verification
- Unit tests cover PIN policy, lockout escalation, and session expiry.
- Full CI build and test suite required.
- Guest access is not yet included in this build; it is the next security milestone and must be time-limited, chat-only, non-persistent, and unable to access owner settings/history/keys/memory/actions.
