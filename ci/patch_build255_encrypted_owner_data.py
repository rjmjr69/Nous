#!/usr/bin/env python3
from pathlib import Path
import re, shutil, sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parent
app = root / "app"
main = app / "src/main/java/com/aetherai/app"
tests = app / "src/test/java/com/aetherai/app"

def replace_once(path, old, new, label):
    text = path.read_text()
    if old not in text:
        if new in text:
            print("Already applied:", label)
            return
        raise SystemExit("Missing anchor for " + label + "; refusing partial patch.")
    if text.count(old) != 1:
        raise SystemExit("Ambiguous anchor for " + label)
    path.write_text(text.replace(old, new, 1))
    print("Applied:", label)

# Overlay files are the complete reviewed source/test replacements.
overlay = repo / "overlays/build255"
shutil.copyfile(overlay / "ConversationStore.kt", main / "ConversationStore.kt")
shutil.copyfile(overlay / "NousMemoryStore.kt", main / "data/NousMemoryStore.kt")
shutil.copyfile(overlay / "ConversationStoreTest.kt", tests / "ConversationStoreTest.kt")
shutil.copyfile(overlay / "NousMemoryStoreTest.kt", tests / "NousMemoryStoreTest.kt")

# Extend existing Tink AEAD purpose limits; preserve the default 128 KiB cap.
p = main / "SecureKeyVault.kt"
s = p.read_text()
anchor = '    /** Encrypt bounded app-private state with a purpose-specific AEAD domain. */'
helpers = '''    private fun localDataPlaintextLimit(purpose: String): Int = when {
        purpose == "research_workspace_v2" -> 1_500_000
        purpose == "system_restore_transaction_v1" -> 8 * 1024 * 1024
        purpose == "conversation_index_v1" -> 256 * 1024
        purpose.startsWith("conversation_file_") -> 1_500_000
        else -> 128 * 1024
    }

    private fun localDataCiphertextLimit(purpose: String): Int = when {
        purpose == "research_workspace_v2" -> 2_500_000
        purpose == "system_restore_transaction_v1" -> 16 * 1024 * 1024
        purpose == "conversation_index_v1" -> 400_000
        purpose.startsWith("conversation_file_") -> 3_000_000
        else -> 200_000
    }

'''
if helpers not in s:
    if anchor not in s: raise SystemExit("SecureKeyVault helper anchor missing.")
    s = s.replace(anchor, helpers + anchor, 1)
s = s.replace('val maxBytes = when (purpose) { "research_workspace_v2" -> 1_500_000; "system_restore_transaction_v1" -> 8 * 1024 * 1024; else -> 128 * 1024 }', 'val maxBytes = localDataPlaintextLimit(purpose)', 1)
s = s.replace('val maxCiphertextChars = when (purpose) { "research_workspace_v2" -> 2_500_000; "system_restore_transaction_v1" -> 16 * 1024 * 1024; else -> 200_000 }', 'val maxCiphertextChars = localDataCiphertextLimit(purpose)', 1)
s = s.replace('val maxBytes = when (purpose) { "research_workspace_v2" -> 1_500_000; "system_restore_transaction_v1" -> 8 * 1024 * 1024; else -> 128 * 1024 }', 'val maxBytes = localDataPlaintextLimit(purpose)', 1)
p.write_text(s)

# Portable memory backup: serialize plaintext only inside the outer passphrase-encrypted envelope.
p = main / "SecureKeyVault.kt"
s = p.read_text()
old = '''        put("researchWorkspaceSnapshot", com.aetherai.app.agent.ResearchWorkspaceStore.create(context).exportForBackup())
        put("preferenceFiles", JSONObject().apply {
            listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",
                "nous_assistant_persona", "nous_persistent_memory").forEach { fileName ->'''
new = '''        put("researchWorkspaceSnapshot", com.aetherai.app.agent.ResearchWorkspaceStore.create(context).exportForBackup())
        // Persistent memory is decrypted locally, then protected only by the outer user-passphrase backup envelope.
        // Never export device-bound Keystore ciphertext as if it were portable.
        put("persistentMemoryJson", com.aetherai.app.data.NousMemoryStore.exportFactsJson(context))
        put("persistentMemoryEnabled", com.aetherai.app.data.NousMemoryStore.isMemoryEnabled(context))
        put("preferenceFiles", JSONObject().apply {
            listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",
                "nous_assistant_persona").forEach { fileName ->'''
