# NOUS automatic Dropbox build archive

Date: 2026-12-05

## Status

The dedicated branch `feature/dropbox-build-archive` adds a post-build Dropbox archive step to `.github/workflows/build.yml`. It preserves GitHub Actions artifacts as the primary build record and independently copies successful build outputs into the existing Dropbox structure.

The workflow uploads:
- Full + Lite debug APK bundle to `/NOUS/Builds/APK/`
- Matching patched source ZIP to `/NOUS/Builds/Source-Archives/`
- Diagnostics and test reports ZIP to `/NOUS/Builds/Diagnostics/`

Names include app version, Build number, and GitHub run number to avoid collisions. Dropbox upload uses `mode=add` with autorename enabled. Dropbox publishing is non-blocking: a Dropbox outage or missing credentials must not invalidate an otherwise successful Android build. The GitHub Actions artifacts remain available as fallback.

## Required one-time owner setup

The workflow uses Dropbox OAuth refresh-token flow; do not use a short-lived access token as a permanent secret.

1. Create a Dropbox API app in the Dropbox App Console with **Scoped access** and the appropriate account/team access type.
2. Enable only the `files.content.write` scope needed to upload build archives. The app may also require the basic account scope for the OAuth authorization flow, depending on the console's current configuration.
3. Complete OAuth authorization with offline access (`token_access_type=offline`) to obtain an app key, app secret, and refresh token.
4. In GitHub repository Settings → Secrets and variables → Actions, add:
   - `DROPBOX_APP_KEY`
   - `DROPBOX_APP_SECRET`
   - `DROPBOX_REFRESH_TOKEN`
5. Never commit these values, put them in source files, or paste them into ChatGPT.
6. Rerun the latest successful build workflow after the secrets are configured, or wait for the next successful build.

## Verification

A successful publishing step prints the Dropbox paths and byte sizes returned by Dropbox. If credentials are absent, the workflow emits a warning and records `not_configured`; this is an intentional safe fallback, not a successful Dropbox upload.

The Dropbox folders must already exist:
- `/NOUS/Builds/APK`
- `/NOUS/Builds/Source-Archives`
- `/NOUS/Builds/Diagnostics`

Current account inspection confirmed those folders exist. Latest inspected Dropbox APK uploads were Build235 and earlier (December 4, 2026); Build268 had not yet been copied.

## Security and rollback

The refresh token and app secret are GitHub Actions secrets and are never written to build artifacts or logs. The workflow obtains a short-lived access token at runtime and does not print it. The uploader is only invoked after the APK build and tests succeed. It does not delete or overwrite older Dropbox archives.

To reverse a particular upload, separately confirm the exact Dropbox file path and delete only that file through Dropbox. GitHub Actions artifacts remain independent.
