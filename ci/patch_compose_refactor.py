#!/usr/bin/env python3
"""Apply the first source-level Compose method-size refactor to the extracted NOUS project."""
from pathlib import Path
import sys

def matching_brace(source: str, opening: int) -> int:
    depth = 0
    i = opening
    state = "code"
    while i < len(source):
        ch = source[i]
        nxt = source[i + 1] if i + 1 < len(source) else ""
        if state == "code":
            if ch == "/" and nxt == "/":
                state = "line_comment"
                i += 2
                continue
            if ch == "/" and nxt == "*":
                state = "block_comment"
                i += 2
                continue
            if source[i:i + 3] == '"""':
                state = "raw_string"
                i += 3
                continue
            if ch == '"':
                state = "string"
                i += 1
                continue
            if ch == "'":
                state = "char"
                i += 1
                continue
            if ch == "{":
                depth += 1
            elif ch == "}":
                depth -= 1
                if depth == 0:
                    return i
            i += 1
        elif state == "line_comment":
            if ch == "\n":
                state = "code"
            i += 1
        elif state == "block_comment":
            if ch == "*" and nxt == "/":
                state = "code"
                i += 2
            else:
                i += 1
        elif state == "string":
            if ch == "\\":
                i += 2
            elif ch == '"':
                state = "code"
                i += 1
            else:
                i += 1
        elif state == "raw_string":
            if source[i:i + 3] == '"""':
                state = "code"
                i += 3
            else:
                i += 1
        elif state == "char":
            if ch == "\\":
                i += 2
            elif ch == "'":
                state = "code"
                i += 1
            else:
                i += 1
    raise RuntimeError("Could not find matching Kotlin block brace")

def main(project: Path) -> None:
    activity = project / "app/src/main/java/com/aetherai/app/MainActivity.kt"
    gradle = project / "app/build.gradle.kts"
    if not activity.is_file() or not gradle.is_file():
        raise SystemExit(f"Expected NOUS Android project files under {project}")

    source = activity.read_text(encoding="utf-8")
    if "fun ColumnScope.ChatTabContent()" not in source:
        marker = '                "Chat" -> {'
        if source.count(marker) != 1:
            raise SystemExit(f"Expected exactly one Chat tab branch; found {source.count(marker)}")
        start = source.index(marker)
        opening = source.index("{", start)
        end = matching_brace(source, opening) + 1
        block = source[start:end]
        inner = block[block.index("{") + 1:-1]
        lines = inner.splitlines()
        while lines and not lines[0].strip():
            lines.pop(0)
        while lines and not lines[-1].strip():
            lines.pop()
        body = [
            line[20:] if line.startswith(" " * 20) else line
            for line in lines
        ]
        function = (
            "\n    @Composable\n"
            "    fun ColumnScope.ChatTabContent() {\n"
            + "\n".join("        " + line if line else "" for line in body)
            + "\n    }\n"
        )
        source = source[:start] + '                "Chat" -> ChatTabContent()' + source[end:]
        anchor = "    val isKeyboardOpen = imeBottomPx > 0\n"
        if source.count(anchor) != 1:
            raise SystemExit("Expected unique Scaffold keyboard-state insertion point")
        source = source.replace(anchor, anchor + function, 1)
        activity.write_text(source, encoding="utf-8")
        print(f"Extracted Chat tab composable ({len(body)} source lines)")
    else:
        print("Chat tab composable already extracted; no duplicate transformation")

    build = gradle.read_text(encoding="utf-8")
    if 'versionCode = 178' in build and 'versionName = "1.10.132"' in build:
        build = build.replace("versionCode = 178", "versionCode = 179", 1)
        build = build.replace('versionName = "1.10.132"', 'versionName = "1.10.133"', 1)
        gradle.write_text(build, encoding="utf-8")
        print("Version bumped to 1.10.133 / Build 179")
    elif 'versionCode = 179' in build and 'versionName = "1.10.133"' in build:
        print("Build 179 version already set")
    else:
        raise SystemExit("Unexpected app version; refusing to overwrite an unrecognized version")

    changelog = project / "BUILD179_CHANGELOG.md"
    if not changelog.exists():
        changelog.write_text(
            "# NOUS Build 179\n\n"
            "- Refactored the Chat tab into a separate Compose function to reduce the oversized generated lambda in NousApp().\n"
            "- Preserved the existing chat UI, message actions, attachments, voice controls, shortcut panels, and composer behavior.\n"
            "- Kept application ID com.aetherai.app unchanged.\n"
            "- This is an initial structural refactor; the CI build and unit tests must pass before the APK is considered ready.\n",
            encoding="utf-8",
        )

if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: patch_compose_refactor.py <extracted-project-directory>")
    main(Path(sys.argv[1]).resolve())
