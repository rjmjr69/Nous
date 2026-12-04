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

## Pending authoritative gates

Kotlin/Android compilation, complete unit suite, APK build, CodeQL, Android Lint, diagnostics archive, source archive and APK SHA-256. Real-device migration and Android Keystore invalidation testing remain required before release.