replace_once(p, old, new, "portable persistent memory backup export")

old = '''                val values = prefFiles.optJSONObject(fileName) ?: return@forEach
                val editor = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit()'''
new = '''                val values = prefFiles.optJSONObject(fileName) ?: return@forEach
                if (fileName == "nous_persistent_memory") {
                    // Older backups stored legacy plaintext facts inside the outer encrypted envelope.
                    // Ignore any device-bound ciphertext from intermediate builds.
                    if (restoreAssistantData) {
                        if (values.has("memory_enabled")) com.aetherai.app.data.NousMemoryStore.setMemoryEnabled(context, values.optBoolean("memory_enabled", true))
                        val legacyFacts = values.optString("facts_json", "")
                        if (legacyFacts.isNotBlank()) com.aetherai.app.data.NousMemoryStore.restoreFactsJson(context, legacyFacts)
                    }
                    return@forEach
                }
                val editor = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit()'''
replace_once(p, old, new, "legacy memory backup compatibility")

old = '''        if (restoreConnectorTokens) {
            val connectorTokens = workspace.optJSONObject("connectorTokens")'''
new = '''        if (restoreAssistantData && workspace.has("persistentMemoryJson")) {
            val memoryJson = workspace.optString("persistentMemoryJson", "")
            if (memoryJson.isNotBlank()) com.aetherai.app.data.NousMemoryStore.restoreFactsJson(context, memoryJson)
            if (workspace.has("persistentMemoryEnabled")) {
                com.aetherai.app.data.NousMemoryStore.setMemoryEnabled(context, workspace.optBoolean("persistentMemoryEnabled", true))
            }
        }
        if (restoreConnectorTokens) {
            val connectorTokens = workspace.optJSONObject("connectorTokens")'''
replace_once(p, old, new, "portable persistent memory backup restore")
p.write_text(s)

# Enable the owner-data gate before any conversation read and use the Keystore-backed cipher.
p = main / "MainActivity.kt"
s = p.read_text()
old = '''        val ownerDataGate = OwnerDataAccessGate()
        val store = ConversationStore(filesDir) { ownerDataGate.canAccessOwnerData() }
        runCatching { SecureKeyVault.recoverPendingSystemRestore(this, store) }.getOrNull()?.let { notice ->
            android.widget.Toast.makeText(this, notice, android.widget.Toast.LENGTH_LONG).show()
        }
        // One-time move of the old single rolling history into the first saved chat.
        val legacy = loadMessages(prefs.getString("chat_history", "[]").orEmpty())
        if (store.list().isEmpty() && legacy.isNotEmpty()) {
            store.save(store.newId(), legacy)
            prefs.edit().remove("chat_history").apply()
        }
        val startId = store.list().firstOrNull()?.id ?: store.newId()'''
new = '''        val ownerLockEnabledAtStartup = prefs.getBoolean(
            "owner_app_lock_enabled",
            com.aetherai.app.data.OwnerAppLockPolicy.defaultEnabled(com.aetherai.app.data.OwnerAccessController.isConfigured(this))
        )
        val ownerDataGate = OwnerDataAccessGate().apply {
            enforcementEnabled = true
            ownerUnlocked = !ownerLockEnabledAtStartup
            guestMode = false
        }
        val store = ConversationStore(filesDir, { ownerDataGate.canAccessOwnerData() }, SecureConversationCipher(this))
        if (ownerDataGate.canAccessOwnerData()) {
            runCatching { SecureKeyVault.recoverPendingSystemRestore(this, store) }.getOrNull()?.let { notice ->
                android.widget.Toast.makeText(this, notice, android.widget.Toast.LENGTH_LONG).show()
            }
            if (!store.migrateLegacyData() && store.lastReadError != null) {
                android.widget.Toast.makeText(this, store.lastReadError, android.widget.Toast.LENGTH_LONG).show()
            }
            val legacy = loadMessages(prefs.getString("chat_history", "[]").orEmpty())
            if (store.lastReadError == null && store.list().isEmpty() && legacy.isNotEmpty()) {
                val legacyId = store.newId()
                runCatching { store.save(legacyId, legacy) }
                if (runCatching { store.load(legacyId) == legacy }.getOrDefault(false)) prefs.edit().remove("chat_history").commit()
            }
        }
        val startId = if (ownerDataGate.canAccessOwnerData()) store.list().firstOrNull()?.id ?: store.newId() else store.newId()'''
