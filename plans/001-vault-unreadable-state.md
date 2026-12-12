# Plan 001: Unreadable provider credentials fail loudly instead of reading as an empty vault

> **Executor instructions**: Follow this plan step by step. Run every verification command and confirm the expected result before moving to the next step. If anything in the "STOP conditions" section occurs, stop and report — do not improvise. When done, update the status row for this plan in `plans/README.md` — unless a reviewer dispatched you and told you they maintain the index.
>
> **Drift check (run first)**: `git diff --stat 8e55ac3e..HEAD -- AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt AetherAI/app/src/test/java/com/aetherai/app/`
> If any in-scope file changed since this plan was written, compare the "Current state" excerpts against the live code before proceeding; on a mismatch, treat it as a STOP condition.

## Status

- **Priority**: P1
- **Effort**: M
- **Risk**: MED
- **Depends on**: none
- **Category**: security
- **Planned at**: commit `8e55ac3e`, 2026-12-12

## Why this matters

`SecureKeyVault.loadProviderKeys` returns an empty map in four different situations and only one of them means "this device has no keys". If the Android Keystore fails, if the encrypted blob fails to decrypt, or if the AEAD cannot be initialised, callers see an empty map — the same value a fresh install sees. Two bad things follow. At launch the app believes there are no credentials and is willing to auto-restore from a backup over whatever is still on disk, which can replace recoverable ciphertext with a backup copy or with nothing. At restore time a decryption failure is reported as "keys could not be saved securely", which points the user at the wrong cause.

A user whose Keystore is temporarily unavailable should be told the credentials cannot be read, and nothing should be overwritten on the strength of a read that failed. That is the whole change: separate "absent" from "unreadable", and make the callers that matter handle the second case.

## Current state

Files involved:

- `AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` — encrypted credential storage; the defect is the early return in `loadProviderKeys`.
- `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt` — the two production read sites (startup, restore verification) and three save sites.
- `AetherAI/app/src/test/java/com/aetherai/app/ProviderKeyRestoreVerificationTest.kt` — existing pure-JVM test style to copy (no Robolectric, plain JUnit against a pure function).

The failure, `SecureKeyVault.kt:124-128`:

```kotlin
fun loadProviderKeys(context: Context, prefs: SharedPreferences): MutableMap<String, String> {
    val aead = getOrInitAead(context) ?: return mutableMapOf()
    val encryptedBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty()
    val decryptedMap = mutableMapOf<String, String>()

    if (aead != null && encryptedBlob.isNotBlank()) {
        runCatching {
            // Base64 decode + aead.decrypt + JSON parse
        }
    }
```

Two things to notice: the `?: return mutableMapOf()` turns an init failure into "no keys", and the `runCatching` around `aead.decrypt` swallows a decryption failure without recording it — `decryptedMap` simply stays empty. The `aead != null` test is dead code after the early return.

Contrast with the writer, `SecureKeyVault.kt:183-208`, which already fails closed:

```kotlin
} else {
    throw IllegalStateException("Secure storage is unavailable. Provider keys were not saved.")
}
check(editor.commit()) { "Android could not persist encrypted provider credentials." }
val persisted = loadProviderKeys(context, prefs)
check(providerKeyMapsMatch(cleanMap, persisted)) {
    "Encrypted provider credentials failed read-back verification. The backup was not fully restored."
}
```

So writes throw and reads shrug. The read-back at `:204` is also why `loadProviderKeys` must keep a throwing path available: silently returning empty there makes every save fail with a misleading message.

Legacy plaintext keys (`provider_keys_json`, `gemini_key`, `openai_key`) are read and migrated only when the AEAD is available — see the comment at `:163-166`. Preserve that: never copy legacy plaintext into a new location when the AEAD is missing.

Call sites, all in `MainActivity.kt`:

- `:353` `val savedKeys = SecureKeyVault.loadProviderKeys(this, prefs)` — startup.
- `:361` `if (ownerDataGate.canAccessOwnerData() && (savedKeys.isEmpty() || isFreshInstall))` — the auto-restore branch that an unreadable vault must not trigger.
- `:371`, `:536`, `:8986` — saves.
- `:8776` `val persistedProviderKeys = SecureKeyVault.loadProviderKeys(context, prefs)` immediately followed by `check(SecureKeyVault.providerKeyMapsMatch(...))` inside the restore transaction.

