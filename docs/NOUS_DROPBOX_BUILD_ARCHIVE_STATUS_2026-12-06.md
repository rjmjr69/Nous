# Dropbox Build Archive — Verified Status and Diagnostic Plan
**Date:** December 6, 2026  
**Branch:** `feature/build269-penpot-hierarchy-inspection`

## Verified current result
Build269 CI run #1034 (run ID `47581642743`) completed successfully at commit `f97312349e4ef051413aad9ba58fb35f35994be7`. The Full/Lite debug APK, source archive and diagnostics artifacts were created in GitHub Actions.

The Dropbox step was **not a successful archive**. It is configured with `continue-on-error: true`, so its failure does not fail the Android build. The step's GitHub job summary therefore showed a green conclusion despite the Dropbox upload attempt failing.

Evidence:
- Job: `145867198075`
- Step 151: “Archive successful build to Dropbox” — displayed as completed/success because continue-on-error masks its failure.
- Job log: `curl: (22) The requested URL returned error: 400`.
- All three Dropbox folders were freshly listed after the run. No Build269 / 1.10.223 / run-1034 file was present:
  - `/NOUS/Builds/APK`
  - `/NOUS/Builds/Source-Archives`
  - `/NOUS/Builds/Diagnostics`
- GitHub artifacts are present and unexpired through January 4, 2027:
  - APK bundle artifact ID `15958329722`
  - Build269 source artifact ID `15959141011`
  - Diagnostics artifact ID `15959610010`

## Likely failure point
The log's failing HTTP 400 occurs immediately after the refresh-token request is invoked and before the script's archive/upload commands have time to run. This strongly suggests the Dropbox OAuth token refresh request is failing, potentially because the refresh token and app credentials no longer match or the refresh grant is no longer valid. This is a hypothesis, not yet proven: the current workflow does not preserve or print the OAuth response's safe error code/description.

The secrets are present in the GitHub Actions environment (values masked). Their presence does not prove validity. Do not expose, print, or request their values.

## Corrective implementation
1. Change token refresh to capture HTTP status and response body separately without printing credentials or tokens.
2. On non-2xx, parse and log only the OAuth `error` and bounded `error_description` fields; never log raw response bodies.
3. Set a step output such as `status=auth_failed` / `status=upload_failed` / `status=uploaded`.
4. Keep Dropbox failure non-blocking for APK delivery, but expose the failure clearly in the Actions summary and diagnostics.
5. Validate upload response JSON and confirm each returned `path_display` and `size`.
6. After the next run, freshly list all three folders and confirm each expected file before marking the backup successful.
7. If OAuth reports `invalid_grant`, `invalid_client`, or another credential issue, owner must reconnect/re-authorize the Dropbox app and update the GitHub Actions refresh-token/app secrets through GitHub's secret UI. Never send secrets in chat.

## Recovery / continuity
GitHub Actions artifacts are the current verified backup fallback. Download the Full/Lite APK bundle, source ZIP and diagnostics ZIP from run #1034 before their January 4, 2027 expiry if long-term retention is needed. Do not represent Dropbox as current until post-upload folder verification succeeds.


## Diagnostic workflow correction started

- Isolated branch: `fix/dropbox-oauth-diagnostics`
- Workflow change commit: `71248bd87bd4f315cfa0ed31ffd809142a835927`
- The Dropbox step now captures the OAuth HTTP status and response privately, emits only the bounded `error` and `error_description` fields on failure, and never prints successful token response bodies.
- Upload failures are separately classified and emit only bounded Dropbox API error summaries.
- The Actions summary now reports whether Dropbox was uploaded, skipped, or failed.
- The build remains deliverable if Dropbox fails; the backup status will no longer be silently represented as a successful archive.
- The first workflow run for this correction must be inspected before determining whether the refresh token needs owner reauthorization.

## Confirmed root cause — workflow #1035

Workflow #1035 (run ID `47584118758`) completed the Android build and tests successfully, but Dropbox token refresh failed with:
`HTTP 400 — invalid_grant: refresh token is invalid or revoked`.

This confirms the failure is not an upload path or file-size problem. The refresh token currently stored in GitHub Actions is invalid/revoked for this Dropbox app/user authorization. Fresh Dropbox folder listings still show no files in the three archive destinations.

### Required owner action
A new Dropbox OAuth authorization-code flow must be completed with offline access, then the newly issued refresh token must replace the GitHub Actions secret `DROPBOX_REFRESH_TOKEN`. Dropbox's official docs specify:
- authorize with `response_type=code` and `token_access_type=offline`;
- exchange the one-time authorization code at `https://api.dropbox.com/oauth2/token` with `grant_type=authorization_code` and the matching app credentials;
- store the returned `refresh_token` securely;
- keep the existing app key/secret only if they belong to the same Dropbox app registration that issues the new token.

Official guidance: https://docs.dropboxapi.com/dropbox-api/docs/oauth and https://dropbox.tech/developers/using-oauth-2-0-with-offline-access.

Do not paste the authorization code, refresh token, app secret or access token into ChatGPT. The owner should update the GitHub secret directly. The workflow's next run will verify the new token and actual file uploads. Afterward, freshly list all three Dropbox folders before marking backup status current.

