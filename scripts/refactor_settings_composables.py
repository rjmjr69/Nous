from pathlib import Path
import re
import textwrap

source = Path("app/src/main/java/com/aetherai/app/MainActivity.kt")
s = source.read_text()

def replace_once(old, new, label):
    global s
    if old not in s:
        raise SystemExit(f"Expected source pattern not found: {label}")
    s = s.replace(old, new, 1)

# Imports required by the extracted state bindings.
if "import android.content.SharedPreferences" not in s:
    replace_once("import android.content.Context\n", "import android.content.Context\nimport android.content.SharedPreferences\n", "Context import")
if "import kotlinx.coroutines.CoroutineScope" not in s:
    replace_once("import kotlinx.coroutines.Job\n", "import kotlinx.coroutines.Job\nimport kotlinx.coroutines.CoroutineScope\n", "CoroutineScope import")

# Preserve the existing remember state objects so the extracted composables can
# receive references to the same state rather than copies.
states = {
    "memoryEnabled": "com.aetherai.app.data.NousMemoryStore.isMemoryEnabled(context)",
    "memoryFacts": "com.aetherai.app.data.NousMemoryStore.loadFacts(context)",
    "assistantName": "com.aetherai.app.data.NousAssistantPersona.loadAssistantName(context)",
    "voiceProfileId": "com.aetherai.app.data.NousAssistantPersona.loadVoiceProfileId(context, voiceStyle)",
    "wakeWordEnabled": "com.aetherai.app.data.NousAssistantPersona.isWakeWordEnabled(context)",
    "directCallNoConfirm": "com.aetherai.app.data.NousAssistantPersona.isDirectCallWithoutConfirm(context)",
    "selectedProvider": "initialProvider",
    "providerKeys": "initialProviderKeys",
    "linkedAccounts": "initialLinkedAccounts",
    "pendingOAuthSession": "PendingOAuthSession?>(null",
    "oauthStatusBanner": "String?>(null",
    "providerModels": "initialProviderModels",
    "customEndpointUrl": "initialCustomEndpointUrl",
    "instructions": "initialInstructions",
    "newMemoryDraft": '""',
    "assistantNameDraft": "assistantName",
    "webSearch": "initialWebSearch",
    "freeOnlyMode": "initialFreeOnlyMode",
    "automaticFallback": "initialAutomaticFallback",
    "allowPaidApi": "initialAllowPaidApi",
    "fallbackOrder": "initialFallbackOrder",
    "themeMode": "initialThemeMode",
    "textScale": "initialTextScale",
    "accentColor": "initialAccentColor",
    "localModelPath": 'prefs.getString("local_model_path", "").orEmpty()',
    "localAcceleratorId": 'prefs.getString("local_accelerator_mode", "auto").orEmpty().ifBlank { "auto" }',
    "localAutoSetupEnabled": 'prefs.getBoolean("local_ai_auto_setup", false)',
    "localFallbackEnabled": 'prefs.getBoolean("local_ai_fallback_enabled", false)',
    "importedLocalModels": "LocalDeviceProvider.listImportedModels(context)",
    "localEngineStatus": "LocalEngineHolder.currentStatusLabel()",
    "showLocalAiAdvantagesDialog": "false",
    "showLocalAiSetupPromptDialog": "false",
    "showLocalModelGuideDialog": "false",
    "pendingLocalImportUri": "Uri?>(null",
    "pendingLocalPreflight": "LocalModelPreflightReport?>(null",
    "voiceStyle": 'prefs.getString("voice_style", "natural") ?: "natural"',
    "attitudeStyle": 'prefs.getString("attitude_style", "balanced") ?: "balanced"',
    "personalityPreset": 'prefs.getString("personality_preset", "assistant") ?: "assistant"',
    "responseStyle": 'prefs.getString("response_style", "balanced") ?: "balanced"',
    "proactiveFollowUps": 'prefs.getBoolean("proactive_followups", false)',
    "allowAdultContent": 'prefs.getBoolean("allow_adult_content", false)',
    "refreshIntervalMin": 'prefs.getInt("refresh_interval_minutes", 60).coerceIn(5, 1440)',
    "panelTransparencyPct": 'prefs.getInt("panel_transparency_pct", 92).coerceIn(20, 100)',
    "customFontHex": 'prefs.getString("custom_font_hex", "") ?: ""',
    "customBgHex": 'prefs.getString("custom_bg_hex", "") ?: ""',
    "widgetBgHex": 'prefs.getString("widget_bg_color", "#121622") ?: "#121622"',
    "widgetBgAlpha": 'prefs.getInt("widget_bg_alpha", 92).coerceIn(15, 100)',
    "widgetFontHex": 'prefs.getString("widget_font_color", "") ?: ""',
    "widgetSizePreset": 'prefs.getString("widget_size_preset", "normal") ?: "normal"',
    "widgetScalePct": '(prefs.getString("widget_scale_pct", "100")?.toIntOrNull() ?: 100).coerceIn(75, 150)',
    "ttsReady": "false",
}
# Explicit generic MutableState initializers need to retain their original type arguments.
generic_states = {
    "pendingOAuthSession": ("PendingOAuthSession?>(null", "PendingOAuthSession?>(null"),
    "oauthStatusBanner": ("String?>(null", "String?>(null"),
    "pendingLocalImportUri": ("Uri?>(null", "Uri?>(null"),
    "pendingLocalPreflight": ("LocalModelPreflightReport?>(null", "LocalModelPreflightReport?>(null"),
}
for name, expr in states.items():
    if name in generic_states:
        old_expr = generic_states[name][0]
        old = f"    var {name} by remember {{ mutableStateOf<{old_expr}) }}"
        new = f"    val {name}State = remember {{ mutableStateOf<{generic_states[name][1]}) }}\n    var {name} by {name}State"
    else:
        old = f"    var {name} by remember {{ mutableStateOf({expr}) }}"
        new = f"    val {name}State = remember {{ mutableStateOf({expr}) }}\n    var {name} by {name}State"
    replace_once(old, new, f"state {name}")

