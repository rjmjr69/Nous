# Build228 Test Report

**Build:** NOUS 1.10.182 / code 228  
**Baseline:** Build225 / code 225  
**Local result:** source patch integrity and static validation passed  
**Full Gradle/JUnit and Android CI:** Passed — GitHub Actions run #623

## Added/updated regression cases

- Existing Build207 evidence records migrate without losing retrieval metadata defaults.
- Corrupt encrypted data does not fall back to legacy plaintext.
- A blank encrypted record does not fall back to legacy plaintext.
- Failed migration retains the original plaintext record and reports failure.
- An unreadable encrypted record cannot be overwritten by a new empty snapshot.
- Saves store ciphertext only and reload correctly through a second store instance.
- Existing project/task/evidence normalization and orphan-record cleanup tests remain in the suite.

## Local patch verification

- SHA-256: 7c4b2456b8572815b0c9e432700461350095fb44b0f4e24cbf3136081786bf27
- Base64 and gzip decode passed.
- GNU patch dry-run and application passed with zero fuzz.
- Patched files compared byte-for-byte with the modified working tree.
- Reapplying patch reported already applied.
- Static validator passed.

## Authoritative CI result

GitHub Actions run #623 (ID 47265440759) passed Kotlin/Android compilation, the complete unit-test task, APK generation, CodeQL, Android Lint and artifact upload. The workflow diagnostics do not expose a numeric total for JUnit cases, so no total is claimed here. APK size: 46,077,938 bytes; SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. Real-device migration, Keystore key-invalidation testing and Dropbox archival remain pending.
