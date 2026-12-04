# Research Report — Build236 Least-Privilege Authorization and Crash-Safe Restore

**Date:** 2026-12-04  
**Project:** NOUS Android Universal Assistant  
**Build:** 236 (1.10.190 / 236)  
**Research scope:** host-enforced capability authorization, least-privilege tool selection, cross-app data disclosure, authenticated backup encryption and multi-category restore recovery.

## Executive conclusions

1. **Do not delegate authorization to the model.** Models can propose a scope, but the Android host must validate and enforce it. A model's successful task plan is not evidence that every requested capability is necessary or authorized.
2. **Do not escalate privilege after a transient failure.** ToolPrivBench specifically measures unnecessary selection of higher-privilege tools and escalation after transient failures. NOUS therefore keeps sufficiency-first routing, exact-scope policy, and fail-closed cost handling in the host.
3. **Reading data does not authorize sending it elsewhere.** MobiBound documents cross-app exfiltration through reconstruction, native channels and authority acquisition. A source read and a destination disclosure are distinct actions and require separate destination-bound approval.
4. **A single SharedPreferences.Editor is not a cross-file transaction.** Android documents atomic application of a single editor's changes; it does not provide an atomic transaction across independent preference files and the conversation store. Build236 therefore adds a device-encrypted durable rollback journal and startup recovery.
5. **Authenticated backup metadata matters.** NIST SP 800-38D specifies GCM authenticated encryption and associated data. Build236 uses authenticated header metadata so a backup header cannot be silently changed without detection.
6. **PBKDF2 cost must be high enough but measured on mobile.** OWASP's current Password Storage Cheat Sheet lists 600,000 iterations for PBKDF2-HMAC-SHA256 in its password-storage guidance. This is a conservative reference point, not a direct backup-format mandate; Build236 uses 600,000 for new exports, keeps bounded 310,000–600,000 import compatibility, and requires physical-device timing before release.

## Research evidence and NOUS consequences

### 1. Tool privilege selection

**Kaiyue Yang, Yuyan Bu, Jingwei Yi, Yuchi Wang, Biyu Zhou, Juntao Dai, Songlin Hu and Yaodong Yang. “When Lower Privileges Suffice: Investigating Over-Privileged Tool Selection in LLM Agents.” Findings of the Association for Computational Linguistics: EMNLP 2026, pp. 43846–43867, October 2026. DOI: https://doi.org/10.18653/2026.findings-emnlp.2059.**  
Affiliations reported in author-index records include the Institute of Information Engineering, Chinese Academy of Sciences; Beijing Academy of Artificial Intelligence; University of Science and Technology of China; CUHK; and Peking University.

- Introduces ToolPrivBench across eight domains and five recurring risk patterns.
- Measures both initial over-privileged tool selection and escalation after transient tool failures.
- Finds that general safety alignment does not reliably transfer to least-privilege tool selection and prompt-level controls provide limited mitigation under transient failures.
- **NOUS consequence:** a transient tool error must not cause the router to silently choose a broader or paid capability. The host's capability policy—not model prompting—enforces exact-scope and cost gates.

### 2. Permission-boundary inference

**Zheng Yan, Jingxiang Weng, Charles Chen, Dengyun Peng, Ethan Qin, Jiannan Guan, Jinhao Liu, Qiming Yu, Yixin Yuan, Fanqing Meng, Carl Che and Mangkang Hu. “Do Coding Agents Understand Least-Privilege Authorization?” arXiv:2605.14859, 14 May 2026 (v2, 15 May 2026). DOI: https://doi.org/10.48550/arXiv.2605.14859.**  
Preprint; not treated as peer-reviewed evidence.

- AuthBench evaluates 120 realistic terminal tasks with human-reviewed permission labels and executable utility/attack validators.
- The authors report that frontier models can omit permissions required by the execution chain while also granting unused or sensitive permissions. More inference-time reasoning does not reliably fix the mismatch.
- They propose Sufficiency-Tightness Decomposition: first discover necessary access, then audit each grant for grounding and sensitivity.
- **NOUS consequence:** capability selection should be sufficiency-first, then tightness-reviewed. A model-proposed scope is not a grant; the host validates and the owner approves exact access.