Repo conventions that apply: comments state why, not what (see `:163-166`); no new dependencies; unit tests are plain JUnit4 with no Android framework on the classpath, so **all new logic that needs a test must be a pure function** — you cannot instantiate `SecureKeyVault` or a real Keystore in `app/src/test`.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Compile + run one test class | `cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.ProviderKeyReadStateTest"` | `BUILD SUCCESSFUL`, tests executed |
| Run the vault-related tests | `cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.ProviderKey*" --tests "com.aetherai.app.SystemBackupCredentialRoundTripTest" --tests "com.aetherai.app.SystemRestoreTransactionTest" --tests "com.aetherai.app.BackupRestoreReportTest"` | `BUILD SUCCESSFUL` |
| Compile app only | `cd AetherAI && ./gradlew :app:compileFullDebugKotlin` | `BUILD SUCCESSFUL` |

If Gradle stops with `SDK location not found` or cannot download the distribution, that is an environment problem, not a code problem: STOP and report it. Do not edit `gradle.properties`, `local.properties` or the wrapper to work around it.

## Scope

**In scope** (the only files you should modify):

- `AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt` — only the five call sites listed above and the guard around the auto-restore condition
- `AetherAI/app/src/test/java/com/aetherai/app/ProviderKeyReadStateTest.kt` (create)

**Out of scope** (do NOT touch, even though they look related):

- `getOrInitAead`, the encryption format, `ASSOCIATED_DATA`, `encryptLocalData`/`decryptLocalData`, `loadLinkedAccountsJson`/`saveLinkedAccountsJson`. Separate surfaces with their own review; changing them here makes this PR unreviewable.
- Any new user-facing string resource or settings screen. This plan changes reading and one guard; presenting the condition nicely is a follow-up.
- Backup file format or `tryAutoRestoreOnLaunch` internals.
- Any other vault PR branch (`fix/…`, `vault/…`). Work only on your own branch from `main`.

## Git workflow

- Branch: `fix/001-vault-unreadable-state` from `main`.
- Commit per step. Message style matches the repo's history, e.g. `vault: treat unreadable provider keys as an error` (see `git log --oneline -15` for tone — lowercase area prefix, imperative).
- Do not push or open a PR unless the operator instructed it.

## Steps

### Step 1: Add the pure state decision and its enum

In `SecureKeyVault.kt`, inside the `SecureKeyVault` object, add:

```kotlin
enum class ProviderKeyReadState { ABSENT, PRESENT, UNREADABLE }

/**
 * Classifies a vault read without touching Android APIs so the decision stays unit-testable.
 * UNREADABLE outranks PRESENT: a legacy fallback must not hide ciphertext we failed to open.
 */
internal fun providerKeyReadState(
    aeadAvailable: Boolean,
    hasStoredBlob: Boolean,
    decryptionSucceeded: Boolean,
    legacyPresent: Boolean
): ProviderKeyReadState = when {
    hasStoredBlob && !aeadAvailable -> ProviderKeyReadState.UNREADABLE
    hasStoredBlob && !decryptionSucceeded -> ProviderKeyReadState.UNREADABLE
    hasStoredBlob -> ProviderKeyReadState.PRESENT
    legacyPresent -> ProviderKeyReadState.PRESENT
    else -> ProviderKeyReadState.ABSENT
}
```

`decryptionSucceeded` means "the blob was present, the AEAD was available, and decode+decrypt+JSON parse all completed". Do not pass `true` for a blank blob — that case is `hasStoredBlob = false`.

**Verify**: `cd AetherAI && ./gradlew :app:compileFullDebugKotlin` → `BUILD SUCCESSFUL`

### Step 2: Add the result type and a result-returning read

Same file. Add a sealed result and a new function that does exactly what today's `loadProviderKeys` does, but reports the state instead of collapsing it:

```kotlin
sealed interface ProviderKeyLoad {
    data class Loaded(val keys: MutableMap<String, String>) : ProviderKeyLoad
    data object Unreadable : ProviderKeyLoad
}

fun readProviderKeys(context: Context, prefs: SharedPreferences): ProviderKeyLoad
```

Implementation requirements, in order:

