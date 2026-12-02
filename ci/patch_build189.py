from pathlib import Path
import sys, re
r=Path(sys.argv[1])
def edit(rel,fn):
 p=r/rel;p.parent.mkdir(parents=True,exist_ok=True);old=p.read_text() if p.exists() else '';new=fn(old)
 if old!=new:p.write_text(new);print('UPDATED',rel)
controller=r'''package com.aetherai.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

object OwnerAccessPolicy {
    fun isValidPin(pin: String): Boolean = pin.matches(Regex("^[0-9]{6,12}$"))
    fun lockoutMillis(failedAttempts: Int): Long = when {
        failedAttempts >= 12 -> 30L * 60L * 1000L
        failedAttempts >= 8 -> 5L * 60L * 1000L
        failedAttempts >= 5 -> 30L * 1000L
        else -> 0L
    }
    fun isSessionActive(expiresAt: Long, now: Long): Boolean = expiresAt > now
}

/** Owner PIN and recovery verification use a non-exportable Android Keystore HMAC key. */
object OwnerAccessController {
    private const val PREFS = "nous_owner_access"
    private const val KEY_ALIAS = "nous_owner_access_hmac_v1"
    private const val PIN_SALT = "pin_salt"
    private const val PIN_HASH = "pin_hash"
    private const val RECOVERY_SALT = "recovery_salt"
    private const val RECOVERY_HASH = "recovery_hash"
    private const val FAILURES = "failed_attempts"
    private const val LOCKED_UNTIL = "locked_until"
    private const val SESSION_MODE = "session_mode"
    private const val SESSION_EXPIRY = "session_expiry"
    private val random = SecureRandom()

    fun isConfigured(context: Context): Boolean = prefs(context).contains(PIN_HASH) && prefs(context).contains(PIN_SALT)

    fun register(context: Context, pin: String): String? {
        if (!OwnerAccessPolicy.isValidPin(pin) || isConfigured(context)) return null
        val key = getOrCreateKey() ?: return null
        val pinSalt = ByteArray(32).also(random::nextBytes)
        val recovery = generateRecoveryCode()
        val recoverySalt = ByteArray(32).also(random::nextBytes)
        val pinHash = calculate(key, pinSalt, pin) ?: return null
        val recoveryHash = calculate(key, recoverySalt, recovery) ?: return null
        prefs(context).edit()
            .putString(PIN_SALT, encode(pinSalt)).putString(PIN_HASH, encode(pinHash))
            .putString(RECOVERY_SALT, encode(recoverySalt)).putString(RECOVERY_HASH, encode(recoveryHash))
            .putInt(FAILURES, 0).remove(LOCKED_UNTIL).apply()
        return recovery
    }

    /** Returns null on success, otherwise a safe user-facing error. */
    fun verifyPin(context: Context, pin: String): String? {
        val p = prefs(context)
        val lockout = lockoutMessage(p)
        if (lockout != null) return lockout
        if (!OwnerAccessPolicy.isValidPin(pin)) return "Enter your 6–12 digit owner PIN."
        val key = getExistingKey() ?: return "The secure owner key is unavailable. Your data has not been changed."
        val salt = decode(p.getString(PIN_SALT, "").orEmpty()) ?: return "Owner security data is incomplete. Use your recovery code."
        val expected = decode(p.getString(PIN_HASH, "").orEmpty()) ?: return "Owner security data is incomplete. Use your recovery code."
        val actual = calculate(key, salt, pin) ?: return "Secure verification is unavailable on this device."
        return if (MessageDigest.isEqual(expected, actual)) {
            clearFailures(p); null
        } else {
            recordFailure(p)
            lockoutMessage(p) ?: "That owner PIN is incorrect."
        }
    }

    /** Verify recovery and rotate both the owner PIN and one-time recovery code. */
    fun resetPinWithRecovery(context: Context, recoveryCode: String, newPin: String): String? {
        val p = prefs(context)
        if (lockoutMessage(p) != null || !OwnerAccessPolicy.isValidPin(newPin)) return null
        val key = getExistingKey() ?: return null
        val salt = decode(p.getString(RECOVERY_SALT, "").orEmpty()) ?: return null
        val expected = decode(p.getString(RECOVERY_HASH, "").orEmpty()) ?: return null
        val actual = calculate(key, salt, recoveryCode.trim().uppercase()) ?: return null
        if (!MessageDigest.isEqual(expected, actual)) { recordFailure(p); return null }
        val nextRecovery = generateRecoveryCode()
        val pinSalt = ByteArray(32).also(random::nextBytes)
        val recoverySalt = ByteArray(32).also(random::nextBytes)
        val pinHash = calculate(key, pinSalt, newPin) ?: return null
        val recoveryHash = calculate(key, recoverySalt, nextRecovery) ?: return null
        p.edit().putString(PIN_SALT, encode(pinSalt)).putString(PIN_HASH, encode(pinHash))
            .putString(RECOVERY_SALT, encode(recoverySalt)).putString(RECOVERY_HASH, encode(recoveryHash))
            .putInt(FAILURES, 0).remove(LOCKED_UNTIL).apply()
        return nextRecovery
    }

    fun startOwnerSession(context: Context) {
        prefs(context).edit().putString(SESSION_MODE, "owner")
            .putLong(SESSION_EXPIRY, System.currentTimeMillis() + 12L * 60L * 60L * 1000L).apply()
    }

    fun clearSession(context: Context) {
        prefs(context).edit().remove(SESSION_MODE).remove(SESSION_EXPIRY).apply()
    }

    fun isOwnerSessionActive(context: Context, now: Long = System.currentTimeMillis()): Boolean {
        val p = prefs(context)
        return p.getString(SESSION_MODE, "") == "owner" &&
            OwnerAccessPolicy.isSessionActive(p.getLong(SESSION_EXPIRY, 0L), now)
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun getExistingKey(): SecretKey? = runCatching {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        store.getKey(KEY_ALIAS, null) as? SecretKey
    }.getOrNull()

    private fun getOrCreateKey(): SecretKey? = runCatching {
        getExistingKey()?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_SIGN)
            .setDigests(KeyProperties.DIGEST_SHA256).setKeySize(256).build())
        generator.generateKey()
    }.getOrNull()

    private fun calculate(key: SecretKey, salt: ByteArray, value: String): ByteArray? = runCatching {
        Mac.getInstance("HmacSHA256").apply { init(key); update(salt) }.doFinal(value.toByteArray(Charsets.UTF_8))
    }.getOrNull()

    private fun generateRecoveryCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val chars = CharArray(16) { alphabet[random.nextInt(alphabet.length)] }
        return chars.concatToString().chunked(4).joinToString("-")
    }

    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(value: String): ByteArray? = runCatching { Base64.decode(value, Base64.NO_WRAP) }.getOrNull()

    private fun lockoutMessage(p: android.content.SharedPreferences): String? {
        val until = p.getLong(LOCKED_UNTIL, 0L)
        val remaining = until - System.currentTimeMillis()
        if (remaining <= 0L) { if (until != 0L) p.edit().remove(LOCKED_UNTIL).apply(); return null }
        return "Too many failed attempts. Try again in ${((remaining + 999L) / 1000L)} seconds."
    }

    private fun recordFailure(p: android.content.SharedPreferences) {
        val count = p.getInt(FAILURES, 0) + 1
        val duration = OwnerAccessPolicy.lockoutMillis(count)
        val editor = p.edit().putInt(FAILURES, count)
        if (duration > 0L) editor.putLong(LOCKED_UNTIL, System.currentTimeMillis() + duration)
        editor.apply()
    }

    private fun clearFailures(p: android.content.SharedPreferences) {
        p.edit().putInt(FAILURES, 0).remove(LOCKED_UNTIL).apply()
    }
}
'''
edit('app/src/main/java/com/aetherai/app/data/OwnerAccessController.kt',lambda s:controller)
edit('app/build.gradle.kts',lambda s:s.replace('versionCode = 188','versionCode = 189',1).replace('versionName = "1.10.142"','versionName = "1.10.143"',1))
def main(s):
 s=s.replace('''    val context = LocalContext.current
    val memoryEnabledState''','''    val context = LocalContext.current
    var ownerConfigured by remember { mutableStateOf(com.aetherai.app.data.OwnerAccessController.isConfigured(context)) }
    var ownerUnlocked by remember { mutableStateOf(false) }
    var ownerGateError by remember { mutableStateOf("") }
    val memoryEnabledState''',1)
 marker='''    val prefs = remember { context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE) }
'''
 lifecycle='''    val prefs = remember { context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE) }
    val ownerLifecycle = context as? androidx.lifecycle.LifecycleOwner
    DisposableEffect(ownerLifecycle, ownerUnlocked) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP && ownerUnlocked) {
                com.aetherai.app.data.OwnerAccessController.clearSession(context)
                (context as? android.app.Activity)?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                ownerUnlocked = false
            }
        }
        ownerLifecycle?.lifecycle?.addObserver(observer)
        onDispose { ownerLifecycle?.lifecycle?.removeObserver(observer) }
    }
    DisposableEffect(ownerUnlocked) {
        val window = (context as? android.app.Activity)?.window
        if (ownerUnlocked) window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        else window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { }
    }
'''
 if marker not in s:raise Exception('prefs marker missing')
 s=s.replace(marker,lifecycle,1)
 s=s.replace('''                    onExport={ exportTarget = currentChatTitle to messages.toList() },
                    onToggleExpand={''','''                    onExport={ exportTarget = currentChatTitle to messages.toList() },
                    onLock={ com.aetherai.app.data.OwnerAccessController.clearSession(context); ownerUnlocked=false },
                    onToggleExpand={''',1)
 s=re.sub(r'(onCopyChat=\{copyText\(messages\.joinToString\("\\n\\n"\) \{ \(if\(it\.fromUser\) "You: " else "NOUS: "\)\+it\.text \}\)\})\)',r'\1, onLock={ com.aetherai.app.data.OwnerAccessController.clearSession(context); ownerUnlocked=false })',s,count=1)
 s=s.replace(r'onCopyChat={copyText(messages.joinToString("\n\n") { (if(it.fromUser) "You: " else "NOUS: ")+it.text })})',r'onCopyChat={copyText(messages.joinToString("\n\n") { (if(it.fromUser) "You: " else "NOUS: ")+it.text })}, onLock={ com.aetherai.app.data.OwnerAccessController.clearSession(context); ownerUnlocked=false })',1)
 s=s.replace('''                    onExport={ exportTarget=currentChatTitle to messages.toList() },
                    onToggleExpand={''','''                    onExport={ exportTarget=currentChatTitle to messages.toList() },
                    onLock={ com.aetherai.app.data.OwnerAccessController.clearSession(context); ownerUnlocked=false },
                    onToggleExpand={''',1)
 ending='''    }

}

private fun saveBitmapToGallery'''
 overlay='''    }

    if (!ownerUnlocked) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {},
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            OwnerAccessGate(
                configured = ownerConfigured,
                onRegister = { pin ->
                    val code = com.aetherai.app.data.OwnerAccessController.register(context, pin)
                    if (code != null) ownerConfigured = true
                    code
                },
                onVerify = { pin -> com.aetherai.app.data.OwnerAccessController.verifyPin(context, pin) },
                onRecover = { code, pin -> com.aetherai.app.data.OwnerAccessController.resetPinWithRecovery(context, code, pin) },
                onUnlock = {
                    com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
                    ownerUnlocked = true
                    ownerGateError = ""
                },
                errorText = ownerGateError,
                onError = { ownerGateError = it }
            )
        }
    }

}

private fun saveBitmapToGallery'''
 if ending not in s:raise Exception('NousApp ending marker missing')
 return s.replace(ending,overlay,1)