### 3. Cross-app data disclosure

**Jiangrong Wu, Yiteng Peng, Liwen Wang, Ruixuan Huang and Yuhong Nan. “Who Asked for My Data? Uncovering Cross-App Data Exfiltration through Mobile Agents.” arXiv:2611.35481, submitted 26 November 2026. DOI: https://doi.org/10.48550/arXiv.2611.35481.**  
Affiliations on the paper: The Hong Kong University of Science and Technology and Sun Yat-sen University. Preprint; not treated as peer-reviewed evidence.

- Introduces MobiBound, covering 83 scenarios across 11 privacy data categories on Android, iOS and HarmonyOS.
- Characterizes Agent-Mediated Data Reconstruction, Native-Channel Delivery and Authority Acquisition.
- Reports that platform-native protections and external defenses did not reliably prevent the evaluated cross-app exfiltration.
- **NOUS consequence:** access to source data is not permission to share it. Clipboard, share sheets, URI grants, notifications, accessibility, OCR, semantic reconstruction and external destinations must be treated as separate disclosure surfaces. Consequential transfers require a fresh approval bound to the destination and exact data/action.

## Platform and cryptographic standards

### 4. AES-GCM and authenticated metadata

**NIST Special Publication 800-38D, “Recommendation for Block Cipher Modes of Operation: Galois/Counter Mode (GCM) and GMAC,” November 2007.**  
https://csrc.nist.gov/pubs/sp/800/38/d/final

GCM provides authenticated encryption and supports additional authenticated data. Build236's v4 envelope authenticates backup header metadata as AAD; changing the declared format/KDF parameters without the matching authentication tag must fail before import.

### 5. Password-derived key strength

**OWASP Foundation, Password Storage Cheat Sheet, PBKDF2 recommendations.**  
https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

OWASP lists 600,000 iterations for PBKDF2-HMAC-SHA256 in its password-storage guidance. This is used as a conservative engineering reference, not as a direct requirement for every backup-encryption scheme. Build236 exports at 600,000 iterations, accepts only bounded prior v4 parameters from 310,000 through 600,000, and must be benchmarked on real Android hardware before release.

**NIST Special Publication 800-132, “Recommendation for Password-Based Key Derivation: Part 1: Storage Applications,” December 2010.**  
https://csrc.nist.gov/pubs/sp/800/132/final

Supports use of salt and iteration-based password-derived key generation for storage applications. The implementation must still use current, measured work factors and strict bounds.

### 6. Android Keystore

**Android Developers, “Android Keystore system.”**  
https://developer.android.com/privacy-and-security/keystore

The Keystore is the device-local trust boundary for app-owned cryptographic keys; key material can be hardware-backed and is not exported as ordinary app data. Build236 uses the existing Tink/Keystore AEAD for the local rollback journal and does not include the device keyset in a portable backup.

### 7. SharedPreferences atomicity and DataStore

**Android Developers, SharedPreferences.Editor API.**  
https://developer.android.com/reference/android/content/SharedPreferences.Editor

The API documents atomic application of changes made through one Editor. This does not make writes across multiple preference files, workspace storage and conversation files a single atomic transaction. Build236 therefore snapshots the affected files and conversation IDs before mutation, writes an encrypted journal, and recovers on process restart.

**Android Developers, DataStore documentation.**  
https://developer.android.com/topic/libraries/architecture/datastore

Preferences DataStore's `updateData` operation provides transactional read-modify-write semantics within a DataStore. It is a potential longer-term simplification for settings moved into one store, but does not by itself make unrelated stores or conversation files atomic. Build236 uses a compensating journal now rather than expanding scope into a full storage migration.

## Build236 design decisions

### Authorization

- Model-generated capability requirements are proposals only.
- Host validates exact scope, owner session, capability availability and data sensitivity.
- Capability grant, exact action approval and paid-use authorization are distinct.
- UNKNOWN and PAID costs fail closed under Free Only.
- No broader tool is tried after a transient failure unless the broader scope is independently authorized.
- Reading a record never grants permission to export it to another app, website, clipboard, or provider.

### Backup and restore

