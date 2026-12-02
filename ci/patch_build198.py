from pathlib import Path
import sys

root = Path(sys.argv[1])

def edit(rel, fn):
    p = root / rel
    before = p.read_text()
    after = fn(before)
    if after == before:
        print(f"Already applied: {rel}")
        return
    p.write_text(after)
    print(f"Updated {rel}")


def patch_vault(s):
    s = s.replace('''    fun restoreWorkspaceData(context: Context, rawJson: String): Pair<Int, Int> {
        if (rawJson.isBlank()) return 0 to 0
        val workspace = JSONObject(rawJson)
        val rulesArray = workspace.optJSONArray("triggerRules") ?: JSONArray()
        val rules = (0 until rulesArray.length()).mapNotNull { i ->
            val r = rulesArray.optJSONObject(i) ?: return@mapNotNull null
            com.aetherai.app.data.NousTriggerRule(
                id = r.optString("id"), name = r.optString("name", "Restored rule"),
                triggerType = r.optString("triggerType", "notification"), matchPattern = r.optString("matchPattern"),
                promptOrReplyTemplate = r.optString("promptOrReplyTemplate"), autoExecute = r.optBoolean("autoExecute"),
                enabled = r.optBoolean("enabled", true)
            )
        }
        com.aetherai.app.data.NousTriggerEngine.saveRules(context, rules)
        val pendingArray = workspace.optJSONArray("pendingTriggerActions") ?: JSONArray()
        val pending = (0 until pendingArray.length()).mapNotNull { i ->
            val a = pendingArray.optJSONObject(i) ?: return@mapNotNull null
            com.aetherai.app.data.PendingTriggerAction(
                id = a.optString("id"), ruleName = a.optString("ruleName"), summary = a.optString("summary"),
                draftReply = a.optString("draftReply"), targetAlertId = a.optString("targetAlertId").ifBlank { null },
                createdAtMillis = a.optLong("createdAtMillis", System.currentTimeMillis())
            )
        }
        com.aetherai.app.data.NousTriggerEngine.savePendingActions(context, pending)
        val prefFiles = workspace.optJSONObject("preferenceFiles")
        if (prefFiles != null) {
            prefFiles.keys().forEach { fileName ->
                val values = prefFiles.optJSONObject(fileName) ?: return@forEach
                val editor = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit()
                values.keys().forEach { key ->
                    when (val value = values.opt(key)) {
                        is Boolean -> editor.putBoolean(key, value)
                        is Int -> editor.putInt(key, value)
                        is Long -> editor.putLong(key, value)
                        is Double -> editor.putFloat(key, value.toFloat())
                        is String -> editor.putString(key, value)
                        is JSONArray -> editor.putStringSet(key, (0 until value.length()).map { value.optString(it) }.toSet())
                    }
                }
                editor.apply()
            }
        }
        val connectorTokens = workspace.optJSONObject("connectorTokens")
        if (connectorTokens != null) connectorTokens.keys().forEach { connectorId ->
            val token = connectorTokens.optString(connectorId)
            if (token.isNotBlank()) com.aetherai.app.data.NousSkillPackEngine.saveConnectorToken(context, connectorId, token)
        }
        return rules.size to pending.size
    }''', '''    fun restoreWorkspaceData(
        context: Context,
        rawJson: String,
        restoreTriggers: Boolean = true,
        restoreSettings: Boolean = true,
        restoreAssistantData: Boolean = true,
        restoreConnectorTokens: Boolean = true
    ): Pair<Int, Int> {
        if (rawJson.isBlank()) return 0 to 0
        val workspace = JSONObject(rawJson)
        var rulesCount = 0
        var pendingCount = 0
        if (restoreTriggers) {
            val rulesArray = workspace.optJSONArray("triggerRules") ?: JSONArray()
            val rules = (0 until rulesArray.length()).mapNotNull { i ->
                val r = rulesArray.optJSONObject(i) ?: return@mapNotNull null
                com.aetherai.app.data.NousTriggerRule(
                    id = r.optString("id"), name = r.optString("name", "Restored rule"),
                    triggerType = r.optString("triggerType", "notification"), matchPattern = r.optString("matchPattern"),
                    promptOrReplyTemplate = r.optString("promptOrReplyTemplate"), autoExecute = r.optBoolean("autoExecute"),
                    enabled = r.optBoolean("enabled", true)
                )
            }
            com.aetherai.app.data.NousTriggerEngine.saveRules(context, rules)
            val pendingArray = workspace.optJSONArray("pendingTriggerActions") ?: JSONArray()
            val pending = (0 until pendingArray.length()).mapNotNull { i ->
                val a = pendingArray.optJSONObject(i) ?: return@mapNotNull null
                com.aetherai.app.data.PendingTriggerAction(
                    id = a.optString("id"), ruleName = a.optString("ruleName"), summary = a.optString("summary"),
                    draftReply = a.optString("draftReply"), targetAlertId = a.optString("targetAlertId").ifBlank { null },
                    createdAtMillis = a.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
            com.aetherai.app.data.NousTriggerEngine.savePendingActions(context, pending)
            rulesCount = rules.size
            pendingCount = pending.size
        }
        val prefFiles = workspace.optJSONObject("preferenceFiles")
        if (prefFiles != null && (restoreSettings || restoreAssistantData)) {
            prefFiles.keys().forEach { fileName ->
                val allowed = if (fileName == "aether_settings") restoreSettings else restoreAssistantData
                if (!allowed) return@forEach
                val values = prefFiles.optJSONObject(fileName) ?: return@forEach
                val editor = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit()
                values.keys().forEach { key ->
                    when (val value = values.opt(key)) {
                        is Boolean -> editor.putBoolean(key, value)
                        is Int -> editor.putInt(key, value)
                        is Long -> editor.putLong(key, value)
                        is Double -> editor.putFloat(key, value.toFloat())
                        is String -> editor.putString(key, value)
                        is JSONArray -> editor.putStringSet(key, (0 until value.length()).map { value.optString(it) }.toSet())
                    }
                }
                editor.apply()
            }
        }
        if (restoreConnectorTokens) {
            val connectorTokens = workspace.optJSONObject("connectorTokens")
            if (connectorTokens != null) connectorTokens.keys().forEach { connectorId ->
                val token = connectorTokens.optString(connectorId)
                if (token.isNotBlank()) com.aetherai.app.data.NousSkillPackEngine.saveConnectorToken(context, connectorId, token)
            }
        }
        return rulesCount to pendingCount
    }''', 1)
    s = s.replace('''        require(cleanPass.length >= 4) { "Enter a passphrase of at least 4 characters to protect your backup." }''', '''        require(cleanPass.length >= 12) { "Use a backup passphrase of at least 12 characters." }''', 1)
    s = s.replace('''        val spec = PBEKeySpec(cleanPass.toCharArray(), salt, 65536, 256)''', '''        val spec = PBEKeySpec(cleanPass.toCharArray(), salt, 310000, 256)''', 1)
    s = s.replace('''                put("formatVersion", 2)''', '''                put("formatVersion", 3)''', 1)
    s = s.replace('''                put("notes", "Credentials are re-encrypted on restore. Android permissions must be granted again. Chat history includes retained text and saved previews; original full-resolution attachments are not retained by the current chat store.")''', '''                put("notes", "PBKDF2-HMAC-SHA256 with 310000 iterations and AES-256-GCM. Credentials are re-encrypted on restore. Android permissions must be granted again. Chat history includes retained text and saved previews; original full-resolution attachments are not retained by the current chat store.")''', 1)
    s = s.replace('''            put("format", "nous_system_backup_v2")''', '''            put("format", "nous_system_backup_v3")
            put("kdfIterations", 310000)''', 1)
    s = s.replace('''        require(format == "aether_encrypted_vault_v1" || format == "nous_system_backup_v2") {''', '''        require(format == "aether_encrypted_vault_v1" || format == "nous_system_backup_v2" || format == "nous_system_backup_v3") {''', 1)
    s = s.replace('''        val spec = PBEKeySpec(cleanPass.toCharArray(), salt, 65536, 256)''', '''        val iterations = wrapper.optInt("kdfIterations", 65536).coerceIn(65536, 600000)
        val spec = PBEKeySpec(cleanPass.toCharArray(), salt, iterations, 256)''', 1)
    s = s.replace('''(txt.contains("aether_encrypted_vault_v1") || txt.contains("nous_system_backup_v2"))''', '''(txt.contains("aether_encrypted_vault_v1") || txt.contains("nous_system_backup_v2") || txt.contains("nous_system_backup_v3"))''')
    return s

