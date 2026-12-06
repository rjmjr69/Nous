# NOUS Dropbox Backup Prevention Policy

**Status:** Permanent engineering requirement  
**Established:** December 6, 2026  
**Applies to:** GitHub Actions, post-build archive operations, project handoffs, and future backup integrations

## Incident summary

The original quick-link Dropbox experience was the existing connected Dropbox integration. A later CI workflow introduced a separate Dropbox developer-app OAuth uploader using app credentials and a refresh token. That second path failed with `HTTP 400 invalid_grant`, which was mistakenly treated as failure of the original connection. Historical comparison showed the successful Build235 workflow did not contain a Dropbox uploader. The connected integration remained functional and was used to upload and independently verify the Build269 APK, source, and diagnostics archives.

## Non-negotiable rules

1. **Do not conflate authentication paths.** ChatGPT's connected Dropbox integration is distinct from a Dropbox developer app's OAuth credentials.
2. **Do not reintroduce developer-app secrets into the connector-based CI workflow.** The CI guard must fail if Dropbox developer-app secret references are added.
3. **GitHub artifacts remain the durable first checkpoint.** Keep source, diagnostics, and APK artifacts in GitHub Actions even when Dropbox is unavailable.
4. **Treat backup as a separate state from build success.** CI success means the artifacts were built and packaged; it does not mean Dropbox backup succeeded.
5. **Use the existing connected Dropbox integration for post-build uploads.** The owner must not be asked to create an app, find team OAuth settings, or paste tokens for this workflow.
6. **Verify every upload independently.** Start a fresh Dropbox folder listing after upload and confirm exact path, filename, and byte size. Do not rely on stale cursor snapshots or the upload request alone.
7. **Keep records synchronized.** Update the roadmap, master handoff, Dropbox archive status, build history, and next-chat handoff at meaningful milestones.
8. **Preserve the fallback.** If Dropbox is unavailable, retain GitHub artifacts, mark Dropbox backup as pending, explain the precise failure, and do not delete or replace the GitHub copies.
9. **Future unattended Dropbox API work requires separate approval.** Before implementation: document the architecture; use a dedicated least-privilege app; bind refresh tokens to the correct app/user authorization; store secrets only in GitHub/secure secret storage; test OAuth, upload, fresh-list verification, revocation/error handling, and fallback. Never test by overwriting production archives.

## Standard post-build procedure

1. Confirm APK build, unit tests, and security analysis results.
2. Confirm GitHub Actions artifacts exist and record artifact IDs, sizes, and expiration.
3. Download the required artifacts through the authorized integration.
4. Upload through the existing connected Dropbox integration to the established archive folders.
5. Start fresh listings for each destination folder.
6. Match each uploaded filename and size to its source artifact.
7. Update project records and report build and backup status separately.

## Diagnostic decision tree

- **GitHub build fails:** inspect CI logs; do not attempt Dropbox troubleshooting.
- **GitHub build succeeds, Dropbox listing/upload works:** upload and verify normally.
- **Connected Dropbox listing/upload fails:** preserve GitHub artifacts; investigate the connector's own authorization/status separately. Do not assume a developer-app refresh token will repair it.
- **Developer-app OAuth returns `invalid_grant`:** treat it as a failure of that specific app/user authorization or credential pairing. Do not label the connected Dropbox integration broken.
- **Any future automated uploader is proposed:** stop and obtain owner approval before adding secrets, OAuth configuration, or workflow changes.

## Evidence and references

- Historical Build235 successful CI run #753: `47297757047`; workflow at commit `c13fa599a8fd2fb1053b14999cf3beb2d25ed77e` contained no Dropbox upload step.
- Build269 archives uploaded and verified through the existing connected integration on December 6, 2026.
- Dropbox official OAuth documentation explains that apps require their own user authorization, refresh tokens are obtained through the offline authorization flow, and authorizations can be revoked:
  - https://docs.dropboxapi.com/dropbox-api/docs/oauth
  - https://docs.dropboxapi.com/dropbox-api/docs/get-started/authorization

## Acceptance criteria for future changes

A change touching backup is not complete until:
- the supported authentication path is explicitly named;
- no unrelated OAuth credential dependency is introduced;
- failure leaves GitHub artifacts intact;
- upload verification is performed using fresh Dropbox listings;
- the roadmap and handoff docs are updated;
- the CI guard passes.

## CI guard implementation note
The workflow now rejects any GitHub Actions secret reference whose name contains `DROPBOX`. The matcher also has a built-in self-test using a representative `secrets.DROPBOX_APP_KEY` reference so a future regex edit cannot silently weaken the guard. The check is run before the build steps.

## Branch-scope clarification
A direct inspection of the current `main` workflow found neither the developer-app OAuth secret references nor a Dropbox uploader. The invalid refresh-token path was introduced on a later feature branch. The correction and guard are carried on the active Dropbox-fix and Build270 development branches; no change has been merged to `main`. This preserves branch safety while preventing the same token dependency from being copied into the current development line.

