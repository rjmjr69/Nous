from pathlib import Path
import re
import sys
root = Path(sys.argv[1])

def edit(rel, fn):
    p = root / rel
    before = p.read_text()
    after = fn(before)
    if after == before:
        raise SystemExit("No changes made to " + rel)
    p.write_text(after)
    print("Updated " + rel)

def patch_vault(s):
    helper = '''    fun serializeWorkspaceData(context: Context): String = JSONObject().apply {
        put("triggerRules", JSONArray().apply {
            com.aetherai.app.data.NousTriggerEngine.loadRules(context).forEach { r ->
                put(JSONObject().put("id", r.id).put("name", r.name).put("triggerType", r.triggerType)
                    .put("matchPattern", r.matchPattern).put("promptOrReplyTemplate", r.promptOrReplyTemplate)
                    .put("autoExecute", r.autoExecute).put("enabled", r.enabled))
            }
        })
        put("pendingTriggerActions", JSONArray().apply {
            com.aetherai.app.data.NousTriggerEngine.loadPendingActions(context).forEach { a ->
                put(JSONObject().put("id", a.id).put("ruleName", a.ruleName).put("summary", a.summary)
                    .put("draftReply", a.draftReply).put("targetAlertId", a.targetAlertId ?: "")
                    .put("createdAtMillis", a.createdAtMillis))
            }
        })
        put("connectorTokens", JSONObject().apply {
            com.aetherai.app.data.NousSkillPackEngine.loadConnectors(context).forEach { connector ->
                val token = com.aetherai.app.data.NousSkillPackEngine.loadConnectorToken(context, connector.id)
                if (token.isNotBlank()) put(connector.id, token)
            }
        })
        put("preferenceFiles", JSONObject().apply {
            listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",
                "nous_assistant_persona", "nous_persistent_memory").forEach { fileName ->
                val source = context.getSharedPreferences(fileName, Context.MODE_PRIVATE)
                val safe = JSONObject()
                source.all.forEach { (key, value) ->
                    val sensitive = key in setOf("provider_keys_json", "gemini_key", "openai_key",
                        "linked_provider_accounts_json", "encrypted_provider_keys_b64",
                        "encrypted_linked_accounts_b64", "persistent_vault_backup_uri", "chat_history") ||
                        key.contains("token", true) || key.contains("secret", true) || key.contains("password", true)
                    if (!sensitive) when (value) {
                        is String, is Boolean, is Int, is Long, is Float -> safe.put(key, value)
                        is Set<*> -> safe.put(key, JSONArray(value.filterIsInstance<String>()))
                    }
                }
                put(fileName, safe)
            }
        })
    }.toString()

    fun restoreWorkspaceData(context: Context, rawJson: String): Pair<Int, Int> {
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
    }

'''
    s = s.replace('''    fun exportEncryptedVaultBackup(
''', helper + '''    fun exportEncryptedVaultBackup(
''', 1)
    s = s.replace('''        conversationsJson: String = ""
    ): String {''', '''        conversationsJson: String = "",
        workspaceDataJson: String = ""
    ): String {''', 1)
    s = s.replace('''            if (conversationsJson.isNotBlank()) {
                put("conversationsJson", conversationsJson)
            }
            put("exportedAt", System.currentTimeMillis())''', '''            if (conversationsJson.isNotBlank()) put("conversationsJson", conversationsJson)
            if (workspaceDataJson.isNotBlank()) put("workspaceData", JSONObject(workspaceDataJson))
            put("backupManifest", JSONObject().apply {
                put("product", "NOUS")
                put("backupType", "FULL_SYSTEM_BACKUP")
                put("formatVersion", 2)
                put("included", JSONArray(listOf("provider_api_keys", "linked_account_tokens", "provider_and_routing_settings", "appearance_and_assistant_preferences", "conversation_history_and_saved_previews", "trigger_rules", "pending_trigger_actions", "custom_skills_and_connectors", "connector_credentials", "assistant_persona", "persistent_memory", "safety_configuration")))
                put("excluded", JSONArray(listOf("installed_apk_and_android_os", "downloaded_local_ai_models_and_rebuildable_cache", "android_permission_grants_and_device_bound_keystore_keys", "original_full_resolution_chat_attachments_not_retained_by_chat_history")))
                put("notes", "Credentials are re-encrypted on restore. Android permissions must be granted again. Chat history includes retained text and saved previews; original full-resolution attachments are not retained by the current chat store.")
            })
            put("exportedAt", System.currentTimeMillis())''', 1)
    s = s.replace('put("format", "aether_encrypted_vault_v1")', 'put("format", "nous_system_backup_v2")', 1)
    s = s.replace('''        val conversationsJson: String = ""
    )''', '''        val conversationsJson: String = "",
        val workspaceDataJson: String = "",
        val backupManifestJson: String = "{}",
        val formatVersion: Int = 1
    )''', 1)
    s = s.replace('''        require(wrapper.optString("format") == "aether_encrypted_vault_v1") {
            "Selected file is not a valid NOUS encrypted vault backup."
        }''', '''        val format = wrapper.optString("format")
        require(format == "aether_encrypted_vault_v1" || format == "nous_system_backup_v2") {
            "Selected file is not a supported NOUS backup."
        }''', 1)
    s = s.replace('''            conversationsJson = payload.optString("conversationsJson", "")
        )''', '''            conversationsJson = payload.optString("conversationsJson", ""),
            workspaceDataJson = payload.optJSONObject("workspaceData")?.toString().orEmpty(),
            backupManifestJson = payload.optJSONObject("backupManifest")?.toString().orEmpty().ifBlank { "{}" },
            formatVersion = payload.optJSONObject("backupManifest")?.optInt("formatVersion", 1) ?: 1
        )''', 1)
    s = s.replace('txt.contains("aether_encrypted_vault_v1")', '(txt.contains("aether_encrypted_vault_v1") || txt.contains("nous_system_backup_v2"))')
    old_selection = 'val selection = ' + chr(34) + chr(36) + '{android.provider.MediaStore.MediaColumns.DISPLAY_NAME} = ?' + chr(34) + '\n                val selectionArgs = arrayOf("NOUS-KeyVault-Backup.json")'
    new_selection = 'val selection = android.provider.MediaStore.MediaColumns.DISPLAY_NAME + " IN (?, ?)"\n                val selectionArgs = arrayOf("NOUS-System-Backup.json", "NOUS-KeyVault-Backup.json")'
    s = s.replace(old_selection, new_selection)
    return s