replace_once(p, old, new, "startup owner gate and encrypted conversation store")
s = p.read_text()
s = s.replace("        ownerDataGate.enforcementEnabled = true\n        setContent {", "        setContent {", 1)
s = s.replace("initialMessages = store.load(startId),", "initialMessages = if (ownerDataGate.canAccessOwnerData()) store.load(startId) else emptyList(),", 1)
p.write_text(s)
replace_once(p, '        if (savedKeys.isEmpty() || isFreshInstall) {', '        if (ownerDataGate.canAccessOwnerData() && (savedKeys.isEmpty() || isFreshInstall)) {', "defer auto-restore until owner unlock")

# Memory state is not read until the owner is unlocked; guest/locked states clear the in-memory copy.
replace_once(p,
'''    val memoryFactsState = remember { mutableStateOf(com.aetherai.app.data.NousMemoryStore.loadFacts(context)) }
    var memoryFacts by memoryFactsState''',
'''    val memoryFactsState = remember { mutableStateOf(emptyList<com.aetherai.app.data.MemoryFact>()) }
    var memoryFacts by memoryFactsState
    val memoryStorageNoticeState = remember { mutableStateOf<String?>(null) }
    var memoryStorageNotice by memoryStorageNoticeState
    LaunchedEffect(ownerUnlocked, guestMode) {
        if (ownerUnlocked && !guestMode) {
            val loaded = runCatching { com.aetherai.app.data.NousMemoryStore.loadFacts(context) }
            if (loaded.isSuccess) {
                memoryFacts = loaded.getOrDefault(emptyList())
                memoryStorageNotice = null
            } else {
                memoryFacts = emptyList()
                memoryStorageNotice = loaded.exceptionOrNull()?.message ?: "Saved memory could not be unlocked; stored data was preserved."
            }
        } else {
            memoryFacts = emptyList()
            memoryStorageNotice = null
        }
    }''', "defer memory load until owner authentication")

# Thread the memory storage warning into the existing settings binding.
replace_once(p,
'''    val memoryFacts: MutableState<List<com.aetherai.app.data.MemoryFact>>,
    val newMemoryDraft: MutableState<String>,''',
'''    val memoryFacts: MutableState<List<com.aetherai.app.data.MemoryFact>>,
    val memoryStorageNotice: MutableState<String?>,
    val newMemoryDraft: MutableState<String>,''', "memory notice binding field")
replace_once(p,
'''    var memoryFacts by bindings.memoryFacts
    var newMemoryDraft by bindings.newMemoryDraft''',
'''    var memoryFacts by bindings.memoryFacts
    var memoryStorageNotice by bindings.memoryStorageNotice
    var newMemoryDraft by bindings.newMemoryDraft''', "memory notice binding state")
replace_once(p,
'''                                    memoryFacts = memoryFactsState,
                                    newMemoryDraft = newMemoryDraftState,''',
'''                                    memoryFacts = memoryFactsState,
                                    memoryStorageNotice = memoryStorageNoticeState,
                                    newMemoryDraft = newMemoryDraftState,''', "memory notice binding call")

# Make memory UI writes fail visibly without replacing unreadable ciphertext.
replace_once(p,
'''                        memoryFacts = com.aetherai.app.data.NousMemoryStore.addFact(context, candidate, cat)
                        newMemoryDraft = ""''',
'''                        val saved = runCatching { com.aetherai.app.data.NousMemoryStore.addFact(context, candidate, cat) }
                        if (saved.isSuccess) {
                            memoryFacts = saved.getOrDefault(emptyList())
                            memoryStorageNotice = null
                            newMemoryDraft = ""
                        } else {
                            memoryStorageNotice = saved.exceptionOrNull()?.message ?: "Saved memory could not be updated; existing data was preserved."
                        }''', "memory add fail-closed handling")
