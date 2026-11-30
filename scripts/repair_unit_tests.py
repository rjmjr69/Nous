from pathlib import Path

root = Path("app/src/test/java/com/aetherai/app")

doc = root / "DocumentExtractorTest.kt"
s = doc.read_text()
old = 'block.contains(""build":152")'
new = r'block.contains("\"build\":152")'
if old not in s:
    raise SystemExit("Expected malformed JSON assertion was not found")
doc.write_text(s.replace(old, new, 1))

skill = root / "SkillAndTriggerEngineTest.kt"
s = skill.read_text()
s = s.replace("import com.aetherai.app.data.NousTriggerAction\n", "", 1)
skill.write_text(s)

local = root / "LocalDeviceProviderTest.kt"
s = local.read_text()
if "import org.robolectric.RobolectricTestRunner" not in s:
    s = s.replace(
        "import org.junit.Test\n",
        "import org.junit.Test\nimport org.junit.runner.RunWith\nimport org.robolectric.RobolectricTestRunner\n",
        1
    )
if "@RunWith(RobolectricTestRunner::class)" not in s:
    s = s.replace(
        "class LocalDeviceProviderTest {",
        "@RunWith(RobolectricTestRunner::class)\nclass LocalDeviceProviderTest {",
        1
    )
local.write_text(s)

gradle = Path("app/build.gradle.kts")
s = gradle.read_text()
if 'testImplementation("org.robolectric:robolectric:4.14.1")' not in s:
    s = s.replace(
        '    testImplementation("junit:junit:4.13.2")\n',
        '    testImplementation("junit:junit:4.13.2")\n    testImplementation("org.robolectric:robolectric:4.14.1")\n',
        1
    )
if "testOptions {" not in s:
    s = s.replace(
        "    buildFeatures { compose = true }\n",
        "    testOptions {\n        unitTests.isIncludeAndroidResources = true\n    }\n    buildFeatures { compose = true }\n",
        1
    )
gradle.write_text(s)

print("Repaired three stale unit-test source issues and configured Robolectric.")
