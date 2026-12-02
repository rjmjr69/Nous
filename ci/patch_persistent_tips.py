#!/usr/bin/env python3
"""Apply Build 181's persistent, touch-friendly chat tips UI."""
from pathlib import Path
import sys

root = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(".")
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
s = main.read_text()

timer = """    LaunchedEffect(hoverTipVisible, tipsEnabled) {
        if (tipsEnabled && hoverTipVisible) {
            kotlinx.coroutines.delay(2800L)
            hoverTipVisible = false
        }
    }
"""
if timer in s:
    s = s.replace(timer, "", 1)

anchor = s.index("    var composerTipIdx by remember")
start = s.index("        if (!chatFocusMode && tipsEnabled) {", anchor)
end = s.index("        if (!chatFocusMode && showLargeChatBubble) {", start)
replacement = '''        if (!chatFocusMode && tipsEnabled) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hoverTipVisible) "Tips" else "Tip",
                        color = Muted,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                if (hoverTipVisible) {
                                    hoverTipVisible = false
                                } else {
                                    composerTipIdx = (0 until chatEfficiencyTips.size).random()
                                    hoverTipVisible = true
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                if (hoverTipVisible) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Panel.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, Muted.copy(alpha = 0.22f)),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = chatEfficiencyTips[composerTipIdx % chatEfficiencyTips.size],
                                color = OnInk,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = {
                                    composerTipIdx = (composerTipIdx + 1) % chatEfficiencyTips.size
                                }) { Text("Next Tip") }
                                TextButton(onClick = { hoverTipVisible = false }) { Text("Close") }
                            }
                        }
                    }
                }
            }
        }
'''
s = s[:start] + replacement + s[end:]

auto = """                if (tipsEnabled && it.isNotEmpty() && !hoverTipVisible) {
                    composerTipIdx = (0 until chatEfficiencyTips.size).random()
                    hoverTipVisible = true
                }
"""
s = s.replace(auto, "", 1)

main.write_text(s)

gradle = root / "app/build.gradle.kts"
g = gradle.read_text()
g = g.replace("versionCode = 180", "versionCode = 181", 1)
g = g.replace('versionName = "1.10.134"', 'versionName = "1.10.135"', 1)
gradle.write_text(g)

(root / "BUILD181_CHANGELOG.md").write_text("""# NOUS Build 181 — Persistent Touch-Friendly Tips

- Replaced hover-triggered, auto-dismissing chat tips with a tap-controlled panel suitable for Android touchscreens.
- Tips remain visible until the user selects Close or switches away from the panel.
- Added readable multiline text wrapping and dedicated Next Tip / Close actions.
- Removed automatic tip popups while typing so the composer does not unexpectedly change layout.
- Preserved Build 180 authenticated Pollinations image-generation behavior and regression coverage.
""")
print("Applied Build 181 persistent tips UI and version 1.10.135 (181).")