replace_once(p,
'''                            onClick = {
                                memoryFacts = com.aetherai.app.data.NousMemoryStore.removeFact(context, fact.id)
                            },''',
'''                            onClick = {
                                val saved = runCatching { com.aetherai.app.data.NousMemoryStore.removeFact(context, fact.id) }
                                if (saved.isSuccess) {
                                    memoryFacts = saved.getOrDefault(emptyList())
                                    memoryStorageNotice = null
                                } else {
                                    memoryStorageNotice = saved.exceptionOrNull()?.message ?: "Saved memory could not be updated; existing data was preserved."
                                }
                            },''', "memory remove fail-closed handling")
replace_once(p,
'''                        onClick = {
                            com.aetherai.app.data.NousMemoryStore.clearFacts(context)
                            memoryFacts = emptyList()
                        }''',
'''                        onClick = {
                            val cleared = runCatching { com.aetherai.app.data.NousMemoryStore.clearFacts(context) }
                            if (cleared.isSuccess) {
                                memoryFacts = emptyList()
                                memoryStorageNotice = null
                            } else {
                                memoryStorageNotice = cleared.exceptionOrNull()?.message ?: "Saved memory could not be cleared; existing data was preserved."
                            }
                        }''', "memory clear fail-closed handling")
replace_once(p,
'''        if (memoryFacts.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {''',
'''        memoryStorageNotice?.let { notice ->
            Text(notice, color = Color(0xFFFFB4A9), fontSize = 11.sp)
        }
        if (memoryFacts.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {''', "memory storage warning disclosure")

# All model prompt assembly sites require an authenticated owner, not merely a non-guest flag.
s = p.read_text()
s = s.replace("if (memoryEnabled && !guestMode) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null",
              "if (memoryEnabled && ownerUnlocked && !guestMode) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null")
p.write_text(s)

# Automatic memory extraction is also owner-only and error-safe.
replace_once(p,
'''        if (!guestMode && memoryEnabled && prompt.isNotBlank()) {
            com.aetherai.app.data.NousMemoryStore.extractMemoryCommand(prompt)?.let { (cat, factText) ->
                memoryFacts = com.aetherai.app.data.NousMemoryStore.addFact(context, factText, cat)
            }
        }''',
'''        if (!guestMode && ownerUnlocked && memoryEnabled && prompt.isNotBlank()) {
            com.aetherai.app.data.NousMemoryStore.extractMemoryCommand(prompt)?.let { (cat, factText) ->
                val saved = runCatching { com.aetherai.app.data.NousMemoryStore.addFact(context, factText, cat) }
                if (saved.isSuccess) {
                    memoryFacts = saved.getOrDefault(emptyList())
                    memoryStorageNotice = null
                } else {
                    memoryStorageNotice = saved.exceptionOrNull()?.message ?: "Saved memory could not be updated; existing data was preserved."
                }
            }
        }''', "automatic memory extraction guard")

# Defer legacy history migration and restore-journal recovery until owner unlock.
replace_once(p,
'''                    ownerDataGate.ownerUnlocked = true
                    com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
                    ownerUnlocked = true
                    guestMode = false
                    guestExpiresAtMillis = 0L
                    chats = store.list()''',
'''                    ownerDataGate.ownerUnlocked = true
                    com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
                    ownerUnlocked = true
                    guestMode = false
                    guestExpiresAtMillis = 0L
                    runCatching { SecureKeyVault.recoverPendingSystemRestore(context, store) }
                    if (store.migrateLegacyData()) {
                        val legacy = loadMessages(prefs.getString("chat_history", "[]").orEmpty())
                        if (store.lastReadError == null && store.list().isEmpty() && legacy.isNotEmpty()) {
                            val legacyId = store.newId()
                            runCatching { store.save(legacyId, legacy) }
                            if (runCatching { store.load(legacyId) == legacy }.getOrDefault(false)) prefs.edit().remove("chat_history").commit()
                        }
                    }
                    chats = store.list()
                    if (store.lastReadError != null) error = store.lastReadError''', "owner unlock migration")

