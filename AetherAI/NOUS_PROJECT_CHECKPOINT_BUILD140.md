# NOUS Project Checkpoint — Build 140

- Project: NOUS Android Assistant (`com.aetherai.app`)
- Version: 1.10.94 (versionCode 140)
- Base: user-provided `NOUS-v1.10.93-Build139.zip`
- Purpose: security-first hardening before additional feature work.

## Files changed

- `app/src/main/java/com/aetherai/app/SecureKeyVault.kt`
- `app/src/main/java/com/aetherai/app/data/NousSkillPackEngine.kt`
- `app/src/main/java/com/aetherai/app/MainActivity.kt`
- `app/build.gradle.kts`
- `.github/workflows/build.yml`
- `AetherAI/.github/workflows/build.yml`

## Security decisions

1. No hardcoded backup password. Automatic mirroring with an empty passphrase is a no-op; restore only tries the explicitly entered passphrase.
2. No plaintext fallback for provider keys or linked account credentials. If Tink/Android Keystore is unavailable, secure saves fail and legacy values are not loaded/migrated.
3. No Base64/plaintext fallback for connector tokens. Legacy unencrypted tokens are removed on read and require reconnecting.
4. HTTPS enforced when adding connectors and at both read-only and approved execution time.
5. Read-only MCP path only permits `tools/list`; it cannot call `tools/call`. HTTP POST is blocked on read-only connectors.
6. Non-read-only connector actions use a separate execution function reached from the explicit approval UI.
7. Release workflow requires GitHub signing secrets and contains no hardcoded signing password or persistent cached-keystore fallback.

## Known limitations / next steps

- Android build and tests remain unverified because Gradle distribution download failed due unavailable DNS/network access to `services.gradle.org`.
- Verify the existing production signing keystore is used in GitHub secrets before publishing; a different signing key prevents in-place upgrades.
- Test encrypted backup export/import on two devices using the user-chosen passphrase.
- Test connector reauthorization after legacy token removal.
- Review whether connector `POST` requests in the approved action path have service-specific schemas and display exact arguments before approval; current generic query payload is intentionally not treated as read-only.
- Continue centralizing phone-control authorization and audit logging in a follow-up security pass.