# Vault UI state is initialized from the incoming encrypted backup.
replace_once(
'''    var showVaultBackupDialog by remember { mutableStateOf(!initialLockedVaultJson.isNullOrBlank()) }''',
'''    val showVaultBackupDialogState = remember { mutableStateOf(!initialLockedVaultJson.isNullOrBlank()) }
    var showVaultBackupDialog by showVaultBackupDialogState''',
"showVaultBackupDialog"
)
replace_once(
'''    var vaultPendingRestoreJson by remember { mutableStateOf<String?>(initialLockedVaultJson) }''',
'''    val vaultPendingRestoreJsonState = remember { mutableStateOf<String?>(initialLockedVaultJson) }
    var vaultPendingRestoreJson by vaultPendingRestoreJsonState''',
"vaultPendingRestoreJson"
)
pattern = re.compile(r'    var vaultStatusMsg by remember \{\n(        mutableStateOf<String\?>\(.*?\n        \))\n    \}', re.S)
m = pattern.search(s)
if not m:
    raise SystemExit("Expected vaultStatusMsg state not found")
s = s[:m.start()] + "    val vaultStatusMsgState = remember {\n" + m.group(1) + "\n    }\n    var vaultStatusMsg by vaultStatusMsgState" + s[m.end():]

# The settings screen has three sections. Extract the two substantial sections
# into separate composables so Compose does not emit one oversized lambda.
replace_once(
'''        var settingsSection by remember { mutableStateOf(0) }
        var showSetupGuide by remember(currentSpec.id) { mutableStateOf(false) }''',
'''        val settingsSectionState = remember { mutableStateOf(0) }
        var settingsSection by settingsSectionState
        val showSetupGuideState = remember(currentSpec.id) { mutableStateOf(false) }
        var showSetupGuide by showSetupGuideState''',
"settings section state"
)

lines = s.splitlines()
when_idx = next((i for i, line in enumerate(lines) if line.strip() == "when (settingsSection) {"), None)
if when_idx is None:
    raise SystemExit("Settings section switch not found")