# Do not crash chat save/switch/history operations if encrypted storage is unreadable.
s = p.read_text()
s = s.replace('''            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { store.save(id, snapshot) }
            chats = store.list()''',
'''            val saved = runCatching { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { store.save(id, snapshot) } }
            chats = store.list()
            if (saved.isFailure || store.lastReadError != null) error = saved.exceptionOrNull()?.message ?: store.lastReadError''', 1)
s = s.replace('''        store.save(conversationId, messages.toList())
        val loaded = if (id == null) emptyList() else store.load(id)''',
'''        val saved = runCatching { store.save(conversationId, messages.toList()) }
        if (saved.isFailure) error = saved.exceptionOrNull()?.message ?: "Conversation could not be saved."
        val loaded = if (id == null) emptyList() else store.load(id)
        if (store.lastReadError != null) error = store.lastReadError''', 1)
s = s.replace('''                    onRename = { id, name -> store.rename(id, name); chats = store.list() },''',
'''                    onRename = { id, name ->
                        runCatching { store.rename(id, name) }.onFailure { error = it.message ?: "Conversation could not be renamed." }
                        chats = store.list()
                        if (store.lastReadError != null) error = store.lastReadError
                    },''', 1)
s = s.replace('''                    onDelete = { id ->
                        store.delete(id)
                        if (id == conversationId) { messages.clear(); pendingImages = emptyList(); conversationId = store.newId() }
                        chats = store.list()
                    }''',
'''                    onDelete = { id ->
                        runCatching { store.delete(id) }.onFailure { error = it.message ?: "Conversation could not be deleted." }
                        if (id == conversationId && store.lastReadError == null) { messages.clear(); pendingImages = emptyList(); conversationId = store.newId() }
                        chats = store.list()
                        if (store.lastReadError != null) error = store.lastReadError
                    }''', 1)
p.write_text(s)

# Owner gate defaults to deny and its tests reflect the new startup invariant.
p = main / "OwnerDataAccessGate.kt"
s = p.read_text().replace("enforcementEnabled: Boolean = false", "enforcementEnabled: Boolean = true")
s = s.replace("Startup may read data before Compose draws the owner gate; after enforcement is enabled, only an authenticated owner session may access it.",
              "Enforcement is enabled before startup reads; owner-private stores remain unavailable until the owner gate is unlocked.")
p.write_text(s)
p = tests / "OwnerDataAccessGateTest.kt"
s = p.read_text().replace('''    @Test fun startupCanReadBeforeComposeGateIsEnabled() {
        val gate = OwnerDataAccessGate()
        assertTrue(gate.canAccessOwnerData())
    }''',
'''    @Test fun startupDeniesOwnerDataUntilOwnerUnlocks() {
        val gate = OwnerDataAccessGate()
        assertFalse(gate.canAccessOwnerData())
        gate.ownerUnlocked = true
        assertTrue(gate.canAccessOwnerData())
    }''')
p.write_text(s)

# System backup uses authenticated encryption; device-bound conversation ciphertext is not Auto-Backup data.
for name in ["backup_rules.xml", "data_extraction_rules.xml"]:
    p = app / "src/main/res/xml" / name
    s = p.read_text()
    s = re.sub(r'(?m)^\s*<include domain="file" path="conversations" />\s*\n', "", s)
    p.write_text(s)

# Fail backup/restore closed when existing encrypted chat data cannot be read.
p = main / "SecureKeyVault.kt"
s = p.read_text()
old = '''    fun serializeAllConversations(store: ConversationStore): String = runCatching {
        val all = store.list()
        val arr = org.json.JSONArray()
        for (info in all) {
            val msgs = store.load(info.id)
            if (msgs.isNotEmpty()) {
                arr.put(
                    JSONObject()
                        .put("id", info.id)
                        .put("title", info.title)
                        .put("updatedAt", info.updatedAt)
                        .put("messages", JSONArray(serializeMessages(msgs)))
                )
            }
        }
        arr.toString()
    }.getOrDefault("")'''
