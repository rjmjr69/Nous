# Plan 001: A failed legacy migration must not discard credentials that were read successfully

> **Executor instructions**: Follow this plan step by step. Run every verification command and confirm the expected result before moving to the next step. If anything in the "STOP conditions" section occurs, stop and report — do not improvise. When done, update the status row for this plan in `plans/README.md` — unless a reviewer dispatched you and told you they maintain the index.
>
> **This plan assumes PR #156 has merged.** It was rewritten against `security/audit-remediation-p0` at `48409d7a`. The earlier version of this plan proposed a new `ProviderKeyReadState` enum and a `readProviderKeys` result type; #156 solved that differently (a `SecureVaultReadException` thrown from the decode helper), so that design is withdrawn. Do not reintroduce it.
>
> **Drift check (run first)**: `git diff --stat 48409d7a..HEAD -- AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt AetherAI/app/src/test/java/com/aetherai/app/SecureKeyVaultReadPolicyTest.kt`
> If either file changed since #156's head, compare the "Current state" excerpts against the live code before proceeding; on a mismatch, treat it as a STOP condition.

## Status

- **Priority**: P2
- **Effort**: S
- **Risk**: LOW
- **Depends on**: no other plan; requires PR #156 merged (planned against its head `48409d7a`)
- **Category**: security
- **Planned at**: commit `48409d7a`, 2026-12-12

## Why this matters

#156 made the vault read fail closed: a stored blob that cannot be decrypted now throws `SecureVaultReadException` instead of yielding an empty map, and `MainActivity` catches it at launch, tells the user, and pauses automatic restore. That part is done and should not be touched.

One path still turns a *successful* read into a failure. `loadProviderKeys` merges legacy plaintext values into the decrypted map and then calls `saveProviderKeys` to migrate them — inside the read. `saveProviderKeys` can now throw from five places (decode of the existing blob, encrypt, the commit check, the read-back check, the legacy-cleanup commit). If any of those throws, the whole read throws, and `MainActivity:353-370` treats it exactly like an unreadable vault: the user is told credentials "could not be opened", `savedKeys` stays empty, and automatic restore is paused — even though the keys were decrypted and are sitting in a local variable that gets discarded.

The cost is a device that cannot use its own credentials and a message that points at the wrong cause, with legacy values still on disk because the migration is what failed. The fix is to keep what was read and only fail when there is genuinely nothing readable.

## Current state

All line numbers verified on `48409d7a`.

`AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt:155-177` — the read and the migration call:

```kotlin
fun loadProviderKeys(context: Context, prefs: SharedPreferences): MutableMap<String, String> {
    val encryptedBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty()
    val legacyJson = prefs.getString("provider_keys_json", "").orEmpty()
    val legacyGemini = prefs.getString("gemini_key", "").orEmpty()
    val legacyOpenAi = prefs.getString("openai_key", "").orEmpty()
    val hasLegacy = legacyJson.isNotBlank() || legacyGemini.isNotBlank() || legacyOpenAi.isNotBlank()
    if (encryptedBlob.isBlank() && !hasLegacy) return mutableMapOf()
    val aead = getOrInitAead(context)
    val decryptedMap = if (encryptedBlob.isNotBlank()) decodeProviderKeysBlob(aead, encryptedBlob) else mutableMapOf()
    if (legacyJson.isNotBlank()) {
        val obj = try { JSONObject(legacyJson) } catch (error: Exception) {
            throw SecureVaultReadException("Legacy provider credentials could not be decoded. The original values were preserved.", error)
        }
        obj.keys().forEach { key ->
            val value = obj.optString(key, "")
            if (value.isNotBlank() && decryptedMap[key].isNullOrBlank()) decryptedMap[key] = value
        }
    }
    if (legacyGemini.isNotBlank() && decryptedMap["gemini"].isNullOrBlank()) decryptedMap["gemini"] = legacyGemini
    if (legacyOpenAi.isNotBlank() && decryptedMap["openai"].isNullOrBlank()) decryptedMap["openai"] = legacyOpenAi
    if (hasLegacy) saveProviderKeys(context, prefs, decryptedMap)
    return decryptedMap
}
```