edit("app/src/main/java/com/aetherai/app/SecureKeyVault.kt", patch_vault)

def patch_main(s):
    old = '''                    "theme_mode" to themeMode,
                    "text_scale" to textScale.toDouble(),
                    "accent_color" to accentColor
                )
                val encryptedJson = SecureKeyVault.exportEncryptedVaultBackup('''
    new = '''                    "theme_mode" to themeMode,
                    "text_scale" to textScale.toDouble(),
                    "accent_color" to accentColor,
                    "show_chat_tips" to prefs.getBoolean("show_chat_tips", true),
                    "voice_style" to (prefs.getString("voice_style", "natural") ?: "natural"),
                    "attitude_style" to (prefs.getString("attitude_style", "balanced") ?: "balanced"),
                    "personality_preset" to (prefs.getString("personality_preset", "assistant") ?: "assistant"),
                    "response_style" to (prefs.getString("response_style", "balanced") ?: "balanced"),
                    "proactive_followups" to prefs.getBoolean("proactive_followups", false),
                    "allow_adult_content" to prefs.getBoolean("allow_adult_content", false),
                    "refresh_interval_minutes" to prefs.getInt("refresh_interval_minutes", 60),
                    "panel_transparency_pct" to prefs.getInt("panel_transparency_pct", 92),
                    "custom_font_hex" to (prefs.getString("custom_font_hex", "") ?: ""),
                    "custom_bg_hex" to (prefs.getString("custom_bg_hex", "") ?: ""),
                    "widget_bg_color" to (prefs.getString("widget_bg_color", "#121622") ?: "#121622"),
                    "widget_bg_alpha" to prefs.getInt("widget_bg_alpha", 92),
                    "widget_font_color" to (prefs.getString("widget_font_color", "") ?: ""),
                    "widget_size_preset" to (prefs.getString("widget_size_preset", "normal") ?: "normal"),
                    "widget_scale_pct" to (prefs.getString("widget_scale_pct", "100") ?: "100")
                )
                val systemWorkspaceData = SecureKeyVault.serializeWorkspaceData(context)
                val encryptedJson = SecureKeyVault.exportEncryptedVaultBackup('''
    if old not in s: raise SystemExit("Backup settings snapshot not found")
    s = s.replace(old, new, 1)
    s = s.replace('''                    settingsMap = settingsSnapshot,
                    conversationsJson = SecureKeyVault.serializeAllConversations(store)
                )''', '''                    settingsMap = settingsSnapshot,
                    conversationsJson = SecureKeyVault.serializeAllConversations(store),
                    workspaceDataJson = systemWorkspaceData
                )''', 1)
    s = s.replace('''                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(encryptedJson.toByteArray(Charsets.UTF_8))
                }
                SecureKeyVault.saveVaultDocumentUri(context, prefs, uri)
                vaultStatusMsg = "Encrypted vault linked & saved! Future key changes auto-sync and auto-restore on launch."
                android.widget.Toast.makeText(context, "Encrypted Key Vault exported", android.widget.Toast.LENGTH_SHORT).show()''', '''                val verified = SecureKeyVault.importEncryptedVaultBackup(encryptedJson, vaultPassphrase)
                check(verified.keys.keys.containsAll(providerKeys.filterValues { it.isNotBlank() }.keys)) { "Backup verification failed: provider credentials are incomplete." }
                check(verified.conversationsJson.isNotBlank()) { "Backup verification failed: conversation history is missing." }
                check(verified.workspaceDataJson.isNotBlank()) { "Backup verification failed: workspace configuration is missing." }
                val workspaceCheck = JSONObject(verified.workspaceDataJson)
                check(workspaceCheck.has("triggerRules") && workspaceCheck.has("pendingTriggerActions") &&
                    workspaceCheck.has("preferenceFiles") && workspaceCheck.has("connectorTokens")) {
                    "Backup verification failed: assistant workspace data is incomplete."
                }
                check(verified.settings.keys.containsAll(settingsSnapshot.keys)) { "Backup verification failed: app settings are incomplete." }
                check(verified.linkedAccountsJson.isNotBlank()) { "Backup verification failed: linked-account section is missing." }
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(encryptedJson.toByteArray(Charsets.UTF_8))
                } ?: error("Could not write the backup file to the selected location.")
                SecureKeyVault.saveVaultDocumentUri(context, prefs, uri)
                vaultStatusMsg = "System backup created and cryptographically verified. " + verified.keys.size + " provider key(s), " + store.list().size + " conversation(s), " + NousTriggerEngine.loadRules(context).size + " trigger rule(s), linked accounts, and settings included."
                android.widget.Toast.makeText(context, "NOUS System Backup verified", android.widget.Toast.LENGTH_SHORT).show()''', 1)
    s = s.replace('Text("Encrypted Key Vault Backup", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)', 'Text("System Backup & Restore", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)')
    s = s.replace('''                SecureKeyVault.saveVaultDocumentUri(context, prefs, uri)
                vaultPendingRestoreJson = raw
                vaultStatusMsg = "Backup file loaded. Enter your passphrase below and tap Decrypt & Restore."''', '''                vaultPendingRestoreJson = raw
                if (JSONObject(raw).optString("format") == "nous-workspace-bundle-v1") {
                    vaultStatusMsg = "Legacy workspace bundle loaded. It contains chats and trigger rules but is not encrypted. Tap Restore System Backup to import it."
                } else {
                    SecureKeyVault.saveVaultDocumentUri(context, prefs, uri)
                    vaultStatusMsg = "Backup file loaded. Enter your passphrase below and tap Decrypt & Restore."
                }''', 1)
    s = s.replace('''                                    val enteredPass = vaultPassphrase.trim()
                                    if (enteredPass.isBlank()) {''', '''                                    val selectedRaw = vaultPendingRestoreJson.orEmpty()
                                    if (JSONObject(selectedRaw).optString("format") == "nous-workspace-bundle-v1") {
                                        val legacy = JSONObject(selectedRaw)
                                        val legacyChats = SecureKeyVault.restoreAllConversations(store, legacy.optJSONArray("conversations")?.toString().orEmpty())
                                        val legacyWorkspace = JSONObject().put("triggerRules", legacy.optJSONArray("triggerRules") ?: JSONArray())
                                            .put("pendingTriggerActions", JSONArray())
                                        val legacyRules = SecureKeyVault.restoreWorkspaceData(context, legacyWorkspace.toString()).first
                                        chats = store.list()
                                        vaultPendingRestoreJson = null
                                        vaultPassphrase = ""
                                        vaultStatusMsg = "Legacy workspace bundle imported: " + legacyChats + " conversation(s), " + legacyRules + " trigger rule(s). This older format was not encrypted; new System Backups are encrypted."
                                        return@runCatching
                                    }
                                    val enteredPass = vaultPassphrase.trim()
                                    if (enteredPass.isBlank()) {''', 1)
    s = s.replace('Tip: Export an encrypted vault backup in Settings so keys and chats survive reinstalls.', 'Tip: Create a full encrypted NOUS System Backup in Settings so credentials, chats, settings and assistant configuration survive reinstalls.')
    s = s.replace('Text("Key Vault Backup (Survives Reinstalls)"', 'Text("System Backup & Restore (Survives Reinstalls)"')
    s = s.replace('Restore an existing Key Vault backup file in one tap', 'Restore an existing NOUS System Backup file in one tap')
    s = s.replace('exported key vault backups', 'NOUS system backup files')
    s = s.replace('"Vault Backup"', '"System Backup"')
    s = s.replace('"Could not export vault backup."', '"Could not create system backup."')
    s = s.replace('''                        "Protect your exported API keys with a passphrase (AES-256-GCM). Save the file to Downloads or Google Drive so uninstalling NOUS never loses your keys.",''', '''                        "Create one encrypted NOUS system backup (AES-256-GCM). It includes provider API keys, linked-account tokens, routing and app settings, conversations, saved chat previews, trigger rules, and pending trigger actions. Android permissions and downloaded local models must be restored separately; original full-resolution attachments not retained by chat history are excluded and listed in the manifest.",''', 1)
    s = s.replace('Text("Export File", fontSize = 12.sp)', 'Text("Create Full System Backup", fontSize = 12.sp)', 1)
    s = s.replace('Text("Choose File", color = Cyan, fontSize = 12.sp)', 'Text("Restore System Backup", color = Cyan, fontSize = 12.sp)', 1)
    block = '''                    OutlinedButton(
                        onClick = {
                            exportWorkspaceBundleLauncher.launch("NOUS-Workspace-Bundle.json")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Export Full Workspace Bundle (Chats + Triggers)", color = Cyan, fontSize = 12.sp)
                    }
'''
    s = s.replace(block, "", 1)
    old_restore = '''                                    val restoredChats = SecureKeyVault.restoreAllConversations(store, restored.conversationsJson)
                                    if (restoredChats > 0) {
                                        chats = store.list()
                                    }'''
    new_restore = '''                                    prefs.edit().apply {
                                        restored.settings.forEach { (key, value) ->
                                            when (value) {
                                                is Boolean -> putBoolean(key, value)
                                                is Int -> putInt(key, value)
                                                is Long -> putLong(key, value)
                                                is Double -> putFloat(key, value.toFloat())
                                                is String -> if (key !in setOf("provider_keys_json", "gemini_key", "openai_key", "encrypted_provider_keys_b64", "encrypted_linked_accounts_b64")) putString(key, value)
                                            }
                                        }
                                    }.apply()
                                    val restoredChats = SecureKeyVault.restoreAllConversations(store, restored.conversationsJson)
                                    val (restoredRules, restoredPending) = SecureKeyVault.restoreWorkspaceData(context, restored.workspaceDataJson)
                                    if (restoredChats > 0) chats = store.list()'''
    if old_restore not in s: raise SystemExit("Restore block not found")
    s = s.replace(old_restore, new_restore, 1)
    s = s.replace('''                                    vaultStatusMsg = if (cleanRestoredKeys.isEmpty()) {
                                        "Decrypted backup (0 API keys in file, $restoredChats chat(s) restored). Check if your export included keys."
                                    } else {
                                        "Decrypted & imported ${cleanRestoredKeys.size} API key(s): ${cleanRestoredKeys.keys.joinToString(", ")}"
                                    }''', '''                                    val manifest = JSONObject(restored.backupManifestJson)
                                    val excluded = manifest.optJSONArray("excluded")?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } }.orEmpty()
                                    vaultStatusMsg = "NOUS System Backup restored. Excluded items: " + excluded + ". Re-grant Android permissions where requested."''', 1)
    s = s.replace('''                                        if (cleanRestoredKeys.isEmpty()) "Vault decrypted (0 keys in backup)"
                                        else "Imported ${cleanRestoredKeys.size} API key(s)",''', '''                                        "NOUS System Backup restored",''', 1)
    s = s.replace('Text("Decrypt & Restore Now", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)', 'Text("Verify & Restore System Backup", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)', 1)
    s = s.replace('exportVaultLauncher.launch("NOUS-KeyVault-Backup.json")', 'exportVaultLauncher.launch("NOUS-System-Backup.json")')
    s = s.replace('Text("Restore Key Vault Backup", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)', 'Text("Restore System Backup", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)')
    s = s.replace('''                if (restored.conversationsJson.isNotBlank()) {
                    SecureKeyVault.restoreAllConversations(store, restored.conversationsJson)
                }
                SecureKeyVault.setFirstLaunchRestorePromptDismissed''', '''                if (restored.conversationsJson.isNotBlank()) {
                    SecureKeyVault.restoreAllConversations(store, restored.conversationsJson)
                }
                if (restored.workspaceDataJson.isNotBlank()) {
                    SecureKeyVault.restoreWorkspaceData(this, restored.workspaceDataJson)
                }
                SecureKeyVault.setFirstLaunchRestorePromptDismissed''', 1)
    return s