1. Compute `aeadAvailable = getOrInitAead(context) != null` — do not early-return.
2. `hasStoredBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty().isNotBlank()`.
3. Keep the existing decode/decrypt/parse block, but capture success in a `var decryptionSucceeded = false` set to `true` only after the whole `runCatching` body completes without throwing. Do not log or rethrow the exception (no key material in messages).
4. Keep the three legacy reads and `foundLegacy` exactly as they are.
5. Keep the migration call `saveProviderKeys(...)` guarded by `foundLegacy && aeadAvailable`, but only after the state check below, and only when state is `PRESENT`. Migration must never run for `UNREADABLE`.
6. `return when (providerKeyReadState(...)) { UNREADABLE -> ProviderKeyLoad.Unreadable; PRESENT -> Loaded(decryptedMap); ABSENT -> Loaded(decryptedMap) }` — `ABSENT` and `PRESENT` both return the map (which for `PRESENT` via legacy contains the legacy values, as today).

**Verify**: `cd AetherAI && ./gradlew :app:compileFullDebugKotlin` → `BUILD SUCCESSFUL`

### Step 3: Keep `loadProviderKeys` as the throwing wrapper

Replace the body of `loadProviderKeys` with a delegation, so existing behaviour for the read-back check and any caller you did not enumerate is "throw rather than lie":

```kotlin
fun loadProviderKeys(context: Context, prefs: SharedPreferences): MutableMap<String, String> =
    when (val load = readProviderKeys(context, prefs)) {
        is ProviderKeyLoad.Loaded -> load.keys
        ProviderKeyLoad.Unreadable ->
            throw IllegalStateException("Stored provider credentials exist but could not be read.")
    }
```

Delete the now-dead `?: return mutableMapOf()` line and the `aead != null` condition inside the old body (the body is gone, so confirm `grep -n "aead != null" SecureKeyVault.kt` has no remaining hit introduced by you; hits in `loadLinkedAccountsJson` are out of scope and stay).

**Verify**: `grep -n "fun loadProviderKeys\|fun readProviderKeys\|ProviderKeyLoad.Unreadable" AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` → both functions plus the `Unreadable` branch present.

### Step 4: Handle the startup read without crashing

At `MainActivity.kt:353`, replace the single call with the state-aware form:

```kotlin
val providerKeyLoad = SecureKeyVault.readProviderKeys(this, prefs)
val vaultUnreadable = providerKeyLoad is SecureKeyVault.ProviderKeyLoad.Unreadable
val savedKeys = (providerKeyLoad as? SecureKeyVault.ProviderKeyLoad.Loaded)?.keys ?: mutableMapOf()
```

Then change the auto-restore condition at `:361` from

```kotlin
if (ownerDataGate.canAccessOwnerData() && (savedKeys.isEmpty() || isFreshInstall)) {
```

to

```kotlin
if (ownerDataGate.canAccessOwnerData() && !vaultUnreadable && (savedKeys.isEmpty() || isFreshInstall)) {
```

The point of this step: an unreadable vault must not be treated as an invitation to overwrite local state from a backup. Do not add UI in this step. If the compiler warns `vaultUnreadable` is unused elsewhere, that is expected.

**Verify**: `cd AetherAI && ./gradlew :app:compileFullDebugKotlin` → `BUILD SUCCESSFUL`, and `grep -n "vaultUnreadable" AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt` → two hits (declaration + guard).

### Step 5: Make the restore verification say what happened

At `MainActivity.kt:8776`, replace the read with:

```kotlin
val providerKeyLoad = SecureKeyVault.readProviderKeys(context, prefs)
check(providerKeyLoad is SecureKeyVault.ProviderKeyLoad.Loaded) {
    "Stored provider credentials could not be read, so the restored API keys could not be verified."
}
val persistedProviderKeys = (providerKeyLoad as SecureKeyVault.ProviderKeyLoad.Loaded).keys
check(SecureKeyVault.providerKeyMapsMatch(cleanRestoredKeys, persistedProviderKeys)) {
    "Backup decrypted, but one or more restored API keys could not be saved securely. No successful credential-restore status was recorded."
}
```

Using `check` (not a new exception type) keeps whatever handler already catches the existing failure, and the first message distinguishes "cannot read the vault" from "saved but does not match".

