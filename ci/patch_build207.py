#!/usr/bin/env python3
"""Stage Build207's owner-local research workspace into the Android source archive."""
from pathlib import Path
import re
import sys

project = Path(sys.argv[1]).resolve()
repo_root = Path(__file__).resolve().parents[1]
source_dir = repo_root / "ci" / "build207"
main_source = source_dir / "ResearchWorkspace.kt"
screen_source = source_dir / "ResearchWorkspaceScreen.kt"
policy_test_source = source_dir / "ResearchWorkspacePolicyTest.kt"
store_test_source = source_dir / "ResearchWorkspaceStoreTest.kt"
if not project.is_dir() or not all(p.is_file() for p in (main_source, screen_source, policy_test_source, store_test_source)):
    raise SystemExit("Build207 source inputs or Android project directory are missing.")

main_target = project / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt"
screen_target = project / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspaceScreen.kt"
policy_test_target = project / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspacePolicyTest.kt"
store_test_target = project / "app/src/test/java/com/aetherai/app/agent/ResearchWorkspaceStoreTest.kt"
for source, target in ((main_source, main_target), (screen_source, screen_target), (policy_test_source, policy_test_target), (store_test_source, store_test_target)):
    target.parent.mkdir(parents=True, exist_ok=True)
    content = source.read_text()
    if target.exists() and target.read_text() != content:
        raise SystemExit(f"Refusing to overwrite different existing source: {target}")
    target.write_text(content)

activity = project / "app/src/main/java/com/aetherai/app/MainActivity.kt"
if not activity.is_file():
    raise SystemExit("MainActivity.kt was not found; refusing to guess the UI integration point.")
text = activity.read_text()

def replace_once(old: str, new: str, label: str) -> None:
    global text
    if new in text:
        print(f"{label} is already integrated.")
        return
    count = text.count(old)
    if count == 1:
        text = text.replace(old, new, 1)
        print(f"Integrated {label}.")
    else:
        raise SystemExit(f"Expected exactly one safe insertion point for {label}; found {count}.")

replace_once(
    "import com.aetherai.app.data.NousSkillPackEngine\n",
    "import com.aetherai.app.data.NousSkillPackEngine\nimport com.aetherai.app.agent.ResearchWorkspaceStore\nimport com.aetherai.app.agent.ResearchWorkspaceScreen\n",
    "Research Workspace imports"
)
replace_once(
    'listOf("Chat", "Explore", "History", "Tools").forEach { tab ->',
    'listOf("Chat", "Research", "Explore", "History", "Tools").forEach { tab ->',
    "Research navigation item"
)
replace_once(
    '''icon = { NousCustomIcon(type = iconType, tint = activeTint, size = 21.dp) },''',
    '''icon = {
                            if (tab == "Research") Icon(Icons.Default.Search, contentDescription = "Research", tint = activeTint, modifier = Modifier.size(21.dp))
                            else NousCustomIcon(type = iconType, tint = activeTint, size = 21.dp)
                        },''',
    "Research navigation icon"
)
replace_once(
    '''                "Explore" -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true })
                "History" -> HistoryScreen(''',
    '''                "Explore" -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true })
                "Research" -> ResearchWorkspaceScreen(
                    store = remember(context) { ResearchWorkspaceStore(context.getSharedPreferences("nous_research_workspace", Context.MODE_PRIVATE)) },
                    onInsertPrompt = { prompt -> navigateToTab("Chat"); draft = prompt }
                )
                "History" -> HistoryScreen(''',
    "Research workspace screen route"
)
activity.write_text(text)

# Include the new owner-local workspace in the existing encrypted System Backup path.
vault = project / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt"
if not vault.is_file():
    raise SystemExit("SecureKeyVault.kt was not found; refusing to skip workspace backup integration.")
vault_text = vault.read_text()
old_allowlist = 'listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",\n                "nous_assistant_persona", "nous_persistent_memory").forEach { fileName ->'
new_allowlist = 'listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",\n                "nous_assistant_persona", "nous_persistent_memory", "nous_research_workspace").forEach { fileName ->'
if new_allowlist in vault_text:
    print("Research workspace is already included in System Backup.")
elif old_allowlist in vault_text:
    vault.write_text(vault_text.replace(old_allowlist, new_allowlist, 1))
    print("Added research workspace to the existing encrypted System Backup preference allowlist.")
else:
    raise SystemExit("Unexpected System Backup preference allowlist; refusing to guess.")

# Versioning is intentionally exact: refuse to silently skip or downgrade a build.
gradle_candidates = [p for p in project.rglob("build.gradle*") if p.is_file() and "versionCode" in p.read_text(errors="ignore")]
if len(gradle_candidates) != 1:
    raise SystemExit(f"Expected one app Gradle file with versionCode; found {len(gradle_candidates)}.")
gradle = gradle_candidates[0]
gradle_text = gradle.read_text()
code_pattern = re.compile(r"(versionCode\s*=?\s*)206\b")
name_pattern = re.compile(r'(versionName\s*=?\s*)"1\.10\.160"')
if code_pattern.search(gradle_text):
    gradle_text = code_pattern.sub(r"\g<1>207", gradle_text, count=1)
elif not re.search(r"versionCode\s*=?\s*207\b", gradle_text):
    raise SystemExit("Unexpected versionCode; refusing to guess.")
if name_pattern.search(gradle_text):
    gradle_text = name_pattern.sub(r'\g<1>"1.10.161"', gradle_text, count=1)
elif '"1.10.161"' not in gradle_text:
    raise SystemExit("Unexpected versionName; refusing to guess.")
gradle.write_text(gradle_text)
print(f"Staged Build207 research workspace. Version file: {gradle}")
