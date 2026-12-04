# Build230 Changelog

## 1.10.184 / versionCode 230 — Portable encrypted Research Workspace backup/restore
- Added a bounded versioned portable representation for Research Workspace records.
- Embedded the snapshot only inside the existing passphrase-encrypted System Backup.
- On restore, preflight and normalize data, then re-encrypt with the destination device's Android Keystore-backed store.
- Omit device-bound workspace ciphertext from new portable backups.
- Preserve compatibility with older backups that do not contain the portable workspace field.
- No new runtime dependency, cloud service or paid API.
- See docs/NOUS_BUILD230_PORTABLE_WORKSPACE_BACKUP_DESIGN.md.