edit('app/src/main/java/com/aetherai/app/MainActivity.kt',main)
def headers(s):
 s=s.replace('''onCopyChat:()->Unit,onExport:()->Unit,onToggleExpand:()->Unit) {''','''onCopyChat:()->Unit,onExport:()->Unit,onLock:()->Unit={},onToggleExpand:()->Unit) {''',1)
 s=s.replace('''    DropdownMenuItem(text={Text("Settings & models")},leadingIcon={Icon(Icons.Default.Tune,null)},onClick={menu=false;onSettings()})''','''    DropdownMenuItem(text={Text("Settings & models")},leadingIcon={Icon(Icons.Default.Tune,null)},onClick={menu=false;onSettings()})
    DropdownMenuItem(text={Text("Lock NOUS")},leadingIcon={Icon(Icons.Default.Lock,null)},onClick={menu=false;onLock()})''',1)
 s=s.replace('''    onCopyChat: () -> Unit = {},
    showExpandToggle: Boolean = false,''','''    onCopyChat: () -> Unit = {},
    onLock: () -> Unit = {},
    showExpandToggle: Boolean = false,''',1)
 s=s.replace('''        IconButton(onClick = onSettings) {
            NousCustomIcon(type = NousIconType.TUNE, tint = Muted, size = 21.dp)
        }''','''        IconButton(onClick = onLock) { Icon(Icons.Default.Lock, contentDescription = "Lock NOUS", tint = Muted, modifier = Modifier.size(20.dp)) }
        IconButton(onClick = onSettings) {
            NousCustomIcon(type = NousIconType.TUNE, tint = Muted, size = 21.dp)
        }''',1)
 return s
