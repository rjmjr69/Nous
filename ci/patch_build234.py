#!/usr/bin/env python3
"""Build234 owner-facing, read-only Capability Explorer."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve()
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
gradle = root / "app/build.gradle.kts"
source_dir = Path(__file__).resolve().parent / "build234"
helper_source = source_dir / "CapabilityExplorerPolicy.kt"
test_source = source_dir / "CapabilityExplorerPolicyTest.kt"
helper_target = root / "app/src/main/java/com/aetherai/app/agent/CapabilityExplorerPolicy.kt"
test_target = root / "app/src/test/java/com/aetherai/app/agent/CapabilityExplorerPolicyTest.kt"

for path in (main, gradle, helper_source, test_source):
    if not path.is_file():
        raise SystemExit(f"Required Build234 input is missing: {path}")

version = gradle.read_text()
if 'versionCode = 234' in version and 'versionName = "1.10.188"' in version:
    if "CapabilityExplorerScreen" in main.read_text():
        print("Build234 is already applied.")
        raise SystemExit(0)
    raise SystemExit("Build234 version is present but Capability Explorer UI is missing.")
if 'versionCode = 229' not in version or 'versionName = "1.10.183"' not in version:
    raise SystemExit("Expected Build229 source (1.10.183 / 229); refusing unknown baseline.")

def copy_exact(source, target):
    content = source.read_text()
    target.parent.mkdir(parents=True, exist_ok=True)
    if target.exists() and target.read_text() != content:
        raise SystemExit(f"Refusing to overwrite different existing source: {target}")
    target.write_text(content)

copy_exact(helper_source, helper_target)
copy_exact(test_source, test_target)

s = main.read_text()

def once(old, new, label):
    global s
    count = s.count(old)
    if count == 1:
        s = s.replace(old, new, 1)
        print("Applied:", label)
    elif count == 0 and new in s:
        print("Already applied:", label)
    else:
        raise SystemExit(f"Expected exactly one insertion point for {label}; found {count}")

once(
    '    var showSettings by remember { mutableStateOf(false) }',
    '    var showSettings by remember { mutableStateOf(false) }\n    var showCapabilityExplorer by remember { mutableStateOf(false) }',
    "Capability Explorer visibility state"
)

once(
    '"Explore" -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true })',
    '"Explore" -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true }, onOpenCapabilityExplorer = { showCapabilityExplorer = true })',
    "Explore entry point"
)

overlay = '''    if (showCapabilityExplorer && ownerUnlocked && !guestMode) {
        val capabilitySnapshot = com.aetherai.app.agent.CapabilityExplorerPolicy.visibleCatalog(
            agentToolRuntime?.registry?.capabilityCatalog().orEmpty(),
            ownerUnlocked = ownerUnlocked,
            guestMode = guestMode
        )
        CapabilityExplorerScreen(
            capabilities = capabilitySnapshot,
            onClose = { showCapabilityExplorer = false },
            onResearch = { prompt ->
                showCapabilityExplorer = false
                navigateToTab("Chat")
                draft = prompt
            }
        )
    }

'''
once(
    '    if (showSettings) {',
    overlay + '    if (showSettings) {',
    "owner-only Capability Explorer overlay"
)

old_signature = 'private fun ExploreScreen(onChoose: (String) -> Unit, onOpenAppFactory: () -> Unit = {}, onOpenSkillPacks: () -> Unit = {}) {'
new_signature = 'private fun ExploreScreen(onChoose: (String) -> Unit, onOpenAppFactory: () -> Unit = {}, onOpenSkillPacks: () -> Unit = {}, onOpenCapabilityExplorer: () -> Unit = {}) {'
once(old_signature, new_signature, "ExploreScreen callback")

card = '''        Surface(
            onClick = onOpenCapabilityExplorer,
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).background(Color(0xFF243653), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Extension, null, tint = Cyan)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text("Capability Explorer", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("See what NOUS can do, what is missing, and what it needs", color = Muted, fontSize = 11.sp)
                }
                Text("›", color = Cyan, fontSize = 24.sp)
            }
        }

'''
once(
    '        // On-device quantum circuit simulator card',
    card + '        // On-device quantum circuit simulator card',
    "Capability Explorer card"
)

screen = '''@Composable
private fun CapabilityExplorerScreen(
    capabilities: List<com.aetherai.app.agent.CapabilityDescriptor>,
    onClose: () -> Unit,
    onResearch: (String) -> Unit
) {
    val readyCount = capabilities.count { it.state == com.aetherai.app.agent.CapabilityState.READY }
    Column(
        Modifier.fillMaxSize().background(Ink).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("Back", color = Cyan) }
            Text("Capabilities", color = OnInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            "$readyCount ready · ${capabilities.size - readyCount} need attention",
            color = Muted, fontSize = 12.sp
        )
        Text(
            "A read-only view of registered capabilities. It cannot grant permissions, activate paid services, or install add-ons.",
            color = Muted, fontSize = 11.sp
        )
        if (capabilities.isEmpty()) {
            Text("No registered capability information is available in this session.", color = Muted, fontSize = 14.sp)
        }
        capabilities.forEach { capability ->
            Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(capability.title, color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(capability.state.name.lowercase().replace('_', ' '), color = Cyan, fontSize = 10.sp)
                    }
                    Text(capability.description, color = Muted, fontSize = 11.sp)
                    Text(
                        "Risk: ${capability.risk.name.lowercase().replace('_', ' ')} · Cost: ${capability.cost.name.lowercase().replace('_', ' ')}",
                        color = Muted, fontSize = 10.sp
                    )
                    if (capability.requiredConnections.isNotEmpty()) {
                        Text("Connections: ${capability.requiredConnections.sorted().joinToString()}", color = Muted, fontSize = 10.sp)
                    }
                    if (capability.requiredPermissions.isNotEmpty()) {
                        Text("Permissions: ${capability.requiredPermissions.sorted().joinToString()}", color = Muted, fontSize = 10.sp)
                    }
                    if (com.aetherai.app.agent.CapabilityExplorerPolicy.canOfferResearch(capability)) {
                        TextButton(onClick = { onResearch(com.aetherai.app.agent.CapabilityExplorerPolicy.researchPrompt(capability)) }) {
                            Text("Research this gap", color = Cyan, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

'''
once(
    '@Composable\nprivate fun HistoryScreen(',
    screen + '@Composable\nprivate fun HistoryScreen(',
    "Capability Explorer screen implementation"
)

gradle_text = gradle.read_text()
gradle_text = re.sub(r'(versionCode\\s*=\\s*)229\\b', r'\\g<1>234', gradle_text, count=1)
gradle_text = re.sub(r'(versionName\\s*=\\s*)"1\\.10\\.183"', r'\\g<1>"1.10.188"', gradle_text, count=1)
if 'versionCode = 234' not in gradle_text or 'versionName = "1.10.188"' not in gradle_text:
    raise SystemExit("Build234 version update failed; refusing to write partial MainActivity changes.")
gradle.write_text(gradle_text)
main.write_text(s)
print("Build234 owner-only, read-only Capability Explorer staged.")
