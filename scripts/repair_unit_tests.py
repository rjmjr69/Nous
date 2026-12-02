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
if "robolectric.dependency.repo.url" not in s:
    s = s.replace(
        "        unitTests.isIncludeAndroidResources = true\n",
        "        unitTests.isIncludeAndroidResources = true\n        unitTests.all {\n            it.systemProperty(\"robolectric.dependency.repo.url\", \"https://repo.maven.apache.org/maven2\")\n        }\n",
        1
    )
gradle.write_text(s)

print("Repaired three stale unit-test source issues and configured Robolectric.")


# Run Android-framework-dependent JVM tests under Robolectric instead of the
# Android mockable JAR, and pin the SDK below Robolectric's supported maximum.
def add_robolectric_runner(file_name, class_name):
    path = root / file_name
    content = path.read_text()
    if "import org.robolectric.RobolectricTestRunner" not in content:
        content = content.replace(
            "import org.junit.Test\n",
            "import org.junit.Test\nimport org.junit.runner.RunWith\nimport org.robolectric.RobolectricTestRunner\nimport org.robolectric.annotation.Config\n",
            1
        )
    elif "import org.robolectric.annotation.Config" not in content:
        content = content.replace(
            "import org.robolectric.RobolectricTestRunner\n",
            "import org.robolectric.RobolectricTestRunner\nimport org.robolectric.annotation.Config\n",
            1
        )
    annotation = "@RunWith(RobolectricTestRunner::class)\n@Config(sdk = [35], manifest = Config.NONE)\n"
    if annotation not in content:
        content = content.replace(
            f"class {class_name} {{",
            annotation + f"class {class_name} {{",
            1
        )
    path.write_text(content)

add_robolectric_runner("DocumentExtractorTest.kt", "DocumentExtractorTest")
add_robolectric_runner("ProviderAccountLinkerTest.kt", "ProviderAccountLinkerTest")

# The LocalDeviceProvider test already has a Robolectric runner from the first
# repair; add the manifest-free API 35 configuration to avoid targetSdk 37
# exceeding Robolectric 4.14's supported SDK ceiling.
local = root / "LocalDeviceProviderTest.kt"
s = local.read_text()
if "import org.robolectric.annotation.Config" not in s:
    s = s.replace(
        "import org.robolectric.RobolectricTestRunner\n",
        "import org.robolectric.RobolectricTestRunner\nimport org.robolectric.annotation.Config\n",
        1
    )
s = s.replace(
    "@RunWith(RobolectricTestRunner::class)\nclass LocalDeviceProviderTest {",
    "@RunWith(RobolectricTestRunner::class)\n@Config(sdk = [35], manifest = Config.NONE)\nclass LocalDeviceProviderTest {",
    1
)
local.write_text(s)

# The metadata test must recognize API_KEY_ONLY providers such as Anthropic;
# it must not incorrectly require every provider to support browser SSO.
provider_test = root / "ProviderAccountLinkerTest.kt"
s = provider_test.read_text()
old_else = '''                else -> {
                    assertEquals(ProviderAuthSupportMode.WEB_SSO_CONSOLE, meta.supportMode)
                    assertTrue(meta.consoleLoginUrl.startsWith("https://"))
                    assertTrue(meta.apiKeysPortalUrl.startsWith("https://"))
                }'''
new_else = '''                else -> {
                    if (meta.supportMode == ProviderAuthSupportMode.API_KEY_ONLY) {
                        assertTrue(meta.apiKeysPortalUrl.startsWith("https://"))
                    } else {
                        assertEquals(ProviderAuthSupportMode.WEB_SSO_CONSOLE, meta.supportMode)
                        assertTrue(meta.consoleLoginUrl.startsWith("https://"))
                        assertTrue(meta.apiKeysPortalUrl.startsWith("https://"))
                    }
                }'''
if old_else not in s:
    raise SystemExit("Expected provider auth-mode test branch was not found")
provider_test.write_text(s.replace(old_else, new_else, 1))

# Prefer the explicit generic "social media" command before the platform-name
# expression so it resolves to a null platform as intended.
social = Path("app/src/main/java/com/aetherai/app/data/SocialHubHelper.kt")
s = social.read_text()
generic_block = '''        val genericRegex = Regex("^(?:post|share)\\\\s+to\\\\s+social(?:\\\\s+media)?\\\\s*:\\\\s*(.+)$", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        genericRegex.find(trimmed)?.let { m ->
            val body = m.groupValues[1].trim()
            if (body.isNotBlank()) return null to body
        }
'''
if generic_block not in s:
    raise SystemExit("Expected generic social-post parser branch was not found")
s = s.replace(generic_block, "", 1)
anchor = "        regex.find(trimmed)?.let { m ->"
if anchor not in s:
    raise SystemExit("Expected platform social-post parser branch was not found")
s = s.replace(anchor, generic_block + anchor, 1)
social.write_text(s)

print("Added Robolectric coverage, corrected provider metadata assertions, and fixed generic social-post parsing.")


# The on-device provider is keyless and must have explicit auth metadata rather
# than falling through to the generic custom-provider entry.
provider_source = Path("app/src/main/java/com/aetherai/app/data/ProviderAccountLinker.kt")
provider_code = provider_source.read_text()
local_device_entry = '''        "local_device" to ProviderAuthMetadata(
            providerId = "local_device",
            supportMode = ProviderAuthSupportMode.KEYLESS_FREE,
            consoleLoginUrl = "",
            apiKeysPortalUrl = "",
            ssoSummary = "Runs supported local models directly on this device. No API key or external provider account is required.",
            keySetupSteps = listOf(
                "No API key is required. Import a supported LiteRT-LM model in NOUS Local AI settings."
            )
        ),
'''
if '"local_device" to ProviderAuthMetadata(' not in provider_code:
    marker = '        "gemini" to ProviderAuthMetadata('
    if marker not in provider_code:
        raise SystemExit("Provider catalog insertion point for local_device was not found")
    provider_code = provider_code.replace(marker, local_device_entry + marker, 1)
    provider_source.write_text(provider_code)

# Validate the local provider's explicit keyless mode in the metadata test.
provider_test = root / "ProviderAccountLinkerTest.kt"
s = provider_test.read_text()
if '"local_device" -> {' not in s:
    marker = '''                "custom" -> {
                    assertEquals(ProviderAuthSupportMode.API_KEY_ONLY, meta.supportMode)
                }'''
    replacement = '''                "local_device" -> {
                    assertEquals(ProviderAuthSupportMode.KEYLESS_FREE, meta.supportMode)
                    assertTrue(meta.apiKeysPortalUrl.isBlank())
                }
                "custom" -> {
                    assertEquals(ProviderAuthSupportMode.API_KEY_ONLY, meta.supportMode)
                }'''
    if marker not in s:
        raise SystemExit("Provider metadata test insertion point for local_device was not found")
    provider_test.write_text(s.replace(marker, replacement, 1))

print("Added explicit keyless Local Device provider authentication metadata.")