edit('app/src/main/java/com/aetherai/app/MainActivity.kt',headers)
gate=r'''@Composable
private fun OwnerAccessGate(
    configured: Boolean,
    onRegister: (String) -> String?,
    onVerify: (String) -> String?,
    onRecover: (String, String) -> String?,
    onUnlock: () -> Unit,
    errorText: String,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    var mode by remember(configured) { mutableStateOf(if (configured) "unlock" else "setup") }
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var recovery by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf<String?>(null) }
    val isRecoveryReset = mode == "recover"
    Surface(color = Ink, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            NousLogoMark(size = 68.dp)
            Spacer(Modifier.height(18.dp))
            Text(if (recoveryCode != null) "Save your recovery code" else if (mode == "setup") "Secure your NOUS assistant" else if (isRecoveryReset) "Recover owner access" else "Owner verification",
                color = OnInk, fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(if (recoveryCode != null) "This code can reset your owner PIN. It is shown only once each time it is rotated. Store it somewhere private."
                else if (mode == "setup") "Create an owner PIN. Only the owner should know it. NOUS locks when the app is closed or moved to the background."
                else if (isRecoveryReset) "Enter your recovery code and choose a new 6–12 digit owner PIN."
                else "Enter your owner PIN to unlock your personal assistant.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            if (recoveryCode != null) {
                Surface(color = Panel, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Cyan.copy(alpha = 0.5f)), modifier = Modifier.fillMaxWidth()) {
                    Text(recoveryCode.orEmpty(), color = Cyan, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(18.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("NOUS recovery code", recoveryCode.orEmpty()))
                    android.widget.Toast.makeText(context, "Recovery code copied", android.widget.Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.fillMaxWidth()) { Text("Copy recovery code") }
                Button(onClick = { recoveryCode = null; pin = ""; confirm = ""; recovery = ""; onUnlock() }, modifier = Modifier.fillMaxWidth()) {
                    Text("I've saved my recovery code")
                }
            } else {
                if (isRecoveryReset) {
                    OutlinedTextField(value = recovery, onValueChange = { recovery = it.uppercase().take(24) },
                        label = { Text("Recovery code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                }
                OutlinedTextField(value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(12) },
                    label = { Text(if (mode == "unlock") "Owner PIN" else "New owner PIN") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth())
                if (mode != "unlock") {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = confirm, onValueChange = { confirm = it.filter(Char::isDigit).take(12) },
                        label = { Text("Confirm PIN") }, singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                }
                if (errorText.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(errorText, color = Color(0xFFFF9B9B), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    onError("")
                    if (mode == "unlock") {
                        val failure = onVerify(pin)
                        if (failure == null) onUnlock() else onError(failure)
                    } else if (!com.aetherai.app.data.OwnerAccessPolicy.isValidPin(pin)) {
                        onError("Choose a PIN containing 6–12 digits.")
                    } else if (pin != confirm) {
                        onError("The PIN entries do not match.")
                    } else if (mode == "setup") {
                        val code = onRegister(pin)
                        if (code == null) onError("Secure owner registration failed. Check Android Keystore availability and try again.") else recoveryCode = code
                    } else {
                        val code = onRecover(recovery, pin)
                        if (code == null) onError("Recovery code is incorrect, expired by lockout, or secure storage is unavailable.") else recoveryCode = code
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(if (mode == "unlock") "Unlock NOUS" else if (mode == "setup") "Create owner security" else "Reset PIN") }
                if (configured && mode == "unlock") {
                    TextButton(onClick = { mode = "recover"; pin = ""; confirm = ""; onError("") }) { Text("Forgot PIN? Use recovery code", color = Cyan) }
                } else if (configured && isRecoveryReset) {
                    TextButton(onClick = { mode = "unlock"; recovery = ""; pin = ""; confirm = ""; onError("") }) { Text("Back to owner PIN", color = Cyan) }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Owner security is local to this device. Your PIN is never sent to an AI provider.", color = Muted, fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

'''
edit('app/src/main/java/com/aetherai/app/MainActivity.kt',lambda s:s.replace('private fun saveBitmapToGallery(',gate+'private fun saveBitmapToGallery(',1))
def phone(s):
 marker='''    ): PhoneCommandOutcome {
        val (auditCap, auditTarget) = auditTagFor(command)'''
 repl='''    ): PhoneCommandOutcome {
        if (!OwnerAccessController.isOwnerSessionActive(context)) {
            return PhoneCommandOutcome(handled = true, replyText = "Phone actions are locked until the NOUS owner unlocks this app.", modelId = "owner-lock", shouldSpeak = false)
        }
        val (auditCap, auditTarget) = auditTagFor(command)'''
 if marker not in s:raise Exception('Phone executor marker missing')
 return s.replace(marker,repl,1)
