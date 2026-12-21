# NOUS development APK signing

NOUS debug APKs use isolated test package IDs so they can be installed beside the owner-tested Build380 installation. To make future CI test APKs updateable without uninstalling the test app, configure a **separate owner-controlled development keystore**. Do not reuse the production release key or attempt to extract the Build380 private key.

## GitHub Actions secrets

Create a PKCS#12 keystore and add these repository Actions secrets:

- `NOUS_DEV_KEYSTORE_BASE64` — base64 encoding of the complete `.p12` file. The build and release-preview workflows use this same exact secret name.
- `NOUS_DEV_SIGNING_STORE_PASSWORD` — keystore password.
- `NOUS_DEV_SIGNING_KEY_ALIAS` — alias of the signing key.
- `NOUS_DEV_SIGNING_KEY_PASSWORD` — private-key password.

Example generation on a machine with Java's `keytool`:

```bash
keytool -genkeypair -v \
  -keystore nous-dev-test.p12 \
  -storetype PKCS12 \
  -keyalg RSA -keysize 3072 \
  -validity 10000 \
  -alias nous-dev-test
base64 -w0 nous-dev-test.p12
```

Use the generated base64 output only as the GitHub secret value. Keep the `.p12` file and passwords private; never commit them, paste them into chat, or place them in a public artifact. Store a secure offline backup under owner control.

## CI behavior

- When all four secrets are present, CI materializes the keystore under the ephemeral runner's temporary directory, validates the alias, and passes the signing settings to Gradle.
- APK metadata records the actual signer certificate details for verification.
- When the keystore secret is absent, CI falls back to the default Android debug signer and marks the APK as **ephemeral / not repeatable across runners**. That artifact can be installed for a one-off test, but a later runner may not be able to update it in place.
- The development key signs only debug/test APKs with the `.test` package suffix. It does not change release package IDs or production signing.
