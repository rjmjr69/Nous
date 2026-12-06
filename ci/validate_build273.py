from pathlib import Path
import sys

root = Path(sys.argv[1])
guard = (root / "app/src/main/java/com/aetherai/app/data/PollinationsBillingGuard.kt").read_text()
provider = (root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt").read_text()
image = (root / "app/src/main/java/com/aetherai/app/data/ImageGeneratorService.kt").read_text()
catalog = (root / "app/src/main/java/com/aetherai/app/data/ProviderCatalog.kt").read_text()
auth = (root / "app/src/main/java/com/aetherai/app/data/ProviderAccountLinker.kt").read_text()
activity = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/PollinationsBillingGuardTest.kt").read_text()
gradle = (root / "app/build.gradle.kts").read_text()

for token in (
    "https://gen.pollinations.ai/account/key",
    'json.optBoolean("valid", false) && json.optBoolean("questPollenOnly", false)',
    "freeOnlyMode || !allowPaidApi",
    "NOUS skipped this request"
):
    if token not in guard:
        raise SystemExit("Build273 billing guard invariant missing: " + token)

if provider.count("PollinationsBillingGuard.requireAllowed") < 2:
    raise SystemExit("Build273 must guard both streaming and non-streaming Pollinations chat.")
if "import org.json.JSONObject" not in image:
    raise SystemExit("Build273 image error parser JSONObject import missing.")
if "PollinationsBillingGuard.requireAllowed(" not in image:
    raise SystemExit("Build273 direct image-generation billing guard is missing.")
if "freeOnlyMode: Boolean = true" not in image or "allowPaidApi: Boolean = false" not in image:
    raise SystemExit("Build273 image generator must default to Free Only and paid-disabled.")
if 'replace("+", "%20")' not in image:
    raise SystemExit("Build273 prompt path must encode spaces as %20.")
if "black-forest-labs/flux.1-schnell" not in image:
    raise SystemExit("Build273 must use the verified canonical FLUX.1 Schnell model ID.")
if "Pollinations (Quest-only in Free Only)" not in catalog:
    raise SystemExit("Build273 provider label still implies Pollinations is inherently free.")
if "Quest Pollen only" not in auth:
    raise SystemExit("Build273 account-linking guidance must require Quest Pollen only.")
if activity.count("freeOnlyMode = freeOnlyMode") < 2 or activity.count("allowPaidApi = allowPaidApi") < 2:
    raise SystemExit("Build273 image-generation entry points are not both wired to owner cost settings.")
for test_name in ("freeOnlyAlwaysRequiresQuestOnlyKey", "keyInfoMustExplicitlyConfirmQuestOnlyRestriction"):
    if test_name not in tests:
        raise SystemExit("Build273 Pollinations billing regression test missing: " + test_name)
if "versionCode = 273" not in gradle or 'versionName = "1.10.227"' not in gradle:
    raise SystemExit("Build273 version stamp is incorrect.")
print("Build273 Pollinations Quest-only guard, direct image cost policy, routing integration and version stamp validated.")