edit("app/src/main/java/com/aetherai/app/SecureKeyVault.kt", patch_vault)


def patch_main(s):
    s = s.replace('''    var vaultPassphrase by remember { mutableStateOf("") }''', '''    var vaultPassphrase by remember { mutableStateOf("") }
    var restoreCredentialsSelected by remember { mutableStateOf(true) }
    var restoreSettingsSelected by remember { mutableStateOf(true) }
    var restoreConversationsSelected by remember { mutableStateOf(true) }
    var restoreAssistantDataSelected by remember { mutableStateOf(true) }
    var restoreTriggersSelected by remember { mutableStateOf(true) }''', 1)
    s = s.replace('''                vaultStatusMsg = "System backup created and cryptographically verified. " + verified.keys.size + " provider key(s), " + store.list().size + " conversation(s), " + NousTriggerEngine.loadRules(context).size + " trigger rule(s), linked accounts, and settings included."''', '''                val backupBytes = encryptedJson.toByteArray(Charsets.UTF_8)
                val history = runCatching { JSONArray(prefs.getString("system_backup_history_json", "[]")) }.getOrElse { JSONArray() }
                history.put(JSONObject().put("createdAt", System.currentTimeMillis()).put("appVersion", "1.10.152")
                    .put("fileName", "NOUS-System-Backup.json").put("sizeBytes", backupBytes.size).put("verified", true).put("formatVersion", 3))
                while (history.length() > 10) history.remove(0)
                prefs.edit().putString("system_backup_history_json", history.toString()).apply()
                vaultStatusMsg = "System backup created and cryptographically verified. " + verified.keys.size + " provider key(s), " + store.list().size + " conversation(s), " + NousTriggerEngine.loadRules(context).size + " trigger rule(s), linked accounts, assistant data, and settings included."''', 1)
    s = s.replace('''            title = { Text("System Backup & Restore", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {''', '''            title = { Text("System Backup & Restore", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {''', 1)
    s = s.replace('Vault Passphrase (min 4 chars)', 'System Backup Passphrase (12+ characters)')
    s = s.replace('vaultPassphrase.trim().length < 4', 'vaultPassphrase.trim().length < 12')
    s = s.replace('Enter a passphrase of at least 4 characters first.', 'Use a passphrase of at least 12 characters first.')
    needle = '''                    vaultStatusMsg?.let { msg ->
                        Text(msg, color = Cyan, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {'''
    replacement = '''                    vaultStatusMsg?.let { msg ->
                        Text(msg, color = Cyan, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    val backupHistory = runCatching { JSONArray(prefs.getString("system_backup_history_json", "[]")) }.getOrElse { JSONArray() }
                    if (backupHistory.length() > 0) {
                        Text("Backup History", color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        for (i in maxOf(0, backupHistory.length() - 5) until backupHistory.length()) {
                            val entry = backupHistory.optJSONObject(i) ?: continue
                            val stamp = entry.optLong("createdAt")
                            val dateLabel = android.text.format.DateFormat.getDateFormat(context).format(java.util.Date(stamp)) + " " + android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(stamp))
                            val sizeKb = entry.optLong("sizeBytes") / 1024L
                            Text(dateLabel + " · v" + entry.optString("appVersion") + " · " + sizeKb + " KB · " + if (entry.optBoolean("verified")) "verified" else "unverified", color = Muted, fontSize = 11.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {'''
    if needle not in s: raise SystemExit("Backup history UI insertion point missing")
    s = s.replace(needle, replacement, 1)
    needle = '''                    if (vaultPendingRestoreJson != null) {
                        Button('''
    replacement = '''                    if (vaultPendingRestoreJson != null) {
                        Text("Choose what to restore", color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreCredentialsSelected, onCheckedChange = { restoreCredentialsSelected = it })
                            Text("API keys, linked accounts & connector credentials", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreSettingsSelected, onCheckedChange = { restoreSettingsSelected = it })
                            Text("Routing, app and appearance settings", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreConversationsSelected, onCheckedChange = { restoreConversationsSelected = it })
                            Text("Conversation history and saved previews", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreAssistantDataSelected, onCheckedChange = { restoreAssistantDataSelected = it })
                            Text("Assistant memory, persona, skills and safety settings", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreTriggersSelected, onCheckedChange = { restoreTriggersSelected = it })
                            Text("Triggers and pending actions", color = Muted, fontSize = 12.sp)
                        }
                        Button('''
    if needle not in s: raise SystemExit("Selective restore UI insertion point missing")
    s = s.replace(needle, replacement, 1)
    s = s.replace('''                                        val legacyChats = SecureKeyVault.restoreAllConversations(store, legacy.optJSONArray("conversations")?.toString().orEmpty())''', '''                                        if (!restoreConversationsSelected && !restoreTriggersSelected) throw IllegalArgumentException("Select conversations or triggers to restore from this legacy bundle.")
                                        val legacyChats = if (restoreConversationsSelected) SecureKeyVault.restoreAllConversations(store, legacy.optJSONArray("conversations")?.toString().orEmpty()) else 0''', 1)
    s = s.replace('''                                        val legacyRules = SecureKeyVault.restoreWorkspaceData(context, legacyWorkspace.toString()).first''', '''                                        val legacyRules = SecureKeyVault.restoreWorkspaceData(context, legacyWorkspace.toString(), restoreTriggers = restoreTriggersSelected, restoreSettings = false, restoreAssistantData = false, restoreConnectorTokens = false).first''', 1)
    s = s.replace('''                                        vaultPassphrase = ""
                                        vaultStatusMsg = "Legacy workspace bundle imported: " + legacyChats''', '''                                        vaultPassphrase = ""
                                        restoreCredentialsSelected = true
                                        restoreSettingsSelected = true
                                        restoreConversationsSelected = true
                                        restoreAssistantDataSelected = true
                                        restoreTriggersSelected = true
                                        vaultStatusMsg = "Legacy workspace bundle imported: " + legacyChats''', 1)
    s = s.replace('''                                    val enteredPass = vaultPassphrase.trim()
                                    if (enteredPass.isBlank()) {''', '''                                    if (!(restoreCredentialsSelected || restoreSettingsSelected || restoreConversationsSelected || restoreAssistantDataSelected || restoreTriggersSelected)) {
                                        throw IllegalArgumentException("Choose at least one category to restore.")
                                    }
                                    val enteredPass = vaultPassphrase.trim()
                                    if (enteredPass.isBlank()) {''', 1)
    s = s.replace('''                                    val cleanRestoredKeys = restored.keys
                                        .mapNotNull { (k, v) ->
                                            val ck = k.trim().lowercase()
                                            val cv = v.trim()
                                            if (ck.isNotBlank() && cv.isNotBlank()) ck to cv else null
                                        }
                                        .toMap()''', '''                                    val cleanRestoredKeys: Map<String, String> = if (restoreCredentialsSelected) {
                                        restored.keys.mapNotNull { (k, v) ->
                                            val ck = k.trim().lowercase()
                                            val cv = v.trim()
                                            if (ck.isNotBlank() && cv.isNotBlank()) ck to cv else null
                                        }.toMap()
                                    } else {
                                        emptyMap()
                                    }''', 1)
    s = s.replace('''                                    val restoredLinked = ProviderAccountLinker.parseLinkedAccountsJson(restored.linkedAccountsJson)''', '''                                    val restoredLinked: Map<String, LinkedProviderAccount> = if (restoreCredentialsSelected) ProviderAccountLinker.parseLinkedAccountsJson(restored.linkedAccountsJson) else emptyMap()''', 1)
    start = '''                                    restored.settings["provider"]?.toString()?.takeIf { it.isNotBlank() }?.let { selectedProvider = it }'''
    end = '''                                    onAppearanceChanged(rTheme, rScale, rAccent)'''
    a = s.find(start)
    b = s.find(end, a)
    if a < 0 or b < 0: raise SystemExit("Settings restore block not found")
    b += len(end)
    block = s[a:b]
    s = s[:a] + '                                    if (restoreSettingsSelected) {\n' + ''.join('    '+line if line.strip() else line for line in block.splitlines(True)) + '\n                                    }' + s[b:]
    s = s.replace('''                                        restored.settings["system_prompt"]?.toString()?.let { instructions = it }
                                        (restored.settings["web_search"] as? Boolean)?.let { webSearch = it }''', '''                                        restored.settings["system_prompt"]?.toString()?.let { instructions = it }
                                        restored.settings["voice_style"]?.toString()?.let { voiceStyle = it }
                                        restored.settings["attitude_style"]?.toString()?.let { attitudeStyle = it }
                                        restored.settings["personality_preset"]?.toString()?.let { personalityPreset = it }
                                        restored.settings["response_style"]?.toString()?.let { responseStyle = it }
                                        (restored.settings["proactive_followups"] as? Boolean)?.let { proactiveFollowUps = it }
                                        (restored.settings["allow_adult_content"] as? Boolean)?.let { allowAdultContent = it }
                                        (restored.settings["show_chat_tips"] as? Boolean)?.let { tipsEnabled = it }
                                        (restored.settings["web_search"] as? Boolean)?.let { webSearch = it }''', 1)
    s = s.replace('''                                    onSaveSettings(
                                        selectedProvider,''', '''                                    if (restoreCredentialsSelected || restoreSettingsSelected) onSaveSettings(
                                        selectedProvider,''', 1)
    s = s.replace('''                                    prefs.edit().apply {
                                        restored.settings.forEach { (key, value) ->''', '''                                    if (restoreSettingsSelected) prefs.edit().apply {
                                        restored.settings.forEach { (key, value) ->''', 1)
    s = s.replace('''                                    val restoredChats = SecureKeyVault.restoreAllConversations(store, restored.conversationsJson)
                                    val (restoredRules, restoredPending) = SecureKeyVault.restoreWorkspaceData(context, restored.workspaceDataJson)
                                    if (restoredChats > 0) chats = store.list()''', '''                                    val restoredChats = if (restoreConversationsSelected) SecureKeyVault.restoreAllConversations(store, restored.conversationsJson) else 0
                                    val (restoredRules, restoredPending) = SecureKeyVault.restoreWorkspaceData(
                                        context, restored.workspaceDataJson,
                                        restoreTriggers = restoreTriggersSelected,
                                        restoreSettings = restoreSettingsSelected,
                                        restoreAssistantData = restoreAssistantDataSelected,
                                        restoreConnectorTokens = restoreCredentialsSelected
                                    )
                                    if (restoredChats > 0) chats = store.list()''', 1)
    s = s.replace('''                                    vaultPassphrase = ""
                                    val manifest = JSONObject(restored.backupManifestJson)''', '''                                    vaultPassphrase = ""
                                    restoreCredentialsSelected = true
                                    restoreSettingsSelected = true
                                    restoreConversationsSelected = true
                                    restoreAssistantDataSelected = true
                                    restoreTriggersSelected = true
                                    val manifest = JSONObject(restored.backupManifestJson)''', 1)
    return s

