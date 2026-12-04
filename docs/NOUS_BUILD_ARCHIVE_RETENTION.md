# NOUS Build Archive and Legacy Retention Policy

**Durable archive:** Dropbox `/NOUS`  
**Authoritative source and provenance:** GitHub `rjmjr69/Nous`

## Retention rules
- Archive every 50-versionCode milestone beginning at 201: 201, 251, 301, 351, 401, 451, and so on.
- Keep the 10 most recent milestone sets.
- Permanently preserve every milestone whose versionCode ends in `01`: 201, 301, 401, 501, and so on, even when outside the rolling 10.
- When rotating beyond 10, remove the oldest non-anchor milestone first. If the oldest is an x01 anchor, keep it and remove the next-oldest eligible set.
- Preserve separately designated useful stable, security-fix, or major-feature builds as additional fallback exceptions.
- Do not delete anything until an inventory confirms exact paths and checksums, all x01 anchors are present, and newer known-good fallbacks remain available. Record each rotation/deletion in build history.

## Minimal package contents
- CI-produced APK ZIP.
- Canonical patched source archive from the same run/commit.
- Compact metadata: versionName, versionCode, branch, commit SHA, workflow run URL/ID, CI conclusion, APK SHA-256 and byte size, artifact IDs and expiry.
- Diagnostics only when they contain meaningful test reports, lint/security findings or recovery information.
- No duplicate secondary source archives unless hashes prove a useful difference. Exclude caches, Gradle intermediates, temporary files and secrets.

## Storage efficiency
- Keep APK/ZIP files as produced; they are already compressed and recompressing them generally saves little.
- Compress text reports/metadata when bundled.
- Never store signing keystores, passwords, API keys, OAuth tokens or other secrets in Dropbox.
- GitHub artifacts are temporary staging, not permanent backup. Ordinary artifacts stay 30 days; milestone artifacts get 90 days for transfer. Dropbox is the durable archive.
- A checksum proves file identity, not builder identity. Keep the Git commit and workflow URL; consider signed GitHub artifact attestations/SBOM in a future supply-chain phase.

## Restore safeguards
- Verify hashes before installing or rebuilding.
- Keep APK, source, metadata and diagnostics tied to one run and commit.
- Debug APKs are test/fallback builds, not release-signed distribution packages.
- Before installing an old build over newer owner data, assess database/schema compatibility and backup strategy.

## Useful-build exception — Build222
Build222 (1.10.176 / versionCode 222) is a useful feature-integration fallback, though not a 50-build milestone. CI run #588 passed on commit `f0ea15a2d9c5cfc7daeac4eaf6cd87cd7f10bec2`. APK SHA-256: `c25f20775707365c35c0b7b5710df923374caec93672d54742277e442f7b464e`; size 46,061,554 bytes (43.93 MiB). GitHub artifacts expire 2027-01-03 UTC. Dropbox transfer is pending.