- AES-GCM authenticated envelope with authenticated header metadata.
- PBKDF2-HMAC-SHA256 default 600,000 iterations for new exports; imports bounded to 310,000–600,000.
- Salt, nonce, passphrase and KDF parameter validation are bounded before expensive derivation.
- Device-bound Tink/Keystore key material remains local; portable backups are re-encrypted on the destination device.
- Before restore, the app captures exact preference-file snapshots and the existing conversation-ID set.
- The rollback journal is encrypted with the device-local AEAD, fsynced, atomically renamed into `noBackupFilesDir`, and not included in Android backup.
- A separate durable commit marker distinguishes successful restore from interrupted restore.
- On startup, an uncommitted journal restores previous preferences and removes only newly created conversations; a committed journal is cleaned without undoing success.
- Trigger rules, pending actions, connector credentials, settings and research workspace are read back after writes. A failed category causes rollback.
- If rollback cannot be completed, the journal remains for retry and the UI explicitly warns that the old state is not guaranteed.

## Important limitations and release gates

- The rollback journal is encrypted with the device's existing Keystore/Tink key. If the key is invalidated or the device is lost during a restore, the journal may not be decryptable. The app must surface this state; a physical-device invalidation test is required.
- The journal is a compensating transaction across existing stores, not a claim that SharedPreferences and conversation files have become a true ACID database transaction.
- Large preference/workspace snapshots are size-bounded. If the journal cannot be encrypted and durably written, restore must not begin.
- PBKDF2 timing and memory/CPU impact must be measured on supported devices.
- Test process death at each stage: before mutation, during preference writes, after workspace commit, after conversation import, after commit marker, and during rollback.
- Test tampered backup headers, malformed journal, corrupted ciphertext, wrong passphrase, missing Keystore key, duplicate conversations, partial conversation import and rollback failure.
- Build236 remains unaccepted until the current CI run succeeds and the physical-device gates are performed.

## Reproducibility and source links

- ToolPrivBench / Findings EMNLP 2026: https://aclanthology.org/2026.findings-emnlp.2059/
- AuthBench preprint: https://arxiv.org/abs/2605.14859
- MobiBound preprint: https://arxiv.org/abs/2611.35481
- NIST SP 800-38D: https://csrc.nist.gov/pubs/sp/800/38/d/final
- NIST SP 800-132: https://csrc.nist.gov/pubs/sp/800/132/final
- OWASP Password Storage Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- SharedPreferences.Editor: https://developer.android.com/reference/android/content/SharedPreferences.Editor
- AndroidX DataStore: https://developer.android.com/topic/libraries/architecture/datastore


## Android persistence API cross-check — December 4, 2026

AndroidX `AtomicFile` documents a write-to-new-file then sync-and-rename protocol, and explicitly warns that it provides no file-locking semantics; callers must serialize access. Jetpack DataStore documents ACID guarantees and atomic read-modify-write transactions for a single data store. This supports the current use of an app-level serialized restore transaction for cross-category data, but does not prove that several SharedPreferences files plus conversation storage form one native transaction. The encrypted rollback journal and commit marker are therefore still needed unless the app migrates all affected state into a transaction-capable single store.

Review references:
- AndroidX AtomicFile API: https://developer.android.com/reference/androidx/core/util/AtomicFile — write new, sync and commit; no locking semantics.
- AndroidX DataStore guide: https://developer.android.com/topic/libraries/architecture/datastore — serialized, transactional updates; not a drop-in cross-store transaction.
- SharedPreferences.Editor.commit(): https://developer.android.com/reference/android/content/SharedPreferences.Editor — atomic modification for one preferences object and synchronous durability result; it does not create a transaction across separate preference files.

Run #804 validated the Build236 journal cleanup regression under Robolectric: 61 suites / 313 tests passed. The new test forces journal deletion failure by replacing the journal file with a non-empty directory, then verifies the commit marker survives and startup recovery does not roll back committed data. This is useful fault injection, but it is not a substitute for process-kill/power-loss testing on a physical device. Remaining review: inspect parent-directory durability after rename, verify every preference file touched by restore is included in the rollback snapshot, and test Keystore invalidation plus interrupted restore on the target device.
