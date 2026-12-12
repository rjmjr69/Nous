# Build370 — fail-closed SecureKeyVault read and recovery semantics

**Branch:** `security/build370-vault-read-fail-closed`  
**Base:** `df31d810cff13178ae3494082b215d747e786321`  
**Scope:** credential vault failure handling, startup safety gate, regression tests and documentation. No new permission, dependency, provider, app version or release signing change.

## Finding

The previous `SecureKeyVault.loadProviderKeys` and `loadLinkedAccountsJson` paths converted Keystore initialization or AEAD decryption failures into empty/default values. That made “no credentials configured” indistinguishable from “existing encrypted credentials cannot currently be opened.” Startup could then enter automatic restore because the resulting key map appeared empty. A later save could replace unreadable ciphertext.

## Changes

- Keystore/AEAD initialization failures now raise a typed `SecureVaultReadException`; an empty vault is returned only when no encrypted or legacy credential data exists.
- Existing provider-key and linked-account ciphertext is authenticated and decoded strictly. Authentication, Base64 or JSON failures are surfaced; they are never treated as an empty map/object and are never silently replaced.
- Save paths verify existing encrypted blobs are readable before overwriting them.
- Legacy plaintext migration runs only after the data is successfully read and new encrypted state has been committed and verified; legacy values remain intact on failure.
- App startup displays a generic owner-facing warning and pauses automatic backup restore if credential reads fail. It does not expose credential values or exception internals.
- Added Robolectric/JUnit regression tests for AEAD failure, malformed authenticated payloads and valid decode behavior.

## Acceptance

- Full/Lite unit tests, Android Lint, R8 and APK size budgets.
- Verify first-run empty vault remains valid.
- Verify unreadable ciphertext remains byte-for-byte unchanged after load and attempted save.
- Verify legacy migration removes plaintext only after encrypted write/read-back succeeds.
- Verify startup does not auto-restore over unreadable existing credentials.
- Physical ARM64 validation for Keystore invalidation, device lock/unlock, reboot and restore recovery.

## Migration ordering correction (final write path)

The first Build370 draft removed legacy plaintext in the same SharedPreferences commit that wrote the encrypted blob. That ordering could still lose the recovery copy if a later authenticated read-back failed. The final implementation now:

1. Writes the new ciphertext while leaving legacy keys intact.
2. Reads and authenticates the ciphertext directly through the same AEAD and compares the decoded payload with the intended credential map/account JSON.
3. Removes legacy plaintext only in a separate commit after successful read-back verification.

This avoids recursive migration reads and preserves the legacy recovery values if encryption, persistence, authentication or payload comparison fails. The exact-head Full/Lite CI run is required to validate this final revision.