branch0 = next((i for i in range(when_idx + 1, len(lines)) if lines[i].strip() == "0 -> {"), None)
branch1 = next((i for i in range(when_idx + 1, len(lines)) if lines[i].strip() == "1 -> {"), None)
branch_else = next((i for i in range(when_idx + 1, len(lines)) if lines[i].strip() == "else -> {"), None)
if None in (branch0, branch1, branch_else) or not (branch0 < branch1 < branch_else):
    raise SystemExit("Could not locate settings branch boundaries")

def branch_body(start, end):
    block = lines[start + 1:end]
    while block and not block[-1].strip():
        block.pop()
    if not block or block[-1].strip() != "}":
        raise SystemExit("Settings branch did not end at its expected closing brace")
    block = block[:-1]
    return textwrap.dedent("\n".join(block))

provider_body = branch_body(branch0, branch1)
behavior_body = branch_body(branch1, branch_else)

provider_call = '''                        0 -> {
                            ProviderSettingsSection(
                                bindings = ProviderSettingsBindings(
                                    context = context,
                                    prefs = prefs,
                                    scope = scope,
                                    providersMap = providersMap,
                                    selectedProvider = selectedProviderState,
                                    providerKeys = providerKeysState,
                                    linkedAccounts = linkedAccountsState,
                                    pendingOAuthSession = pendingOAuthSessionState,
                                    oauthStatusBanner = oauthStatusBannerState,
                                    providerModels = providerModelsState,
                                    customEndpointUrl = customEndpointUrlState,
                                    localModelPath = localModelPathState,
                                    localAcceleratorId = localAcceleratorIdState,
                                    importedLocalModels = importedLocalModelsState,
                                    localEngineStatus = localEngineStatusState,
                                    showLocalAiAdvantagesDialog = showLocalAiAdvantagesDialogState,
                                    showLocalModelGuideDialog = showLocalModelGuideDialogState,
                                    showVaultBackupDialog = showVaultBackupDialogState,
                                    vaultPendingRestoreJson = vaultPendingRestoreJsonState,
                                    vaultStatusMsg = vaultStatusMsgState,
                                    showSetupGuide = showSetupGuideState,
                                    importLocalModel = { importLocalModelLauncher.launch(arrayOf("*/*")) },
                                    importVault = { importVaultLauncher.launch(arrayOf("application/json", "*/*")) }
                                )
                            )
                        }'''
behavior_call = '''                        1 -> {
                            BehaviorSettingsSection(
                                bindings = BehaviorSettingsBindings(
                                    context = context,
                                    prefs = prefs,
                                    scope = scope,
                                    settingsSection = settingsSectionState,
                                    accentColor = accentColorState,
                                    allowAdultContent = allowAdultContent,
                                    allowPaidApi = allowPaidApiState,
                                    assistantName = assistantNameState,
                                    assistantNameDraft = assistantNameDraftState,
                                    attitudeStyle = attitudeStyle,
                                    automaticFallback = automaticFallbackState,
                                    customBgHex = customBgHexState,
                                    customEndpointUrl = customEndpointUrl,
                                    customFontHex = customFontHexState,
                                    directCallNoConfirm = directCallNoConfirmState,
                                    fallbackOrder = fallbackOrderState,
                                    freeOnlyMode = freeOnlyModeState,
                                    instructions = instructionsState,
                                    linkedAccounts = linkedAccounts,
                                    localAutoSetupEnabled = localAutoSetupEnabledState,
                                    localEngineStatus = localEngineStatusState,
                                    localFallbackEnabled = localFallbackEnabledState,
                                    localModelPath = localModelPathState,
                                    importedLocalModels = importedLocalModelsState,
                                    memoryEnabled = memoryEnabledState,
                                    memoryFacts = memoryFactsState,
                                    newMemoryDraft = newMemoryDraftState,
                                    onAppearanceChanged = onAppearanceChanged,
                                    onAttitudeStyleChanged = onAttitudeStyleChanged,
                                    onPersonalityPresetChanged = onPersonalityPresetChanged,
                                    onResponseStyleChanged = onResponseStyleChanged,
                                    onToggleAdultContent = onToggleAdultContent,
                                    onToggleChatTips = onToggleChatTips,
                                    onToggleProactiveFollowUps = onToggleProactiveFollowUps,
                                    onVoiceStyleChanged = onVoiceStyleChanged,
                                    panelTransparencyPct = panelTransparencyPctState,
                                    pendingLocalImportUri = pendingLocalImportUriState,
                                    pendingLocalPreflight = pendingLocalPreflightState,
                                    personalityPreset = personalityPreset,
                                    proactiveFollowUps = proactiveFollowUps,
                                    providerKeys = providerKeys,
                                    providerModels = providerModels,
                                    refreshIntervalMin = refreshIntervalMinState,
                                    responseStyle = responseStyle,
                                    selectedProvider = selectedProviderState,
                                    showChatTips = showChatTips,
                                    showLocalAiAdvantagesDialog = showLocalAiAdvantagesDialogState,
                                    showLocalAiSetupPromptDialog = showLocalAiSetupPromptDialogState,
                                    showLocalModelGuideDialog = showLocalModelGuideDialogState,
                                    speak = { text -> speak(text) },
                                    textScale = textScaleState,
                                    themeMode = themeModeState,
                                    tts = tts,
                                    ttsReady = ttsReady,
                                    voiceProfileId = voiceProfileIdState,
                                    voiceStyle = voiceStyle,
                                    wakeWordEnabled = wakeWordEnabledState,
                                    webSearch = webSearchState,
                                    widgetBgAlpha = widgetBgAlphaState,
                                    widgetBgHex = widgetBgHexState,
                                    widgetFontHex = widgetFontHexState,
                                    widgetScalePct = widgetScalePctState,
                                    widgetSizePreset = widgetSizePresetState,
                                    importLocalModel = { importLocalModelLauncher.launch(arrayOf("*/*")) }
                                )
                            )
                        }'''
