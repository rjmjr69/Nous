#!/usr/bin/env python3
"""Build191: stabilize the agreed ChatGPT-style NOUS chat surface."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1])
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
gradle = root / "app/build.gradle.kts"
s = main.read_text()

def replace_once(old: str, new: str, label: str):
    global s
    count = s.count(old)
    if count != 1:
        raise SystemExit(f"{label}: expected one match, found {count}")
    s = s.replace(old, new, 1)

# The empty-chat welcome is a calm empty state, not a second toolbar or shortcut grid.
start = s.index("@Composable\nprivate fun WelcomeScreen(")
end = s.index("@Composable\nprivate fun MessageBubble(", start)
welcome = '''@Suppress("UNUSED_PARAMETER")
@Composable
private fun WelcomeScreen(
    onPrompt: (String) -> Unit,
    onFocusSearch: () -> Unit = {},
    onOpenTools: () -> Unit = {},
    toolsExpanded: Boolean = false,
    onOpenVoice: () -> Unit = {},
    onOpenAttachments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth().fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NousLogoMark(size = 58.dp)
            Text(
                "How can I help?",
                color = OnInk,
                fontSize = 29.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                "Your personal AI assistant",
                color = Muted,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

'''
s = s[:start] + welcome + s[end:]

# Make Explore and Tools reachable from the clean top-bar menu when the chat bottom bar is hidden.
replace_once(
    "private fun ChatTopBar(title:String,hasMessages:Boolean,isExpanded:Boolean,onNewChat:()->Unit,onHistory:()->Unit,onSettings:()->Unit,onCopyChat:()->Unit,onExport:()->Unit,onToggleExpand:()->Unit)",
    "private fun ChatTopBar(title:String,hasMessages:Boolean,isExpanded:Boolean,onNewChat:()->Unit,onHistory:()->Unit,onNavigateTab:(String)->Unit,onSettings:()->Unit,onCopyChat:()->Unit,onExport:()->Unit,onToggleExpand:()->Unit)",
    "ChatTopBar signature"
)
replace_once(
    '    DropdownMenuItem(text={Text("Conversation history")},leadingIcon={Icon(Icons.Default.History,null)},onClick={menu=false;onHistory()})',
    '    DropdownMenuItem(text={Text("Conversation history")},leadingIcon={Icon(Icons.Default.History,null)},onClick={menu=false;onHistory()})\n    DropdownMenuItem(text={Text("Explore")},leadingIcon={Icon(Icons.Default.Explore,null)},onClick={menu=false;onNavigateTab("Explore")})\n    DropdownMenuItem(text={Text("Phone tools")},leadingIcon={Icon(Icons.Default.Build,null)},onClick={menu=false;onNavigateTab("Tools")})',
    "Top-bar navigation menu"
)
replace_once(
    'onNewChat={ if(busy) interruptThinking(); openChat(null) }, onHistory={ navigateToTab("History") }, onSettings={ showSettings=true },',
    'onNewChat={ if(busy) interruptThinking(); openChat(null) }, onHistory={ navigateToTab("History") }, onNavigateTab={ navigateToTab(it) }, onSettings={ showSettings=true },',
    "ChatTopBar call"
)

# Chat stays uncluttered: bottom navigation is reserved for non-chat destinations.
replace_once(
    'if (!isKeyboardOpen && !(selectedTab == "Chat" && chatFocusMode)) {',
    'if (selectedTab != "Chat" && !isKeyboardOpen) {',
    "Chat-only bottom navigation"
)

# Add a real attachment control beside the tools button in the persistent composer.
replace_once(
    '    onVoice: () -> Unit,\n    onOpenTools: () -> Unit = {},',
    '    onVoice: () -> Unit,\n    onPickImages: () -> Unit = {},\n    onPickFiles: () -> Unit = {},\n    onOpenTools: () -> Unit = {},',
    "Composer attachment callbacks"
)
replace_once(
    ') {\n    Surface(\n        color = Panel,\n        shape = RoundedCornerShape(if (compactMode) 20.dp else 24.dp),',
    ') {\n    var attachMenuExpanded by remember { mutableStateOf(false) }\n    Surface(\n        color = Panel,\n        shape = RoundedCornerShape(if (compactMode) 20.dp else 24.dp),',
    "Composer attachment menu state"
)
replace_once(
    '            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {\n                IconButton(onClick = onOpenTools, enabled = enabled, modifier = Modifier.size(38.dp)) {',
    '''            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box {
                    IconButton(onClick = { attachMenuExpanded = true }, enabled = enabled, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Attach photos or files", tint = OnInk, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(expanded = attachMenuExpanded, onDismissRequest = { attachMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Photos and images") },
                            leadingIcon = { Icon(Icons.Default.Image, null) },
                            onClick = { attachMenuExpanded = false; onPickImages() }
                        )
                        DropdownMenuItem(
                            text = { Text("Files and documents") },
                            leadingIcon = { Icon(Icons.Default.Description, null) },
                            onClick = { attachMenuExpanded = false; onPickFiles() }
                        )
                    }
                }
                IconButton(onClick = onOpenTools, enabled = enabled, modifier = Modifier.size(38.dp)) {''',
    "Composer attachment menu"
)
replace_once(
    '            onVoice = {\n                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {',
    '            onVoice = {\n                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {',
    "Composer call anchor"
)
# Insert image/document callbacks at the single Composer invocation, immediately before the existing tools callback.
replace_once(
    '            onOpenTools = { showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts },',
    '            onPickImages = { imagePicker.launch("image/*") },\n            onPickFiles = { docPicker.launch(arrayOf("text/*", "application/pdf", "application/json")) },\n            onOpenTools = { showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts },',
    "Wire attachment pickers"
)

# Bump the Android version for this corrective build.
g = gradle.read_text()
g2, n = re.subn(r'versionCode\s*=\s*\d+', 'versionCode = 191', g, count=1)
if n != 1:
    raise SystemExit("Could not update versionCode")
g3, n = re.subn(r'versionName\s*=\s*"[^"]+"', 'versionName = "1.10.145"', g2, count=1)
if n != 1:
    raise SystemExit("Could not update versionName")
gradle.write_text(g3)
main.write_text(s)

(root / "BUILD191_CHANGELOG.md").write_text("""# Build191 / NOUS 1.10.145

## Chat interface correction
- Retains the Build188 top navigation, scrollable conversation, contextual message actions, Markdown/code/image rendering, and pinned composer.
- Replaces the crowded welcome shortcut grid with a clean centered empty-chat greeting.
- Keeps the welcome greeting visible only for an idle conversation with zero messages; the existing ChatScreenPolicy remains the single source of truth.
- Keeps the composer consistent before and after the first message.
- Adds a dedicated attachment menu for photos/images and documents/files.
- Hides the old bottom navigation row while in Chat; Explore and Phone Tools remain accessible from the chat top-bar menu, while non-chat screens retain bottom navigation.
- Preserves the Build186 conversation-only pinch zoom and Build187 quota-aware Gemini diagnostics/copy behavior.
- Defers owner PIN and temporary guest-access changes until the core chat experience is accepted.
- No new runtime dependencies.

## Verification
- Full CI compilation and unit tests required before delivery.
- Device acceptance remains required for composer/keyboard behavior, attachment selection, navigation, and first-message transition.
""")
print("Build191 patch applied")