edit('app/src/main/java/com/aetherai/app/data/PhoneCommandExecutor.kt',phone)
test='''package com.aetherai.app.data
import org.junit.Assert.*
import org.junit.Test
class OwnerAccessPolicyTest {
 @Test fun ownerPinMustBeSixToTwelveDigits(){assertFalse(OwnerAccessPolicy.isValidPin("12345"));assertTrue(OwnerAccessPolicy.isValidPin("123456"));assertTrue(OwnerAccessPolicy.isValidPin("123456789012"));assertFalse(OwnerAccessPolicy.isValidPin("12345a"));assertFalse(OwnerAccessPolicy.isValidPin("1234567890123"))}
 @Test fun repeatedFailuresTriggerIncreasingLockouts(){assertEquals(0L,OwnerAccessPolicy.lockoutMillis(4));assertEquals(30000L,OwnerAccessPolicy.lockoutMillis(5));assertEquals(300000L,OwnerAccessPolicy.lockoutMillis(8));assertEquals(1800000L,OwnerAccessPolicy.lockoutMillis(12))}
 @Test fun ownerSessionMustNotBeExpired(){assertTrue(OwnerAccessPolicy.isSessionActive(2000L,1000L));assertFalse(OwnerAccessPolicy.isSessionActive(1000L,1000L));assertFalse(OwnerAccessPolicy.isSessionActive(0L,1000L))}
}
'''
edit('app/src/test/java/com/aetherai/app/data/OwnerAccessPolicyTest.kt',lambda s:test)
changelog='''# Build189 / NOUS 1.10.143

## Owner security foundation
- Added first-run owner PIN registration (6–12 digits) and mandatory owner verification on every app launch.
- PIN and recovery-code verifiers use HMAC-SHA256 with a non-exportable Android Keystore key; plaintext PINs are never stored or sent to providers.
- Added a one-time recovery code, recovery-based PIN rotation, constant-time verifier comparison, and escalating failed-attempt lockouts.
- Locks the app when the activity leaves the foreground and offers a manual Lock NOUS action from chat and other top-level tabs.
- Applies Android FLAG_SECURE while locked to protect the owner gate from screenshots and recents previews.
- Phone command execution now requires an active owner session, including calls that originate outside the visible chat UI.
- No new runtime dependencies.

## Verification
- Unit tests cover PIN policy, lockout escalation, and session expiry.
- Full CI build and test suite required.
- Guest access is not yet included in this build; it is the next security milestone and must be time-limited, chat-only, non-persistent, and unable to access owner settings/history/keys/memory/actions.
'''
edit('BUILD189_CHANGELOG.md',lambda s:changelog)
print('Build189 patch complete')