`SecureKeyVault.kt:187-205` — the writer called from that read, and the five throwing points:

```kotlin
fun saveProviderKeys(context: Context, prefs: SharedPreferences, keysMap: Map<String, String>) {
    val cleanMap = keysMap.filterValues { it.isNotBlank() }
    val jsonPayload = JSONObject().apply { cleanMap.forEach { (k, v) -> put(k, v) } }.toString()
    val aead = getOrInitAead(context)
    val existingBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty()
    if (existingBlob.isNotBlank()) decodeProviderKeysBlob(aead, existingBlob)
    val encrypted = aead.encrypt(jsonPayload.toByteArray(Charsets.UTF_8), ASSOCIATED_DATA.toByteArray(Charsets.UTF_8))
    check(prefs.edit().putString(ENCRYPTED_KEYS_BLOB, Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit()) {
        "Android could not persist encrypted provider credentials."
    }
    val persisted = decodeProviderKeysBlob(aead, prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty())
    check(providerKeyMapsMatch(cleanMap, persisted)) {
        "Encrypted provider credentials failed read-back verification. Legacy recovery values were preserved."
    }
    check(prefs.edit().remove("provider_keys_json").remove("gemini_key").remove("openai_key").commit()) {
        "Encrypted provider credentials were verified, but legacy cleanup could not be committed."
    }
}
```

Supporting facts:

- `SecureVaultReadException` is declared at `SecureKeyVault.kt:25` as `class SecureVaultReadException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)`. Because it extends `IllegalStateException`, handlers that already catch restore `check(...)` failures cover it too — which is why `MainActivity:8796` needs no change.
- `getOrInitAead` at `SecureKeyVault.kt:67` returns a non-nullable `Aead`, so a Keystore failure surfaces as a throw, not as a null the caller must handle.
- The launch handler at `MainActivity.kt:353-370` catches any `Exception`, keeps the first message in `secureVaultReadFailure`, shows a toast, and `:385` adds `secureVaultReadFailure == null` to the auto-restore condition. Do not modify this; it is the correct behaviour for a genuinely unreadable vault.
- The existing test style for this area: `AetherAI/app/src/test/java/com/aetherai/app/SecureKeyVaultReadPolicyTest.kt` (62 lines). It is **Robolectric** (`@RunWith(RobolectricTestRunner::class)`), uses a `FixedAead` fake that can be made to fail, and asserts on `SecureVaultReadException` from `SecureKeyVault.decodeProviderKeysBlob`. `decodeProviderKeysBlob` is `internal` and takes an `Aead`, which is why it can be tested without a real Keystore. Match this file; do not invent a new test harness.
- The repo convention in this file: comments explain why a value is preserved, and messages never contain key material — see the two `"original values were preserved"` messages.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Compile | `(cd AetherAI && ./gradlew :app:compileFullDebugKotlin)` | `BUILD SUCCESSFUL` |
| Run the vault policy tests | `(cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.SecureKeyVaultReadPolicyTest")` | `BUILD SUCCESSFUL`, tests executed |
| Run the related suites | `(cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.ProviderKeyRestoreVerificationTest" --tests "com.aetherai.app.SystemBackupCredentialRoundTripTest" --tests "com.aetherai.app.SystemRestoreTransactionTest" --tests "com.aetherai.app.BackupRestoreReportTest")` | `BUILD SUCCESSFUL` |
| Confirm no empty-map fallback returned | `grep -n "return mutableMapOf()" AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` | exactly one match, the `encryptedBlob.isBlank() && !hasLegacy` early return |

If Gradle cannot start (`SDK location not found`, missing distribution and no network), STOP and report. Do not edit `local.properties`, `gradle.properties` or the wrapper.

## Scope

**In scope** (the only files you should modify):

