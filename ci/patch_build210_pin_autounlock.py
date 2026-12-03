#!/usr/bin/env python3
"""Build210 owner PIN auto-unlock enhancement; idempotent and fail-closed."""
from pathlib import Path
import sys

root = Path(sys.argv[1])
controller = root / "app/src/main/java/com/aetherai/app/data/OwnerAccessController.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"

s = controller.read_text()
if 'private const val PIN_LENGTH = "pin_length"' not in s:
    s = s.replace('    private const val PIN_HASH = "pin_hash"\n',
                  '    private const val PIN_HASH = "pin_hash"\n    private const val PIN_LENGTH = "pin_length"\n', 1)
if '.putInt(PIN_LENGTH, pin.length)' not in s:
    s = s.replace('.putString(PIN_SALT, encode(pinSalt)).putString(PIN_HASH, encode(pinHash))',
                  '.putString(PIN_SALT, encode(pinSalt)).putString(PIN_HASH, encode(pinHash))\n            .putInt(PIN_LENGTH, pin.length)', 1)
if 'fun expectedPinLength(context: Context): Int' not in s:
    anchor = '    /** Returns null on success, otherwise a safe user-facing error. */\n'
    addition = '    /** Stored length is non-secret metadata used only to submit a complete PIN without guessing. */\n    fun expectedPinLength(context: Context): Int = prefs(context).getInt(PIN_LENGTH, 0).takeIf { it in 6..12 } ?: 0\n\n'
    if anchor not in s: raise SystemExit("OwnerAccessController insertion point missing")
    s = s.replace(anchor, addition + anchor, 1)
# A successful legacy verification learns the length without recording it on failed attempts.
needle = '            clearFailures(p); null\n'
if needle in s:
    s = s.replace(needle, '            p.edit().putInt(PIN_LENGTH, pin.length).apply()\n            clearFailures(p); null\n', 1)
# Recovery rotation also updates length.
# Scope the recovery update to resetPinWithRecovery; registration also writes recovery hashes.
start = s.find('    fun resetPinWithRecovery(')
if start < 0: raise SystemExit("PIN recovery function missing")
end = s.find('    fun startOwnerSession(', start)
if end < 0: raise SystemExit("PIN recovery function end missing")
recovery = s[start:end]
needle = '.putString(RECOVERY_SALT, encode(recoverySalt)).putString(RECOVERY_HASH, encode(recoveryHash))'
if '.putInt(PIN_LENGTH, newPin.length)' not in recovery:
    if needle not in recovery: raise SystemExit("PIN recovery persistence anchor missing")
    recovery = recovery.replace(needle, needle + '\n            .putInt(PIN_LENGTH, newPin.length)', 1)
s = s[:start] + recovery + s[end:]
controller.write_text(s)

s = activity.read_text()
old = '''                OutlinedTextField(value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(12) },
                    label = { Text(if (mode == "unlock") "Owner PIN" else "New owner PIN") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth())'''
new = '''                val submitOwnerPin: (String) -> Unit = { candidate ->
                    if (mode == "unlock" && candidate.length in 6..12) {
                        onError("")
                        val failure = onVerify(candidate)
                        if (failure == null) onUnlock() else onError(failure)
                    }
                }
                OutlinedTextField(value = pin, onValueChange = { entered ->
                    val next = entered.filter(Char::isDigit).take(12)
                    pin = next
                    val expectedLength = com.aetherai.app.data.OwnerAccessController.expectedPinLength(context)
                    if (mode == "unlock" && expectedLength in 6..12 && next.length == expectedLength) {
                        submitOwnerPin(next)
                    }
                },
                    label = { Text(if (mode == "unlock") "Owner PIN" else "New owner PIN") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword,
                        imeAction = if (mode == "unlock") ImeAction.Done else ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitOwnerPin(pin) }),
                    modifier = Modifier.fillMaxWidth())'''
if old in s:
    s = s.replace(old, new, 1)
elif new not in s:
    raise SystemExit("OwnerAccessGate PIN field did not match expected Build209 source")
# Keep explicit button as accessible fallback, but prevent second verification after auto-unlock by dialog teardown.
activity.write_text(s)
print("Build210 PIN auto-unlock patch applied.")