**Verify**: `cd AetherAI && ./gradlew :app:compileFullDebugKotlin` → `BUILD SUCCESSFUL`

### Step 6: Leave the save path's read-back on the throwing wrapper

At `SecureKeyVault.kt:204` the read-back already calls `loadProviderKeys`, which now throws on `Unreadable` — a save that cannot be read back fails loudly, which is the desired outcome. Do not change it to `readProviderKeys`. Confirm no other in-scope caller was missed.

**Verify**: `grep -rn "loadProviderKeys\|readProviderKeys" AetherAI/app/src/main/java` → print the full list, then confirm by reading it that:

- `SecureKeyVault.kt` contains the `loadProviderKeys` definition, the `readProviderKeys` definition, and the read-back call inside `saveProviderKeys`;
- `MainActivity.kt` no longer calls `loadProviderKeys` at `:353` or `:8776` (both now call `readProviderKeys`), and its three `saveProviderKeys` calls are unchanged.

Any other caller whose correct behaviour for `UNREADABLE` you cannot decide is a STOP condition.

## Test plan

New file `AetherAI/app/src/test/java/com/aetherai/app/ProviderKeyReadStateTest.kt`, modelled on `ProviderKeyRestoreVerificationTest.kt` (plain JUnit4, `org.junit.Assert.*`, no Android imports). Cover `SecureKeyVault.providerKeyReadState`:

1. `absentWhenNothingStored` — `(aeadAvailable=false, hasStoredBlob=false, decryptionSucceeded=false, legacyPresent=false)` → `ABSENT`.
2. `presentWhenBlobDecrypts` — `(true, true, true, false)` → `PRESENT`.
3. `unreadableWhenBlobCannotDecrypt` — `(true, true, false, false)` → `UNREADABLE` (the regression this plan fixes: today this is indistinguishable from `ABSENT`).
4. `unreadableWhenAeadUnavailableButBlobExists` — `(false, true, false, false)` → `UNREADABLE`.
5. `legacyAloneIsPresentNotUnreadable` — `(false, false, false, true)` → `PRESENT`.
6. `legacyDoesNotMaskUnreadableBlob` — `(true, true, false, true)` → `UNREADABLE`.

Verification: `cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.ProviderKeyReadStateTest"` → `BUILD SUCCESSFUL`, 6 tests, no failures. Then the vault-related set from the commands table → `BUILD SUCCESSFUL`.

## Done criteria

Machine-checkable. ALL must hold:

- [ ] `cd AetherAI && ./gradlew :app:compileFullDebugKotlin` exits 0
- [ ] The vault-related test command exits 0; `ProviderKeyReadStateTest` has 6 passing tests
- [ ] `grep -n "?: return mutableMapOf()" AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` → no match
- [ ] `grep -n "!vaultUnreadable" AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt` → one match
- [ ] `git status --porcelain` lists no file outside the in-scope list
- [ ] No secret value, key material, or ciphertext appears in the diff or in test fixtures (`git diff` review)
- [ ] `plans/README.md` status row updated

## STOP conditions

Stop and report back (do not improvise) if:

- The excerpts at `SecureKeyVault.kt:124-128` or `MainActivity.kt:353-361` do not match the live code.
- Any existing test that touches restore or backup fails after your change for a reason other than an assertion you can trace to the new `UNREADABLE` state.
- Gradle cannot run in the environment (missing SDK, no network for the distribution).
- You find a caller of `loadProviderKeys` outside the five listed, or a caller where throwing would crash the app on a normal launch path.
- The change appears to require touching `getOrInitAead`, the backup format, or a string resource.
- You need a Robolectric or instrumentation test: the decision must stay pure instead. If it cannot, STOP and report the design conflict.

## Maintenance notes

- If a fifth vault surface is added (another encrypted blob), it needs the same three-way outcome. Copying the old "return empty" idiom will silently reintroduce this bug; the state function is the pattern to follow.
- Reviewer should scrutinise: the auto-restore guard (a wrong edit here means a user's working device stops restoring from backup), and whether `decryptionSucceeded` is set anywhere other than after the full decode/decrypt/parse.
- Follow-up deliberately deferred: showing the user a "credentials unreadable, restore from backup?" affordance. Today the condition is only observable in logs and in failed restore messages.