new = '''    fun serializeAllConversations(store: ConversationStore): String {
        val all = store.list()
        check(store.lastReadError == null) { store.lastReadError ?: "Conversation history could not be read for backup." }
        val arr = org.json.JSONArray()
        for (info in all) {
            val msgs = store.load(info.id)
            check(store.lastReadError == null) { store.lastReadError ?: "A conversation could not be read for backup." }
            if (msgs.isNotEmpty()) {
                arr.put(
                    JSONObject()
                        .put("id", info.id)
                        .put("title", info.title)
                        .put("updatedAt", info.updatedAt)
                        .put("messages", JSONArray(serializeMessages(msgs)))
                )
            }
        }
        return arr.toString()
    }'''
replace_once(p, old, new, "fail-closed conversation backup serialization")
s = p.read_text()
s = s.replace('''            if (store.load(id).isNotEmpty()) { duplicates++; continue }
            try {''',
'''            val existing = store.load(id)
            check(store.lastReadError == null) { store.lastReadError ?: "Existing conversation history is unreadable; restore was stopped." }
            if (existing.isNotEmpty()) { duplicates++; continue }
            try {''', 1)
p.write_text(s)

# Remove stale conversation folder includes from Android Auto Backup; keep only explicit passphrase export.
p = app / "build.gradle.kts"
s = p.read_text()
s = s.replace("versionCode = 253", "versionCode = 255")
s = s.replace('versionName = "1.10.207"', 'versionName = "1.10.209"')
if "versionCode = 255" not in s or 'versionName = "1.10.209"' not in s:
    raise SystemExit("Build255 version stamp failed.")
p.write_text(s)

# Keep restore transaction tests using the injected cipher; never require a real Keystore in JVM tests.
p = tests / "SystemRestoreTransactionTest.kt"
s = p.read_text()
s = s.replace("ConversationStore(tmp.root)", "ConversationStore(tmp.root, { true }, TestConversationCipher())")
s = s.replace('ConversationStore(tmp.newFolder("crash-recovery"))', 'ConversationStore(tmp.newFolder("crash-recovery"), { true }, TestConversationCipher())')
s = s.replace('ConversationStore(tmp.newFolder("committed-recovery"))', 'ConversationStore(tmp.newFolder("committed-recovery"), { true }, TestConversationCipher())')
s = s.replace('ConversationStore(tmp.newFolder("committed-cleanup-failure"))', 'ConversationStore(tmp.newFolder("committed-cleanup-failure"), { true }, TestConversationCipher())')
p.write_text(s)

# Validate all integration anchors and fail if the clean source archive differs from the expected Build253 base.
checks = {
    "encrypted memory implementation": "facts_encrypted_v1" in (main / "data/NousMemoryStore.kt").read_text(),
    "encrypted conversation implementation": "SecureConversationCipher" in (main / "ConversationStore.kt").read_text(),
    "secure conversation wiring": "SecureConversationCipher(this)" in (main / "MainActivity.kt").read_text(),
    "startup owner gate": "ownerLockEnabledAtStartup" in (main / "MainActivity.kt").read_text(),
    "memory load after unlock": "mutableStateOf(emptyList<com.aetherai.app.data.MemoryFact>())" in (main / "MainActivity.kt").read_text(),
    "backup excludes device-bound chats": "path=\"conversations\"" not in (app / "src/main/res/xml/backup_rules.xml").read_text(),
    "version code": "versionCode = 255" in (app / "build.gradle.kts").read_text(),
    "version name": 'versionName = "1.10.209"' in (app / "build.gradle.kts").read_text(),
    "conversation corruption tests": "corruptCiphertextIsPreservedAndBackupFailsClosed" in (tests / "ConversationStoreTest.kt").read_text(),
    "memory corruption tests": "corruptedCiphertextIsPreservedAndCannotBeOverwritten" in (tests / "NousMemoryStoreTest.kt").read_text(),
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
if not all(checks.values()):
    raise SystemExit("Build255 source validation failed.")
print("Build255 encrypted owner-data patch applied.")