- `AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` — the tail of `loadProviderKeys`, plus one small `internal` helper next to `decodeProviderKeysBlob`.
- `AetherAI/app/src/test/java/com/aetherai/app/SecureKeyVaultReadPolicyTest.kt` — add tests for the helper.
- `plans/README.md` — update this plan's status row after verification.

**Out of scope** (do NOT touch, even though they look related):

- `MainActivity.kt` — no change is needed. `SecureVaultReadException` is an `IllegalStateException`, so `:8796` already behaves like the surrounding `check(...)`, and `:353-370` is correct for genuinely unreadable vaults.
- `decodeProviderKeysBlob`, `saveProviderKeys`, `getOrInitAead` — their throwing behaviour is the point of #156.
- `loadLinkedAccountsJson` / `saveLinkedAccountsJson` — same shape of problem may exist there, but it has its own surface and its own tests; a separate plan.
- Any `ProviderKeyReadState` enum, `ProviderKeyLoad` sealed type, or `readProviderKeys` function. That design was withdrawn; #156 uses exceptions.
- The backup format, `tryAutoRestoreOnLaunch`, or the toast text.

## Git workflow

- Branch: `fix/001-vault-migration-keeps-keys` from the merge commit of #156.
- One or two commits, message style as in this repo's history (`git log --oneline -15`): lowercase area prefix, imperative, e.g. `vault: keep readable provider keys when legacy migration fails`.
- Do not push or open a PR unless the operator instructed it.

## Steps

### Step 1: Add a pure outcome helper

In `SecureKeyVault.kt`, directly after `decodeProviderKeysBlob`, add:

```kotlin
/**
 * A migration failure happens after the credentials were already read. Reporting it as an
 * unreadable vault would hide working keys and point the user at the wrong cause, so keep the
 * values and only fail when nothing readable came back.
 */
internal fun providerKeyReadOutcome(
    decrypted: MutableMap<String, String>,
    migrationFailure: Throwable?
): MutableMap<String, String> {
    if (migrationFailure != null && decrypted.isEmpty()) {
        throw SecureVaultReadException(
            "Stored provider credentials could not be migrated and no readable values were found. The original values were preserved.",
            migrationFailure
        )
    }
    return decrypted
}
```

**Verify**: `(cd AetherAI && ./gradlew :app:compileFullDebugKotlin)` → `BUILD SUCCESSFUL`.

### Step 2: Route the migration through it

In `loadProviderKeys`, replace the single line

```kotlin
        if (hasLegacy) saveProviderKeys(context, prefs, decryptedMap)
        return decryptedMap
```

with

```kotlin
        var migrationFailure: Exception? = null
        if (hasLegacy) {
            try {
                saveProviderKeys(context, prefs, decryptedMap)
            } catch (error: Exception) {
                migrationFailure = error
            }
        }
        return providerKeyReadOutcome(decryptedMap, migrationFailure)
```

Change nothing else in the function: the legacy-parse throw for malformed `provider_keys_json` stays as it is (that one happens before any value is merged, and it is a real read failure).

**Verify**: `grep -n "providerKeyReadOutcome" AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` → two matches: the helper definition and the `return providerKeyReadOutcome(decryptedMap, migrationFailure)` call.

### Step 3: Confirm the absent case still returns empty

The early return at the top of the function must remain the only path that yields an empty map for a device with nothing stored.

**Verify**: `grep -n "return mutableMapOf()" AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` → one match, on the `if (encryptedBlob.isBlank() && !hasLegacy) return mutableMapOf()` line.

### Step 4: Add the tests

In `SecureKeyVaultReadPolicyTest.kt`, add three tests using the existing imports and style (plain `@Test`, `assertThrows`, `assertEquals`):

```kotlin
    @Test fun readOutcomeReturnsKeysWhenMigrationFails() {
        val keys = mutableMapOf("gemini" to "secret-value")
        assertEquals(keys, SecureKeyVault.providerKeyReadOutcome(keys, IllegalStateException("commit failed")))
    }

    @Test fun readOutcomeFailsWhenMigrationFailsAndNothingWasRead() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.providerKeyReadOutcome(mutableMapOf(), IllegalStateException("commit failed"))
        }
    }

    @Test fun readOutcomePassesThroughWhenNothingFailed() {
        assertEquals(mutableMapOf<String, String>(), SecureKeyVault.providerKeyReadOutcome(mutableMapOf(), null))
    }
```