# Replace from bottom upward so line indexes remain valid.
lines[branch1:branch_else] = behavior_call.splitlines()
lines[branch0:branch1] = provider_call.splitlines()
s = "\n".join(lines) + "\n"

provider_bindings = '''private data class ProviderSettingsBindings(
    val context: Context,
    val prefs: SharedPreferences,
    val scope: CoroutineScope,
    val providersMap: Map<String, AiProvider>,
    val selectedProvider: MutableState<String>,
    val providerKeys: MutableState<Map<String, String>>,
    val linkedAccounts: MutableState<Map<String, LinkedProviderAccount>>,
    val pendingOAuthSession: MutableState<PendingOAuthSession?>,
    val oauthStatusBanner: MutableState<String?>,
    val providerModels: MutableState<Map<String, String>>,
    val customEndpointUrl: MutableState<String>,
    val localModelPath: MutableState<String>,
    val localAcceleratorId: MutableState<String>,
    val importedLocalModels: MutableState<List<com.aetherai.app.data.LocalModelFileInfo>>,
    val localEngineStatus: MutableState<String>,
    val showLocalAiAdvantagesDialog: MutableState<Boolean>,
    val showLocalModelGuideDialog: MutableState<Boolean>,
    val showVaultBackupDialog: MutableState<Boolean>,
    val vaultPendingRestoreJson: MutableState<String?>,
    val vaultStatusMsg: MutableState<String?>,
    val showSetupGuide: MutableState<Boolean>,
    val importLocalModel: () -> Unit,
    val importVault: () -> Unit
)

@Composable
private fun ProviderSettingsSection(bindings: ProviderSettingsBindings) {
    val context = bindings.context
    val prefs = bindings.prefs
    val scope = bindings.scope
    val providersMap = bindings.providersMap
    var selectedProvider by bindings.selectedProvider
    var providerKeys by bindings.providerKeys
    var linkedAccounts by bindings.linkedAccounts
    var pendingOAuthSession by bindings.pendingOAuthSession
    var oauthStatusBanner by bindings.oauthStatusBanner
    var providerModels by bindings.providerModels
    var customEndpointUrl by bindings.customEndpointUrl
    var localModelPath by bindings.localModelPath
    var localAcceleratorId by bindings.localAcceleratorId
    var importedLocalModels by bindings.importedLocalModels
    var localEngineStatus by bindings.localEngineStatus
    var showLocalAiAdvantagesDialog by bindings.showLocalAiAdvantagesDialog
    var showLocalModelGuideDialog by bindings.showLocalModelGuideDialog
    var showVaultBackupDialog by bindings.showVaultBackupDialog
    var vaultPendingRestoreJson by bindings.vaultPendingRestoreJson
    var vaultStatusMsg by bindings.vaultStatusMsg
    var showSetupGuide by bindings.showSetupGuide
    val currentSpec = ProviderCatalog.byId(selectedProvider)
    val currentModel = providerModels[currentSpec.id].orEmpty().ifBlank { currentSpec.defaultModel }
    val currentKey = providerKeys[currentSpec.id].orEmpty()

''' + textwrap.indent(provider_body.replace('importLocalModelLauncher.launch(arrayOf("*/*"))', 'bindings.importLocalModel()').replace('importVaultLauncher.launch(arrayOf("application/json", "*/*"))', 'bindings.importVault()'), "    ") + '''
}

'''