edit("app/src/main/java/com/aetherai/app/MainActivity.kt", patch_main)

# Keep app defaults and regression fixtures aligned with the corrected live Gemini model catalog.
main_path = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
main_text = main_path.read_text().replace("gemini-3.8-flash", "gemini-3.5-flash")
main_path.write_text(main_text)

security_test = root / "app/src/test/java/com/aetherai/app/NousSecurityHardeningTest.kt"
if security_test.exists():
    t = security_test.read_text()
    t = t.replace('classifyModelBillingTier("gemini", "gemini-3.8-flash")', 'classifyModelBillingTier("gemini", "gemini-3.5-flash")')
    t = t.replace('classifyModelBillingTier("gemini", "gemini-4-argon")', 'classifyModelBillingTier("deepseek", "deepseek-flash")')
    security_test.write_text(t)

for rel in (
    "app/src/test/java/com/aetherai/app/RouterAndExportTest.kt",
    "app/src/test/java/com/aetherai/app/QuantumRouteOptimizerTest.kt",
    "app/src/test/java/com/aetherai/app/data/GeminiQuotaManagerTest.kt"
):
    p = root / rel
    if p.exists():
        p.write_text(p.read_text().replace("gemini-3.8-flash", "gemini-3.5-flash"))

edit("app/build.gradle.kts", lambda s: s.replace("versionCode = 196", "versionCode = 197", 1).replace('versionName = "1.10.150"', 'versionName = "1.10.151"', 1))
print("Build197 System Backup & Restore patch applied.")