Do not add a test that calls `loadProviderKeys` itself: under Robolectric `getOrInitAead` cannot be given a fake `Aead`, so such a test would assert on Tink/Keystore behaviour rather than on this policy.

**Verify**: `(cd AetherAI && ./gradlew :app:testFullDebugUnitTest --tests "com.aetherai.app.SecureKeyVaultReadPolicyTest")` → `BUILD SUCCESSFUL`, 9 tests (6 existing + 3 new), no failures.

## Test plan

- New tests in `SecureKeyVaultReadPolicyTest.kt`, listed in step 4: migration failure with keys keeps them, migration failure with nothing read throws `SecureVaultReadException`, no failure passes through (including the empty map).
- Structural pattern: the existing tests in the same file, especially `providerCredentialAuthenticationFailureIsNotConvertedToEmptyMap`, which is the same "do not collapse a failure into an empty result" idea one layer down.
- Regression coverage is at the helper boundary, not end-to-end; the launch handler is verified by reading `MainActivity.kt:353-370` and confirming it is unchanged (`git diff --stat` shows no `MainActivity.kt`).
- Verification: the two test commands in the table → all pass, including 3 new tests.

## Done criteria

Machine-checkable. ALL must hold:

- [ ] `(cd AetherAI && ./gradlew :app:compileFullDebugKotlin)` exits 0
- [ ] `SecureKeyVaultReadPolicyTest` passes with 9 tests
- [ ] The four related suites in the commands table pass
- [ ] `grep -n "providerKeyReadOutcome" AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` → 1 definition + 1 call site in `loadProviderKeys`
- [ ] `grep -n "return mutableMapOf()" AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt` → exactly one match
- [ ] `git diff --stat` lists only `SecureKeyVault.kt` and `SecureKeyVaultReadPolicyTest.kt`
- [ ] No `ProviderKeyReadState`, `ProviderKeyLoad` or `readProviderKeys` appears anywhere in the diff
- [ ] No key material, ciphertext or passphrase appears in the diff or the new tests (use the literal `"secret-value"` as above)
- [ ] `plans/README.md` status row updated

## STOP conditions

Stop and report back (do not improvise) if:

- `loadProviderKeys` at `:155` does not match the excerpt, or `if (hasLegacy) saveProviderKeys(...)` is not the last statement before `return decryptedMap`.
- #156 has not merged, or `SecureVaultReadException` / `decodeProviderKeysBlob` are absent — then this plan is being run against the wrong base.
- Any existing vault or restore test fails for a reason other than the three new assertions.
- You conclude the migration-failure swallow hides a persistence bug that must be surfaced instead. That is a legitimate design objection: report it rather than picking one behaviour silently. In particular, if `saveProviderKeys` throws because the read-back check fails, that may deserve its own signal rather than being swallowed.
- Gradle cannot run in the environment.
- The change appears to require touching `MainActivity.kt`, `saveProviderKeys`, or the toast text.

## Maintenance notes

- Trade-off to keep in mind: swallowing the migration failure leaves legacy plaintext (`provider_keys_json`, `gemini_key`, `openai_key`) on disk until a later save succeeds. That is the status quo on failure, not a new exposure, and the next successful write removes those keys — but a persistently failing write means plaintext stays. If that becomes unacceptable, the follow-up is to surface a non-fatal "credentials not migrated" signal, not to throw from the read.
- Reviewer should scrutinise: that the legacy-parse `throw` for malformed JSON was not swallowed along with the migration call, and that the helper is only used at this one site.
- Deferred: the same read/migrate coupling in `loadLinkedAccountsJson`, and any user-facing way to see that migration is pending.
- If #156's author intended migration failure to be fatal, this plan should be marked REJECTED rather than merged — that decision belongs to the vault owner, not to an executor.