behavior_bindings = '''private data class BehaviorSettingsBindings(
    val context: Context,
    val prefs: SharedPreferences,
    val scope: CoroutineScope,
    val settingsSection: MutableState<Int>,
    val accentColor: MutableState<String>,
    val allowAdultContent: Boolean,
    val allowPaidApi: MutableState<Boolean>,
    val assistantName: MutableState<String>,
    val assistantNameDraft: MutableState<String>,
    val attitudeStyle: String,
    val automaticFallback: MutableState<Boolean>,
    val customBgHex: MutableState<String>,
    val customEndpointUrl: String,
    val customFontHex: MutableState<String>,
    val directCallNoConfirm: MutableState<Boolean>,
    val fallbackOrder: MutableState<List<String>>,
    val freeOnlyMode: MutableState<Boolean>,
    val instructions: MutableState<String>,
    val linkedAccounts: Map<String, LinkedProviderAccount>,
    val localAutoSetupEnabled: MutableState<Boolean>,
    val localEngineStatus: MutableState<String>,
    val localFallbackEnabled: MutableState<Boolean>,
    val localModelPath: MutableState<String>,
    val importedLocalModels: MutableState<List<com.aetherai.app.data.LocalModelFileInfo>>,
    val memoryEnabled: MutableState<Boolean>,
    val memoryFacts: MutableState<List<com.aetherai.app.data.MemoryFact>>,
    val newMemoryDraft: MutableState<String>,
    val onAppearanceChanged: (String, Float, String) -> Unit,
    val onAttitudeStyleChanged: (String) -> Unit,
    val onPersonalityPresetChanged: (String) -> Unit,
    val onResponseStyleChanged: (String) -> Unit,
    val onToggleAdultContent: (Boolean) -> Unit,
    val onToggleChatTips: (Boolean) -> Unit,
    val onToggleProactiveFollowUps: (Boolean) -> Unit,
    val onVoiceStyleChanged: (String) -> Unit,
    val panelTransparencyPct: MutableState<Int>,
    val pendingLocalImportUri: MutableState<Uri?>,
    val pendingLocalPreflight: MutableState<LocalModelPreflightReport?>,
    val personalityPreset: String,
    val proactiveFollowUps: Boolean,
    val providerKeys: Map<String, String>,
    val providerModels: Map<String, String>,
    val refreshIntervalMin: MutableState<Int>,
    val responseStyle: String,
    val selectedProvider: MutableState<String>,
    val showChatTips: Boolean,
    val showLocalAiAdvantagesDialog: MutableState<Boolean>,
    val showLocalAiSetupPromptDialog: MutableState<Boolean>,
    val showLocalModelGuideDialog: MutableState<Boolean>,
    val speak: (String) -> Unit,
    val textScale: MutableState<Float>,
    val themeMode: MutableState<String>,
    val tts: TextToSpeech,
    val ttsReady: Boolean,
    val voiceProfileId: MutableState<String>,
    val voiceStyle: String,
    val wakeWordEnabled: MutableState<Boolean>,
    val webSearch: MutableState<Boolean>,
    val widgetBgAlpha: MutableState<Int>,
    val widgetBgHex: MutableState<String>,
    val widgetFontHex: MutableState<String>,
    val widgetScalePct: MutableState<Int>,
    val widgetSizePreset: MutableState<String>,
    val importLocalModel: () -> Unit
)

@Composable
private fun BehaviorSettingsSection(bindings: BehaviorSettingsBindings) {
    val context = bindings.context
    val prefs = bindings.prefs
    val scope = bindings.scope
    var settingsSection by bindings.settingsSection
    var accentColor by bindings.accentColor
    val allowAdultContent = bindings.allowAdultContent
    var allowPaidApi by bindings.allowPaidApi
    var assistantName by bindings.assistantName
    var assistantNameDraft by bindings.assistantNameDraft
    val attitudeStyle = bindings.attitudeStyle
    var automaticFallback by bindings.automaticFallback
    var customBgHex by bindings.customBgHex
    val customEndpointUrl = bindings.customEndpointUrl
    var customFontHex by bindings.customFontHex
    var directCallNoConfirm by bindings.directCallNoConfirm
    var fallbackOrder by bindings.fallbackOrder
    var freeOnlyMode by bindings.freeOnlyMode
    var instructions by bindings.instructions
    val linkedAccounts = bindings.linkedAccounts
    var localAutoSetupEnabled by bindings.localAutoSetupEnabled
    var localEngineStatus by bindings.localEngineStatus
    var localFallbackEnabled by bindings.localFallbackEnabled
    var localModelPath by bindings.localModelPath
    var importedLocalModels by bindings.importedLocalModels
    var memoryEnabled by bindings.memoryEnabled
    var memoryFacts by bindings.memoryFacts
    var newMemoryDraft by bindings.newMemoryDraft
    val onAppearanceChanged = bindings.onAppearanceChanged
    val onAttitudeStyleChanged = bindings.onAttitudeStyleChanged
    val onPersonalityPresetChanged = bindings.onPersonalityPresetChanged
    val onResponseStyleChanged = bindings.onResponseStyleChanged
    val onToggleAdultContent = bindings.onToggleAdultContent
    val onToggleChatTips = bindings.onToggleChatTips
    val onToggleProactiveFollowUps = bindings.onToggleProactiveFollowUps
    val onVoiceStyleChanged = bindings.onVoiceStyleChanged
    var panelTransparencyPct by bindings.panelTransparencyPct
    var pendingLocalImportUri by bindings.pendingLocalImportUri
    var pendingLocalPreflight by bindings.pendingLocalPreflight
    val personalityPreset = bindings.personalityPreset
    val proactiveFollowUps = bindings.proactiveFollowUps
    val providerKeys = bindings.providerKeys
    val providerModels = bindings.providerModels
    var refreshIntervalMin by bindings.refreshIntervalMin
    val responseStyle = bindings.responseStyle
    var selectedProvider by bindings.selectedProvider
    val showChatTips = bindings.showChatTips
    var showLocalAiAdvantagesDialog by bindings.showLocalAiAdvantagesDialog
    var showLocalAiSetupPromptDialog by bindings.showLocalAiSetupPromptDialog
    var showLocalModelGuideDialog by bindings.showLocalModelGuideDialog
    val speak = bindings.speak
    var textScale by bindings.textScale
    var themeMode by bindings.themeMode
    val tts = bindings.tts
    val ttsReady = bindings.ttsReady
    var voiceProfileId by bindings.voiceProfileId
    val voiceStyle = bindings.voiceStyle
    var wakeWordEnabled by bindings.wakeWordEnabled
    var webSearch by bindings.webSearch
    var widgetBgAlpha by bindings.widgetBgAlpha
    var widgetBgHex by bindings.widgetBgHex
    var widgetFontHex by bindings.widgetFontHex
    var widgetScalePct by bindings.widgetScalePct
    var widgetSizePreset by bindings.widgetSizePreset

''' + textwrap.indent(behavior_body.replace('importLocalModelLauncher.launch(arrayOf("*/*"))', 'bindings.importLocalModel()'), "    ") + '''
}

'''

marker = "@Composable\nprivate fun NousApp("
if marker not in s:
    raise SystemExit("Could not locate NousApp insertion point")
s = s.replace(marker, provider_bindings + behavior_bindings + marker, 1)
source.write_text(s)
print("Extracted provider and behavior settings into separate composables.")
