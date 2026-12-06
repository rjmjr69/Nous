# NOUS v1.10.94 — Build 140

## Security hardening

- Removed the embedded automatic-vault passphrase and disabled automatic backup mirroring unless an explicit user passphrase is supplied.
- Removed automatic decryption attempts using an APK-embedded passphrase. Restores now require the user-entered backup passphrase.
- Removed plaintext SharedPreferences fallback paths for provider keys and linked-account credentials. Secure storage failures now fail closed; legacy values are not loaded or migrated until Keystore-backed encryption is available.
- Removed Base64/plaintext connector-token fallback. Legacy unencrypted connector tokens are discarded and must be re-authorized; new tokens require Tink/Android Keystore encryption.
- Required HTTPS for newly configured connectors and at execution time, including previously stored connectors.
- Restricted read-only connector execution: HTTP POST and MCP `tools/call` are not permitted through the read-only path. MCP read-only discovery is limited to `tools/list`.
- Added a distinct approved-action execution path for non-read-only connectors. It requires a non-read-only connector and is invoked from the existing explicit approval UI.
- Removed hardcoded release-keystore passwords and cached-keystore fallback from both GitHub Actions workflows. Release builds now require all four signing secrets and fail closed if any are missing.
- Incremented Android version to versionCode 140 / versionName 1.10.94.

## Validation

- Both GitHub Actions YAML files parsed successfully with PyYAML.
- Changed Kotlin files passed basic delimiter-balance checks.
- Static searches found no remaining embedded auto-vault passphrase, hardcoded release password, or Base64 connector-token fallback.
- Gradle compilation and unit tests were not run: Gradle 8.9 could not be downloaded because this environment could not resolve `services.gradle.org`.

## Required repository configuration

Before a GitHub Actions release build, configure these repository Actions secrets:

- `SIGNING_KEYSTORE_BASE64`
- `SIGNING_STORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`

The signing keystore must be the same keystore used for the currently distributed app if users are expected to install this as an in-place update. Do not generate a new signing identity for an existing production app.

## Important behavior change

Build 140 no longer creates portable automatic vault backups using a built-in password. Users must explicitly export a backup with a passphrase they choose. Existing connector credentials that were stored as plaintext/Base64 are no longer accepted; users must reconnect those services so the token is re-stored securely.
