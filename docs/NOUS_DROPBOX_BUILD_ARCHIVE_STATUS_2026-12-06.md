# December 6, 2026 — corrected diagnosis and recovery

## Executive result
**The existing connected Dropbox integration is working.** No developer-console OAuth setup is needed to use that connection. Build269 archives have been uploaded through the connected integration and verified in the expected Dropbox folders.

## Why the issue appeared suddenly
A comparison of historical workflow sources found:
- Build235 successful CI run #753 (run ID `47297757047`, commit `c13fa599a8fd2fb1053b14999cf3beb2d25ed77e`) used a workflow with no Dropbox upload step.
- The later Build269 workflow added a distinct Dropbox API uploader using GitHub Actions secrets `DROPBOX_APP_KEY`, `DROPBOX_APP_SECRET`, and `DROPBOX_REFRESH_TOKEN`.
- That separate uploader fails during OAuth refresh with `HTTP 400 invalid_grant: refresh token is invalid or revoked`.
- This does not mean the quick-link Dropbox integration was revoked. It means the later-added developer-app credential path is invalid or mismatched.

Dropbox's official documentation confirms refresh tokens are app- and user-specific, are long-lived but revocable, and must be used with the matching app key/secret. A refresh token from another app registration will fail. Sources:
- https://docs.dropboxapi.com/dropbox-api/docs/oauth
- https://dropbox.tech/developers/using-oauth-2-0-with-offline-access
- https://community.dropbox.com/en/discussion/583067/400-badrequest-from-net-client-when-using-refresh-tokens

## Recovery completed
Connected account identity: personal Dropbox account.
Build269 files uploaded through the existing connector and independently verified:
| Destination | File | Size |
|---|---|---:|
| /NOUS/Builds/APK | NOUS-Build269-APK-artifacts.zip | 61,817,297 bytes |
| /NOUS/Builds/Source-Archives | NOUS-Build269-source-artifact.zip | 1,903,931 bytes |
| /NOUS/Builds/Diagnostics | NOUS-Build269-diagnostics.zip | 634,032 bytes |
| /NOUS/Builds/Source | NOUS-Build269-source-archive.zip | 1,716,521 bytes |

The uploads completed successfully and fresh Dropbox folder listings returned all four files.

## CI correction
Branch: `fix/build270-dropbox-connector-backup`.
The workflow is being changed to stop attempting the unrelated developer-app OAuth flow. GitHub Actions will create and retain artifacts; the connected Dropbox integration will perform the post-build sync and verify the resulting paths. No Dropbox app secrets or refresh-token setup is needed for that connector path.

## Operating procedure
1. Run the Android CI workflow.
2. Confirm APK/source/diagnostics artifacts exist.
3. Download the exact artifacts from that run.
4. Upload each through the connected Dropbox integration to the established destination folders.
5. Fresh-list each destination and confirm exact filename and size.
6. Only then mark the Dropbox backup complete.
7. Keep GitHub artifacts as a second copy until Dropbox verification succeeds.

## Remaining limitation
The connected Dropbox upload is an assistant-side post-build operation, not an action GitHub Actions can invoke directly. Fully unattended CI-to-Dropbox uploads would require a separately valid Dropbox developer-app OAuth integration. The owner does not need to configure that now to restore the existing backup workflow.


---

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

## Permanent prevention and operating procedure
This incident is now a permanent roadmap and CI rule, not a one-off workaround.

- The original connected Dropbox integration and the later developer-app OAuth uploader are separate authentication paths.
- Do not request developer-console setup, team OAuth settings, or owner-supplied tokens for the connected-integration process.
- GitHub Actions artifacts remain the authoritative fallback until post-build Dropbox transfer and independent verification complete.
- Verify each upload using a new folder listing (not a stale cursor) and compare exact filename, destination, and byte size.
- A successful build is not a successful Dropbox backup. Report the two statuses separately.
- Do not reintroduce Dropbox developer-app secret references in the connector-based workflow. Any future unattended API integration needs a separate approved design and tested recovery path.

See `docs/NOUS_DROPBOX_BACKUP_PREVENTION_POLICY_2026-12-06.md` for the full permanent policy.
## Build270 backup verification — run #1048
Fresh Dropbox folder listings verified:
- APK bundle: `/NOUS/Builds/APK/NOUS-Build270-Full-Lite-APKs-run1048.zip` — 61,825,438 bytes.
- Source artifact: `/NOUS/Builds/Source/NOUS-Build270-source-run1048.zip` — 1,904,711 bytes.
- Diagnostics: `/NOUS/Builds/Diagnostics/NOUS-Build270-diagnostics-run1048.zip` — 633,885 bytes.
- Source archive: `/NOUS/Builds/Source-Archives/NOUS-Build270-source-archive-run1048.zip` — 1,716,521 bytes.
## Build271 backup verification — run #1052
Fresh Dropbox folder listings verified:
- APK bundle: `/NOUS/Builds/APK/NOUS-Build271-Full-Lite-APKs-run1052.zip` — 61,829,882 bytes.
- Source artifact: `/NOUS/Builds/Source/NOUS-Build271-source-run1052.zip` — 1,905,351 bytes.
- Diagnostics: `/NOUS/Builds/Diagnostics/NOUS-Build271-diagnostics-run1052.zip` — 633,824 bytes.
- Source archive: `/NOUS/Builds/Source-Archives/NOUS-Build271-source-archive-run1052.zip` — 1,716,521 bytes.