edit("app/src/main/java/com/aetherai/app/MainActivity.kt", patch_main)


def patch_gradle(s):
    dev_marker = '        create("nousDevelopment") {'
    if dev_marker not in s:
        marker = '''    signingConfigs {
        create("release") {'''
        replacement = '''    signingConfigs {
        create("nousDevelopment") {
            storeType = "PKCS12"
            val devStorePath = System.getenv("NOUS_DEV_KEYSTORE_PATH")
            if (!devStorePath.isNullOrBlank()) {
                storeFile = file(devStorePath)
                storePassword = System.getenv("NOUS_DEV_SIGNING_STORE_PASSWORD").orEmpty()
                keyAlias = System.getenv("NOUS_DEV_SIGNING_KEY_ALIAS").orEmpty()
                keyPassword = System.getenv("NOUS_DEV_SIGNING_KEY_PASSWORD").orEmpty()
            }
        }
        create("release") {'''
        if marker not in s:
            raise SystemExit("Signing config insertion point missing")
        s = s.replace(marker, replacement, 1)
    elif 'storeType = "PKCS12"' not in s:
        s = s.replace(dev_marker, dev_marker + '\\n            storeType = "PKCS12"', 1)

    old = '''        getByName("debug") {
            val storePath = System.getenv("AETHER_KEYSTORE_PATH")
            if (!storePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }'''
    new = '''        getByName("debug") {
            val devStorePath = System.getenv("NOUS_DEV_KEYSTORE_PATH")
            val releaseStorePath = System.getenv("AETHER_KEYSTORE_PATH")
            if (!devStorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("nousDevelopment")
            } else if (!releaseStorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }'''
    if old in s:
        s = s.replace(old, new, 1)
    return s

edit("app/build.gradle.kts", patch_gradle)
edit("app/build.gradle.kts", lambda s: s.replace("versionCode = 198", "versionCode = 199", 1).replace('versionName = "1.10.152"', 'versionName = "1.10.153"', 1))
print("Build198 selective restore, backup history, stronger encryption, and optional private signing patch applied.")
